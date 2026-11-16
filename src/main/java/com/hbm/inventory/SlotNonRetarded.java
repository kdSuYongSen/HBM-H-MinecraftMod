package com.hbm.inventory;

import com.hbm.interfaces.NotableComments;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

@NotableComments
public class SlotNonRetarded extends Slot {
   public SlotNonRetarded(IInventory inventory, int id, int x, int y) {
      super(inventory, id, x, y);
   }

   public boolean isItemValid(ItemStack stack) {
      return this.inventory.isItemValidForSlot(this.slotNumber, stack);
   }

   public int getSlotStackLimit() {
      return Math.max(this.inventory.getInventoryStackLimit(), this.getHasStack() ? this.getStack().stackSize : 1);
   }
}
