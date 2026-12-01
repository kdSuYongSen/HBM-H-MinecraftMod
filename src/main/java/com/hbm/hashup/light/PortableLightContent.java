package com.hbm.hashup.light;

import com.hbm.hashup.HashUP;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/**
 * 移动光源的注册入口。
 *
 * <p>
 * 物品在 preInit 注册（创造模式标签页需要它足够早），配方在 postInit 注册。
 * </p>
 */
public final class PortableLightContent {

    private static ItemPortableLight portableLight;

    private PortableLightContent() {}

    public static void register() {
        portableLight = new ItemPortableLight();
        GameRegistry.registerItem(portableLight, "portable_light");
        HashUP.LOG.info("[light] portable light registered (item.hbmhashup.portable_light)");
    }

    public static void registerRecipes() {
        if (portableLight == null) {
            return;
        }
        // 四份荧石粉围着一支火把 = 一盏能提在手里的灯
        GameRegistry.addRecipe(
            new ItemStack(portableLight),
            " G ",
            "GTG",
            " G ",
            'G',
            Items.glowstone_dust,
            'T',
            Item.getItemFromBlock(Blocks.torch));
        HashUP.LOG.info("[light] portable light recipe registered");
    }

    public static ItemPortableLight item() {
        return portableLight;
    }
}
