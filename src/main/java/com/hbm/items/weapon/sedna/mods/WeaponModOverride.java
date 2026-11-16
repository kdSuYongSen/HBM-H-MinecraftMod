package com.hbm.items.weapon.sedna.mods;

import net.minecraft.item.ItemStack;

public class WeaponModOverride extends WeaponModBase {
   protected final float baseDamage;

   public WeaponModOverride(int id, float baseDamage, String... slots) {
      super(id, slots);
      this.baseDamage = baseDamage;
      this.setPriority(1000000);
   }

   @Override
   public <T> T eval(T base, ItemStack gun, String key, Object parent) {
      return key == "F_BASEDAMAGE" ? this.cast(this.baseDamage, base) : base;
   }
}
