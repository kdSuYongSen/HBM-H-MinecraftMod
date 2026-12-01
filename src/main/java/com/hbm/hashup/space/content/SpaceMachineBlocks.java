// 由 tools/gen_space_blocks.py 从 HBM: Space 1.0.27_X5645_H261 的 com/hbm/blocks/ModBlocks.java 生成。
// 内容：28 个星球方块，定义与上游逐字一致；主分支没有的贴图已拷到 assets/hbmhashup。
package com.hbm.hashup.space.content;

import com.hbm.hashup.space.blocks.BlockDummyableBeam;
import com.hbm.hashup.space.blocks.WarController;
import com.hbm.hashup.space.blocks.machine.BlockStationPropulsionCreative;
import com.hbm.hashup.space.blocks.machine.BlockTransporterRocket;
import com.hbm.hashup.space.blocks.machine.MachineAlkylation;
import com.hbm.hashup.space.blocks.machine.MachineCryoDistill;
import com.hbm.hashup.space.blocks.machine.MachineDishControl;
import com.hbm.hashup.space.blocks.machine.MachineDysonConverterAnatmogenesis;
import com.hbm.hashup.space.blocks.machine.MachineDysonConverterHE;
import com.hbm.hashup.space.blocks.machine.MachineDysonConverterTU;
import com.hbm.hashup.space.blocks.machine.MachineDysonLauncher;
import com.hbm.hashup.space.blocks.machine.MachineDysonReceiver;
import com.hbm.hashup.space.blocks.machine.MachineFENSU;
import com.hbm.hashup.space.blocks.machine.MachineHTR3;
import com.hbm.hashup.space.blocks.machine.MachineHTRF4;
import com.hbm.hashup.space.blocks.machine.MachineHTRFNeo;
import com.hbm.hashup.space.blocks.machine.MachineHydroponic;
import com.hbm.hashup.space.blocks.machine.MachineITER;
import com.hbm.hashup.space.blocks.machine.MachineMagma;
import com.hbm.hashup.space.blocks.machine.MachineMilkReformer;
import com.hbm.hashup.space.blocks.machine.MachineMiniRTG;
import com.hbm.hashup.space.blocks.machine.MachineRadiator;
import com.hbm.hashup.space.blocks.machine.MachineRocketAssembly;
import com.hbm.hashup.space.blocks.machine.MachineSolar;
import com.hbm.hashup.space.blocks.machine.MachineStardar;
import com.hbm.hashup.space.blocks.machine.MachineTrollDisturber;
import com.hbm.hashup.space.blocks.machine.MachineVacuumCircuit;
import com.hbm.hashup.space.blocks.machine.MachineXenonThruster;
import com.hbm.hashup.space.blocks.machine.MachineTurbine;
import com.hbm.hashup.space.blocks.machine.MachineGasDock;
import com.hbm.hashup.space.blocks.machine.MachinePlasmaHeater;
import com.hbm.hashup.space.blocks.machine.MachineDriveProcessor;
import com.hbm.hashup.space.blocks.machine.BlockAtmosphereEditor;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import com.hbm.main.MainRegistry;
import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraftforge.fluids.Fluid;

/** 机器方块（推进器、戴森球等）。 */
public final class SpaceMachineBlocks {

    public static Block machine_htr3;
    public static Block machine_htrf4;
    public static Block machine_htrf4neo;
    public static Block machine_xenon_thruster;
    public static Block dyson_launcher;
    public static Block dyson_receiver;
    public static Block dyson_converter_he;
    public static Block dyson_converter_tu;
    public static Block dyson_converter_anatmogenesis;
    public static Block propulsion_creative;
    public static Block machine_rocket_assembly;
    public static Block machine_vacuum_circuit;
    public static Block machine_powerrtg;
    public static Block dummy_beam;
    public static Block hydrobay;
    public static Block iter;
    public static Block machine_alkylation;
    public static Block machine_cryo_distill;
    public static Block machine_magma;
    public static Block machine_milk_reformer;
    public static Block machine_radiator;
    public static Block machine_solar;
    public static Block machine_stardar;
    public static Block transporter_rocket;
    public static Block machine_fensu;
    public static Block troll_disturber;
    public static Block machine_dish_controller;
    public static Block war_controller;
    public static Block air_vent;
    public static Block machine_turbine;
    public static Block gas_dock;
    public static Block plasma_heater;
    public static Block algae_film;
    public static Block atmosphere_editor;
    public static Block machine_drive_processor;

    private static boolean registered;

    private SpaceMachineBlocks() {}

    public static void register() {
        if (registered) {
            return;
        }
        registered = true;

        machine_htr3 = new MachineHTR3()
         .setBlockName("machine_htr3")
         .setHardness(5.0F)
         .setResistance(100.0F)
         .setCreativeTab(MainRegistry.machineTab)
         .setBlockTextureName("hbm:block_steel");
        GameRegistry.registerBlock(machine_htr3, "machine_htr3");
        machine_htrf4 = new MachineHTRF4()
         .setBlockName("machine_htrf4")
         .setHardness(5.0F)
         .setResistance(100.0F)
         .setCreativeTab(MainRegistry.machineTab)
         .setBlockTextureName("hbm:block_steel");
        GameRegistry.registerBlock(machine_htrf4, "machine_htrf4");
        machine_htrf4neo = new MachineHTRFNeo()
         .setBlockName("machine_htrf4neo")
         .setHardness(5.0F)
         .setResistance(100.0F)
         .setCreativeTab(MainRegistry.machineTab)
         .setBlockTextureName("hbm:block_steel");
        GameRegistry.registerBlock(machine_htrf4neo, "machine_htrf4neo");
        machine_xenon_thruster = new MachineXenonThruster(Material.iron)
         .setBlockName("machine_xenon_thruster")
         .setHardness(5.0F)
         .setResistance(100.0F)
         .setCreativeTab(MainRegistry.machineTab)
         .setBlockTextureName("hbm:block_steel");
        GameRegistry.registerBlock(machine_xenon_thruster, "machine_xenon_thruster");
        dyson_launcher = new MachineDysonLauncher(Material.iron)
         .setBlockName("dyson_launcher")
         .setHardness(10.0F)
         .setResistance(20.0F)
         .setCreativeTab(MainRegistry.machineTab)
         .setBlockTextureName("hbm:block_steel_machine");
        GameRegistry.registerBlock(dyson_launcher, "dyson_launcher");
        dyson_receiver = new MachineDysonReceiver(Material.iron)
         .setBlockName("dyson_receiver")
         .setHardness(10.0F)
         .setResistance(20.0F)
         .setCreativeTab(MainRegistry.machineTab)
         .setBlockTextureName("hbm:block_steel_machine");
        GameRegistry.registerBlock(dyson_receiver, "dyson_receiver");
        dyson_converter_he = new MachineDysonConverterHE(Material.iron)
         .setBlockName("dyson_converter_he")
         .setHardness(10.0F)
         .setResistance(20.0F)
         .setCreativeTab(MainRegistry.machineTab)
         .setBlockTextureName("hbm:block_steel_machine");
        GameRegistry.registerBlock(dyson_converter_he, "dyson_converter_he");
        dyson_converter_tu = new MachineDysonConverterTU(Material.iron)
         .setBlockName("dyson_converter_tu")
         .setHardness(10.0F)
         .setResistance(20.0F)
         .setCreativeTab(MainRegistry.machineTab)
         .setBlockTextureName("hbm:block_steel_machine");
        GameRegistry.registerBlock(dyson_converter_tu, "dyson_converter_tu");
        dyson_converter_anatmogenesis = new MachineDysonConverterAnatmogenesis(Material.iron)
         .setBlockName("dyson_converter_anatmogenesis")
         .setHardness(10.0F)
         .setResistance(20.0F)
         .setCreativeTab(MainRegistry.machineTab)
         .setBlockTextureName("hbm:block_steel_machine");
        GameRegistry.registerBlock(dyson_converter_anatmogenesis, "dyson_converter_anatmogenesis");
        propulsion_creative = new BlockStationPropulsionCreative(Material.iron)
         .setBlockName("propulsion_creative")
         .setHardness(1.0F)
         .setCreativeTab(MainRegistry.machineTab)
         .setBlockTextureName("hbm:block_steel");
        GameRegistry.registerBlock(propulsion_creative, "propulsion_creative");
        machine_rocket_assembly = new MachineRocketAssembly(Material.iron)
         .setBlockName("machine_rocket_assembly")
         .setHardness(5.0F)
         .setResistance(10.0F)
         .setCreativeTab(MainRegistry.missileTab)
         .setBlockTextureName("hbm:machine_missile_assembly");
        GameRegistry.registerBlock(machine_rocket_assembly, "machine_rocket_assembly");
        machine_vacuum_circuit = new MachineVacuumCircuit(Material.iron)
         .setBlockName("machine_vacuum_circuit")
         .setHardness(5.0F)
         .setResistance(30.0F)
         .setCreativeTab(MainRegistry.machineTab)
         .setBlockTextureName("hbm:block_steel");
        GameRegistry.registerBlock(machine_vacuum_circuit, "machine_vacuum_circuit");
        machine_powerrtg = new MachineMiniRTG(Material.iron)
         .setBlockName("machine_powerrtg")
         .setHardness(5.0F)
         .setResistance(10.0F)
         .setCreativeTab(MainRegistry.machineTab)
         .setBlockTextureName("hbm:rtg_polonium");
        GameRegistry.registerBlock(machine_powerrtg, "machine_powerrtg");
        dummy_beam = new BlockDummyableBeam(Material.iron)
         .setBlockName("dummy_beam")
         .setHardness(10.0F)
         .setResistance(20.0F)
         .setBlockTextureName("hbm:block_steel_machine");
        GameRegistry.registerBlock(dummy_beam, "dummy_beam");
        hydrobay = new MachineHydroponic(Material.iron)
         .setBlockName("hydrobay")
         .setHardness(5.0F)
         .setResistance(10.0F)
         .setCreativeTab(MainRegistry.machineTab)
         .setBlockTextureName("hbm:block_steel_machine");
        GameRegistry.registerBlock(hydrobay, "hydrobay");
        iter = new MachineITER().setBlockName("iter").setHardness(5.0F).setResistance(60.0F).setCreativeTab(null).setBlockTextureName("hbm:iter");
        GameRegistry.registerBlock(iter, "iter");
        machine_alkylation = new MachineAlkylation(Material.iron)
         .setBlockName("machine_alkylation")
         .setHardness(5.0F)
         .setResistance(10.0F)
         .setCreativeTab(MainRegistry.machineTab)
         .setBlockTextureName("hbm:block_steel_machine");
        GameRegistry.registerBlock(machine_alkylation, "machine_alkylation");
        machine_cryo_distill = new MachineCryoDistill(Material.iron)
         .setBlockName("machine_cryo_distill")
         .setHardness(5.0F)
         .setResistance(10.0F)
         .setCreativeTab(MainRegistry.machineTab)
         .setBlockTextureName("hbm:block_steel");
        GameRegistry.registerBlock(machine_cryo_distill, "machine_cryo_distill");
        machine_magma = new MachineMagma()
         .setBlockName("machine_magma")
         .setHardness(5.0F)
         .setResistance(100.0F)
         .setCreativeTab(MainRegistry.machineTab)
         .setBlockTextureName("hbm:block_steel");
        GameRegistry.registerBlock(machine_magma, "machine_magma");
        machine_milk_reformer = new MachineMilkReformer(Material.iron)
         .setBlockName("machine_milk_reformer")
         .setHardness(5.0F)
         .setResistance(10.0F)
         .setCreativeTab(MainRegistry.machineTab)
         .setBlockTextureName("hbm:block_steel");
        GameRegistry.registerBlock(machine_milk_reformer, "machine_milk_reformer");
        machine_radiator = new MachineRadiator(Material.iron)
         .setBlockName("machine_radiator")
         .setHardness(5.0F)
         .setResistance(10.0F)
         .setCreativeTab(MainRegistry.machineTab)
         .setBlockTextureName("hbm:block_steel_machine");
        GameRegistry.registerBlock(machine_radiator, "machine_radiator");
        machine_solar = new MachineSolar(Material.iron)
         .setBlockName("machine_solar")
         .setHardness(5.0F)
         .setResistance(10.0F)
         .setCreativeTab(MainRegistry.machineTab)
         .setBlockTextureName("hbm:block_steel_machine");
        GameRegistry.registerBlock(machine_solar, "machine_solar");
        machine_stardar = new MachineStardar(Material.iron)
         .setBlockName("machine_stardar")
         .setHardness(5.0F)
         .setResistance(10.0F)
         .setCreativeTab(MainRegistry.machineTab)
         .setBlockTextureName("hbm:block_steel_machine");
        GameRegistry.registerBlock(machine_stardar, "machine_stardar");
        transporter_rocket = new BlockTransporterRocket(Material.iron)
         .setBlockName("transporter_rocket")
         .setHardness(1.0F)
         .setCreativeTab(MainRegistry.machineTab)
         .setBlockTextureName("hbm:block_steel");
        GameRegistry.registerBlock(transporter_rocket, "transporter_rocket");
        machine_fensu = new MachineFENSU(Material.iron)
         .setBlockName("machine_fensu")
         .setHardness(5.0F)
         .setResistance(10.0F)
         .setCreativeTab(null)
         .setBlockTextureName("hbm:machine_fensu");
        GameRegistry.registerBlock(machine_fensu, "machine_fensu");
        troll_disturber = new MachineTrollDisturber(1.0E7F)
         .setBlockName("troll_disturber")
         .setHardness(5.0F)
         .setResistance(200.0F)
         .setCreativeTab(null)
         .setBlockTextureName("hbm:field_disturber");
        GameRegistry.registerBlock(troll_disturber, "troll_disturber");
        machine_dish_controller = new MachineDishControl(Material.iron)
         .setBlockName("dish_control")
         .setHardness(5.0F)
         .setResistance(10.0F)
         .setCreativeTab(MainRegistry.machineTab)
         .setBlockTextureName("hbm:block_steel_machine");
        GameRegistry.registerBlock(machine_dish_controller, "machine_dish_controller");
        war_controller = new WarController()
         .setBlockName("war_controller")
         .setStepSound(Block.soundTypeMetal)
         .setHardness(10.0F)
         .setResistance(10.0F)
         .setCreativeTab(null)
         .setBlockTextureName("hbm:block_steel");
        GameRegistry.registerBlock(war_controller, "war_controller");

        // ===== 这批方块之前只注册了 TE、方块本身漏了（渲染补全时才发现）=====
        air_vent = new com.hbm.hashup.space.blocks.generic.BlockAirPump(Material.iron)
         .setBlockName("air_vent")
         .setHardness(5.0F)
         .setResistance(10.0F)
         .setCreativeTab(MainRegistry.machineTab)
         .setBlockTextureName("hbm:block_steel_machine");
        GameRegistry.registerBlock(air_vent, "air_vent");

        machine_turbine = new MachineTurbine(Material.iron)
         .setBlockName("machine_turbine")
         .setHardness(5.0F)
         .setResistance(10.0F)
         .setCreativeTab(MainRegistry.machineTab)
         .setBlockTextureName("hbm:machine_turbine");
        GameRegistry.registerBlock(machine_turbine, "machine_turbine");

        gas_dock = new MachineGasDock(Material.iron)
         .setBlockName("gas_dock")
         .setHardness(5.0F)
         .setResistance(10.0F)
         .setCreativeTab(MainRegistry.missileTab)
         .setBlockTextureName("hbm:sat_dock");
        GameRegistry.registerBlock(gas_dock, "gas_dock");

        plasma_heater = new MachinePlasmaHeater()
         .setBlockName("plasma_heater")
         .setHardness(5.0F)
         .setResistance(60.0F)
         .setCreativeTab(null)
         .setBlockTextureName("hbm:plasma_heater");
        GameRegistry.registerBlock(plasma_heater, "plasma_heater");

        algae_film = new com.hbm.hashup.space.blocks.generic.BlockAlgaeFilm(Material.iron)
         .setBlockName("algae_film")
         .setHardness(5.0F)
         .setResistance(10.0F)
         .setCreativeTab(MainRegistry.machineTab)
         .setBlockTextureName("hbmhashup:algae_film");
        GameRegistry.registerBlock(algae_film, "algae_film");

        atmosphere_editor = new BlockAtmosphereEditor(Material.iron)
         .setBlockName("atmosphere_editor")
         .setHardness(1.0F)
         .setCreativeTab(MainRegistry.machineTab)
         .setBlockTextureName("hbmhashup:atmosphere_editor");
        GameRegistry.registerBlock(atmosphere_editor, "atmosphere_editor");

        machine_drive_processor = new MachineDriveProcessor(Material.iron)
         .setBlockName("machine_drive_processor")
         .setHardness(5.0F)
         .setResistance(10.0F)
         .setCreativeTab(MainRegistry.machineTab)
         .setBlockTextureName("hbm:block_steel_machine");
        GameRegistry.registerBlock(machine_drive_processor, "machine_drive_processor");
    }
}
