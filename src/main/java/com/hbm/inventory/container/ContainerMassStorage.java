package com.hbm.inventory.container;

import com.hbm.inventory.SlotPattern;
import com.hbm.inventory.SlotTakeOnly;
import com.hbm.tileentity.machine.storage.TileEntityMassStorage;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerMassStorage extends ContainerBase {
   private TileEntityMassStorage storage;

   public ContainerMassStorage(InventoryPlayer invPlayer, TileEntityMassStorage te) {
      super(invPlayer, te);
      this.storage = te;
      this.storage.openInventory();
      this.addSlotToContainer(new Slot(this.storage, 0, 61, 17));
      this.addSlotToContainer(new SlotPattern(this.storage, 1, 61, 53));
      this.addSlotToContainer(new SlotTakeOnly(this.storage, 2, 61, 89));
      this.playerInv(invPlayer, 8, 139, 197);
   }

   @Override
   public ItemStack transferStackInSlot(EntityPlayer player, int index) {
      ItemStack result = null;
      Slot slot = (Slot)this.inventorySlots.get(index);
      if (index == 2 && slot != null && !slot.getHasStack()) {
         slot.putStack(this.storage.quickExtract());
      }

      if (slot != null && slot.getHasStack()) {
         ItemStack initial = slot.getStack();
         result = initial.copy();
         if (index != 0 && index != 2) {
            if (!this.storage.quickInsert(initial) && !this.mergeItemStack(initial, 0, 1, false)) {
               return null;
            }
         } else if (!this.mergeItemStack(initial, this.storage.getSizeInventory(), this.inventorySlots.size(), true)) {
            return null;
         }

         if (initial.stackSize == 0) {
            slot.putStack((ItemStack)null);
         } else {
            slot.onSlotChanged();
         }

         slot.onPickupFromSlot(player, initial);
      }

      return result;
   }

   public ItemStack slotClick(int index, int button, int mode, EntityPlayer player) {
      if (index != 1) {
         return super.slotClick(index, button, mode, player);
      } else {
         Slot slot = this.getSlot(index);
         ItemStack ret = null;
         ItemStack held = player.inventory.getItemStack();
         if (slot.getHasStack()) {
            ret = slot.getStack().copy();
         }

         if (this.storage.getStockpile() > 0) {
            return ret;
         } else {
            slot.putStack(held);
            return ret;
         }
      }
   }

   @Override
   public boolean canInteractWith(EntityPlayer player) {
      return this.storage.isUseableByPlayer(player);
   }

   public void onContainerClosed(EntityPlayer p_75134_1_) {
      super.onContainerClosed(p_75134_1_);
      this.storage.closeInventory();
   }
}
