package com.hbm.inventory;

import com.hbm.inventory.fluid.FluidType;
import net.minecraft.item.ItemStack;

public class FluidContainer {
   public ItemStack fullContainer;
   public ItemStack emptyContainer;
   public FluidType type;
   public int content;

   public FluidContainer(ItemStack full, ItemStack empty, FluidType type, int amount) {
      this.fullContainer = full;
      this.emptyContainer = empty;
      this.type = type;
      this.content = amount;
   }
}
