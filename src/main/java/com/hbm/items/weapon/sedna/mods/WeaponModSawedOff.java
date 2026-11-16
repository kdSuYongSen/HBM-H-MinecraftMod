package com.hbm.items.weapon.sedna.mods;

import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.factory.XFactory12ga;
import net.minecraft.item.ItemStack;

public class WeaponModSawedOff extends WeaponModBase {
   public WeaponModSawedOff(int id) {
      super(id, "BARREL");
   }

   @Override
   public <T> T eval(T base, ItemStack gun, String key, Object parent) {
      if (key == "F_SPREADINNATE") {
         return this.cast(Math.max(0.025F, (Float)base), base);
      } else if (key == "F_SPREADAMMO") {
         return this.cast((Float)base * 1.5F, base);
      } else if (key == "F_BASEDAMAGE") {
         return this.cast((Float)base * 1.35F, base);
      } else {
         if (gun.getItem() == ModItems.gun_maresleg) {
            if (key == "FUN_ANIMNATIONS") {
               return (T)XFactory12ga.LAMBDA_MARESLEG_SHORT_ANIMS;
            }

            if (key == "I_DRAWDURATION") {
               return this.cast(5, base);
            }
         }

         return base;
      }
   }
}
