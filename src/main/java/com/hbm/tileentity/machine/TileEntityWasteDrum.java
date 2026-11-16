package com.hbm.tileentity.machine;

import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.container.ContainerWasteDrum;
import com.hbm.inventory.gui.GUIWasteDrum;
import com.hbm.inventory.recipes.FuelPoolRecipes;
import com.hbm.items.machine.ItemRBMKRod;
import com.hbm.tileentity.IGUIProvider;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityWasteDrum extends TileEntity implements ISidedInventory, IGUIProvider {
   private ItemStack[] slots = new ItemStack[12];
   private static final int[] slots_arr = new int[]{0, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11};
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
      return this.hasCustomInventoryName() ? this.customName : "container.wasteDrum";
   }

   public boolean hasCustomInventoryName() {
      return this.customName != null && this.customName.length() > 0;
   }

   public void setCustomName(String name) {
      this.customName = name;
      this.markDirty();
   }

   public int getInventoryStackLimit() {
      return 1;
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
      return FuelPoolRecipes.recipes.keySet().contains(new RecipesCommon.ComparableStack(itemStack)) || itemStack.getItem() instanceof ItemRBMKRod;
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
      return slots_arr;
   }

   public boolean canInsertItem(int i, ItemStack itemStack, int j) {
      return this.isItemValidForSlot(i, itemStack);
   }

   public boolean canExtractItem(int i, ItemStack itemStack, int j) {
      return !(itemStack.getItem() instanceof ItemRBMKRod)
         ? !FuelPoolRecipes.recipes.containsKey(new RecipesCommon.ComparableStack(this.getStackInSlot(i)))
         : ItemRBMKRod.getCoreHeat(itemStack) < 50.0 && ItemRBMKRod.getHullHeat(itemStack) < 50.0;
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         int water = 0;

         for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            if (this.worldObj.getBlock(this.xCoord + dir.offsetX, this.yCoord + dir.offsetY, this.zCoord + dir.offsetZ) == Blocks.water
               || this.worldObj.getBlock(this.xCoord + dir.offsetX, this.yCoord + dir.offsetY, this.zCoord + dir.offsetZ) == Blocks.flowing_water) {
               water++;
            }
         }

         if (water > 0) {
            int r = 72000 / water;

            for (int i = 0; i < 12; i++) {
               if (this.slots[i] != null) {
                  if (this.slots[i].getItem() instanceof ItemRBMKRod) {
                     ItemRBMKRod rod = (ItemRBMKRod)this.slots[i].getItem();
                     rod.updateHeat(this.worldObj, this.slots[i], 0.025);
                     rod.provideHeat(this.worldObj, this.slots[i], 20.0, 0.025);
                  } else if (this.worldObj.rand.nextInt(r) == 0) {
                     RecipesCommon.ComparableStack comp = new RecipesCommon.ComparableStack(this.getStackInSlot(i));
                     if (FuelPoolRecipes.recipes.containsKey(comp)) {
                        this.slots[i] = FuelPoolRecipes.recipes.get(comp).copy();
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerWasteDrum(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIWasteDrum(player.inventory, this);
   }
}
