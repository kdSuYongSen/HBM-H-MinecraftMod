package com.hbm.hashup.satellite;

import com.hbm.hashup.HashUP;
import com.hbm.items.ModItems;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * 卫星相关内容的注册入口（当前只有「卫星操作接口」）。
 *
 * <p>
 * 物品在 preInit 注册（创造标签/NEI 需要它足够早），配方在 postInit 注册
 * （preInit 时 HBM 的物品还没全部就位）。
 * </p>
 */
public final class SatelliteContent {

    private static ItemSatInterface satInterface;

    private SatelliteContent() {}

    public static void register() {
        satInterface = new ItemSatInterface();
        GameRegistry.registerItem(satInterface, "sat_interface");
        HashUP.LOG.info("[sat] satellite control interface registered (item.sat_interface)");
    }

    public static void registerRecipes() {
        if (satInterface == null) {
            return;
        }
        Item chip = ModItems.sat_chip;
        Item plate = ModItems.plate_steel;
        Object top = plate != null ? plate : Items.iron_ingot;
        Object core = chip != null ? chip : Items.diamond;

        // 与旧版思路一致：钢壳包着一颗卫星 ID 芯片
        GameRegistry.addRecipe(new ItemStack(satInterface), "PPP", "PCP", "PPP", 'P', top, 'C', core);
        HashUP.LOG.info("[sat] satellite control interface recipe registered");
    }

    public static ItemSatInterface item() {
        return satInterface;
    }
}
