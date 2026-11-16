package com.hbm.items.tool;

import com.hbm.inventory.container.ContainerPlasticBag;
import com.hbm.inventory.gui.GUIPlasticBag;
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

public class ItemPlasticBag extends Item implements IGUIProvider {
   public ItemPlasticBag() {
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
      return new ContainerPlasticBag(player.inventory, new ItemPlasticBag.InventoryPlasticBag(player, player.getHeldItem()));
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIPlasticBag(player.inventory, new ItemPlasticBag.InventoryPlasticBag(player, player.getHeldItem()));
   }

   public static class InventoryPlasticBag implements IInventory {
      public final EntityPlayer player;
      public final ItemStack bag;
      public ItemStack[] slots;

      public InventoryPlasticBag(EntityPlayer player, ItemStack box) {
         this.player = player;
         this.bag = box;
         this.slots = new ItemStack[this.getSizeInventory()];
         if (!box.hasTagCompound()) {
            box.setTagCompound(new NBTTagCompound());
         }

         ItemStack[] fromNBT = ItemStackUtil.readStacksFromNBT(box, this.slots.length);
         if (fromNBT != null) {
            for (int i = 0; i < this.slots.length; i++) {
               this.slots[i] = fromNBT[i];
            }
         }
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

      public void markDirty() {
         for (int i = 0; i < this.getSizeInventory(); i++) {
            if (this.getStackInSlot(i) != null && this.getStackInSlot(i).stackSize == 0) {
               this.slots[i] = null;
            }
         }

         ItemStackUtil.addStacksToNBT(this.bag, this.slots);
      }

      public int getSizeInventory() {
         return 1;
      }

      public ItemStack getStackInSlot(int slot) {
         return this.slots[slot];
      }

      public String getInventoryName() {
         return "container.plasticBag";
      }

      public boolean hasCustomInventoryName() {
         return this.bag.hasDisplayName();
      }

      public int getInventoryStackLimit() {
         return 1;
      }

      public boolean isUseableByPlayer(EntityPlayer player) {
         return true;
      }

      public void openInventory() {
      }

      public void closeInventory() {
      }

      public boolean isItemValidForSlot(int slot, ItemStack stack) {
         return true;
      }
   }
}
