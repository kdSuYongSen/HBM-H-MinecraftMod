package com.hbm.interfaces;

import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public interface IFactory {
   boolean isStructureValid(World var1);

   long getPowerScaled(long var1);

   int getProgressScaled(int var1);

   boolean isProcessable(ItemStack var1);
}
