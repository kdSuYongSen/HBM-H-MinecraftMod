// 手工编写（非反编译产物）：Space 内容的客户端渲染绑定。
package com.hbm.hashup.space.client;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.client.registry.RenderingRegistry;

/**
 * 把移植过来的 TileEntitySpecialRenderer 绑定到对应的 TE。
 * 只在客户端调用（服务端走 CommonProxy 分支）。
 */
public final class SpaceClientContent {

    private SpaceClientContent() {}


    /** TE 分布在这几个子包里（上游按功能分包），按顺序找。 */
    private static final String[] TE_PACKAGES = {
        "com.hbm.hashup.space.tileentity.machine.",
        "com.hbm.hashup.space.tileentity.machine.oil.",
        "com.hbm.hashup.space.tileentity.machine.storage.",
    };

    private static Class<?> findTileEntity(String simpleName) throws ClassNotFoundException {
        for (String pkg : TE_PACKAGES) {
            try {
                return Class.forName(pkg + simpleName);
            } catch (ClassNotFoundException ignored) {
                // 继续找下一个包
            }
        }
        throw new ClassNotFoundException("找不到 TE 类: " + simpleName);
    }

    /** 按简单类名绑定渲染器：省掉一长串全限定名，也便于后续批量补。 */
    private static void bind(String teSimpleName, String renderSimpleName) {
        try {
            Class<?> te = findTileEntity(teSimpleName);
            Class<?> render = Class.forName("com.hbm.hashup.space.render.tileentity." + renderSimpleName);
            ClientRegistry.bindTileEntitySpecialRenderer(
                (Class<? extends net.minecraft.tileentity.TileEntity>) te,
                (net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer) render.newInstance());
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("绑定渲染器失败: " + teSimpleName + " -> " + renderSimpleName, e);
        }
    }

    public static void register() {
        ClientRegistry.bindTileEntitySpecialRenderer(
            com.hbm.hashup.space.tileentity.machine.TileEntityAirScrubber.class,
            new com.hbm.hashup.space.render.tileentity.RenderAirScrubber());
        ClientRegistry.bindTileEntitySpecialRenderer(
            com.hbm.hashup.space.tileentity.machine.TileEntityAtmoTower.class,
            new com.hbm.hashup.space.render.tileentity.RenderAtmoTower());
        ClientRegistry.bindTileEntitySpecialRenderer(
            com.hbm.hashup.space.tileentity.machine.TileEntityAtmosphericCompressor.class,
            new com.hbm.hashup.space.render.tileentity.RenderAtmosphericCompressor());
        ClientRegistry.bindTileEntitySpecialRenderer(
            com.hbm.hashup.space.tileentity.machine.TileEntityAtmosphericEmitter.class,
            new com.hbm.hashup.space.render.tileentity.RenderAtmosphericEmitter());
        // 推进器
        ClientRegistry.bindTileEntitySpecialRenderer(
            com.hbm.hashup.space.tileentity.machine.TileEntityMachineHTR3.class,
            new com.hbm.hashup.space.render.tileentity.RenderHTR3());
        ClientRegistry.bindTileEntitySpecialRenderer(
            com.hbm.hashup.space.tileentity.machine.TileEntityMachineHTRF4.class,
            new com.hbm.hashup.space.render.tileentity.RenderHTRF4());
        ClientRegistry.bindTileEntitySpecialRenderer(
            com.hbm.hashup.space.tileentity.machine.TileEntityMachineHTRNeo.class,
            new com.hbm.hashup.space.render.tileentity.RenderHTRNeo());
        ClientRegistry.bindTileEntitySpecialRenderer(
            com.hbm.hashup.space.tileentity.machine.TileEntityXenonThruster.class,
            new com.hbm.hashup.space.render.tileentity.RenderXenonThruster());

        // 戴森球
        ClientRegistry.bindTileEntitySpecialRenderer(
            com.hbm.hashup.space.tileentity.machine.TileEntityDysonLauncher.class,
            new com.hbm.hashup.space.render.tileentity.RenderDysonLauncher());
        ClientRegistry.bindTileEntitySpecialRenderer(
            com.hbm.hashup.space.tileentity.machine.TileEntityDysonReceiver.class,
            new com.hbm.hashup.space.render.tileentity.RenderDysonReceiver());
        ClientRegistry.bindTileEntitySpecialRenderer(
            com.hbm.hashup.space.tileentity.machine.TileEntityDysonConverterHE.class,
            new com.hbm.hashup.space.render.tileentity.RenderDysonConverterHE());
        ClientRegistry.bindTileEntitySpecialRenderer(
            com.hbm.hashup.space.tileentity.machine.TileEntityDysonConverterTU.class,
            new com.hbm.hashup.space.render.tileentity.RenderDysonConverterTU());
        ClientRegistry.bindTileEntitySpecialRenderer(
            com.hbm.hashup.space.tileentity.machine.TileEntityDysonConverterAnatmogenesis.class,
            new com.hbm.hashup.space.render.tileentity.RenderDysonConverterAnatmogenesis());

        // 工业批
        bind("TileEntityMachineAlkylation", "RenderAlkylation");
        bind("TileEntityMachineCryoDistill", "RenderCryoDistill");
        bind("TileEntityMachineMilkReformer", "RenderMilkReformer");
        // TileEntityMachineTurbine 上游没有对应的 TESR（方块直接走模型）
        bind("TileEntityMachineVacuumCircuit", "RenderVacuumCircuit");
        bind("TileEntityRadiator", "RenderRadiator");
        bind("TileEntityHydroponic", "RenderHydroponic");
        bind("TileEntityMachineRocketAssembly", "RenderRocketAssembly");
        bind("TileEntityMachineMagma", "RenderMagma");
        bind("TileEntityMachinePlasmaHeater", "RenderPlasmaHeater");
        bind("TileEntityMachineSolarPanel", "RenderSolarPanel");
        bind("TileEntityITER", "RenderITER");
        bind("TileEntityTransporterRocket", "RenderTransporterRocket");
        bind("TileEntityMachineFENSU", "RenderFENSU");

        // P3 机器的 TESR（之前只移植了 TE，渲染器没搬；方块本身也漏注册，一并补了）
        bind("TileEntityDishControl", "RenderDishControl");
        bind("TileEntityMachineStardar", "RenderStardar");
        bind("TileEntityOrbitalStation", "RenderOrbitalStation");
        bind("TileEntityOrbitalStationComputer", "RenderOrbitalComputer");
        bind("TileEntityMachineDriveProcessor", "RenderDriveProcessor");
        ClientRegistry.bindTileEntitySpecialRenderer(
            com.hbm.hashup.space.tileentity.bomb.TileEntityLaunchPadRocket.class,
            new com.hbm.hashup.space.render.tileentity.RenderLaunchPadRocket());
        ClientRegistry.bindTileEntitySpecialRenderer(
            com.hbm.hashup.space.tileentity.machine.storage.TileEntityCombatDropPod.class,
            new com.hbm.hashup.space.render.tileentity.RenderCombatPod());
        ClientRegistry.bindTileEntitySpecialRenderer(
            com.hbm.hashup.space.blocks.BlockVolcanoV2.TileEntityLightningVolcano.class,
            new com.hbm.hashup.space.render.tileentity.RenderVol2());

        // 方块渲染（ISimpleBlockRenderingHandler）：方块自己用 getNextAvailableRenderId 拿了 id，
        // 但之前没注册 handler，所以藻膜/珊瑚/橡胶仙人掌都是"没有模型"的状态
        RenderingRegistry.registerBlockHandler(
            com.hbm.hashup.space.blocks.generic.BlockAlgaeFilm.renderID,
            new com.hbm.hashup.space.render.block.RenderAlgaeFilm());
        RenderingRegistry.registerBlockHandler(
            com.hbm.hashup.space.blocks.BlockCoral.renderID,
            new com.hbm.hashup.space.render.block.RenderCoral());
        RenderingRegistry.registerBlockHandler(
            com.hbm.hashup.space.blocks.generic.BlockRubberCacti.renderID,
            new com.hbm.hashup.space.render.block.RenderRubberCactus());

        // 炮塔 / 天球仪的 TESR
        ClientRegistry.bindTileEntitySpecialRenderer(
            com.hbm.hashup.space.tileentity.turret.TileEntityTurretBrandon.class,
            new com.hbm.hashup.space.render.tileentity.RenderTurretBrandon());
        ClientRegistry.bindTileEntitySpecialRenderer(
            com.hbm.hashup.space.blocks.generic.BlockOrrery.TileEntityOrrery.class,
            new com.hbm.hashup.space.render.tileentity.RenderOrrery());

        registerEntityRenderers();

        // 反物质核弹（TE 在 tileentity.bomb 包，bind 只查 machine 三个子包，这里直接绑）
        ClientRegistry.bindTileEntitySpecialRenderer(
            com.hbm.hashup.space.tileentity.bomb.TileEntityAntimatter.class,
            new com.hbm.hashup.space.render.tileentity.RenderAntimatter());
    }

    /** P5 生物渲染。上游对应 ClientProxy 里的 registerEntityRenderingHandler 那几行。 */
    private static void registerEntityRenderers() {
        RenderingRegistry.registerEntityRenderingHandler(
            com.hbm.hashup.space.entity.mob.siege.EntitySiegeUFO.class,
            new com.hbm.hashup.space.render.entity.mob.RenderSiegeUFO());
        RenderingRegistry.registerEntityRenderingHandler(
            com.hbm.hashup.space.entity.mob.EntityBFAngel.class,
            new com.hbm.hashup.space.render.entity.mob.RenderBFA());
        RenderingRegistry.registerEntityRenderingHandler(
            com.hbm.hashup.space.entity.mob.EntityMoonCow.class,
            new com.hbm.hashup.space.render.entity.mob.RenderMoonCow(
                new com.hbm.hashup.space.render.model.ModelMoonCow(), 0.7F));
        RenderingRegistry.registerEntityRenderingHandler(
            com.hbm.hashup.space.entity.mob.EntityScutterfish.class,
            new com.hbm.hashup.space.render.entity.mob.RenderScutter(
                new com.hbm.hashup.space.render.model.ModelScutter(), 0.3F));
        RenderingRegistry.registerEntityRenderingHandler(
            com.hbm.hashup.space.entity.mob.EntityTankbot.class,
            new com.hbm.hashup.space.render.entity.mob.RenderTankbot());
        RenderingRegistry.registerEntityRenderingHandler(
            com.hbm.hashup.space.entity.mob.EntityWarBehemoth.class,
            new com.hbm.hashup.space.render.entity.mob.RenderBehemoth());
        // 多形态生物统一用 RenderEntityMulti（枚举决定贴图）
        RenderingRegistry.registerEntityRenderingHandler(
            com.hbm.hashup.space.entity.mob.EntityScuttlecrab.class,
            new com.hbm.hashup.space.render.entity.mob.RenderEntityMulti(
                new com.hbm.hashup.space.render.model.ModelScuttlecrab(),
                com.hbm.hashup.space.entity.mob.EntityScuttlecrab.Scuttlecrab.class, 0.5F));
        RenderingRegistry.registerEntityRenderingHandler(
            com.hbm.hashup.space.entity.mob.EntityDepthSquid.class,
            new com.hbm.hashup.space.render.entity.mob.RenderEntityMulti(
                new com.hbm.hashup.space.render.model.ModelDepthSquid(),
                com.hbm.hashup.space.entity.mob.EntityDepthSquid.DepthSquid.class, 0.5F));
        RenderingRegistry.registerEntityRenderingHandler(
            com.hbm.hashup.space.entity.mob.EntityScrapFish.class,
            new com.hbm.hashup.space.render.entity.mob.RenderEntityMulti(
                new com.hbm.hashup.space.render.model.ModelScrapFish(),
                com.hbm.hashup.space.entity.mob.EntityScrapFish.ScrapFish.class, 0.5F));
        RenderingRegistry.registerEntityRenderingHandler(
            com.hbm.hashup.space.entity.mob.EntitySifterEel.class,
            new com.hbm.hashup.space.render.entity.mob.RenderEntityMulti(
                new com.hbm.hashup.space.render.model.ModelSifterEel(),
                com.hbm.hashup.space.entity.mob.EntitySifterEel.SifterEel.class, 0.5F));
    }
}
