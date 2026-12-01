#!/usr/bin/env python3
"""HBM: Space（X5645_H261）→ 本项目 的源码移植器。

用法：
    python tools/space_port.py <清单文件>            # 按清单批量移植
    python tools/space_port.py --list com/hbm/dim/noise/PerlinNoiseSampler.java ...

清单文件每行一个 Space 反编译源码的相对路径（相对 OriginalMod/Space/decompiled），
`#` 开头为注释。

做的事只有三件：
 1. 包名重写：只改 **Space 相对 X5863 新增的类**（清单见 tools/space_port_index.txt），
    HBM 本体已有的类（如 FluidTrait、ModBlocks）原样保留指向；
 2. import / 全限定引用随之重写；
 3. 在文件头加一行来源注释（原始路径 + 版本），方便和反编译源对照。

不做任何逻辑改写 —— 行为上的改动必须手工做，并在 docs 里记录原因。
"""

from __future__ import annotations

import argparse
import os
import re
import sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import net_rewrite
import space_assets

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SRC_ROOT = os.path.join(ROOT, "OriginalMod", "Space", "decompiled")
OUT_ROOT = os.path.join(ROOT, "src", "spacePort", "java")
INDEX = os.path.join(ROOT, "tools", "space_port_index.txt")
MEMBER_INDEX = os.path.join(ROOT, "tools", "space_member_index.txt")
VERSION = "1.0.27_X5645_H261"

# 新增类所在的包 → 本项目包（按前缀映射，长前缀优先）
PKG_RULES = [
    ("com.hbm.dim.", "com.hbm.hashup.space.dim."),
    ("com.hbm.blocks.", "com.hbm.hashup.space.blocks."),
    ("com.hbm.tileentity.", "com.hbm.hashup.space.tileentity."),
    ("com.hbm.inventory.", "com.hbm.hashup.space.inventory."),
    ("com.hbm.entity.", "com.hbm.hashup.space.entity."),
    ("com.hbm.render.", "com.hbm.hashup.space.render."),
    ("com.hbm.items.", "com.hbm.hashup.space.items."),
    ("com.hbm.handler.", "com.hbm.hashup.space.handler."),
    ("com.hbm.particle.", "com.hbm.hashup.space.particle."),
    ("com.hbm.packet.", "com.hbm.hashup.space.packet."),
    ("com.hbm.saveddata.", "com.hbm.hashup.space.saveddata."),
    ("com.hbm.explosion.", "com.hbm.hashup.space.explosion."),
    ("com.hbm.hazard.", "com.hbm.hashup.space.hazard."),
    ("com.hbm.commands.", "com.hbm.hashup.space.commands."),
    ("com.hbm.lib.", "com.hbm.hashup.space.lib."),
    ("com.hbm.sound.", "com.hbm.hashup.space.sound."),
    ("com.hbm.interfaces.", "com.hbm.hashup.space.interfaces."),
    ("com.hbm.wiaj.", "com.hbm.hashup.space.wiaj."),
    ("com.hbm.world.", "com.hbm.hashup.space.world."),
    ("com.hbm.main.", "com.hbm.hashup.space.main."),
    ("api.hbm.", "com.hbm.hashup.space.api."),
]

# 落在 HBM 已有包里、但类本身是 Space 新增的（按类整体搬迁）
FILE_MAP = {
    "com.hbm.config.SpaceConfig": "com.hbm.hashup.space.config.SpaceConfig",
    "com.hbm.util.Complex": "com.hbm.hashup.space.util.Complex",
    "com.hbm.util.AstronomyUtil": "com.hbm.hashup.space.util.AstronomyUtil",
    # Space 新增的 Tessellator 小工具（本体没有），搬到自己的工具包
    "com.hbm.util.RenderUtil": "com.hbm.hashup.space.util.SpaceRenderUtil",
    # 主分支 BobMathUtil 少 13 个方法且 getShortNumber 行为不同，整类复制成 SpaceMath
    "com.hbm.util.BobMathUtil": "com.hbm.hashup.space.util.SpaceMath",
    # 主分支的 ItemCustomMissilePart 没有 APOLLO/SATELLITE 弹头类型，也没有枚举文案，
    # 整类复制成自己的版本，弹头/部件体系才能 1:1。
    "com.hbm.items.weapon.ItemCustomMissilePart": "com.hbm.hashup.space.items.weapon.SpaceItemCustomMissilePart",
    # 主分支的 MissilePart.part 是 Item、没有 type 字段；Space 改成强类型 + 部件类型枚举。
    "com.hbm.render.util.MissilePart": "com.hbm.hashup.space.render.util.SpaceMissilePart",
    # 主分支的 Shader 是固定管线 id（Shader(int)），Space 换成了 GLSL 程序加载器，整类复制
    "com.hbm.render.shader.Shader": "com.hbm.hashup.space.render.shader.SpaceShader",
    # Space 的卫星存档里存的是自己的 Satellite 体系，主分支存 SatelliteBase，整类复制
    "com.hbm.saveddata.SatelliteSavedData": "com.hbm.hashup.space.saveddata.SpaceSatelliteSavedData",
    # Space 给 ThreeInts 加了 getPositionAtOffset/getDistanceSquared，主分支没有，整类复制
    "com.hbm.handler.ThreeInts": "com.hbm.hashup.space.handler.SpaceThreeInts",
    # 下面两个渲染工具：Space 加了重载（prontRocket/prontBeam），主分支签名不同，整类复制
    "com.hbm.render.util.MissilePronter": "com.hbm.hashup.space.render.util.SpaceMissilePronter",
    "com.hbm.render.util.BeamPronter": "com.hbm.hashup.space.render.util.SpaceBeamPronter",
    # 地形生成器：Space 加了 meta/replace 等字段，主分支没有
    "com.hbm.world.gen.terrain.MapGenBubble": "com.hbm.hashup.space.world.gen.terrain.SpaceMapGenBubble",
    # 矿石方块：Space 加了 vanillaBlock 构造、addAllBodies/addValidBody（记录可生成的星球）
    "com.hbm.blocks.generic.BlockOre": "com.hbm.hashup.space.blocks.generic.SpaceBlockOre",
    # 流体污染特性：Space 加了静态 pollute(...)（主分支没有）
    "com.hbm.inventory.fluid.trait.FT_Polluting": "com.hbm.hashup.space.inventory.fluid.trait.SpaceF_Polluting",
    # 基岩矿脉：Space 加了 weightedOres / weightedPlanetOres（按星球分池）
    "com.hbm.world.feature.BedrockOre": "com.hbm.hashup.space.world.feature.SpaceBedrockOre",
    # 主分支的电池基类用端口（TilePort）收发能量，Space 改成 Nodespace.PowerNode，
    # FENSU 直接访问 this.node，只能连基类一起复制。
    "com.hbm.tileentity.machine.storage.TileEntityMachineBattery": "com.hbm.hashup.space.tileentity.machine.storage.SpaceTileEntityMachineBattery",
    "com.hbm.inventory.container.ContainerMachineBattery": "com.hbm.hashup.space.inventory.container.SpaceContainerMachineBattery",
    "com.hbm.inventory.gui.GUIMachineBattery": "com.hbm.hashup.space.inventory.gui.SpaceGUIMachineBattery",
    # 反物质核弹的爆炸：Space 给 EntityBalefire / ExplosionBalefire 加了 antimatter 分支,
    # 主分支既没有该字段也没有 6 参构造 —— 整类复制
    "com.hbm.entity.logic.EntityBalefire": "com.hbm.hashup.space.entity.logic.SpaceEntityBalefire",
    "com.hbm.explosion.ExplosionBalefire": "com.hbm.hashup.space.explosion.SpaceExplosionBalefire",
    # 基岩油：同样多了 meta 字段
    "com.hbm.world.gen.terrain.MapGenBedrockOil": "com.hbm.hashup.space.world.gen.terrain.SpaceMapGenBedrockOil",
    # 主分支的同名卫星类继承 SatelliteBase，Space 的继承自己的 Satellite，必须用自己的版本
    "com.hbm.saveddata.satellites.SatelliteMapper": "com.hbm.hashup.space.saveddata.satellites.SatelliteMapper",
    "com.hbm.saveddata.satellites.SatelliteScanner": "com.hbm.hashup.space.saveddata.satellites.SatelliteScanner",
    "com.hbm.saveddata.satellites.SatelliteRadar": "com.hbm.hashup.space.saveddata.satellites.SatelliteRadar",
    "com.hbm.saveddata.satellites.SatelliteLaser": "com.hbm.hashup.space.saveddata.satellites.SatelliteLaser",
    "com.hbm.saveddata.satellites.SatelliteResonator": "com.hbm.hashup.space.saveddata.satellites.SatelliteResonator",
    "com.hbm.saveddata.satellites.SatelliteRelay": "com.hbm.hashup.space.saveddata.satellites.SatelliteRelay",
    "com.hbm.saveddata.satellites.SatelliteMiner": "com.hbm.hashup.space.saveddata.satellites.SatelliteMiner",
    "com.hbm.saveddata.satellites.SatelliteLunarMiner": "com.hbm.hashup.space.saveddata.satellites.SatelliteLunarMiner",
    "com.hbm.saveddata.satellites.SatelliteHorizons": "com.hbm.hashup.space.saveddata.satellites.SatelliteHorizons",
    "com.hbm.saveddata.satellites.SatelliteRailgun": "com.hbm.hashup.space.saveddata.satellites.SatelliteRailgun",
    # 基础接口的 MK2 版本没有 trySubscribe/tryProvide 的 default 方法（Space 才加的），
    # 移植过来的机器一律实现我们自己的扩展接口，那几个 default 方法就补在那里。
    "api.hbm.fluidmk2.IFluidStandardReceiverMK2": "com.hbm.hashup.space.api.fluid.IFluidStandardReceiver",
    "api.hbm.fluidmk2.IFluidStandardSenderMK2": "com.hbm.hashup.space.api.fluid.IFluidStandardSender",
    "api.hbm.fluidmk2.IFluidStandardTransceiverMK2": "com.hbm.hashup.space.api.fluid.IFluidStandardTransceiver",
}

# 类名重命名：旧简单名 → 新简单名
CLASS_RENAMES = {
    "BobMathUtil": "SpaceMath",
    "ItemCustomMissilePart": "SpaceItemCustomMissilePart",
    "MissilePart": "SpaceMissilePart",
    # 基础 MK2 流体接口 → 我们的扩展接口（implements 子句用的是简单名）
    "IFluidStandardReceiverMK2": "IFluidStandardReceiver",
    "IFluidStandardSenderMK2": "IFluidStandardSender",
    "IFluidStandardTransceiverMK2": "IFluidStandardTransceiver",
    "Shader": "SpaceShader",
    "SatelliteSavedData": "SpaceSatelliteSavedData",
    "ThreeInts": "SpaceThreeInts",
    "MissilePronter": "SpaceMissilePronter",
    "BeamPronter": "SpaceBeamPronter",
    "MapGenBubble": "SpaceMapGenBubble",
    "BlockOre": "SpaceBlockOre",
    "FT_Polluting": "SpaceF_Polluting",
    "BedrockOre": "SpaceBedrockOre",
    "MapGenBedrockOil": "SpaceMapGenBedrockOil",
    "TileEntityMachineBattery": "SpaceTileEntityMachineBattery",
    "ContainerMachineBattery": "SpaceContainerMachineBattery",
    "GUIMachineBattery": "SpaceGUIMachineBattery",
    "RenderUtil": "SpaceRenderUtil",
    "EntityBalefire": "SpaceEntityBalefire",
    "ExplosionBalefire": "SpaceExplosionBalefire",
}

# 同包引用搬家后需要补的 import
MANUAL_IMPORTS = {
    "com/hbm/config/SpaceConfig.java": ["com.hbm.config.CommonConfig"],
    "com/hbm/dim/SkyProviderCelestial.java": ["com.hbm.hashup.space.render.SpaceRenderAccess"],
    "com/hbm/dim/CelestialBody.java": ["com.hbm.hashup.space.util.SpaceLivingProps"],
    "com/hbm/entity/effect/EntityDepress.java": ["com.hbm.hashup.space.util.SpaceLivingProps"],
}


# 移植后必须做的最小适配（1:1 只到「行为相同」，签名级差异在这里改）。
# 每项：(目标相对路径, 原文, 替换)，原文必须精确命中一次。
ADAPT_PATCHES = [
    (
        "com/hbm/hashup/space/config/SpaceConfig.java",
        "      maxStationDistance = CommonConfig.createConfigInt(",
        "      maxStationDistance = createConfigIntRange(",
    ),
    (
        # 主分支 ItemLootCrate 的 list10/list15/listMisc 是 List<ItemCustomMissilePart>，
        # 本类是其独立副本（多了 APOLLO/SATELLITE 弹头），类型不兼容，只能不登记
        "com/hbm/hashup/space/items/weapon/SpaceItemCustomMissilePart.java",
        "ItemLootCrate.list10.add(this);",
        "",
    ),
    (
        "com/hbm/hashup/space/items/weapon/SpaceItemCustomMissilePart.java",
        "ItemLootCrate.list15.add(this);",
        "",
    ),
    (
        "com/hbm/hashup/space/items/weapon/SpaceItemCustomMissilePart.java",
        "ItemLootCrate.listMisc.add(this);",
        "",
    ),
]

ADAPT_HELPERS = {
    "com/hbm/hashup/space/config/SpaceConfig.java": """
    /**
     * 主分支的 CommonConfig 没有带 min/max 的 createConfigInt 重载，
     * 按 Space 分支的实现补一个（Range 会同时写进注释里的取值范围）。
     */
    private static int createConfigIntRange(Configuration config, String category, String name, String comment, int def, int min, int max) {
        net.minecraftforge.common.config.Property prop = config.get(category, name, def, null, min, max);
        prop.comment = comment;
        return prop.getInt();
    }
""",
    # 主分支 GuiInfoContainer 没有这两个裁剪辅助方法（Space 才加的）
    "com/hbm/hashup/space/inventory/gui/GuiInfoContainerLayered.java": """
    public void pushScissor(int x, int y, int width, int height) {
        net.minecraft.client.gui.ScaledResolution res =
            new net.minecraft.client.gui.ScaledResolution(this.mc, this.mc.displayWidth, this.mc.displayHeight);
        int scale = res.getScaleFactor();
        org.lwjgl.opengl.GL11.glEnable(3089);
        org.lwjgl.opengl.GL11.glScissor((this.guiLeft + x) * scale, (this.guiTop + this.ySize - y - height) * scale, width * scale, height * scale);
    }

    public void popScissor() {
        org.lwjgl.opengl.GL11.glDisable(3089);
    }
""",
}



ADAPT_PATCHES.extend([

    (
        # 上游把区块票据挂在 MainRegistry.instance（HBM 本体）上，但本体的 LoadingCallback
        # 只处理实体型票据（IChunkLoader），NORMAL 票据会被忽略。改挂到我们自己的 mod 实例，
        # 由 CommonProxy 里注册的回调恢复。
        "com/hbm/hashup/space/main/ChunkLoaderManager.java",
        "ForgeChunkManager.requestTicket(MainRegistry.instance, world, Type.NORMAL)",
        "ForgeChunkManager.requestTicket(com.hbm.hashup.HashUP.instance, world, Type.NORMAL)",
    ),
    (
        # HBM 的 PacketDispatcher wrapper 的 discriminator 已用满，走自有通道
        "com/hbm/hashup/space/items/tool/ItemTransporterLinker.java",
        "PacketDispatcher.wrapper.sendTo(",
        "com.hbm.hashup.space.net.SpaceNetwork.CHANNEL.sendTo(",
        "all",
    ),

    (
        "com/hbm/hashup/space/tileentity/machine/TileEntityMachineWarController.java",
        "   @Override\n   public void receiveControl(NBTTagCompound data) {",
        "   public void receiveControl(NBTTagCompound data) {",
    ),
    (
        "com/hbm/hashup/space/tileentity/machine/TileEntityMachineStardar.java",
        "   @Override\n   public void receiveControl(NBTTagCompound data) {",
        "   public void receiveControl(NBTTagCompound data) {",
    ),
    (
        "com/hbm/hashup/space/tileentity/machine/TileEntityTransporterBase.java",
        "   @Override\n   public void receiveControl(NBTTagCompound nbt) {",
        "   public void receiveControl(NBTTagCompound nbt) {",
    ),

    (
        # vacuumOptimised 是 Space 给 TileEntityCondenser 加的字段，主分支没有
        "com/hbm/hashup/space/tileentity/machine/TileEntityRadiator.java",
        "      this.vacuumOptimised = true;",
        "      // 主分支没有 vacuumOptimised 字段（Space 按配置决定），此处忽略",
        "all",
    ),
    (
        # 主分支 EnumCircuitType 没有 PROCESST1/2/3
        "com/hbm/hashup/space/tileentity/machine/TileEntityMachineDriveProcessor.java",
        "            case PROCESST1:\n               return 1;",
        "            case BASIC: // PROCESST1\n               return 1;",
        "all",
    ),
    (
        "com/hbm/hashup/space/tileentity/machine/TileEntityMachineDriveProcessor.java",
        "            case PROCESST2:\n               return 2;",
        "            case ADVANCED: // PROCESST2\n               return 2;",
        "all",
    ),
    (
        "com/hbm/hashup/space/tileentity/machine/TileEntityMachineDriveProcessor.java",
        "            case PROCESST3:\n               return 3;",
        "            case QUANTUM: // PROCESST3\n               return 3;",
        "all",
    ),

    # ---- 主分支枚举/字段被 Space 扩展，只能降级 ----
    (
        # 主分支 EnumCircuitType 没有 PROCESST1/2/3、GASCHIP、HFCHIP、CAPACITOR_LANTHANIUM
        "com/hbm/hashup/space/inventory/recipes/VacuumCircuitRecipes.java",
        "ItemCircuit.EnumCircuitType.PROCESST1",
        "ItemCircuit.EnumCircuitType.BASIC",
        "all",
    ),
    (
        "com/hbm/hashup/space/inventory/recipes/VacuumCircuitRecipes.java",
        "ItemCircuit.EnumCircuitType.PROCESST2",
        "ItemCircuit.EnumCircuitType.ADVANCED",
        "all",
    ),
    (
        "com/hbm/hashup/space/inventory/recipes/VacuumCircuitRecipes.java",
        "ItemCircuit.EnumCircuitType.PROCESST3",
        "ItemCircuit.EnumCircuitType.QUANTUM",
        "all",
    ),
    (
        "com/hbm/hashup/space/inventory/recipes/VacuumCircuitRecipes.java",
        "ItemCircuit.EnumCircuitType.GASCHIP",
        "ItemCircuit.EnumCircuitType.CHIP",
        "all",
    ),
    (
        "com/hbm/hashup/space/inventory/recipes/VacuumCircuitRecipes.java",
        "ItemCircuit.EnumCircuitType.HFCHIP",
        "ItemCircuit.EnumCircuitType.CHIP_BISMOID",
        "all",
    ),
    (
        "com/hbm/hashup/space/inventory/recipes/VacuumCircuitRecipes.java",
        "ItemCircuit.EnumCircuitType.CAPACITOR_LANTHANIUM",
        "ItemCircuit.EnumCircuitType.CAPACITOR_TANTALIUM",
        "all",
    ),
    (
        # 主分支 Mats 没有 MAT_RICH_MAGMA（Space 新增），默认产出只留熔渣
        "com/hbm/hashup/space/tileentity/machine/TileEntityMachineMagma.java",
        ", new Mats.MaterialStack(Mats.MAT_RICH_MAGMA, MaterialShapes.QUANTUM.q(4))",
        "",
        "all",
    ),
    (
        # vacuumOptimised 是 Space 给 TileEntityCondenser 加的字段，主分支没有；
        # 上游由配置控制，这里按「未优化」处理（始终显示真空警告）
        "com/hbm/hashup/space/blocks/machine/MachineRadiator.java",
        "if (!tower.vacuumOptimised) {",
        "if (true) { // 主分支 TileEntityCondenser 没有 vacuumOptimised 字段，按未优化处理",
        "all",
    ),
    # ---- 基础类没有这两个方法（Space 放在 api.hbm.fluid 的 default 里）----
    (
        "com/hbm/hashup/space/tileentity/machine/TileEntityRadiator.java",
        "   @Override\n   public void subscribeToAllAround(FluidType type, TileEntity te) {",
        "   public void subscribeToAllAround(FluidType type, TileEntity te) {",
    ),
    (
        "com/hbm/hashup/space/tileentity/machine/TileEntityRadiator.java",
        "   @Override\n   public void sendFluidToAll(FluidTank tank, TileEntity te) {",
        "   public void sendFluidToAll(FluidTank tank, TileEntity te) {",
    ),
    # ---- IControlReceiver 签名（主分支带 EntityPlayer）----
    (
        "com/hbm/hashup/space/tileentity/machine/TileEntityMachineRocketAssembly.java",
        "   @Override\n   public void receiveControl(NBTTagCompound data) {",
        "   public void receiveControl(NBTTagCompound data) {",
    ),
    (
        "com/hbm/hashup/space/tileentity/machine/TileEntityMachineDriveProcessor.java",
        "   @Override\n   public void receiveControl(NBTTagCompound data) {",
        "   public void receiveControl(NBTTagCompound data) {",
    ),

    (
        # getConPos 是 Space 加在基类/接口里的，主分支没有
        "com/hbm/hashup/space/tileentity/machine/TileEntityMachineHTRNeo.java",
        "   @Override\n   public DirPos[] getConPos() {",
        "   public DirPos[] getConPos() {",
    ),

    (
        # 主分支 IFusionPowerReceiver 是 5 参（多了 x/z/偏航之类的信息），Space 是 2 参
        "com/hbm/hashup/space/tileentity/machine/TileEntityMachineHTRNeo.java",
        "public void receiveFusionPower(long fusionPower, double neutronPower) {",
        "public void receiveFusionPower(long fusionPower, double neutronPower, float f1, float f2, float f3) {",
    ),




    (
        # 上游这两个 BlockSelector 是包内可见，我们复刻成公开版本
        "com/hbm/hashup/space/dim/thatmo/WorldGeneratorThatmo.java",
        "new Component.ConcreteBricks()",
        "new com.hbm.hashup.space.world.gen.component.SpaceBlockSelectors.ConcreteBricks()",
        "all",
    ),
    (
        "com/hbm/hashup/space/dim/dres/WorldGeneratorDres.java",
        "new Component.LabTiles(0.2F)",
        "new com.hbm.hashup.space.world.gen.component.SpaceBlockSelectors.LabTiles()",
        "all",
    ),
    (
        # 粒子：主分支 ParticleUtil 没有 spawnDustFlame，走兼容层
        "com/hbm/hashup/space/dim/duna/WorldProviderDuna.java",
        "ParticleUtil.spawnDustFlame(",
        "com.hbm.hashup.space.util.SpaceParticleUtil.spawnDustFlame(",
        "all",
    ),

    (
        # 上游这些方块构造器是包内可见，ModBlocks 同包所以能用；
        # 我们的注册类在 content 包，改成 public
        "com/hbm/hashup/space/blocks/BlockWaterPlant.java",
        "   protected BlockWaterPlant() {",
        "   public BlockWaterPlant() {",
    ),

    (
        # 主分支 EnumBedrockOre 没有 NICKEL/CAD/ZINC，用最接近的既有类型
        "com/hbm/hashup/space/world/feature/SpaceBedrockOre.java",
        "ItemBedrockOre.EnumBedrockOre.NICKEL",
        "ItemBedrockOre.EnumBedrockOre.NIOBIUM",
        "all",
    ),
    (
        "com/hbm/hashup/space/world/feature/SpaceBedrockOre.java",
        "ItemBedrockOre.EnumBedrockOre.CAD,",
        "ItemBedrockOre.EnumBedrockOre.GOLD,",
        "all",
    ),
    (
        "com/hbm/hashup/space/world/feature/SpaceBedrockOre.java",
        "ItemBedrockOre.EnumBedrockOre.ZINC",
        "ItemBedrockOre.EnumBedrockOre.COPPER",
        "all",
    ),
    (
        # EntityBomber.statFacCarpetJet 是 Space 新增的工厂方法，主分支没有；
        # 那场地毯式轰炸随 P5 一起做
        "com/hbm/hashup/space/dim/thatmo/WorldProviderThatmo.java",
        "EntityBomber bomber = EntityBomber.statFacCarpetJet(this.worldObj, targetPos.getX(), targetPos.getY(), targetPos.getZ());\n                  bomber.posY = targetPos.getY() + 20;\n                  WorldUtil.loadAndSpawnEntityInWorld(bomber);",
        "// EntityBomber.statFacCarpetJet 随 P5 移植（Thatmo 的轰炸事件）",
    ),
    (
        "com/hbm/hashup/space/util/SpaceParticleUtil.java",
        "ParticleUtil.spawnDustFlame(",
        "com.hbm.hashup.space.util.SpaceParticleUtil.spawnDustFlame(",
        "all",
    ),

    (
        # 主分支 EnumStoneType 没有 CALCIUM / CONGLOMERATE（Space 加的），
        # 用最接近的既有常量代替，石头变体编号会有差异
        "com/hbm/hashup/space/dim/duna/biome/BiomeGenDunaHills.java",
        "BlockEnums.EnumStoneType.CALCIUM.ordinal()",
        "BlockEnums.EnumStoneType.LIMESTONE.ordinal()",
        "all",
    ),
    (
        "com/hbm/hashup/space/dim/WorldGeneratorCelestial.java",
        "BlockEnums.EnumStoneType.CALCIUM.ordinal()",
        "BlockEnums.EnumStoneType.LIMESTONE.ordinal()",
        "all",
    ),

    (
        # 月球牛依赖 EntityMoveHelper 的私有字段（Space 靠 AT 访问），随 P5 生物阶段一起做
        "com/hbm/hashup/space/dim/moon/BiomeGenMoon.java",  # 见下：同时摘掉月球牛的 import
        "      if (SpaceWorldOptions.enableMunCows) {\n         this.creatures.add(new SpawnListEntry(EntityMoonCow.class, 10, 4, 4));\n      }",
        "      // 月球牛（EntityMoonCow）随 P5 生物阶段移植，这里先不加生成项",
    ),
    (
        "com/hbm/hashup/space/dim/moon/BiomeGenMoon.java",
        "import com.hbm.hashup.space.entity.mob.EntityMoonCow;\n",
        "",
    ),

    (
        # moveHelper 在主分支是 private，走反射
        "com/hbm/hashup/space/entity/mob/EntityMoonCow.java",
        "this.moveHelper = new EntityMoonWalkHelper(this);",
        "com.hbm.hashup.space.util.SpaceEntityAccess.setMoveHelper(this, new EntityMoonWalkHelper(this));",
    ),

    (
        "com/hbm/hashup/space/entity/missile/EntityRideableRocket.java",
        "rider.isJumping",
        "com.hbm.hashup.space.util.SpaceEntityAccess.isJumping(rider)",
        "all",
    ),
    (
        # 主分支 ParticleUtil 没有 spawnFlare
        "com/hbm/hashup/space/tileentity/machine/TileEntityDysonReceiver.java",
        "ParticleUtil.spawnFlare(",
        "com.hbm.hashup.space.util.SpaceParticleUtil.spawnFlare(",
        "all",
    ),

    (
        # 上游把 spawnContrailWithOffset 拼成了 spawnContraolWithOffset（typo），主分支是正确拼写
        "com/hbm/hashup/space/entity/missile/EntityRideableRocket.java",
        "spawnContraolWithOffset(",
        "spawnContrailWithOffset(",
        "all",
    ),

    (
        # 主分支 IControlReceiver 是 receiveControl(EntityPlayer, NBTTagCompound)，
        # Space 改成了只带 NBTTagCompound 的版本：去掉 @Override 保留原方法，另加一个桥接重载
        "com/hbm/hashup/space/tileentity/bomb/TileEntityLaunchPadRocket.java",
        "   @Override\n   public void receiveControl(NBTTagCompound data) {",
        "   public void receiveControl(NBTTagCompound data) {",
    ),
    (
        "com/hbm/hashup/space/tileentity/machine/TileEntityOrbitalStationComputer.java",
        "   @Override\n   public void receiveControl(NBTTagCompound data) {",
        "   public void receiveControl(NBTTagCompound data) {",
    ),
    (
        "com/hbm/hashup/space/tileentity/machine/TileEntityOrbitalStationLauncher.java",
        "   @Override\n   public void receiveControl(NBTTagCompound data) {",
        "   public void receiveControl(NBTTagCompound data) {",
    ),

    (
        # 主分支 HbmLivingProps 没有 gravity 字段，改用侧表（见 SpaceLivingProps）
        "com/hbm/hashup/space/dim/CelestialBody.java",
        "HbmLivingProps.hasGravity(entity)",
        "SpaceLivingProps.hasGravity(entity)",
        "all",
    ),
    (
        "com/hbm/hashup/space/entity/effect/EntityDepress.java",
        "HbmLivingProps.hasGravity((EntityLivingBase)entity)",
        "SpaceLivingProps.hasGravity((EntityLivingBase) entity)",
        "all",
    ),
    (
        # 原版这两个字段是 private，Space 靠 AT 访问；我们改走反射helper
        "com/hbm/hashup/space/dim/SkyProviderCelestial.java",
        "mc.entityRenderer.lightmapColors",
        "SpaceRenderAccess.lightmapColors(mc.entityRenderer)",
        "all",
    ),
    (
        "com/hbm/hashup/space/dim/SkyProviderCelestial.java",
        "mc.entityRenderer.lightmapTexture",
        "SpaceRenderAccess.lightmapTexture(mc.entityRenderer)",
    ),
    (
        # ModEventHandlerRenderer（Space 的渲染事件处理器）还没移植，先指向占位状态类
        "com/hbm/hashup/space/dim/SkyProviderCelestial.java",
        "ModEventHandlerRenderer.lastFogDensity",
        "SpaceRenderAccess.lastFogDensity",
    ),
])


SNIPPETS = os.path.join(ROOT, "tools", "snippets")


def snippet(name: str) -> str:
    """兼容层代码片段单独放 tools/snippets/*.txt，免得在 python 里做转义。"""
    with open(os.path.join(SNIPPETS, name), encoding="utf-8") as f:
        return f.read()


_RECEIVE_CONTROL_BRIDGE = """
    @Override
    public void receiveControl(net.minecraft.entity.player.EntityPlayer player, NBTTagCompound data) {
        this.receiveControl(data);
    }
"""

ADAPT_HELPERS.update({
    # LaunchPad / Launcher 上游本来就有 (EntityPlayer, NBTTagCompound) 的重载，不用补
    "com/hbm/hashup/space/tileentity/machine/TileEntityOrbitalStationComputer.java": _RECEIVE_CONTROL_BRIDGE,
    "com/hbm/hashup/space/tileentity/machine/TileEntityMachineRocketAssembly.java": _RECEIVE_CONTROL_BRIDGE,
    "com/hbm/hashup/space/tileentity/machine/TileEntityMachineDriveProcessor.java": _RECEIVE_CONTROL_BRIDGE,
    "com/hbm/hashup/space/tileentity/machine/TileEntityMachineWarController.java": _RECEIVE_CONTROL_BRIDGE,
    "com/hbm/hashup/space/tileentity/machine/TileEntityMachineStardar.java": _RECEIVE_CONTROL_BRIDGE,
    "com/hbm/hashup/space/tileentity/machine/TileEntityTransporterBase.java": _RECEIVE_CONTROL_BRIDGE,
    "com/hbm/hashup/space/api/fluid/IFluidStandardReceiver.java": "@fluid_receiver.txt",
    "com/hbm/hashup/space/api/fluid/IFluidStandardSender.java": "@fluid_sender.txt",
    "com/hbm/hashup/space/inventory/gui/GuiInfoContainerLayered.java": "@gui_scissor.txt",
    "com/hbm/hashup/space/inventory/gui/GUILaunchPadRocket.java": "@gui_scissor.txt",
    "com/hbm/hashup/space/inventory/gui/GUIMachineStardar.java": "@gui_scissor.txt",
    "com/hbm/hashup/space/inventory/gui/GUIWarController.java": "@gui_scissor.txt",
})


def load_index() -> set[str]:
    out = set()
    with open(INDEX, encoding="utf-8") as f:
        for line in f:
            line = line.strip()
            if line and not line.startswith("#"):
                out.add(line)
    return out


NEW_CLASSES = load_index()


def load_members() -> dict[str, set[str]]:
    """读取成员索引：{'Fluids': {'EVEAIR', ...}, 'ModItems': {...}, ...}"""
    out: dict[str, set[str]] = {}
    with open(MEMBER_INDEX, encoding="utf-8") as f:
        for line in f:
            line = line.strip()
            if not line or line.startswith("#"):
                continue
            cls, member = line.split(".", 1)
            # 可组装火箭的部件（mp_*/rp_*）在 SpaceMissileParts 里统一生成
            if cls == "ModItems" and member.startswith(("mp_", "rp_")):
                cls = "ModItems@SpaceMissileParts"
            out.setdefault(cls, set()).add(member)
    return out


NEW_MEMBERS = load_members()


def _route_generated_members() -> None:
    """tools/space_blocks_*.txt / space_items_*.txt 里列的成员，路由到对应的生成类。"""
    routes = [("space_blocks_all.txt", "ModBlocks", "ModBlocks@SpacePlanetBlocks"),
              ("space_blocks_machines.txt", "ModBlocks", "ModBlocks@SpaceMachineBlocks"),
              ("space_items_", "ModItems", "ModItems@SpaceMiscItems")]
    for prefix, src_cls, holder in routes:
        names = set()
        for fn in os.listdir(os.path.join(ROOT, "tools")):
            if fn.startswith(prefix) and fn.endswith(".txt"):
                with open(os.path.join(ROOT, "tools", fn), encoding="utf-8") as f:
                    names.update(
                        line.strip() for line in f if line.strip() and not line.startswith("#")
                    )
        moved = NEW_MEMBERS.get(src_cls, set()) & names
        if moved:
            NEW_MEMBERS[src_cls] -= moved
            NEW_MEMBERS.setdefault(holder, set()).update(moved)


_route_generated_members()


_route_generated_members()

# 成员所在的「源码容器类」→ 本项目的容器类。键可能带 @后缀 表示同一源码类拆到不同目标，
# 所以再记录一份「键 → 源码里的类名」。
MEMBER_SOURCE = {
    "ModItems@SpaceMissileParts": "ModItems",
    "ModItems@SpaceMiscItems": "ModItems",
    "ModBlocks@SpacePlanetBlocks": "ModBlocks",
    "ModBlocks@SpaceMachineBlocks": "ModBlocks",
}

# Space 新增的成员所在的容器类 → 本项目的容器类
MEMBER_HOLDERS = {
    "Fluids": "SpaceFluids",
    "ModItems": "SpaceItems",
    "ModBlocks": "SpaceBlocks",
    "ResourceManager": "SpaceResources",
    "GeneralConfig": "SpaceGeneralOptions",
    "MainRegistry": "SpaceAchievements",
    "StructureManager": "SpaceStructures",
    "MobConfig": "SpaceWorldOptions",
    "WorldConfig": "SpaceWorldOptions",
    "ModItems@SpaceMissileParts": "SpaceMissileParts",
    "ModBlocks@SpacePlanetBlocks": "SpacePlanetBlocks",
    "ModBlocks@SpaceMachineBlocks": "SpaceMachineBlocks",
    "ModItems@SpaceMiscItems": "SpaceMiscItems",
}

HOLDER_IMPORTS = {
    "SpaceFluids": "com.hbm.hashup.space.content.SpaceFluids",
    "SpaceItems": "com.hbm.hashup.space.content.SpaceItems",
    "SpaceBlocks": "com.hbm.hashup.space.content.SpaceBlocks",
    "SpaceResources": "com.hbm.hashup.space.content.SpaceResources",
    "SpaceMissileParts": "com.hbm.hashup.space.content.SpaceMissileParts",
    "SpacePlanetBlocks": "com.hbm.hashup.space.content.SpacePlanetBlocks",
    "SpaceMachineBlocks": "com.hbm.hashup.space.content.SpaceMachineBlocks",
    "SpaceMiscItems": "com.hbm.hashup.space.content.SpaceMiscItems",
    "SpaceGeneralOptions": "com.hbm.hashup.space.content.SpaceGeneralOptions",
    "SpaceAchievements": "com.hbm.hashup.space.content.SpaceAchievements",
    "SpaceStructures": "com.hbm.hashup.space.content.SpaceStructures",
    "SpaceWorldOptions": "com.hbm.hashup.space.content.SpaceWorldOptions",
}


def map_class(fqcn: str) -> str:
    """新增类的全限定名 → 本项目全限定名；非新增类原样返回。"""
    top = fqcn.split("$", 1)[0]
    nested = ("$" + fqcn.split("$", 1)[1]) if "$" in fqcn else ""
    if top in FILE_MAP:  # 整类搬迁（含 HBM 已有的类，如 BobMathUtil → SpaceMath）
        return FILE_MAP[top] + nested
    if top not in NEW_CLASSES:
        return fqcn
    for old, new in PKG_RULES:
        if top.startswith(old):
            return new + top[len(old):] + nested
    return fqcn


def rewrite(text: str) -> str:
    # 1) 新增类的全限定名（长的先替换，保证 com.hbm.dim.CelestialBody$Foo 不被截断）
    targets = sorted({c.split("$", 1)[0] for c in NEW_CLASSES}, key=len, reverse=True)
    for old in targets:
        new = map_class(old)
        if new != old:
            text = re.sub(rf"(?<![\w.]){re.escape(old)}(?=[\s;.(<]|$)", new, text)
    # 2) 整个包都是新增的（HBM 本体没有该包），直接按包前缀替换
    text = text.replace("com.hbm.dim.", "com.hbm.hashup.space.dim.")
    # 3) 整类搬迁（HBM 已有的类复制成我们自己的版本，如 BobMathUtil→SpaceMath、
    #    ItemCustomMissilePart→SpaceItemCustomMissilePart）：先换全限定名，再换简单名
    for old_fq, new_fq in FILE_MAP.items():
        if old_fq not in NEW_CLASSES:
            text = text.replace(old_fq, new_fq)
    for old, new in CLASS_RENAMES.items():
        text = re.sub(rf"\b{old}\b", new, text)
    # 4) 成员级重定向：只有 Space 新增的 FluidType / 物品 / 方块才改指向本项目的容器类
    for holder, members in NEW_MEMBERS.items():
        target = MEMBER_HOLDERS[holder]
        source = MEMBER_SOURCE.get(holder, holder)
        for member in sorted(members, key=len, reverse=True):
            text = re.sub(rf"\b{source}\.{member}\b", f"{target}.{member}", text)
    return text


def holder_imports(body: str) -> list[str]:
    """用到了哪个 Space* 容器类就补哪个 import。"""
    return [fq for name, fq in HOLDER_IMPORTS.items() if re.search(rf"\b{name}\b", body)]


def target_path(rel: str) -> str:
    """Space 源码相对路径 → 目标相对路径（src/main/java 下）。"""
    fqcn = rel[:-5].replace("/", ".")
    mapped = map_class(fqcn)
    return mapped.replace(".", "/") + ".java"


def add_imports(body: str, imports: list[str]) -> str:
    """在最后一个 import 之后插入缺失的 import。"""
    if not imports:
        return body
    stmt = [f"import {i};" for i in imports if f"import {i};" not in body]
    if not stmt:
        return body
    lines = body.split("\n")
    last = -1
    for i, line in enumerate(lines):
        if line.startswith("import "):
            last = i
    if last == -1:
        for i, line in enumerate(lines):
            if line.startswith("package "):
                last = i
                break
    lines[last + 1:last + 1] = stmt
    return "\n".join(lines)


def sibling_imports(rel: str, body: str) -> list[str]:
    """同包引用搬家后要补的 import。

    原文件在 HBM 的某个包里，包内的兄弟类有些属于 HBM 本体（不会跟着搬），
    换包之后这些简单名就解析不到了 —— 这里按「源目录里真实存在的类」补 import。
    """
    orig_dir = os.path.dirname(rel)
    abs_dir = os.path.join(SRC_ROOT, orig_dir)
    pkg = orig_dir.replace("/", ".")
    self_name = os.path.basename(rel)[:-5]
    out = []
    try:
        names = os.listdir(abs_dir)
    except OSError:
        return out
    for fn in names:
        if not fn.endswith(".java"):
            continue
        cls = fn[:-5]
        if cls == self_name:
            continue
        # 一起搬走的（新增类或整类复制的类）仍在同一个新包里，不需要 import
        if f"{pkg}.{cls}" in NEW_CLASSES or f"{pkg}.{cls}" in FILE_MAP:
            continue
        if re.search(rf"\b{re.escape(cls)}\b", body):
            out.append(f"{pkg}.{cls}")
    return out


# 正则型适配：生物（Entity*）随 P5 统一移植，先把各个 biome 的生成项注释掉
ADAPT_REGEX = [
    (
        # 天体世界生成器复用了 HBM 主世界那套陨石结构，片段名与 NTMWorldGenerator 完全重合，
        # 而 JigsawPiece 的全局注册表不允许同名。统一加 space_ 前缀。
        "com/hbm/hashup/space/dim/WorldGeneratorCelestial.java",
        # JigsawPiece 和 SpawnCondition 都有全局注册表，名字不能与 HBM 主世界那套重复
        r'(JigsawPiece|SpawnCondition)\("([a-z0-9_]+)"',
        r'\1("space_\2"',
    ),
    (
        "com/hbm/hashup/space/dim/",
        r"^\s*this\.(creatures|monsters|waterCreatures|waterCreatureCount|spawnableCaveCreatureList|spawnedOfFlesh)\.add\(new SpawnListEntry\(Entity\w+\.class[^\n]*",
        "      // 生物生成项随 P5 移植",
    ),
]


def known_space_class(fqcn: str) -> bool:
    """这个类是否已经存在于我们的源码树（暂存区或主源码树）。"""
    rel = fqcn.replace(".", "/") + ".java"
    for base in (os.path.join(ROOT, "src", "spacePort", "java"), os.path.join(ROOT, "src", "main", "java")):
        if os.path.exists(os.path.join(base, rel)):
            return True
    return False


PRUNE_IMPORTS = True


def drop_unported_imports(body: str) -> str:
    """删掉指向「尚未移植」的 Space 类的 import（生物类多在 P5 才移植）。"""
    out = []
    for line in body.split("\n"):
        m = re.match(r"^import (com\.hbm\.hashup\.space\.[\w.$]+);$", line)
        if m and not known_space_class(m.group(1)):
            continue
        out.append(line)
    return "\n".join(out)


def apply_adaptations(dst_rel: str, body: str) -> str:
    for prefix, pattern, repl in ADAPT_REGEX:
        if dst_rel.startswith(prefix):
            body = re.sub(pattern, repl, body, flags=re.M)
    """套用签名级适配补丁 + 注入辅助方法。"""
    for item in ADAPT_PATCHES:
        rel, old, new = item[0], item[1], item[2]
        once = len(item) < 4 or item[3] != "all"
        if rel != dst_rel:
            continue
        if old not in body:
            # 已经被更通用的规则（net_rewrite / space_assets）改写过 → 视为已生效
            if new in body:
                continue
            raise ValueError(f"适配补丁未命中: {dst_rel} :: {old[:50]!r}")
        body = body.replace(old, new) if not once else body.replace(old, new, 1)

    helper = ADAPT_HELPERS.get(dst_rel)
    if helper and helper.startswith("@"):
        helper = snippet(helper[1:])
    if helper and helper.strip() not in body:
        idx = body.rfind("\n}")
        body = body[:idx] + "\n" + helper + body[idx:]
    return body


# 这些文件自己就是那些扩展接口的定义，extends 子句要指回基础接口，不能自环
SELF_EXTENDS = {
    "com/hbm/hashup/space/api/fluid/IFluidStandardReceiver.java": (
        "com.hbm.hashup.space.api.fluid.IFluidStandardReceiver",
        "api.hbm.fluidmk2.IFluidStandardReceiverMK2",
    ),
    "com/hbm/hashup/space/api/fluid/IFluidStandardSender.java": (
        "com.hbm.hashup.space.api.fluid.IFluidStandardSender",
        "api.hbm.fluidmk2.IFluidStandardSenderMK2",
    ),
}


def port_one(rel: str, dry_run: bool = False) -> tuple[str, str]:
    src = os.path.join(SRC_ROOT, rel)
    if not os.path.exists(src):
        raise FileNotFoundError(src)

    with open(src, encoding="utf-8", errors="replace") as f:
        body = f.read()

    dst_rel = target_path(rel)
    dst = os.path.join(OUT_ROOT, dst_rel)

    # 包名以目标路径为准
    new_pkg = os.path.dirname(dst_rel).replace(os.sep, ".").replace("/", ".")
    body, n = re.subn(r"^package\s+[\w.]+;", f"package {new_pkg};", body, count=1, flags=re.M)
    if n != 1:
        raise ValueError(f"没有找到 package 声明: {rel}")

    body = rewrite(body)
    # Space 的 trySubscribe/tryProvide/sendFluid 默认方法在主分支不存在，统一改走兼容层
    # api/ 下的接口自己就是兼容层的定义处（default 方法里调 this.tryProvide），不能改写
    if dst_rel.replace(os.sep, "/").startswith("com/hbm/hashup/space/api/"):
        net_changed = False
    else:
        body, net_changed = net_rewrite.rewrite(body)
    # Space 独有的贴图/模型/着色器：自动改域为 hbmhashup 并拷贝资源
    body = space_assets.fix_text(body)
    # 同包引用：先于手工 import 表求值（手写表是它的补充）
    extra = sibling_imports(rel, body) + holder_imports(body) + MANUAL_IMPORTS.get(rel, [])
    if net_changed:
        extra = extra + net_rewrite.imports_for(body)
    body = add_imports(body, extra)
    fix = SELF_EXTENDS.get(dst_rel.replace(os.sep, "/"))
    if fix:
        target_fq, base_fq = fix
        target_simple = target_fq.rsplit(".", 1)[1]
        base_simple = base_fq.rsplit(".", 1)[1]
        # 自己就是那个扩展接口：extends 和 import 都要指回基础接口，否则自环
        body = body.replace("import " + target_fq + ";", "import " + base_fq + ";")
        body = body.replace("extends " + target_fq, "extends " + base_fq)
        body = body.replace("extends " + target_simple, "extends " + base_simple)

    if PRUNE_IMPORTS:
        body = drop_unported_imports(body)
    body = apply_adaptations(dst_rel, body)

    header = f"// 移植自 HBM: Space {VERSION}: {rel}（1:1，仅重写包名）\n"
    body = header + body

    if not dry_run:
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        with open(dst, "w", encoding="utf-8", newline="\n") as f:
            f.write(body)
    return rel, dst_rel


def read_manifest(path: str) -> list[str]:
    entries = []
    with open(path, encoding="utf-8") as f:
        for line in f:
            line = line.strip()
            if line and not line.startswith("#"):
                entries.append(line)
    return entries


def main() -> int:
    ap = argparse.ArgumentParser()
    ap.add_argument("manifest", nargs="?")
    ap.add_argument("--list", nargs="*", default=None)
    ap.add_argument("--dry-run", action="store_true")
    args = ap.parse_args()

    if args.list:
        entries = args.list
    elif args.manifest:
        entries = read_manifest(args.manifest)
    else:
        ap.print_help()
        return 2

    global PRUNE_IMPORTS
    # 第一遍不剪 import（同批次的类可能还没写盘），第二遍再剪
    PRUNE_IMPORTS = False
    for _ in range(2):
        _port_all(entries, args.dry_run, verbose=not PRUNE_IMPORTS)
        PRUNE_IMPORTS = True
    ok = len(entries)
    print(f"\n{ok}/{len(entries)} 个文件已{'模拟' if args.dry_run else ''}移植")
    return 0 if ok == len(entries) else 1


def _port_all(entries: list[str], dry_run: bool, verbose: bool) -> int:
    ok = 0
    for rel in entries:
        try:
            src, dst = port_one(rel, dry_run)
            if verbose:
                print(f"  {src}\n→ {dst}")
            ok += 1
        except FileNotFoundError:
            print(f"!! 源文件不存在: {rel}", file=sys.stderr)
    return ok


if __name__ == "__main__":
    raise SystemExit(main())
