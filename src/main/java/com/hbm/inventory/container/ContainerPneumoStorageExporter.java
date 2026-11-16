package com.hbm.inventory.container;

import com.hbm.inventory.SlotPattern;
import com.hbm.tileentity.network.pneumatic.TileEntityPneumoStorageExporter;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerPneumoStorageExporter extends ContainerBase {
   public ContainerPneumoStorageExporter(InventoryPlayer invPlayer, TileEntityPneumoStorageExporter exporter) {
      super(invPlayer, exporter);

      for (int i = 0; i < 9; i++) {
         this.addSlotToContainer(new SlotPattern(exporter, i, 17 + i % 3 * 18, 17 + i / 3 * 18).allowStackSize());
      }

      this.addTakeOnlySlots(exporter, 9, 80, 17, 3, 3);
      this.playerInv(invPlayer, 103);
   }

   public ItemStack slotClick(int index, int button, int mode, EntityPlayer player) {
      if (index >= 0 && index < 9) {
         Slot slot = this.getSlot(index);
         ItemStack ret = null;
         ItemStack held = player.inventory.getItemStack();
         if (slot.getHasStack()) {
            ret = slot.getStack().copy();
         }

         slot.putStack(held);
         return ret;
      } else {
         return super.slotClick(index, button, mode, player);
      }
   }

   @Override
   public ItemStack transferStackInSlot(EntityPlayer player, int index) {
      ItemStack slotOriginal = null;
      Slot slot = (Slot)this.inventorySlots.get(index);
      if (slot != null && slot.getHasStack()) {
         ItemStack slotStack = slot.getStack();
         slotOriginal = slotStack.copy();
         if (index > this.tile.getSizeInventory() - 1) {
            return null;
         }

         if (!this.mergeItemStack(slotStack, this.tile.getSizeInventory(), this.inventorySlots.size(), true)) {
            return null;
         }

         if (slotStack.stackSize == 0) {
            slot.putStack(null);
         } else {
            slot.onSlotChanged();
         }

         slot.onPickupFromSlot(player, slotStack);
      }

      return slotOriginal;
   }
}
