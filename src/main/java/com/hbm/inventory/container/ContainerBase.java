package com.hbm.inventory.container;

import com.hbm.inventory.SlotCraftingOutput;
import com.hbm.inventory.SlotNonRetarded;
import com.hbm.inventory.SlotTakeOnly;
import com.hbm.util.InventoryUtil;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

public class ContainerBase extends Container {
   public IInventory tile;

   public ContainerBase(InventoryPlayer invPlayer, IInventory tedf) {
      this.tile = tedf;
   }

   public boolean canInteractWith(EntityPlayer player) {
      return this.tile.isUseableByPlayer(player);
   }

   public ItemStack transferStackInSlot(EntityPlayer player, int index) {
      ItemStack slotOriginal = null;
      Slot slot = (Slot)this.inventorySlots.get(index);
      if (slot != null && slot.getHasStack()) {
         ItemStack slotStack = slot.getStack();
         slotOriginal = slotStack.copy();
         if (index <= this.tile.getSizeInventory() - 1) {
            if (!InventoryUtil.mergeItemStack(this.inventorySlots, slotStack, this.tile.getSizeInventory(), this.inventorySlots.size(), true)) {
               return null;
            }
         } else if (!InventoryUtil.mergeItemStack(this.inventorySlots, slotStack, 0, this.tile.getSizeInventory(), false)) {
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

   public void playerInv(InventoryPlayer invPlayer, int playerInvY) {
      this.playerInv(invPlayer, 8, playerInvY, playerInvY + 58);
   }

   public void playerInv(InventoryPlayer invPlayer, int playerInvX, int playerInvY) {
      this.playerInv(invPlayer, playerInvX, playerInvY, playerInvY + 58);
   }

   public void playerInv(InventoryPlayer invPlayer, int playerInvX, int playerInvY, int playerHotbarY) {
      for (int i = 0; i < 3; i++) {
         for (int j = 0; j < 9; j++) {
            this.addSlotToContainer(new SlotNonRetarded(invPlayer, j + i * 9 + 9, playerInvX + j * 18, playerInvY + i * 18));
         }
      }

      for (int i = 0; i < 9; i++) {
         this.addSlotToContainer(new SlotNonRetarded(invPlayer, i, playerInvX + i * 18, playerHotbarY));
      }
   }

   public void addSlots(IInventory inv, int from, int x, int y, int rows, int cols) {
      this.addSlots(inv, from, x, y, rows, cols, 18);
   }

   public void addSlots(IInventory inv, int from, int x, int y, int rows, int cols, int slotSize) {
      for (int row = 0; row < rows; row++) {
         for (int col = 0; col < cols; col++) {
            this.addSlotToContainer(new SlotNonRetarded(inv, col + row * cols + from, x + col * slotSize, y + row * slotSize));
         }
      }
   }

   public void addOutputSlots(EntityPlayer player, IInventory inv, int from, int x, int y, int rows, int cols) {
      this.addOutputSlots(player, inv, from, x, y, rows, cols, 18);
   }

   public void addOutputSlots(EntityPlayer player, IInventory inv, int from, int x, int y, int rows, int cols, int slotSize) {
      for (int row = 0; row < rows; row++) {
         for (int col = 0; col < cols; col++) {
            this.addSlotToContainer(new SlotCraftingOutput(player, inv, col + row * cols + from, x + col * slotSize, y + row * slotSize));
         }
      }
   }

   public void addTakeOnlySlots(IInventory inv, int from, int x, int y, int rows, int cols) {
      this.addTakeOnlySlots(inv, from, x, y, rows, cols, 18);
   }

   public void addTakeOnlySlots(IInventory inv, int from, int x, int y, int rows, int cols, int slotSize) {
      for (int row = 0; row < rows; row++) {
         for (int col = 0; col < cols; col++) {
            this.addSlotToContainer(new SlotTakeOnly(inv, col + row * cols + from, x + col * slotSize, y + row * slotSize));
         }
      }
   }
}
