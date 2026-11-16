package com.hbm.items.tool;

import com.hbm.inventory.container.ContainerLeadBox;
import com.hbm.inventory.gui.GUILeadBox;
import com.hbm.items.ItemInventory;
import com.hbm.items.block.ItemBlockStorageCrate;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.util.ItemStackUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;

public class ItemLeadBox extends Item implements IGUIProvider {
   public ItemLeadBox() {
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
      return new ContainerLeadBox(player.inventory, new ItemLeadBox.InventoryLeadBox(player, player.getHeldItem()));
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUILeadBox(player.inventory, new ItemLeadBox.InventoryLeadBox(player, player.getHeldItem()));
   }

   public static class InventoryLeadBox extends ItemInventory {
      public InventoryLeadBox(EntityPlayer player, ItemStack box) {
         this.player = player;
         this.target = box;
         this.slots = new ItemStack[this.getSizeInventory()];
         if (!box.hasTagCompound()) {
            box.setTagCompound(new NBTTagCompound());
         }

         ItemStack[] fromNBT = ItemStackUtil.readStacksFromNBT(box, this.slots.length);
         if (fromNBT != null) {
            System.arraycopy(fromNBT, 0, this.slots, 0, this.slots.length);
         }
      }

      public int getSizeInventory() {
         return 20;
      }

      public String getInventoryName() {
         return "container.leadBox";
      }

      public boolean hasCustomInventoryName() {
         return this.target.hasDisplayName();
      }

      @Override
      public int getInventoryStackLimit() {
         return 1;
      }

      @Override
      public boolean isItemValidForSlot(int slot, ItemStack stack) {
         return stack == null || !(stack.getItem() instanceof ItemBlockStorageCrate);
      }
   }
}
