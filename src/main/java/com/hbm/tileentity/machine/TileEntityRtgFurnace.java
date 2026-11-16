package com.hbm.tileentity.machine;

import com.hbm.blocks.machine.MachineRtgFurnace;
import com.hbm.inventory.container.ContainerRtgFurnace;
import com.hbm.inventory.gui.GUIRtgFurnace;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.util.RTGUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

public class TileEntityRtgFurnace extends TileEntity implements ISidedInventory, IGUIProvider {
   private ItemStack[] slots = new ItemStack[5];
   public int dualCookTime;
   public static final int processingSpeed = 1000;
   private static final int[] slots_top = new int[]{0};
   private static final int[] slots_bottom = new int[]{4};
   private static final int[] slots_side = new int[]{1, 2, 3};
   private String customName;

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
      return this.hasCustomInventoryName() ? this.customName : "container.rtgFurnace";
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

   public boolean isUseableByPlayer(EntityPlayer player) {
      return this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord) != this
         ? false
         : player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) <= 64.0;
   }

   public void openInventory() {
   }

   public void closeInventory() {
   }

   public boolean isItemValidForSlot(int i, ItemStack itemStack) {
      return true;
   }

   public boolean isLoaded() {
      return RTGUtil.hasHeat(this.slots, slots_side);
   }

   public ItemStack decrStackSize(int i, int j) {
      if (this.slots[i] != null) {
         if (this.slots[i].stackSize <= j) {
            ItemStack itemStack = this.slots[i];
            this.slots[i] = null;
            return itemStack;
         } else {
            ItemStack itemStack1 = this.slots[i].splitStack(j);
            if (this.slots[i].stackSize == 0) {
               this.slots[i] = null;
            }

            return itemStack1;
         }
      } else {
         return null;
      }
   }

   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      NBTTagList list = nbt.getTagList("items", 10);
      this.dualCookTime = nbt.getShort("CookTime");
      this.slots = new ItemStack[this.getSizeInventory()];

      for (int i = 0; i < list.tagCount(); i++) {
         NBTTagCompound nbt1 = list.getCompoundTagAt(i);
         byte b0 = nbt1.getByte("slot");
         if (b0 >= 0 && b0 < this.slots.length) {
            this.slots[b0] = ItemStack.loadItemStackFromNBT(nbt1);
         }
      }

      this.customName = nbt.getString("name");
   }

   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setShort("cookTime", (short)this.dualCookTime);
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

   public int[] getAccessibleSlotsFromSide(int p_94128_1_) {
      return p_94128_1_ == 0 ? slots_bottom : (p_94128_1_ == 1 ? slots_top : slots_side);
   }

   public boolean canInsertItem(int i, ItemStack itemStack, int j) {
      return this.isItemValidForSlot(i, itemStack);
   }

   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return j != 0 || i != 1 || itemStack.getItem() == Items.bucket;
   }

   public int getDiFurnaceProgressScaled(int i) {
      return this.dualCookTime * i / 1000;
   }

   public boolean canProcess() {
      if (this.slots[0] == null) {
         return false;
      } else {
         ItemStack itemStack = FurnaceRecipes.smelting().getSmeltingResult(this.slots[0]);
         if (itemStack == null) {
            return false;
         } else if (this.slots[4] == null) {
            return true;
         } else if (!this.slots[4].isItemEqual(itemStack)) {
            return false;
         } else {
            return this.slots[4].stackSize < this.getInventoryStackLimit() && this.slots[4].stackSize < this.slots[4].getMaxStackSize()
               ? true
               : this.slots[4].stackSize < itemStack.getMaxStackSize();
         }
      }
   }

   private void processItem() {
      if (this.canProcess()) {
         ItemStack itemStack = FurnaceRecipes.smelting().getSmeltingResult(this.slots[0]);
         if (this.slots[4] == null) {
            this.slots[4] = itemStack.copy();
         } else if (this.slots[4].isItemEqual(itemStack)) {
            this.slots[4].stackSize = this.slots[4].stackSize + itemStack.stackSize;
         }

         for (int i = 0; i < 1; i++) {
            if (this.slots[i].stackSize <= 0) {
               this.slots[i] = new ItemStack(this.slots[i].getItem());
            } else {
               this.slots[i].stackSize--;
            }

            if (this.slots[i].stackSize <= 0) {
               this.slots[i] = null;
            }
         }
      }
   }

   public boolean hasPower() {
      return this.isLoaded();
   }

   public boolean isProcessing() {
      return this.dualCookTime > 0;
   }

   public void updateEntity() {
      this.hasPower();
      boolean flag1 = false;
      if (!this.worldObj.isRemote) {
         if (this.hasPower() && this.canProcess()) {
            this.dualCookTime = this.dualCookTime + RTGUtil.updateRTGs(this.slots, slots_side);
            if (this.dualCookTime >= 1000) {
               this.dualCookTime = 0;
               this.processItem();
               flag1 = true;
            }
         } else {
            this.dualCookTime = 0;
            RTGUtil.updateRTGs(this.slots, slots_side);
         }

         boolean trigger = true;
         if (this.hasPower() && this.canProcess() && this.dualCookTime == 0) {
            trigger = false;
         }

         if (trigger) {
            flag1 = true;
            MachineRtgFurnace.updateBlockState(this.dualCookTime > 0, this.worldObj, this.xCoord, this.yCoord, this.zCoord);
         }
      }

      if (flag1) {
         this.markDirty();
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerRtgFurnace(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIRtgFurnace(player.inventory, this);
   }
}
