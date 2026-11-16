package com.hbm.items.machine;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public class ItemFuelRod extends Item {
   public int lifeTime;

   public ItemFuelRod(int life) {
      this.lifeTime = life;
      this.canRepair = false;
   }

   public static void setLifeTime(ItemStack stack, int time) {
      if (!stack.hasTagCompound()) {
         stack.stackTagCompound = new NBTTagCompound();
      }

      stack.stackTagCompound.setInteger("life", time);
   }

   public static int getLifeTime(ItemStack stack) {
      if (!stack.hasTagCompound()) {
         stack.stackTagCompound = new NBTTagCompound();
         return 0;
      } else {
         return stack.stackTagCompound.getInteger("life");
      }
   }

   public boolean showDurabilityBar(ItemStack stack) {
      return this.getDurabilityForDisplay(stack) > 0.0;
   }

   public double getDurabilityForDisplay(ItemStack stack) {
      return (double)getLifeTime(stack) / ((ItemFuelRod)stack.getItem()).lifeTime;
   }
}
