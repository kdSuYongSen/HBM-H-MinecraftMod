package com.hbm.tileentity.machine.rbmk;

import net.minecraft.item.ItemStack;

public interface IRBMKLoadable {
   boolean canLoad(ItemStack var1);

   void load(ItemStack var1);

   boolean canUnload();

   ItemStack provideNext();

   void unload();
}
