package com.hbm.items.weapon.sedna.mods;

import net.minecraft.item.ItemStack;

public class WeaponModMinigunSpeedup extends WeaponModBase {
   public WeaponModMinigunSpeedup(int id) {
      super(id, "SPEED");
   }

   @Override
   public <T> T eval(T base, ItemStack gun, String key, Object parent) {
      if (key == "I_ROUNDSPERCYCLE") {
         return this.cast((Integer)base * 3, base);
      } else {
         return key == "F_SPREADINNATE" ? this.cast((Float)base * 1.5F, base) : base;
      }
   }
}
