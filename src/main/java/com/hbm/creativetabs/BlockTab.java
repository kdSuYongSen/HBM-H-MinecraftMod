package com.hbm.creativetabs;

import com.hbm.blocks.ModBlocks;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.Item;

public class BlockTab extends CreativeTabs {
   public BlockTab(int p_i1853_1_, String p_i1853_2_) {
      super(p_i1853_1_, p_i1853_2_);
   }

   public Item getTabIconItem() {
      return ModBlocks.ore_uranium != null ? Item.getItemFromBlock(ModBlocks.ore_uranium) : Items.iron_pickaxe;
   }
}
