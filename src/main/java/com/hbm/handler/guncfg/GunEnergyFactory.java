package com.hbm.handler.guncfg;

import com.hbm.handler.BulletConfiguration;
import com.hbm.inventory.RecipesCommon;
import com.hbm.items.ModItems;

@Deprecated
public class GunEnergyFactory {
   public static BulletConfiguration getTurbineConfig() {
      BulletConfiguration bullet = new BulletConfiguration();
      bullet.ammo = new RecipesCommon.ComparableStack(ModItems.nothing);
      bullet.dmgMin = 100.0F;
      bullet.dmgMax = 150.0F;
      bullet.velocity = 1.0F;
      bullet.gravity = 0.0;
      bullet.maxAge = 200;
      bullet.style = 15;
      bullet.destroysBlocks = true;
      bullet.doesRicochet = false;
      return bullet;
   }
}
