package com.hbm.tileentity.machine.rbmk;

import com.hbm.tileentity.IGUIProvider;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

public abstract class TileEntityRBMKSlottedBase extends TileEntityRBMKActiveBase implements ISidedInventory, IGUIProvider {
   public ItemStack[] slots;
   private String customName;

   public TileEntityRBMKSlottedBase(int scount) {
      this.slots = new ItemStack[scount];
   }

   public int getSizeInventory() {
      return this.slots.length;
   }

   public ItemStack getStackInSlot(int i) {
      return this.slots[i];
   }

   public ItemStack getStackInSlotOnClosing(int i) {
      if (this.slots[i] != null) {
         ItemStack itemStack = this.slots[i];
         this.slots[i] = null;
         return itemStack;
      } else {
         return null;
      }
   }

   public void setInventorySlotContents(int i, ItemStack itemStack) {
      this.slots[i] = itemStack;
      if (itemStack != null && itemStack.stackSize > this.getInventoryStackLimit()) {
         itemStack.stackSize = this.getInventoryStackLimit();
      }
   }

   public String getInventoryName() {
      return this.hasCustomInventoryName() ? this.customName : this.getName();
   }

   public boolean hasCustomInventoryName() {
      return this.customName != null && this.customName.length() > 0;
   }

   public void setCustomName(String name) {
      this.customName = name;
      this.markDirty();
   }

   public int getInventoryStackLimit() {
      return 64;
   }

   public void openInventory() {
   }

   public void closeInventory() {
   }

   public boolean isItemValidForSlot(int i, ItemStack itemStack) {
      return false;
   }

   @Override
   public boolean isUseableByPlayer(EntityPlayer player) {
      return this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord) != this
         ? false
         : player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) <= 128.0;
   }

   public ItemStack decrStackSize(int slot, int amount) {
      if (this.slots[slot] != null) {
         if (this.slots[slot].stackSize <= amount) {
            ItemStack itemStack = this.slots[slot];
            this.slots[slot] = null;
            return itemStack;
         } else {
            ItemStack itemStack1 = this.slots[slot].splitStack(amount);
            if (this.slots[slot].stackSize == 0) {
               this.slots[slot] = null;
            }

            return itemStack1;
         }
      } else {
         return null;
      }
   }

   public boolean canInsertItem(int i, ItemStack itemStack, int j) {
      return this.isItemValidForSlot(i, itemStack);
   }

   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return false;
   }

   public int[] getAccessibleSlotsFromSide(int p_94128_1_) {
      return new int[0];
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      if (!diag) {
         NBTTagList list = nbt.getTagList("items", 10);

         for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound nbt1 = list.getCompoundTagAt(i);
            byte b0 = nbt1.getByte("slot");
            if (b0 >= 0 && b0 < this.slots.length) {
               this.slots[b0] = ItemStack.loadItemStackFromNBT(nbt1);
            }
         }

         this.customName = nbt.getString("name");
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      if (!diag) {
         NBTTagList list = new NBTTagList();

         for (int i = 0; i < this.slots.length; i++) {
            if (this.slots[i] != null) {
               NBTTagCompound nbt1 = new NBTTagCompound();
               nbt1.setByte("slot", (byte)i);
               this.slots[i].writeToNBT(nbt1);
               list.appendTag(nbt1);
            }
         }

         nbt.setTag("items", list);
         if (this.customName != null) {
            nbt.setString("name", this.customName);
         }
      }
   }
}
