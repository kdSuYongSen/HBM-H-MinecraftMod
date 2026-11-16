package com.hbm.items.weapon.sedna.mods;

import net.minecraft.item.ItemStack;

public class WeaponModLasAuto extends WeaponModBase {
   public WeaponModLasAuto(int id) {
      super(id, "RECEIVER");
      this.setPriority(1000000);
   }

   @Override
   public <T> T eval(T base, ItemStack gun, String key, Object parent) {
      if (key == "F_BASEDAMAGE") {
         return this.cast((Float)base * 0.66F, base);
      } else if (key == "B_REFIREONHOLD") {
         return this.cast(true, base);
      } else if (key == "I_DELAYAFTERFIRE") {
         return this.cast(5, base);
      } else {
         return key == "O_SCOPETEXTURE" ? this.cast(null, base) : base;
      }
   }
}
