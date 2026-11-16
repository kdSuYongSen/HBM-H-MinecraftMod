package com.hbm.items.tool;

import com.hbm.inventory.container.ContainerCasingBag;
import com.hbm.inventory.gui.GUICasingBag;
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

public class ItemCasingBag extends Item implements IGUIProvider {
   public ItemCasingBag() {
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
      return new ContainerCasingBag(player.inventory, new ItemCasingBag.InventoryCasingBag(player.getHeldItem()));
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUICasingBag(player.inventory, new ItemCasingBag.InventoryCasingBag(player.getHeldItem()));
   }

   public static boolean pushCasing(ItemStack bag, ItemStack casing, float amount) {
      if (!bag.hasTagCompound()) {
         bag.stackTagCompound = new NBTTagCompound();
      }

      String name = casing.getUnlocalizedName() + "@" + casing.getItemDamage();
      boolean ret = false;
      if (bag.stackTagCompound.getFloat(name) < 1.0F) {
         ret = true;
         bag.stackTagCompound.setFloat(name, bag.stackTagCompound.getFloat(name) + amount);
      }

      if (bag.stackTagCompound.getFloat(name) >= 1.0F) {
         ItemCasingBag.InventoryCasingBag inv = new ItemCasingBag.InventoryCasingBag(bag);

         for (ItemStack toAdd = casing.copy(); bag.stackTagCompound.getFloat(name) >= 1.0F; ret = true) {
            boolean didSomething = false;

            for (int i = 0; i < inv.getSizeInventory() && toAdd.stackSize > 0; i++) {
               ItemStack slot = inv.getStackInSlot(i);
               if (slot != null && slot.getItem() == toAdd.getItem() && slot.getItemDamage() == toAdd.getItemDamage()) {
                  int am = Math.min(toAdd.stackSize, slot.getMaxStackSize() - slot.stackSize);
                  toAdd.stackSize -= am;
                  slot.stackSize += am;
                  if (am > 0) {
                     didSomething = true;
                  }
               }
            }

            for (int ix = 0; ix < inv.getSizeInventory() && toAdd.stackSize > 0; ix++) {
               ItemStack slot = inv.getStackInSlot(ix);
               if (slot == null) {
                  inv.setInventorySlotContents(ix, toAdd);
                  didSomething = true;
                  break;
               }
            }

            if (!didSomething) {
               break;
            }

            bag.stackTagCompound.setFloat(name, bag.stackTagCompound.getFloat(name) - 1.0F);
         }

         inv.markDirty();
      }

      return ret;
   }

   public static class InventoryCasingBag implements IInventory {
      public final ItemStack box;
      public ItemStack[] slots;

      public InventoryCasingBag(ItemStack box) {
         this.box = box;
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

      public int getSizeInventory() {
         return 15;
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
         return "container.casingBag";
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
         return false;
      }
   }
}
