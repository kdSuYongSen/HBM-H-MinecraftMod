package com.hbm.inventory.container;

import com.hbm.inventory.SlotNonRetarded;
import com.hbm.items.tool.ItemCasingBag;
import com.hbm.util.InventoryUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerCasingBag extends Container {
   private ItemCasingBag.InventoryCasingBag bag;

   public ContainerCasingBag(InventoryPlayer invPlayer, ItemCasingBag.InventoryCasingBag box) {
      this.bag = box;
      this.bag.openInventory();

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 5; j++) {
            this.addSlotToContainer(new SlotNonRetarded(box, j + i * 5, 44 + j * 18, 18 + i * 18));
         }
      }

      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 9; j++) {
            this.addSlotToContainer(new Slot(invPlayer, j + i * 9 + 9, 8 + j * 18, 100 + i * 18));
         }
      }

      for (int i = 0; i < 9; i++) {
         this.addSlotToContainer(new Slot(invPlayer, i, 8 + i * 18, 158));
      }
   }

   public ItemStack transferStackInSlot(EntityPlayer p_82846_1_, int par2) {
      ItemStack var3 = null;
      Slot var4 = (Slot)this.inventorySlots.get(par2);
      if (var4 != null && var4.getHasStack()) {
         ItemStack var5 = var4.getStack();
         var3 = var5.copy();
         if (par2 <= this.bag.getSizeInventory() - 1) {
            if (!InventoryUtil.mergeItemStack(this.inventorySlots, var5, this.bag.getSizeInventory(), this.inventorySlots.size(), true)) {
               return null;
            }
         } else if (!InventoryUtil.mergeItemStack(this.inventorySlots, var5, 0, this.bag.getSizeInventory(), false)) {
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

   public ItemStack slotClick(int index, int button, int mode, EntityPlayer player) {
      if (mode == 2 && button == player.inventory.currentItem) {
         return null;
      } else {
         return index == player.inventory.currentItem + 27 + this.bag.getSizeInventory() ? null : super.slotClick(index, button, mode, player);
      }
   }

   public boolean canInteractWith(EntityPlayer player) {
      return this.bag.isUseableByPlayer(player);
   }

   public void onContainerClosed(EntityPlayer player) {
      super.onContainerClosed(player);
      this.bag.closeInventory();
   }
}
