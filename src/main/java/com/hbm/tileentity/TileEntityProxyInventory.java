package com.hbm.tileentity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

@Deprecated
public class TileEntityProxyInventory extends TileEntityProxyBase implements ISidedInventory {
   public int getSizeInventory() {
      ISidedInventory inv = this.getBase();
      return inv != null ? inv.getSizeInventory() : 0;
   }

   public ItemStack getStackInSlot(int slot) {
      ISidedInventory inv = this.getBase();
      return inv != null ? inv.getStackInSlot(slot) : null;
   }

   public ItemStack decrStackSize(int slot, int count) {
      ISidedInventory inv = this.getBase();
      return inv != null ? inv.decrStackSize(slot, count) : null;
   }

   public ItemStack getStackInSlotOnClosing(int slot) {
      ISidedInventory inv = this.getBase();
      return inv != null ? inv.getStackInSlotOnClosing(slot) : null;
   }

   public void setInventorySlotContents(int slot, ItemStack stack) {
      ISidedInventory inv = this.getBase();
      if (inv != null) {
         inv.setInventorySlotContents(slot, stack);
      }
   }

   public String getInventoryName() {
      ISidedInventory inv = this.getBase();
      return inv != null ? inv.getInventoryName() : "";
   }

   public boolean hasCustomInventoryName() {
      ISidedInventory inv = this.getBase();
      return inv != null ? inv.hasCustomInventoryName() : false;
   }

   public int getInventoryStackLimit() {
      ISidedInventory inv = this.getBase();
      return inv != null ? inv.getInventoryStackLimit() : 64;
   }

   public boolean isUseableByPlayer(EntityPlayer player) {
      return false;
   }

   public void openInventory() {
   }

   public void closeInventory() {
   }

   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      ISidedInventory inv = this.getBase();
      return inv != null ? inv.isItemValidForSlot(slot, stack) : false;
   }

   public int[] getAccessibleSlotsFromSide(int side) {
      ISidedInventory inv = this.getBase();
      return inv != null ? inv.getAccessibleSlotsFromSide(side) : new int[0];
   }

   public boolean canInsertItem(int slot, ItemStack stack, int side) {
      ISidedInventory inv = this.getBase();
      return inv != null ? inv.canInsertItem(slot, stack, side) : false;
   }

   public boolean canExtractItem(int slot, ItemStack stack, int side) {
      ISidedInventory inv = this.getBase();
      return inv != null ? inv.canExtractItem(slot, stack, side) : false;
   }

   private ISidedInventory getBase() {
      TileEntity te = this.getTE();
      return te instanceof ISidedInventory ? (ISidedInventory)te : null;
   }
}
