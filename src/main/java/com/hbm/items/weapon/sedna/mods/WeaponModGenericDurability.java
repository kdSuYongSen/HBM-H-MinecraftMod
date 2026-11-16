package com.hbm.items.weapon.sedna.mods;

import com.hbm.items.weapon.sedna.GunConfig;
import net.minecraft.item.ItemStack;

public class WeaponModGenericDurability extends WeaponModBase {
   public WeaponModGenericDurability(int id) {
      super(id, "GENERIC_DURABILITY");
      this.setPriority(1000);
   }

   @Override
   public <T> T eval(T base, ItemStack gun, String key, Object parent) {
      return parent instanceof GunConfig && key == "F_DURABILITY" && base instanceof Float ? this.cast((Float)base * 2.0F, base) : base;
   }
}
