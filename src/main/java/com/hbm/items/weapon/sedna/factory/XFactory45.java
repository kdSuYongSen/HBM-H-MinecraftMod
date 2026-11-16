package com.hbm.items.weapon.sedna.factory;

import com.hbm.items.ItemEnums;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.particle.SpentCasing;

public class XFactory45 {
   public static BulletConfig p45_sp;
   public static BulletConfig p45_fmj;
   public static BulletConfig p45_jhp;
   public static BulletConfig p45_ap;
   public static BulletConfig p45_du;

   public static void init() {
      SpentCasing casing9 = new SpentCasing(SpentCasing.CasingType.STRAIGHT).setColor(15450974).setScale(1.0F, 1.0F, 0.75F);
      p45_sp = new BulletConfig().setItem(GunFactory.EnumAmmo.P45_SP).setCasing(ItemEnums.EnumCasingType.SMALL, 8).setCasing(casing9.clone().register("p45"));
      p45_fmj = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.P45_FMJ)
         .setCasing(ItemEnums.EnumCasingType.SMALL, 8)
         .setDamage(0.8F)
         .setThresholdNegation(2.0F)
         .setArmorPiercing(0.1F)
         .setCasing(casing9.clone().register("p45fmj"));
      p45_jhp = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.P45_JHP)
         .setCasing(ItemEnums.EnumCasingType.SMALL, 8)
         .setDamage(1.5F)
         .setHeadshot(1.5F)
         .setArmorPiercing(-0.25F)
         .setCasing(casing9.clone().register("p45jhp"));
      p45_ap = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.P45_AP)
         .setCasing(ItemEnums.EnumCasingType.SMALL_STEEL, 8)
         .setDoesPenetrate(true)
         .setDamageFalloffByPen(false)
         .setDamage(1.25F)
         .setThresholdNegation(5.0F)
         .setArmorPiercing(0.15F)
         .setCasing(casing9.clone().setColor(4079166).register("p45ap"));
      p45_du = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.P45_DU)
         .setCasing(ItemEnums.EnumCasingType.SMALL_STEEL, 8)
         .setDoesPenetrate(true)
         .setDamageFalloffByPen(false)
         .setDamage(2.5F)
         .setThresholdNegation(15.0F)
         .setArmorPiercing(0.25F)
         .setCasing(casing9.clone().setColor(4079166).register("p45du"));
   }
}
