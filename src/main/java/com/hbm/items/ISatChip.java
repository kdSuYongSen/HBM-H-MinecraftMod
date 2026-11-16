package com.hbm.items;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public interface ISatChip {
   static int getFreqS(ItemStack stack) {
      return stack != null && stack.getItem() instanceof ISatChip ? ((ISatChip)stack.getItem()).getFreq(stack) : 0;
   }

   static void setFreqS(ItemStack stack, int freq) {
      if (stack != null && stack.getItem() instanceof ISatChip) {
         ((ISatChip)stack.getItem()).setFreq(stack, freq);
      }
   }

   default int getFreq(ItemStack stack) {
      if (stack.stackTagCompound == null) {
         stack.stackTagCompound = new NBTTagCompound();
         return 0;
      } else {
         return stack.stackTagCompound.getInteger("freq");
      }
   }

   default void setFreq(ItemStack stack, int freq) {
      if (stack.stackTagCompound == null) {
         stack.stackTagCompound = new NBTTagCompound();
      }

      stack.stackTagCompound.setInteger("freq", freq);
   }
}
