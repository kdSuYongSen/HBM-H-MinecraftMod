package com.hbm.items.weapon.sedna.mods;

import com.hbm.items.weapon.sedna.Receiver;
import net.minecraft.item.ItemStack;

public class WeaponModTestMulti extends WeaponModBase {
   public WeaponModTestMulti(int id, String... slots) {
      super(id, slots);
      this.setPriority(-1);
   }

   @Override
   public <T> T eval(T base, ItemStack gun, String key, Object parent) {
      return parent instanceof Receiver && key == "I_ROUNDSPERCYCLE" && base instanceof Integer ? this.cast((Integer)base * 3, base) : base;
   }
}
