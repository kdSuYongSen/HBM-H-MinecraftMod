package com.hbm.creativetabs;

import com.hbm.items.ModItems;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.Item;

public class ControlTab extends CreativeTabs {
   public ControlTab(int p_i1853_1_, String p_i1853_2_) {
      super(p_i1853_1_, p_i1853_2_);
   }

   public Item getTabIconItem() {
      return ModItems.pellet_rtg != null ? ModItems.pellet_rtg : Items.iron_pickaxe;
   }
}
