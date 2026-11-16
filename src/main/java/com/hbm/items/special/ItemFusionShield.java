package com.hbm.items.special;

import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumChatFormatting;

public class ItemFusionShield extends Item {
   public long maxDamage;
   public int maxTemp;

   public ItemFusionShield(long maxDamage, int maxTemp) {
      this.maxDamage = maxDamage;
      this.maxTemp = maxTemp;
   }

   public static long getShieldDamage(ItemStack stack) {
      if (!stack.hasTagCompound()) {
         stack.stackTagCompound = new NBTTagCompound();
         return 0L;
      } else {
         return stack.stackTagCompound.getLong("damage");
      }
   }

   public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean bool) {
      long damage = getShieldDamage(stack);
      int percent = (int)((this.maxDamage - damage) * 100L / this.maxDamage);
      list.add("Durability: " + (this.maxDamage - damage) + "/" + this.maxDamage + " (" + percent + "%)");
      list.add("Melting point: " + EnumChatFormatting.RED + "" + this.maxTemp + "\u00b0C");
   }

   public static void setShieldDamage(ItemStack stack, long damage) {
      if (!stack.hasTagCompound()) {
         stack.stackTagCompound = new NBTTagCompound();
      }

      stack.stackTagCompound.setLong("damage", damage);
   }

   public double getDurabilityForDisplay(ItemStack stack) {
      return (double)getShieldDamage(stack) / this.maxDamage;
   }

   public boolean showDurabilityBar(ItemStack stack) {
      return this.getDurabilityForDisplay(stack) != 0.0;
   }
}
