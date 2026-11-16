package com.hbm.creativetabs;

import com.hbm.items.ModItems;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.Item;

public class WeaponTab extends CreativeTabs {
   public WeaponTab(int index, String name) {
      super(index, name);
   }

   public Item getTabIconItem() {
      return ModItems.gun_greasegun != null ? ModItems.gun_greasegun : Items.iron_pickaxe;
   }
}
