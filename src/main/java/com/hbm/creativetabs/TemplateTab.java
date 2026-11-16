package com.hbm.creativetabs;

import com.hbm.items.ModItems;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.Item;

public class TemplateTab extends CreativeTabs {
   public TemplateTab(int p_i1853_1_, String p_i1853_2_) {
      super(p_i1853_1_, p_i1853_2_);
      this.setBackgroundImageName("item_search.png");
   }

   public Item getTabIconItem() {
      return ModItems.blueprints != null ? ModItems.blueprints : Items.iron_pickaxe;
   }

   public boolean hasSearchBar() {
      return true;
   }
}
