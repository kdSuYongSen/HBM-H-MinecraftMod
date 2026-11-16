package com.hbm.items.weapon.sedna.mods;

import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.factory.XFactory44;
import com.hbm.items.weapon.sedna.factory.XFactory556mm;
import com.hbm.items.weapon.sedna.factory.XFactoryTool;
import net.minecraft.item.ItemStack;

public class WeaponModScope extends WeaponModBase {
   public WeaponModScope(int id) {
      super(id, "SCOPE");
   }

   @Override
   public <T> T eval(T base, ItemStack gun, String key, Object parent) {
      if (key == "O_SCOPETEXTURE") {
         if (gun.getItem() == ModItems.gun_heavy_revolver) {
            return (T)XFactory44.scope_lilmac;
         } else {
            return (T)(((ItemGunBaseNT)gun.getItem()).quality == ItemGunBaseNT.WeaponQuality.UTILITY ? XFactoryTool.scope : XFactory556mm.scope);
         }
      } else {
         return key == "B_HIDECROSSHAIR" ? this.cast(true, base) : base;
      }
   }
}
