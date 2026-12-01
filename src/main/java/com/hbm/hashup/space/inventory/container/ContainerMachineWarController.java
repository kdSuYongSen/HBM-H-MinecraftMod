// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/inventory/container/ContainerMachineWarController.java（1:1，仅重写包名）
package com.hbm.hashup.space.inventory.container;

import com.hbm.hashup.space.tileentity.machine.TileEntityMachineWarController;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import com.hbm.inventory.container.ContainerBase;

public class ContainerMachineWarController extends ContainerBase {
   private TileEntityMachineWarController shill;

   public ContainerMachineWarController(InventoryPlayer invPlayer, TileEntityMachineWarController tedf) {
      super(invPlayer, tedf);
      this.shill = tedf;
      this.addSlotToContainer(new Slot(tedf, 0, 6, 52));
      this.addSlotToContainer(new Slot(tedf, 1, 29, 11));
      this.addSlotToContainer(new Slot(tedf, 2, 49, 11));
      this.addSlotToContainer(new Slot(tedf, 3, 29, 31));
      this.playerInv(invPlayer, 8, 103, 162);
   }

   @Override
   public ItemStack transferStackInSlot(EntityPlayer player, int index) {
      ItemStack itemstack = null;
      Slot slot = (Slot)this.inventorySlots.get(index);
      if (slot != null && slot.getHasStack()) {
         ItemStack itemstack1 = slot.getStack();
         itemstack = itemstack1.copy();
         if (index < 4) {
            if (!this.mergeItemStack(itemstack1, 4, this.inventorySlots.size(), true)) {
               return null;
            }
         } else if (!this.mergeItemStack(itemstack1, 0, 4, false)) {
            return null;
         }

         if (itemstack1.stackSize == 0) {
            slot.putStack(null);
         } else {
            slot.onSlotChanged();
         }
      }

      return itemstack;
   }

   @Override
   public boolean canInteractWith(EntityPlayer player) {
      return this.shill.isUseableByPlayer(player);
   }
}
