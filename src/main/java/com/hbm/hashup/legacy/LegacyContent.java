package com.hbm.hashup.legacy;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.hbm.hashup.HashUP;
import com.hbm.main.MainRegistry;
import com.kdsys.reactionindustry.config.RIOptions;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * 历史产物：把旧版 HBM 中已被移除的方块重新实现并注册。
 *
 * <p>分两部分：</p>
 * <ul>
 * <li>3 个不需要 TileEntity 的装饰方块（{@code ReinforcedBlock} / {@code CheaterVirus} 系列）；</li>
 * <li>旧版 {@code com/hbm/blocks/machine/**} 中当前版本已不存在的 66 个机器/结构方块，
 * 统一由 {@link LegacyMachineRegistry} 驱动，注册在 {@code hbmhashup:legacy_*} 下。</li>
 * </ul>
 *
 * <p>开关：{@code enableLegacyContent}（设置界面「开启历史产物」），默认关闭。
 * 方块只在启动时注册，切换后需要重启游戏。</p>
 */
public final class LegacyContent {

    public static Block reinforcedStone;
    public static Block gelidEuphemium;
    public static Block unstableEuphemium;
    /** 反应堆指令手册（HBM 工具分类）。 */
    public static Item manual;

    private static final Map<String, BlockLegacyMachine> MACHINES = new LinkedHashMap<String, BlockLegacyMachine>();
    private static boolean machinesRegistered;

    private LegacyContent() {}

    public static void register() {
        if (!RIOptions.legacyContentEnabled()) {
            HashUP.LOG.info("[legacy] disabled (enableLegacyContent=false)");
            return;
        }

        // 旧 ReinforcedBlock：使用 reinforced_brick 贴图，高硬度高抗爆
        reinforcedStone = create(
            "legacy_reinforced_stone",
            "legacy_reinforced_brick",
            Material.rock,
            5.0F,
            1200.0F,
            Block.soundTypeStone,
            0.0F,
            2);

        // 旧 CheaterVirus（Gelid Euphemium）：发光装饰方块
        gelidEuphemium = create(
            "legacy_gelid_euphemium",
            "legacy_cheater_virus",
            Material.rock,
            50.0F,
            6000.0F,
            Block.soundTypeMetal,
            7.0F,
            3);

        // 旧 CheaterVirusSeed（Unstable Euphemium Schrabide Block）
        unstableEuphemium = create(
            "legacy_unstable_euphemium",
            "legacy_cheater_virus_seed",
            Material.rock,
            50.0F,
            6000.0F,
            Block.soundTypeMetal,
            10.0F,
            3);

        registerMachines();

        manual = new ItemLegacyManual();
        GameRegistry.registerItem(manual, "legacy_manual");

        HashUP.LOG.info(
            "[legacy] registered 3 legacy blocks + {} machine blocks",
            MACHINES.size());
    }

    private static void registerMachines() {
        if (machinesRegistered) {
            return;
        }
        machinesRegistered = true;

        for (LegacyMachineDef def : LegacyMachineRegistry.all()) {
            BlockLegacyMachine block = new BlockLegacyMachine(def);
            GameRegistry.registerBlock(block, "legacy_" + def.id);
            MACHINES.put(def.id, block);
        }

        // 所有机器共用一个 TE 类；具体型号从方块传入、并写入 NBT
        GameRegistry.registerTileEntity(TileEntityLegacyMachine.class, "hbmhashup:legacy_machine");

        int withGui = 0;
        for (LegacyMachineDef def : LegacyMachineRegistry.all()) {
            if (def.hasGui()) {
                withGui++;
            }
        }
        HashUP.LOG.info(
            "[legacy] machine blocks registered: {} total ({} with GUI, {} structural)",
            MACHINES.size(),
            withGui,
            MACHINES.size() - withGui);
    }

    private static Block create(String name, String texture, Material material, float hardness, float resistance,
        Block.SoundType sound, float light, int harvestLevel) {
        Block block = new BlockLegacy(material);
        block.setBlockName("hbmhashup." + name);
        block.setBlockTextureName("hbmhashup:" + texture);
        block.setHardness(hardness);
        block.setResistance(resistance);
        block.setStepSound(sound);
        block.setHarvestLevel("pickaxe", harvestLevel);
        if (light > 0.0F) {
            block.setLightLevel(light / 15.0F);
        }
        block.setCreativeTab(creativeTab());
        GameRegistry.registerBlock(block, name);
        return block;
    }

    /** 放进 HBM 的建筑标签页；标签页还没初始化时退回原版建筑方块页。 */
    public static CreativeTabs creativeTab() {
        try {
            if (MainRegistry.blockTab != null) {
                return MainRegistry.blockTab;
            }
        } catch (Throwable ignored) {
            // HBM 未就绪时用原版页兜底
        }
        return CreativeTabs.tabBlock;
    }

    public static BlockLegacyMachine machine(String id) {
        return MACHINES.get(id);
    }

    public static List<BlockLegacyMachine> machines() {
        return new ArrayList<BlockLegacyMachine>(MACHINES.values());
    }

    /**
     * 配方为「按旧版用途重建」：装饰方块用对应的旧材料，机器按档次用钢/钛。
     * 配方统一在 postInit 注册（preInit 时 HBM 的物品还没注册完）。
     */
    public static void registerRecipes() {
        if (reinforcedStone == null) {
            return;
        }
        GameRegistry.addRecipe(new ItemStack(reinforcedStone, 4),
            " S ", "SIS", " S ", 'S', Blocks.stone, 'I', Items.iron_ingot);

        // 直接取 HBM 的静态字段：注册表键名和字段名不一定一致，直接引用字段最可靠。
        Item euphemium = com.hbm.items.ModItems.ingot_euphemium;
        if (euphemium != null) {
            GameRegistry.addRecipe(new ItemStack(gelidEuphemium), "EEE", "EEE", "EEE", 'E', euphemium);
            GameRegistry.addRecipe(new ItemStack(unstableEuphemium), "GGG", "GEG", "GGG", 'G', gelidEuphemium, 'E',
                euphemium);
            HashUP.LOG.info("[legacy] recipes registered: reinforced stone + 2 euphemium blocks");
        } else {
            HashUP.LOG.warn("[legacy] hbm:ingot_euphemium not found, euphemium recipes skipped");
        }

        registerMachineRecipes();

        if (manual != null) {
            GameRegistry.addRecipe(new ItemStack(manual), " P ", "PBP", " P ", 'P', Items.paper, 'B', Items.book);
            HashUP.LOG.info("[legacy] reactor command manual registered (HBM control tab)");
        }
    }

    private static void registerMachineRecipes() {
        Item steel = com.hbm.items.ModItems.plate_steel;
        Item titanium = com.hbm.items.ModItems.ingot_titanium;
        Item copper = com.hbm.items.ModItems.ingot_copper;

        int count = 0;
        for (Map.Entry<String, BlockLegacyMachine> entry : MACHINES.entrySet()) {
            LegacyMachineDef def = entry.getValue().def;
            Object plate = def.tier >= 2 && titanium != null ? titanium : steel != null ? steel : Items.iron_ingot;
            Object core = def.tier >= 2 && titanium != null ? titanium : copper != null ? copper : Items.gold_ingot;

            GameRegistry.addRecipe(new ItemStack(entry.getValue()), "PPP", "PCP", "PPP", 'P', plate, 'C', core);
            count++;
        }
        HashUP.LOG.info("[legacy] machine recipes registered: {}", count);
    }
}
