package com.hbm.tileentity;

import api.hbm.energymk2.IBatteryItem;
import api.hbm.fluidmk2.IFillableItem;
import com.hbm.inventory.FluidContainerRegistry;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.items.ModItems;
import com.hbm.util.fauxpointtwelve.DirPos;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.common.util.ForgeDirection;

public abstract class TileEntityMachineBase extends TileEntityLoadedBase implements ISidedInventory {
   public ItemStack[] slots;
   private String customName;

   public TileEntityMachineBase(int slotCount) {
      this.slots = new ItemStack[slotCount];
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

   public abstract String getName();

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

   public boolean isUseableByPlayer(EntityPlayer player) {
      if (this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord) != this) {
         return false;
      } else {
         double range = this.getUseRange();
         return player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) <= range * range;
      }
   }

   public double getUseRange() {
      return 12.0;
   }

   public void openInventory() {
   }

   public void closeInventory() {
   }

   public boolean isItemValidForSlot(int slot, ItemStack itemStack) {
      return false;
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

   public boolean canInsertItem(int slot, ItemStack itemStack, int side) {
      return this.isItemValidForSlot(slot, itemStack);
   }

   public boolean canExtractItem(int slot, ItemStack itemStack, int side) {
      return false;
   }

   public int[] getAccessibleSlotsFromSide(int side) {
      return new int[0];
   }

   public abstract void updateEntity();

   @Deprecated
   public void handleButtonPacket(int value, int meta) {
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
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
      if (this.customName != null) {
         nbt.setString("name", this.customName);
      }
   }

   public void triggerNeighborUpdate(DirPos pos) {
      int x = pos.getX();
      int y = pos.getY();
      int z = pos.getZ();
      ForgeDirection dir = pos.getDir();
      Block block1 = this.worldObj.getBlock(x, y, z);
      block1.onNeighborChange(this.worldObj, x, y, z, this.xCoord, this.yCoord, this.zCoord);
      block1.onNeighborBlockChange(this.worldObj, x, y, z, this.getBlockType());
      if (block1.isNormalCube(this.worldObj, x, y, z)) {
         x += dir.offsetX;
         y += dir.offsetY;
         z += dir.offsetZ;
         Block block2 = this.worldObj.getBlock(x, y, z);
         if (block2.getWeakChanges(this.worldObj, x, y, z)) {
            block2.onNeighborChange(this.worldObj, x, y, z, this.xCoord, this.yCoord, this.zCoord);
            block2.onNeighborBlockChange(this.worldObj, x, y, z, this.getBlockType());
         }
      }
   }

   public boolean isBattery(ItemStack stack) {
      if (stack == null) {
         return false;
      } else {
         return stack.getItem() == ModItems.battery_creative ? true : stack.getItem() instanceof IBatteryItem;
      }
   }

   public boolean isFluidContainer(ItemStack stack, FluidTank tank) {
      if (stack == null) {
         return false;
      } else if (stack.getItem() == ModItems.fluid_barrel_infinite) {
         return true;
      } else {
         return FluidContainerRegistry.getFluidContent(stack, tank.getTankType()) > 0
            ? true
            : stack.getItem() instanceof IFillableItem && ((IFillableItem)stack.getItem()).providesFluid(tank.getTankType(), stack);
      }
   }
}
