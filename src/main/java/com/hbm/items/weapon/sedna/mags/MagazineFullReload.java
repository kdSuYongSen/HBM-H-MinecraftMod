package com.hbm.items.weapon.sedna.mags;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

public class MagazineFullReload extends MagazineSingleTypeBase {
   public MagazineFullReload(int index, int capacity) {
      super(index, capacity);
   }

   @Override
   public void reloadAction(ItemStack stack, IInventory inventory) {
      this.standardReload(stack, inventory, this.capacity);
   }
}
