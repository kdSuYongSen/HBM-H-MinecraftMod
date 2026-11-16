package com.hbm.tileentity.machine;

import com.hbm.inventory.material.Mats;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemMold;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public abstract class TileEntityFoundryCastingBase extends TileEntityFoundryBase implements ISidedInventory {
   public ItemStack[] slots;
   public int cooloff = 100;

   public TileEntityFoundryCastingBase(int slotCount) {
      this.slots = new ItemStack[slotCount];
   }

   @Override
   public void updateEntity() {
      super.updateEntity();
      if (!this.worldObj.isRemote) {
         if (this.amount > this.getCapacity()) {
            this.amount = this.getCapacity();
         }

         if (this.amount == 0) {
            this.type = null;
         }

         ItemMold.Mold mold = this.getInstalledMold();
         if (mold != null && this.amount == this.getCapacity() && this.slots[1] == null) {
            this.cooloff--;
            if (this.cooloff <= 0) {
               this.amount = 0;
               ItemStack out = mold.getOutput(this.type);
               if (out != null) {
                  this.slots[1] = out.copy();
               }

               this.cooloff = 200;
               this.markDirty();
            }
         } else {
            this.cooloff = 200;
         }
      }
   }

   @Override
   protected boolean shouldClientReRender() {
      return false;
   }

   public ItemMold.Mold getInstalledMold() {
      if (this.slots[0] == null) {
         return null;
      } else {
         if (this.slots[0].getItem() == ModItems.mold) {
            ItemMold.Mold mold = ((ItemMold)this.slots[0].getItem()).getMold(this.slots[0]);
            if (mold.size == this.getMoldSize()) {
               return mold;
            }
         }

         return null;
      }
   }

   @Override
   public int getCapacity() {
      ItemMold.Mold mold = this.getInstalledMold();
      return mold == null ? 0 : mold.getCost();
   }

   @Override
   public boolean standardCheck(World world, int x, int y, int z, ForgeDirection side, Mats.MaterialStack stack) {
      if (!super.standardCheck(world, x, y, z, side, stack)) {
         return false;
      } else if (this.slots[1] != null) {
         return false;
      } else {
         ItemMold.Mold mold = this.getInstalledMold();
         return mold == null ? false : mold.getOutput(stack.material) != null;
      }
   }

   public abstract int getMoldSize();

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

      this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
   }

   public ItemStack decrStackSize(int slot, int amount) {
      this.worldObj.markBlockForUpdate(this.xCoord, this.yCoord, this.zCoord);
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

   public int getSizeInventory() {
      return this.slots.length;
   }

   public ItemStack getStackInSlot(int i) {
      return this.slots[i];
   }

   public String getInventoryName() {
      return "ntmFoundry";
   }

   public int getInventoryStackLimit() {
      return 64;
   }

   public boolean hasCustomInventoryName() {
      return false;
   }

   public boolean isUseableByPlayer(EntityPlayer player) {
      return false;
   }

   public boolean isItemValidForSlot(int i, ItemStack stack) {
      return false;
   }

   public void openInventory() {
   }

   public void closeInventory() {
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      NBTTagList list = nbt.getTagList("items", 10);
      this.slots = new ItemStack[this.getSizeInventory()];

      for (int i = 0; i < list.tagCount(); i++) {
         NBTTagCompound nbt1 = list.getCompoundTagAt(i);
         byte b0 = nbt1.getByte("slot");
         if (b0 >= 0 && b0 < this.slots.length) {
            this.slots[b0] = ItemStack.loadItemStackFromNBT(nbt1);
         }
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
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
   }

   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[]{1};
   }

   public boolean canInsertItem(int slot, ItemStack stack, int side) {
      return false;
   }

   public boolean canExtractItem(int slot, ItemStack stack, int side) {
      return slot == 1;
   }
}
