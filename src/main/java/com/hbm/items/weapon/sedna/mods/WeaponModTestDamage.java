package com.hbm.items.weapon.sedna.mods;

import com.hbm.items.weapon.sedna.Receiver;
import net.minecraft.item.ItemStack;

public class WeaponModTestDamage extends WeaponModBase {
   public WeaponModTestDamage(int id, String... slots) {
      super(id, slots);
      this.setPriority(-1);
   }

   @Override
   public <T> T eval(T base, ItemStack gun, String key, Object parent) {
      return parent instanceof Receiver && key == "F_BASEDAMAGE" && base instanceof Float ? this.cast((Float)base * 1.5F, base) : base;
   }
}
