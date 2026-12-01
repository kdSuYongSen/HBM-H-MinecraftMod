// 手工编写（非反编译产物）：把 Space 分支里 ModBlocks 新增、且本阶段要用的方块注册到 hbmhashup 命名空间。
// 定义逐条对应 HBM: Space 1.0.27_X5645_H261 的 com/hbm/blocks/ModBlocks.java。
package com.hbm.hashup.space.content;

import com.hbm.hashup.space.blocks.machine.CombatDropPod;
import com.hbm.hashup.space.blocks.bomb.LaunchPadRocket;
import com.hbm.hashup.space.blocks.generic.BlockAirPump;
import com.hbm.hashup.space.blocks.generic.BlockAirScrubber;
import com.hbm.hashup.space.blocks.machine.AtmoTower;
import com.hbm.hashup.space.blocks.machine.BlockAtmosphericCompressor;
import com.hbm.hashup.space.blocks.machine.BlockOrbitalStation;
import com.hbm.hashup.space.blocks.machine.MachineAtmosphericEmitter;
import com.hbm.hashup.space.blocks.machine.BlockOrbitalStationComputer;
import com.hbm.hashup.space.blocks.machine.BlockOrbitalStationLauncher;
import com.hbm.main.MainRegistry;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;

/**
 * Space 独有的方块。
 *
 * <p>命名沿用上游（{@code orbital_station} 等），注册在 {@code hbmhashup} 域下，
 * 与 HBM 本体不冲突。贴图直接引用 HBM 自带的资源。</p>
 */
public final class SpaceBlocks {

    public static Block combat_drop;
    public static Block crate_template;
    public static Block air_scrubber;
    public static Block machine_atmo_emitter;
    public static Block machine_atmo_tower;
    public static Block machine_atmo_vent;
    public static Block launch_pad_rocket;
    public static Block orbital_station;
    public static Block orbital_station_port;
    public static Block orbital_station_launcher;
    public static Block orbital_station_computer;
    /** 等离子方块：反物质爆炸/ITER 用到的占位方块（上游 @Deprecated，本体已移除）。 */
    public static Block plasma;
    /** 反物质核弹（Space 新增，本体没有反物质弹）。 */
    public static Block nuke_antimatter;
    /** 天球仪（装饰方块，TESR 用 OrreryPronter 画整个太阳系）。 */
    public static Block orrery;

    private static boolean registered;

    private SpaceBlocks() {}

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;

        combat_drop = new CombatDropPod(Material.iron).setBlockName("combat_drop")
            .setHardness(5.0F)
            .setResistance(10.0F)
            .setCreativeTab(MainRegistry.missileTab)
            .setBlockTextureName("hbm:crate_can");

        // ===== 模板箱（Space 新增；TE 需要自己的方块分支）=====
        crate_template = new com.hbm.hashup.space.blocks.storage.SpaceCrateTemplate(Material.iron)
            .setBlockName("crate_template")
            .setStepSound(Block.soundTypeMetal)
            .setHardness(7.5F)
            .setResistance(300.0F)
            .setCreativeTab(MainRegistry.machineTab);

        // ===== 大气工程机器（上游 com/hbm/blocks/ModBlocks.java）=====
        air_scrubber = new BlockAirScrubber(Material.iron).setBlockName("air_scrubber")
            .setHardness(5.0F)
            .setResistance(10.0F)
            .setCreativeTab(MainRegistry.machineTab)
            .setBlockTextureName("hbm:block_steel");

        machine_atmo_emitter = new MachineAtmosphericEmitter().setBlockName("machine_atmo_emitter")
            .setHardness(5.0F)
            .setResistance(10.0F)
            .setCreativeTab(MainRegistry.machineTab)
            .setBlockTextureName("hbm:block_steel");

        machine_atmo_tower = new AtmoTower(Material.iron).setBlockName("machine_atmo_tower")
            .setHardness(10.0F)
            .setResistance(20.0F)
            .setCreativeTab(MainRegistry.machineTab)
            .setBlockTextureName("hbm:concrete");

        machine_atmo_vent = new BlockAtmosphericCompressor(Material.iron).setBlockName("machine_atmo_vent")
            .setHardness(10.0F)
            .setResistance(20.0F)
            .setCreativeTab(MainRegistry.machineTab)
            .setBlockTextureName("hbm:concrete");

        launch_pad_rocket = new LaunchPadRocket(Material.iron).setBlockName("launch_pad_rocket")
            .setHardness(5.0F)
            .setResistance(10.0F)
            .setCreativeTab(MainRegistry.missileTab)
            .setBlockTextureName("hbm:launch_pad");

        orbital_station = new BlockOrbitalStation(Material.iron).setBlockName("orbital_station")
            .setBlockUnbreakable()
            .setResistance(Float.POSITIVE_INFINITY)
            .setCreativeTab(null)
            .setBlockTextureName("hbm:block_steel");

        orbital_station_port = new BlockOrbitalStation(Material.iron).setBlockName("orbital_station_port")
            .setHardness(1.0F)
            .setCreativeTab(MainRegistry.machineTab)
            .setBlockTextureName("hbm:block_steel");

        orbital_station_launcher = new BlockOrbitalStationLauncher(Material.iron).setBlockName("orbital_station_launcher")
            .setHardness(1.0F)
            .setCreativeTab(MainRegistry.machineTab)
            .setBlockTextureName("hbm:block_steel");

        orbital_station_computer = new BlockOrbitalStationComputer(Material.iron).setBlockName("orbital_station_computer")
            .setHardness(1.0F)
            .setCreativeTab(MainRegistry.machineTab)
            .setBlockTextureName("hbm:block_steel");

        GameRegistry.registerBlock(combat_drop, "combat_drop");
        GameRegistry.registerBlock(crate_template, com.hbm.items.block.ItemBlockStorageCrate.class, "crate_template");
        GameRegistry.registerBlock(air_scrubber, "air_scrubber");
        GameRegistry.registerBlock(machine_atmo_emitter, "machine_atmo_emitter");
        GameRegistry.registerBlock(machine_atmo_tower, "machine_atmo_tower");
        GameRegistry.registerBlock(machine_atmo_vent, "machine_atmo_vent");
        GameRegistry.registerBlock(launch_pad_rocket, "launch_pad_rocket");
        GameRegistry.registerBlock(orbital_station, "orbital_station");
        GameRegistry.registerBlock(orbital_station_port, "orbital_station_port");
        GameRegistry.registerBlock(orbital_station_launcher, "orbital_station_launcher");
        GameRegistry.registerBlock(orbital_station_computer, "orbital_station_computer");

        plasma = new com.hbm.hashup.space.blocks.generic.BlockPlasma(Material.iron)
            .setBlockName("plasma")
            .setHardness(5.0F)
            .setResistance(6000.0F)
            .setLightLevel(1.0F)
            .setCreativeTab(null)
            .setBlockTextureName("hbmhashup:plasma");
        GameRegistry.registerBlock(plasma, "plasma");

        nuke_antimatter = new com.hbm.hashup.space.blocks.bomb.NukeAntimatter(Material.iron)
            .setBlockName("nuke_antimatter")
            .setCreativeTab(MainRegistry.nukeTab)
            .setHardness(5.0F)
            .setResistance(6000.0F)
            .setBlockTextureName("hbm:theGadget");
        GameRegistry.registerBlock(nuke_antimatter, "nuke_antimatter");

        orrery = new com.hbm.hashup.space.blocks.generic.BlockOrrery(Material.iron)
            .setBlockName("orrery")
            .setHardness(10.0F)
            .setResistance(20.0F)
            .setCreativeTab(MainRegistry.machineTab)
            .setBlockTextureName("hbm:block_steel_machine");
        GameRegistry.registerBlock(orrery, "orrery");

        registerTileEntities();
    }

    /**
     * HBM 本体把所有 TE 集中在 {@code TileMappings} 里注册，空间部分的 TE 不在那张表里，
     * 这里单独注册。ID 用上游同名 + {@code hbmhashup.} 前缀，避免与别的模组撞车。
     */
    private static void registerTileEntities() {
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.bomb.TileEntityLaunchPadRocket.class, "hbmhashup.tileentity_launchpad_rocket");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.storage.TileEntityCombatDropPod.class, "hbmhashup.tileentity_combat_pod");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityOrbitalStation.class, "hbmhashup.tileentity_orbital_station");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityOrbitalStationComputer.class, "hbmhashup.tileentity_orbital_station_computer");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityOrbitalStationLauncher.class, "hbmhashup.tileentity_orbital_station_launcher");
        // 大气工程机器
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.bomb.TileEntityAntimatter.class, "hbmhashup.tileentity_nuke_antimatter");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityAirPump.class, "hbmhashup.tileentity_air_pump");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityAirScrubber.class, "hbmhashup.tileentity_air_scrubber");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityAtmoTower.class, "hbmhashup.tileentity_atmo_tower");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityAtmosphericCompressor.class, "hbmhashup.tileentity_atmospheric_compressor");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityAtmosphericEmitter.class, "hbmhashup.tileentity_atmospheric_emitter");

        // 空间站推进器
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityMachineHTR3.class, "hbmhashup.tileentity_machine_htr3");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityMachineHTRF4.class, "hbmhashup.tileentity_machine_htrf4");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityMachineHTRNeo.class, "hbmhashup.tileentity_machine_htrf4neo");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityXenonThruster.class, "hbmhashup.tileentity_xenon_thruster");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityStationPropulsionCreative.class, "hbmhashup.tileentity_propulsion_creative");

        // 戴森球
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityDysonLauncher.class, "hbmhashup.tileentity_dyson_launcher");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityDysonReceiver.class, "hbmhashup.tileentity_dyson_receiver");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityDysonConverterHE.class, "hbmhashup.tileentity_dyson_converter_he");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityDysonConverterTU.class, "hbmhashup.tileentity_dyson_converter_tu");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityDysonConverterAnatmogenesis.class, "hbmhashup.tileentity_dyson_converter_anatmogenesis");

        // ===== P3 工业批（ID 沿用上游名字，加 hbmhashup. 前缀）=====
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.oil.TileEntityMachineAlkylation.class, "hbmhashup.tileentity_alkylation");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityMachineCryoDistill.class, "hbmhashup.tileentity_cryogenic_distillator");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityMachineMilkReformer.class, "hbmhashup.tileentity_milk_reformer");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityMachineTurbine.class, "hbmhashup.tileentity_turbine");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityMachineVacuumCircuit.class, "hbmhashup.tileentity_vacuum_circuit");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityRadiator.class, "hbmhashup.tileentity_radiator");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityHydroponic.class, "hbmhashup.tileentity_hydrobay");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityAlgaeFilm.class, "hbmhashup.tileentity_algae_film");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityMachineRocketAssembly.class, "hbmhashup.tileentity_rocket_assembly");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityMachineGasDock.class, "hbmhashup.tileentity_gas_dock");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityMachineMagma.class, "hbmhashup.tileentity_magma");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityMachineMiniRTG.class, "hbmhashup.tileentity_mini_rtg");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityMachineDriveProcessor.class, "hbmhashup.tileentity_drive_processor");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityMachinePlasmaHeater.class, "hbmhashup.tileentity_plasma_heater");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityMachineSolarPanel.class, "hbmhashup.tileentity_solarpanel");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityITER.class, "hbmhashup.tileentity_iter");

        // ===== 轨道设施 / 战争控制台 / 模板箱 / FENSU =====
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityDishControl.class, "hbmhashup.tileentity_dish_control");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityMachineStardar.class, "hbmhashup.tileentity_stardar");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityMachineWarController.class, "hbmhashup.tileentity_war");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.TileEntityTransporterRocket.class, "hbmhashup.tileentity_transporter");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.storage.TileEntityCrateTemplate.class, "hbmhashup.tileentity_crate_template");
        GameRegistry.registerTileEntity(
            com.hbm.hashup.space.tileentity.machine.storage.TileEntityMachineFENSU.class, "hbmhashup.tileentity_fensu");
    }
}
