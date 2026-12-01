package com.hbm.hashup.legacy.iter;

import com.hbm.hashup.HashUP;
import com.hbm.hashup.legacy.fusion.FusionContent;
import com.hbm.items.ModItems;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * 旧版 ITER 的注册入口（X5491 的 {@code ModBlocks.struct_iter_core} + {@code ModBlocks.iter}）。
 *
 * <p>
 * 三个方块：</p>
 * <ul>
 *   <li>{@code struct_iter_core} —— 玩家搭壳体时放的结构核心，校验通过后自动变成反应堆本体；</li>
 *   <li>{@code iter} —— 反应堆本体（{@code BlockDummyable}，占满 15×15×5 碰撞体积）；</li>
 *   <li>{@code iter_plasma_heater} —— 等离子加热器。</li>
 * </ul>
 *
 * <p>
 * 壳体本身不是新方块：导体 / 中心 / 电机沿用本工程已移植的旧聚变结构件，
 * 玻璃用 HBM 本体的 {@code reinforced_glass}，和上游完全一致。
 * </p>
 */
public final class IterContent {

    /** 结构核心（{@code struct_iter_core}）。 */
    public static Block core;
    /** 反应堆本体（{@code iter}）。 */
    public static Block machine;
    /** 等离子加热器。 */
    public static Block plasmaHeater;

    private IterContent() {}

    public static void register() {
        core = new BlockIterStructCore();
        machine = new BlockIterMachine();
        plasmaHeater = new BlockPlasmaHeater();

        GameRegistry.registerBlock(core, "struct_iter_core");
        GameRegistry.registerBlock(machine, "iter_reactor");
        GameRegistry.registerBlock(plasmaHeater, "iter_plasma_heater");

        GameRegistry.registerTileEntity(TileEntityIterStruct.class, "hbmhashup:iter_struct_core");
        GameRegistry.registerTileEntity(TileEntityIter.class, "hbmhashup:iter_reactor");
        GameRegistry.registerTileEntity(TileEntityPlasmaHeater.class, "hbmhashup:iter_plasma_heater");

        HashUP.LOG.info("[iter] 旧版 ITER 已注册（结构核心 + 反应堆本体 + 等离子加热器）");
    }

    public static void registerRecipes() {
        if (core == null || machine == null || plasmaHeater == null) {
            return;
        }

        Object plate = ModItems.plate_steel != null ? ModItems.plate_steel : Item.getItemFromBlock(Blocks.iron_block);
        Object frame = FusionContent.conductor != null ? FusionContent.conductor : plate;

        // 结构核心：壳体材料 + 一颗聚变核心。
        // （X5491 的原始配方在仓库里抓不下来，这里按用途重建，和旧聚变控制器的配方同风格）
        if (ModItems.fusion_core != null) {
            GameRegistry.addRecipe(
                new ItemStack(core),
                "PFP",
                "FCF",
                "PFP",
                'P',
                plate,
                'F',
                frame,
                'C',
                ModItems.fusion_core);
        } else {
            GameRegistry.addRecipe(new ItemStack(core), "PFP", "F F", "PFP", 'P', plate, 'F', frame);
        }

        // 等离子加热器：钢壳 + 电机 + 玻璃观察窗
        GameRegistry.addRecipe(
            new ItemStack(plasmaHeater),
            "PMP",
            "MGM",
            "PMP",
            'P',
            plate,
            'M',
            ModItems.motor != null ? ModItems.motor : plate,
            'G',
            Blocks.glass);

        HashUP.LOG.info("[iter] ITER 配方已注册");
    }
}
