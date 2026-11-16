package com.hbm.items.weapon.sedna.mags;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

public class MagazineSingleReload extends MagazineSingleTypeBase {
   public MagazineSingleReload(int index, int capacity) {
      super(index, capacity);
   }

   @Override
   public void reloadAction(ItemStack stack, IInventory inventory) {
      this.standardReload(stack, inventory, 1);
   }
}
