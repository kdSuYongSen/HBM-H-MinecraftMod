package com.hbm.hashup.legacy.fusion;

import com.hbm.hashup.HashUP;
import com.hbm.items.ItemCustomLore;
import com.hbm.items.ModItems;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * 旧版聚变堆的内容注册。
 *
 * <p>
 * 7 种方块：控制器 {@code legacy_fusion_core}、结构件（导体 / 磁约束中心 / 电机 / 加热器）、
 * 带朝向的舱门 {@code legacy_fusion_hatch}，以及控制器运行时往环里填的等离子块。
 * 结构里那 116 格钨块直接用 HBM 自己的 {@code block_tungsten}，不再重复注册一份。
 * </p>
 *
 * <p>
 * 另外补回两个旧版物品：{@code energy_core}（100,000 HE 电池，可替代聚变核心点火）和
 * {@code tritium_deuterium_cake}（氚氘蛋糕，进料槽里每 tick 被吃掉一个，氘氚各 +10,000 mB）。
 * 这两个物品在 1.0.27 里被删掉了，只有贴图还留在旧 jar 里。
 * </p>
 */
public final class FusionContent {

    public static Block core;
    public static Block conductor;
    public static Block center;
    public static Block motor;
    public static Block heater;
    public static Block hatch;
    public static Block plasma;

    /** 旧版 energy_core：100k HE 电池，兼作点火核心。 */
    public static Item energyCore;
    /** 旧版 tritium_deuterium_cake：一次性氘氚燃料。 */
    public static Item deuteriumCake;
    /** 3D 提示器：右键控制器看全息预览，潜行右键一键建造。 */
    public static Item projector;

    private FusionContent() {}

    public static void register() {
        core = new BlockLegacyFusionCore();
        conductor = new BlockLegacyFusionPart("legacy_fusion_conductor", "fusion_conductor_side", 5.0F);
        center = new BlockLegacyFusionPart("legacy_fusion_center", "fusion_center_side", 5.0F);
        motor = new BlockLegacyFusionPart("legacy_fusion_motor", "fusion_motor_side", 5.0F);
        heater = new BlockLegacyFusionPart("legacy_fusion_heater", "fusion_heater_side", 5.0F);
        hatch = new BlockLegacyFusionHatch();
        plasma = new BlockLegacyFusionPlasma();

        // 注册顺序 = 创造模式物品栏里的顺序：先结构件，再控制器，最后内部方块（不在标签页里）
        GameRegistry.registerBlock(conductor, "legacy_fusion_conductor");
        GameRegistry.registerBlock(center, "legacy_fusion_center");
        GameRegistry.registerBlock(motor, "legacy_fusion_motor");
        GameRegistry.registerBlock(heater, "legacy_fusion_heater");
        GameRegistry.registerBlock(hatch, "legacy_fusion_hatch");
        GameRegistry.registerBlock(core, "legacy_fusion_core");
        GameRegistry.registerBlock(plasma, "legacy_fusion_plasma");

        energyCore = new ItemLegacyEnergyCore().setUnlocalizedName("hbmhashup.energy_core")
            .setTextureName("hbmhashup:energy_core")
            .setCreativeTab(BlockLegacyFusionPart.tab());
        GameRegistry.registerItem(energyCore, "energy_core");

        deuteriumCake = new ItemCustomLore().setUnlocalizedName("hbmhashup.tritium_deuterium_cake")
            .setTextureName("hbmhashup:tritium_deuterium_cake")
            .setMaxStackSize(1)
            .setCreativeTab(BlockLegacyFusionPart.tab());
        GameRegistry.registerItem(deuteriumCake, "tritium_deuterium_cake");

        projector = new ItemFusionProjector().setCreativeTab(BlockLegacyFusionPart.tab());
        GameRegistry.registerItem(projector, "fusion_projector");

        GameRegistry.registerTileEntity(TileEntityLegacyFusion.class, "hbmhashup:legacy_fusion");

        HashUP.LOG.info("[fusion] 旧版聚变堆已注册：控制器 + 5 种结构件 + 等离子块 + energy_core + 氘氚蛋糕");
    }

    public static void registerRecipes() {
        if (conductor == null) {
            return;
        }
        Item steel = ModItems.plate_steel;
        Item titanium = ModItems.ingot_titanium;
        Item copper = ModItems.ingot_copper;
        Item tungsten = ModItems.ingot_tungsten;

        Object frame = titanium != null ? titanium : steel != null ? steel : Items.iron_ingot;
        Object coil = copper != null ? copper : Items.gold_ingot;
        Object heavy = tungsten != null ? tungsten : frame;

        // 结构件：导体/加热器/电机/中心/舱门，按旧版用途给不同配方
        GameRegistry.addRecipe(new ItemStack(conductor, 4), "SCS", "CTC", "SCS", 'S', frame, 'C', coil, 'T', heavy);
        GameRegistry.addRecipe(new ItemStack(heater, 2), "SSS", "CCC", "SSS", 'S', frame, 'C', coil);
        GameRegistry.addRecipe(new ItemStack(motor, 2), "ICI", "CMC", "ICI", 'I', frame, 'C', coil, 'M',
            Items.redstone);
        GameRegistry.addRecipe(new ItemStack(center), "CTC", "TMT", "CTC", 'C', coil, 'T', heavy, 'M', frame);
        GameRegistry.addRecipe(new ItemStack(hatch, 2), "SSS", "S S", "SSS", 'S', frame);

        // 控制器：4 个导体 + 磁约束中心 + 一颗聚变核心
        if (ModItems.fusion_core != null) {
            GameRegistry.addRecipe(new ItemStack(core), "CTC", "TFT", "CTC", 'C', conductor, 'T', heavy, 'F',
                ModItems.fusion_core);
        } else {
            GameRegistry.addRecipe(new ItemStack(core), "CTC", "TMT", "CTC", 'C', conductor, 'T', heavy, 'M', center);
        }

        // energy_core：钢壳 + 金线 + 红石，容量 100k HE
        GameRegistry.addRecipe(
            new ItemStack(energyCore),
            "GRG",
            "RSR",
            "GRG",
            'G',
            Items.gold_ingot,
            'R',
            Items.redstone,
            'S',
            frame);

        // 氘氚蛋糕：一管氘 + 一管氚 + 糖
        if (ModItems.cell_deuterium != null && ModItems.cell_tritium != null) {
            GameRegistry.addShapelessRecipe(
                new ItemStack(deuteriumCake),
                ModItems.cell_deuterium,
                ModItems.cell_tritium,
                Items.sugar);
        }

        // 3D 提示器：钢壳 + 红石 + 玻璃，便宜点，毕竟是工具
        GameRegistry.addRecipe(
            new ItemStack(projector),
            "SRS",
            "RGR",
            "SRS",
            'S',
            frame,
            'R',
            Items.redstone,
            'G',
            Blocks.glass);

        HashUP.LOG.info("[fusion] 旧版聚变堆配方已注册");
    }
}
