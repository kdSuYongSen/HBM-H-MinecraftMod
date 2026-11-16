package com.hbm.blocks;

import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

public interface IBlockMulti {
   int getSubCount();

   default String getUnlocalizedName(ItemStack stack) {
      return ((Block)this).getUnlocalizedName();
   }

   default String getOverrideDisplayName(ItemStack stack) {
      return null;
   }

   default int rectify(int meta) {
      return Math.abs(meta % this.getSubCount());
   }
}
