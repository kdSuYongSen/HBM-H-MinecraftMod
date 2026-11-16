package com.hbm.items.weapon.sedna.mods;

import net.minecraft.item.ItemStack;

public class WeaponModChoke extends WeaponModBase {
   public WeaponModChoke(int id) {
      super(id, "BARREL");
   }

   @Override
   public <T> T eval(T base, ItemStack gun, String key, Object parent) {
      return key == "F_SPREADAMMO" ? this.cast((Float)base * 0.5F, base) : base;
   }
}
