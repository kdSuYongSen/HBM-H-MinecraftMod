package com.hbm.items.weapon.sedna.mods;

import com.hbm.items.weapon.sedna.Receiver;
import net.minecraft.item.ItemStack;

public class WeaponModGenericDamage extends WeaponModBase {
   public WeaponModGenericDamage(int id) {
      super(id, "GENERIC_DAMAGE");
      this.setPriority(1000);
   }

   @Override
   public <T> T eval(T base, ItemStack gun, String key, Object parent) {
      return parent instanceof Receiver && key == "F_BASEDAMAGE" && base instanceof Float ? this.cast((Float)base * 1.15F, base) : base;
   }
}
