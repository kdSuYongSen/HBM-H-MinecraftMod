package com.hbm.creativetabs;

import com.hbm.blocks.ModBlocks;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.Item;

public class NukeTab extends CreativeTabs {
   public NukeTab(int p_i1853_1_, String p_i1853_2_) {
      super(p_i1853_1_, p_i1853_2_);
      this.setBackgroundImageName("nuke.png");
   }

   public Item getTabIconItem() {
      return ModBlocks.nuke_man != null ? Item.getItemFromBlock(ModBlocks.nuke_man) : Items.iron_pickaxe;
   }
}
