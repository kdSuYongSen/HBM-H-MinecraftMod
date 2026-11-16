package com.hbm.items;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class ItemRemap extends Item {
   Item remapItem;
   int remapMeta;

   public ItemRemap(Item item, int meta) {
      this.remapItem = item;
      this.remapMeta = meta;
   }

   @SideOnly(Side.CLIENT)
   public IIcon getIconFromDamage(int meta) {
      return this.remapItem.getIconFromDamage(this.remapMeta);
   }

   public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean held) {
      if (entity instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)entity;
         player.inventory.setInventorySlotContents(slot, new ItemStack(this.remapItem, stack.stackSize, this.remapMeta));
      }
   }

   @SideOnly(Side.CLIENT)
   public int getColorFromItemStack(ItemStack stack, int pass) {
      return 16744576;
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean ext) {
      list.add(EnumChatFormatting.RED + "Compatibility item, hold in inventory to convert!");
   }
}
