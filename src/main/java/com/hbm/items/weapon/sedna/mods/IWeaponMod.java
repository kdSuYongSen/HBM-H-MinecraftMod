package com.hbm.items.weapon.sedna.mods;

import net.minecraft.item.ItemStack;

public interface IWeaponMod {
   int getModPriority();

   String[] getSlots();

   <T> T eval(T var1, ItemStack var2, String var3, Object var4);

   default void onInstall(ItemStack gun, ItemStack mod, int index) {
   }

   default void onUninstall(ItemStack gun, ItemStack mod, int index) {
   }
}
