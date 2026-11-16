package com.hbm.items.weapon.sedna.mods;

import com.hbm.items.weapon.sedna.mags.MagazineFullReload;
import net.minecraft.item.ItemStack;

public class WeaponModLasCapacitor extends WeaponModBase {
   public WeaponModLasCapacitor(int id) {
      super(id, "UNDERBARREL");
      this.setPriority(1000);
   }

   @Override
   public <T> T eval(T base, ItemStack gun, String key, Object parent) {
      if (key == "F_BASEDAMAGE") {
         return this.cast((Float)base * 1.05F, base);
      } else if (key == "O_MAGAZINE") {
         MagazineFullReload original = (MagazineFullReload)base;
         WeaponModStackMag.DUMMY_FULL.acceptedBullets = original.acceptedBullets;
         WeaponModStackMag.DUMMY_FULL.capacity = original.capacity * 3 / 2;
         WeaponModStackMag.DUMMY_FULL.index = original.index;
         return (T)WeaponModStackMag.DUMMY_FULL;
      } else {
         return base;
      }
   }
}
