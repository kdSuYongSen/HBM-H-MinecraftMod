package com.hbm.items.tool;

import com.hbm.inventory.container.ContainerAmmoBag;
import com.hbm.inventory.gui.GUIAmmoBag;
import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.util.ItemStackUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class ItemAmmoBag extends Item implements IGUIProvider {
   public ItemAmmoBag() {
      this.setMaxStackSize(1);
   }

   public int getMaxItemUseDuration(ItemStack stack) {
      return 1;
   }

   public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
      if (!world.isRemote) {
         player.openGui(MainRegistry.instance, 0, world, 0, 0, 0);
      }

      return stack;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerAmmoBag(player.inventory, new ItemAmmoBag.InventoryAmmoBag(player.getHeldItem()));
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIAmmoBag(player.inventory, new ItemAmmoBag.InventoryAmmoBag(player.getHeldItem()));
   }

   public boolean showDurabilityBar(ItemStack stack) {
      return this == ModItems.ammo_bag_infinite ? false : !stack.hasTagCompound() || this.getDurabilityForDisplay(stack) != 0.0;
   }

   public double getDurabilityForDisplay(ItemStack stack) {
      if (!stack.hasTagCompound()) {
         return 1.0;
      } else {
         ItemAmmoBag.InventoryAmmoBag inv = new ItemAmmoBag.InventoryAmmoBag(stack);
         int capacity = 0;
         int bullets = 0;

         for (int i = 0; i < inv.getSizeInventory(); i++) {
            ItemStack slot = inv.getStackInSlot(i);
            if (slot == null) {
               capacity += 64;
            } else {
               capacity += slot.getMaxStackSize();
               bullets += slot.stackSize;
            }
         }

         return 1.0 - (double)bullets / capacity;
      }
   }

   public static class InventoryAmmoBag implements IInventory {
      public final ItemStack box;
      public ItemStack[] slots;

      public InventoryAmmoBag(ItemStack bag) {
         this.box = bag;
         this.slots = new ItemStack[this.getSizeInventory()];
         if (!bag.hasTagCompound()) {
            bag.setTagCompound(new NBTTagCompound());
         }

         ItemStack[] fromNBT = ItemStackUtil.readStacksFromNBT(bag, this.slots.length);
         if (fromNBT != null) {
            for (int i = 0; i < this.slots.length; i++) {
               this.slots[i] = fromNBT[i];
            }
         }
      }

      public int getSizeInventory() {
         return 8;
      }

      public ItemStack getStackInSlot(int slot) {
         return this.slots[slot];
      }

      public ItemStack decrStackSize(int slot, int amount) {
         ItemStack stack = this.getStackInSlot(slot);
         if (stack != null) {
            if (stack.stackSize > amount) {
               stack = stack.splitStack(amount);
               this.markDirty();
            } else {
               this.setInventorySlotContents(slot, null);
            }
         }

         return stack;
      }

      public ItemStack getStackInSlotOnClosing(int slot) {
         ItemStack stack = this.getStackInSlot(slot);
         this.setInventorySlotContents(slot, null);
         return stack;
      }

      public void setInventorySlotContents(int slot, ItemStack stack) {
         if (stack != null) {
            stack.stackSize = Math.min(stack.stackSize, this.getInventoryStackLimit());
         }

         this.slots[slot] = stack;
         this.markDirty();
      }

      public String getInventoryName() {
         return "container.ammoBag";
      }

      public boolean hasCustomInventoryName() {
         return this.box.hasDisplayName();
      }

      public int getInventoryStackLimit() {
         return 64;
      }

      public void markDirty() {
         for (int i = 0; i < this.getSizeInventory(); i++) {
            if (this.getStackInSlot(i) != null && this.getStackInSlot(i).stackSize == 0) {
               this.slots[i] = null;
            }
         }

         ItemStackUtil.addStacksToNBT(this.box, this.slots);
      }

      public boolean isUseableByPlayer(EntityPlayer player) {
         return true;
      }

      public void openInventory() {
      }

      public void closeInventory() {
      }

      public boolean isItemValidForSlot(int slot, ItemStack stack) {
         return !stack.hasTagCompound() && (stack.getItem() == ModItems.ammo_standard || stack.getItem() == ModItems.ammo_secret);
      }
   }
}
