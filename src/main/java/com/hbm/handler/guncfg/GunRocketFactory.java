package com.hbm.handler.guncfg;

import com.hbm.handler.BulletConfiguration;
import com.hbm.inventory.RecipesCommon;
import com.hbm.items.ModItems;

public class GunRocketFactory {
   public static BulletConfiguration getRocketConfig() {
      BulletConfiguration bullet = BulletConfigFactory.standardRocketConfig();
      bullet.ammo = new RecipesCommon.ComparableStack(ModItems.nothing);
      bullet.dmgMin = 10.0F;
      bullet.dmgMax = 15.0F;
      bullet.explosive = 4.0F;
      bullet.trail = 0;
      return bullet;
   }
}
