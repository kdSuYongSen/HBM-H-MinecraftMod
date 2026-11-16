package com.hbm.tileentity;

import net.minecraft.item.ItemStack;

public interface IConditionalInvAccess {
   boolean isItemValidForSlot(int var1, int var2, int var3, int var4, ItemStack var5);

   default boolean canInsertItem(int x, int y, int z, int slot, ItemStack stack, int side) {
      return this.isItemValidForSlot(x, y, z, slot, stack);
   }

   boolean canExtractItem(int var1, int var2, int var3, int var4, ItemStack var5, int var6);

   int[] getAccessibleSlotsFromSide(int var1, int var2, int var3, int var4);
}
