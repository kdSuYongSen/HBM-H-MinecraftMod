// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/container/ContainerTransporterRocket.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.container;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerTransporterRocket extends Container {
   IInventory transporterInventory;

   public ContainerTransporterRocket(InventoryPlayer invPlayer, IInventory invTransporter) {
      this.transporterInventory = invTransporter;
      this.addSlots(invTransporter, 0, 8, 34, 2, 4);
      this.addSlots(invTransporter, 8, 98, 34, 2, 4);
      this.addSlots(invTransporter, 16, 8, 106, 1, 4);
      this.addSlots(invTransporter, 20, 188, 90, 1, 2);
      this.addSlots(invPlayer, 9, 8, 154, 3, 9);
      this.addSlots(invPlayer, 0, 8, 212, 1, 9);
   }

   private void addSlots(IInventory inv, int from, int x, int y, int rows, int cols) {
      int slotSize = 18;

      for (int row = 0; row < rows; row++) {
         for (int col = 0; col < cols; col++) {
            this.addSlotToContainer(new Slot(inv, col + row * cols + from, x + col * slotSize, y + row * slotSize));
         }
      }
   }

   public ItemStack transferStackInSlot(EntityPlayer p_82846_1_, int par2) {
      ItemStack var3 = null;
      Slot var4 = (Slot)this.inventorySlots.get(par2);
      if (var4 != null && var4.getHasStack()) {
         ItemStack var5 = var4.getStack();
         var3 = var5.copy();
         if (par2 <= this.transporterInventory.getSizeInventory() - 1) {
            if (!this.mergeItemStack(var5, this.transporterInventory.getSizeInventory(), this.inventorySlots.size(), true)) {
               return null;
            }
         } else if (!this.mergeItemStack(var5, 0, this.transporterInventory.getSizeInventory(), false)) {
            return null;
         }

         if (var5.stackSize == 0) {
            var4.putStack((ItemStack)null);
         } else {
            var4.onSlotChanged();
         }

         var4.onPickupFromSlot(p_82846_1_, var5);
      }

      return var3;
   }

   public boolean canInteractWith(EntityPlayer p_75145_1_) {
      return true;
   }
}
