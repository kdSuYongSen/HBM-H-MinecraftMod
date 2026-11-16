package com.hbm.hazard.modifier;

import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public abstract class HazardModifier {
   public abstract float modify(ItemStack var1, EntityLivingBase var2, float var3);

   public static float evalAllModifiers(ItemStack stack, EntityLivingBase entity, float level, List<HazardModifier> mods) {
      for (HazardModifier mod : mods) {
         level = mod.modify(stack, entity, level);
      }

      return level;
   }
}
