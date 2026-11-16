package com.hbm.items.weapon.sedna.mods;

import com.hbm.items.weapon.sedna.Crosshair;
import net.minecraft.item.ItemStack;

public class WeaponModLasShotgun extends WeaponModBase {
   public WeaponModLasShotgun(int id) {
      super(id, "BARREL");
      this.setPriority(1000);
   }

   @Override
   public <T> T eval(T base, ItemStack gun, String key, Object parent) {
      if (key == "F_BASEDAMAGE") {
         return this.cast((Float)base * 0.35F, base);
      } else if (key == "F_SPLITPROJECTILES") {
         return this.cast((Float)base * 3.0F, base);
      } else if (key == "F_SPREADINNATE") {
         return this.cast((Float)base + 3.0F, base);
      } else if (key == "F_SPREADHIPFIRE") {
         return this.cast(0.0F, base);
      } else {
         return key == "O_CROSSHAIR" ? this.cast(Crosshair.L_CIRCLE, base) : base;
      }
   }
}
