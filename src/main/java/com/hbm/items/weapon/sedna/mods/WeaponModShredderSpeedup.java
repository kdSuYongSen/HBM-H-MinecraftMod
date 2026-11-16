package com.hbm.items.weapon.sedna.mods;

import net.minecraft.item.ItemStack;

public class WeaponModShredderSpeedup extends WeaponModBase {
   public WeaponModShredderSpeedup(int id) {
      super(id, "SPEED");
   }

   @Override
   public <T> T eval(T base, ItemStack gun, String key, Object parent) {
      if (key == "I_DELAYAFTERFIRE") {
         return this.cast((Integer)base / 2, base);
      } else {
         return key == "I_DELAYAFTERDRYFIRE" ? this.cast((Integer)base / 2, base) : base;
      }
   }
}
