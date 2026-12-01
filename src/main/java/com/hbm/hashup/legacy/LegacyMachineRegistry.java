package com.hbm.hashup.legacy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 历史机器的完整清单（1.0.27_X2936 中 {@code com/hbm/blocks/machine/**} 里当前版本已不存在的方块）。
 *
 * <p>贴图名与显示名都从旧 jar 中读取，因此不需要再对着源码猜。</p>
 */
public final class LegacyMachineRegistry {

    private static final List<LegacyMachineDef> ALL = new ArrayList<LegacyMachineDef>();

    static {
        // ===== 单方块加工机 =====
        add(
            LegacyMachineDef
                .processor("assembler", "machine_assembler", "Assembly Machine", LegacyRecipeMode.CRAFT, 9, 100000, 100, 100, 5F, 45F, 1));
        add(
            LegacyMachineDef.processor(
                "chemplant", "machine_chemplant", "Chemical Plant", LegacyRecipeMode.SMELT, 1, 100000, 100, 100, 5F, 45F, 1));
        add(
            LegacyMachineDef.processor(
                "cmb_factory", "machine_cmb_side", "CMB Steel Furnace", LegacyRecipeMode.SMELT, 1, 100000000, 100000, 200, 5F, 60F, 2));
        add(
            LegacyMachineDef.processor(
                "centrifuge", "machine_centrifuge", "Centrifuge", LegacyRecipeMode.CENTRIFUGE, 1, 100000, 500, 500, 5F, 45F, 1));
        add(
            LegacyMachineDef.processor(
                "cyclotron", "cyclotron", "Cyclotron", LegacyRecipeMode.CENTRIFUGE, 1, 1000000000, 1000, 690, 5F, 60F, 2));
        add(
            LegacyMachineDef.processor(
                "deuterium", "machine_deuterium_front", "Deuterium Extractor", LegacyRecipeMode.CENTRIFUGE, 1, 100000,
                25, 200, 5F, 45F, 1));
        add(
            LegacyMachineDef.processor(
                "nuke_furnace", "machine_nuke_furnace_front_off", "Nuclear Powered Furnace", LegacyRecipeMode.FUEL_SMELT, 2,
                0, 0, 30, 5F, 45F, 1));
        add(
            LegacyMachineDef.processor(
                "schrabidium_transmutator", "transmutator_side", "Schrabidium Transmutation Device",
                LegacyRecipeMode.TRANSMUTE, 1, 5000000, 0, 60, 5F, 120F, 2));

        // ===== 发电机 =====
        add(LegacyMachineDef.generator("coal", "machine_coal_front_off", "Coal Generator", 100000, 25, 5F, 45F, 1).withSlots(1, -1, 0));
        add(
            LegacyMachineDef
                .generator("generator", "machine_generator", "Nuclear Reactor (Old)", 1000000, 500, 5F, 120F, 2));
        add(
            LegacyMachineDef.generator(
                "reactor_small", "machine_reactor_small", "Nuclear Reactor", 400000, 200, 5F, 80F, 1));
        add(
            LegacyMachineDef
                .generator("breeder_reactor", "reactor_side", "Breeding Reactor", 800000, 300, 5F, 100F, 2));
        add(
            LegacyMachineDef
                .generator("radgen", "machine_radgen", "Radiation-Powered Engine", 100000, 1000, 5F, 45F, 1));
        add(
            LegacyMachineDef.generator(
                "selenium_engine", "machine_selenium", "Radial Performance Engine", 250000, 150, 5F, 60F, 2));
        add(
            LegacyMachineDef
                .generator("turbofan", "machine_turbofan", "Turbofan", 150000, 1250, 5F, 60F, 2).withSlots(0, 1, -1));
        add(
            LegacyMachineDef
                .generator("igenerator", "industrial_generator", "Industrial Generator", 100000, 100, 5F, 80F, 2));
        add(
            LegacyMachineDef
                .solar("spp_bottom", "machine_spp_b_side", "ZPE Potential Generator (Bottom)", 100000, 15, 5F, 80F, 2));

        // ===== 容器/控制类 =====
        add(LegacyMachineDef.storage("reix_mainframe", "reix_side", "Rei-X Mainframe (WIP)", 9, 5F, 60F, 2));
        add(LegacyMachineDef.storage("telelinker", "machine_telelinker_side", "Turret Telemetry Linker", 3, 5F, 45F, 1));
        add(LegacyMachineDef.storage("fluid_tank", "machine_fluidtank", "Tank", 9, 5F, 45F, 1));
        add(LegacyMachineDef.storage("refinery", "machine_refinery", "Oil Refinery", 9, 5F, 45F, 1));
        add(LegacyMachineDef.storage("pumpjack", "machine_pumpjack", "Pumpjack", 3, 5F, 45F, 1));
        add(LegacyMachineDef.storage("well", "machine_well", "Oil Derrick", 3, 5F, 45F, 1));
        add(LegacyMachineDef.storage("mining_drill", "machine_drill", "Automatic Mining Drill", 9, 5F, 45F, 1));
        add(LegacyMachineDef.storage("ams_base", "ams_base", "AMS Base [WIP]", 9, 5F, 120F, 2));
        // 注意：这里原本有一个 fusion_core 单方块占位机（注册名 hbmhashup:legacy_fusion_core），
        // 旧聚变多结构移植过来后由 legacy/fusion/FusionContent 里的真控制器占用同名，故删掉占位机，
        // 否则 GameRegistry 会报 "registered twice" 直接崩在 preInit。
        add(
            LegacyMachineDef
                .storage("factory_core_titanium", "factory_titanium_core", "Basic Factory Core", 9, 5F, 60F, 1));
        add(
            LegacyMachineDef
                .storage("factory_core_advanced", "factory_advanced_core", "Advanced Factory Core", 9, 5F, 90F, 2));

        // ===== 结构方块 =====
        add(LegacyMachineDef.structure("flare", "machine_flare", "Gas Flare", 5F, 45F));
        add(LegacyMachineDef.structure("ams_emitter", "ams_emitter", "AMS Emitter [WIP]", 5F, 120F));
        add(LegacyMachineDef.structure("ams_limiter", "ams_limiter", "AMS Stabilizer [WIP]", 5F, 120F));
        add(
            LegacyMachineDef.generator("reactor_core", "reactor_control_side", "Reactor Core", 1000000, 400, 5F, 100F, 2)
                .withSlots(0, -1, -1));
        add(LegacyMachineDef.reactorPart("reactor_hatch", "reactor_hatch", "Reactor Access Hatch", 5F, 100F));
        add(LegacyMachineDef.reactorPart("reactor_port", "reactor_element_side", "Reactor Chamber", 5F, 100F));
        add(
            LegacyMachineDef.generator("watz_core", "watz_control_side", "Watz Reactor Core", 2000000, 800, 5F, 120F, 2)
                .withSlots(0, -1, -1));
        add(LegacyMachineDef.reactorPart("watz_hatch", "watz_hatch", "Watz Reactor Access Hatch", 5F, 120F));
        add(
            LegacyMachineDef.generator("fwatz_core", "fwatz_core", "FWatz Core", 5000000, 2000, 5F, 120F, 2)
                .withSlots(0, -1, -1));
        add(LegacyMachineDef.reactorPart("fwatz_hatch", "fwatz_hatch", "FWatz Hatch", 5F, 120F));
        add(LegacyMachineDef.structure("factory_hatch", "factory_titanium_furnace", "Factory Access Hatch", 5F, 60F));
        add(LegacyMachineDef.structure("spp_top", "machine_spp_t_side", "ZPE Potential Generator (Top)", 5F, 80F));
        add(LegacyMachineDef.structure("vault_door", "vault_door", "Vault-Tec Blast Door", 100F, 6000F));
        add(LegacyMachineDef.structure("cable", "red_cable", "Red Copper Cable", 2F, 10F));
        add(LegacyMachineDef.structure("fluid_duct", "fluid_duct", "Universal Fluid Duct", 2F, 10F));
        add(LegacyMachineDef.structure("gas_duct", "gas_duct", "Gas Pipe", 2F, 10F));
        add(LegacyMachineDef.structure("oil_duct", "oil_duct", "Oil Pipe", 2F, 10F));
        add(LegacyMachineDef.structure("gas_duct_solid", "gas_duct_solid", "Coated Gas Pipe", 2F, 10F));
        add(LegacyMachineDef.structure("oil_duct_solid", "oil_duct_solid", "Coated Oil Pipe", 2F, 10F));
        add(LegacyMachineDef.structure("pylon", "red_pylon", "Electricity Pole", 2F, 10F));
        add(LegacyMachineDef.structure("wire_coated", "red_wire_coated", "Coated Red Copper Cable", 2F, 10F));

        // ===== 多方块占位块 =====
        add(LegacyMachineDef.structure("dummy_ams_base", "ams_base", "AMS Base (Multiblock Dummy)", 5F, 120F));
        add(LegacyMachineDef.structure("dummy_ams_emitter", "ams_emitter", "AMS Emitter (Multiblock Dummy)", 5F, 120F));
        add(LegacyMachineDef.structure("dummy_ams_limiter", "ams_limiter", "AMS Stabilizer (Multiblock Dummy)", 5F, 120F));
        add(
            LegacyMachineDef
                .structure("dummy_assembler", "machine_assembler", "Assembly Machine (Multiblock Dummy)", 5F, 45F));
        add(
            LegacyMachineDef
                .structure("dummy_centrifuge", "machine_centrifuge", "Centrifuge (Multiblock Dummy)", 5F, 45F));
        add(
            LegacyMachineDef
                .structure("dummy_chemplant", "machine_chemplant", "Chemical Plant (Multiblock Dummy)", 5F, 45F));
        add(LegacyMachineDef.structure("dummy_cyclotron", "cyclotron", "Cyclotron (Multiblock Dummy)", 5F, 60F));
        add(LegacyMachineDef.structure("dummy_drill", "machine_drill", "Mining Drill (Multiblock Dummy)", 5F, 45F));
        add(LegacyMachineDef.structure("dummy_flare", "machine_flare", "Gas Flare (Multiblock Dummy)", 5F, 45F));
        add(
            LegacyMachineDef
                .structure("dummy_fluid_tank", "machine_fluidtank", "Tank (Multiblock Dummy)", 5F, 45F));
        add(
            LegacyMachineDef.structure(
                "dummy_igenerator",
                "industrial_generator",
                "Industrial Generator (Multiblock Dummy)",
                5F,
                80F));
        add(LegacyMachineDef.structure("dummy_pumpjack", "machine_pumpjack", "Pumpjack (Multiblock Dummy)", 5F, 45F));
        add(LegacyMachineDef.structure("dummy_radgen", "machine_radgen", "Radiation Engine (Multiblock Dummy)", 5F, 45F));
        add(LegacyMachineDef.structure("dummy_refinery", "machine_refinery", "Refinery (Multiblock Dummy)", 5F, 45F));
        add(LegacyMachineDef.structure("dummy_turbofan", "machine_turbofan", "Turbofan (Multiblock Dummy)", 5F, 60F));
        add(LegacyMachineDef.structure("dummy_vault", "vault_door", "Vault Door (Multiblock Dummy)", 100F, 6000F));
        add(LegacyMachineDef.structure("dummy_well", "machine_well", "Oil Derrick (Multiblock Dummy)", 5F, 45F));
    }

    private static void add(LegacyMachineDef def) {
        ALL.add(def);
    }

    private LegacyMachineRegistry() {}

    public static List<LegacyMachineDef> all() {
        return Collections.unmodifiableList(ALL);
    }

    public static LegacyMachineDef byId(String id) {
        for (LegacyMachineDef def : ALL) {
            if (def.id.equals(id)) {
                return def;
            }
        }
        return null;
    }
}
