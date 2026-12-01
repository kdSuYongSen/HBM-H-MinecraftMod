package com.hbm.hashup.invtweaks;

import net.minecraft.client.settings.KeyBinding;

import org.lwjgl.input.Keyboard;

import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/** 整理按键。上游默认 R（keyCode 19），这里保持一致。 */
@SideOnly(Side.CLIENT)
public final class SortKeys {

    private SortKeys() {}

    public static final String CATEGORY = "key.categories.hbmhashup";

    public static final KeyBinding SORT_KEY = new KeyBinding("hbmhashup.invtweaks.key.sort", Keyboard.KEY_R, CATEGORY);

    private static boolean registered = false;

    public static void register() {
        if (registered) return;
        ClientRegistry.registerKeyBinding(SORT_KEY);
        registered = true;
    }
}
