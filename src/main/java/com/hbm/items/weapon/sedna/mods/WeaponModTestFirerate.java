package com.hbm.items.weapon.sedna.mods;

import com.hbm.items.weapon.sedna.Receiver;
import net.minecraft.item.ItemStack;

public class WeaponModTestFirerate extends WeaponModBase {
   public WeaponModTestFirerate(int id, String... slots) {
      super(id, slots);
      this.setPriority(-1);
   }

   @Override
   public <T> T eval(T base, ItemStack gun, String key, Object parent) {
      return parent instanceof Receiver && key == "I_DELAYAFTERFIRE" && base instanceof Integer ? this.cast(Math.max((Integer)base / 2, 1), base) : base;
   }
}
