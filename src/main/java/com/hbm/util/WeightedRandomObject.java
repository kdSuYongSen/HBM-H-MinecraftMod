package com.hbm.util;

import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandom.Item;

public class WeightedRandomObject extends Item {
   Object item;

   public WeightedRandomObject(Object o, int weight) {
      super(weight);
      this.item = o;
   }

   public ItemStack asStack() {
      return this.item instanceof ItemStack ? ((ItemStack)this.item).copy() : null;
   }

   public net.minecraft.item.Item asItem() {
      return this.item instanceof net.minecraft.item.Item ? (net.minecraft.item.Item)this.item : null;
   }
}
