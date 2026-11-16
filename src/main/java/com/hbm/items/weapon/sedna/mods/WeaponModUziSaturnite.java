package com.hbm.items.weapon.sedna.mods;

import net.minecraft.item.ItemStack;

public class WeaponModUziSaturnite extends WeaponModBase {
   public WeaponModUziSaturnite(int id) {
      super(id, "FURNITURE");
      this.setPriority(500);
   }

   @Override
   public <T> T eval(T base, ItemStack gun, String key, Object parent) {
      if (key == "F_DURABILITY") {
         return this.cast((Float)base * 5.0F, base);
      } else {
         return key == "F_BASEDAMAGE" ? this.cast((Float)base + 3.0F, base) : base;
      }
   }
}
