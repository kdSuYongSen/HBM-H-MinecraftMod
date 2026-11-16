package com.hbm.items.tool;

import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemHoe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item.ToolMaterial;

public class HoeSchrabidium extends ItemHoe {
   public HoeSchrabidium(ToolMaterial p_i45343_1_) {
      super(p_i45343_1_);
   }

   public EnumRarity getRarity(ItemStack p_77613_1_) {
      return EnumRarity.rare;
   }
}
