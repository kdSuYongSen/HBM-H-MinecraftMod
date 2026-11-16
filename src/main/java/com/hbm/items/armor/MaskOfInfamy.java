package com.hbm.items.armor;

import net.minecraft.entity.Entity;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemArmor.ArmorMaterial;

public class MaskOfInfamy extends ItemArmor {
   public MaskOfInfamy(ArmorMaterial mat, int slot) {
      super(mat, 0, slot);
   }

   public String getArmorTexture(ItemStack stack, Entity entity, int slot, String layer) {
      return "hbm:textures/armor/MaskOfInfamy.png";
   }
}
