package com.hbm.inventory.fluid.tank;

import net.minecraft.item.ItemStack;

public abstract class FluidLoadingHandler {
   public abstract boolean fillItem(ItemStack[] var1, int var2, int var3, FluidTank var4);

   public abstract boolean emptyItem(ItemStack[] var1, int var2, int var3, FluidTank var4);
}
