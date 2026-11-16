package com.hbm.items.weapon.sedna.mods;

import com.hbm.items.ModItems;
import net.minecraft.item.ItemStack;

public class WeaponModSilencer extends WeaponModBase {
   public WeaponModSilencer(int id) {
      super(id, "SILENCER");
   }

   @Override
   public <T> T eval(T base, ItemStack gun, String key, Object parent) {
      if (key == "S_FIRESOUND") {
         return (T)(gun.getItem() == ModItems.gun_amat ? "hbm:weapon.silencerShoot" : "hbm:weapon.fire.silenced");
      } else {
         return base;
      }
   }
}
