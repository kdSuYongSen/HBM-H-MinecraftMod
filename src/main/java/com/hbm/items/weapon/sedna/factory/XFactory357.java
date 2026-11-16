package com.hbm.items.weapon.sedna.factory;

import com.hbm.config.RunningConfig;
import com.hbm.config.ServerConfig;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.Crosshair;
import com.hbm.items.weapon.sedna.GunConfig;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.Receiver;
import com.hbm.items.weapon.sedna.mags.MagazineFullReload;
import com.hbm.render.anim.AnimationEnums;
import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationKeyframe;
import com.hbm.render.anim.BusAnimationSequence;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import net.minecraft.item.ItemStack;

public class XFactory357 {
   public static RunningConfig.ConfigWrapper<Float> GUN_LIGHT_REVOLVER_DAMAGE = new RunningConfig.ConfigWrapper<>(7.5F);
   public static RunningConfig.ConfigWrapper<Float> GUN_ATLAS_DAMAGE = new RunningConfig.ConfigWrapper<>(12.5F);
   public static RunningConfig.ConfigWrapper<Float> GUN_DANI_CELESTIAL_DAMAGE = new RunningConfig.ConfigWrapper<>(15.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_DANI_LUNAR_DAMAGE = new RunningConfig.ConfigWrapper<>(15.0F);
   public static BulletConfig m357_bp;
   public static BulletConfig m357_sp;
   public static BulletConfig m357_fmj;
   public static BulletConfig m357_jhp;
   public static BulletConfig m357_ap;
   public static BulletConfig m357_express;
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_RECOIL_ATLAS = (stack, ctx) -> ItemGunBaseNT.setupRecoil(
      10.0F, (float)(ctx.getPlayer().getRNG().nextGaussian() * 1.5)
   );
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_RECOIL_DANI = (stack, ctx) -> ItemGunBaseNT.setupRecoil(
      5.0F, (float)(ctx.getPlayer().getRNG().nextGaussian() * 0.75)
   );
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_ATLAS_ANIMS = (stack, type) -> {
      switch (type) {
         case EQUIP:
            return new BusAnimation()
               .addBus("EQUIP", new BusAnimationSequence().addPos(-90.0, 0.0, 0.0, 0).addPos(0.0, 0.0, 0.0, 350, BusAnimationKeyframe.IType.SIN_DOWN));
         case CYCLE:
            return new BusAnimation()
               .addBus("RECOIL", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 50).addPos(0.0, 0.0, -3.0, 50).addPos(0.0, 0.0, 0.0, 250))
               .addBus("HAMMER", new BusAnimationSequence().addPos(0.0, 0.0, 1.0, 50).addPos(0.0, 0.0, 1.0, 300).addPos(0.0, 0.0, 0.0, 200))
               .addBus("DRUM", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 250).addPos(0.0, 0.0, 1.0, 200));
         case CYCLE_DRY:
            return new BusAnimation()
               .addBus("HAMMER", new BusAnimationSequence().addPos(0.0, 0.0, 1.0, 50).addPos(0.0, 0.0, 1.0, 200).addPos(0.0, 0.0, 0.0, 200))
               .addBus("DRUM", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 250).addPos(0.0, 0.0, 1.0, 200));
         case RELOAD:
            return new BusAnimation()
               .addBus("LATCH", new BusAnimationSequence().addPos(0.0, 0.0, 90.0, 300).addPos(0.0, 0.0, 90.0, 2000).addPos(0.0, 0.0, 0.0, 150))
               .addBus(
                  "FRONT",
                  new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 200).addPos(0.0, 0.0, 45.0, 150).addPos(0.0, 0.0, 45.0, 2000).addPos(0.0, 0.0, 0.0, 75)
               )
               .addBus(
                  "RELOAD_ROT",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 300)
                     .addPos(60.0, 0.0, 0.0, 500)
                     .addPos(60.0, 0.0, 0.0, 500)
                     .addPos(0.0, -90.0, -90.0, 0)
                     .addPos(0.0, -90.0, -90.0, 600)
                     .addPos(0.0, 0.0, 0.0, 300)
                     .addPos(0.0, 0.0, 0.0, 100)
                     .addPos(-45.0, 0.0, 0.0, 50)
                     .addPos(-45.0, 0.0, 0.0, 100)
                     .addPos(0.0, 0.0, 0.0, 300)
               )
               .addBus("RELOAD_MOVE", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 300).addPos(0.0, -15.0, 0.0, 1000).addPos(0.0, 0.0, 0.0, 450))
               .addBus("DRUM_PUSH", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 1600).addPos(0.0, 0.0, -5.0, 0).addPos(0.0, 0.0, 0.0, 300));
         case INSPECT:
            return new BusAnimation()
               .addBus("LATCH", new BusAnimationSequence().addPos(0.0, 0.0, 90.0, 300).addPos(0.0, 0.0, 90.0, 1000).addPos(0.0, 0.0, 0.0, 150))
               .addBus(
                  "FRONT",
                  new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 200).addPos(0.0, 0.0, 45.0, 150).addPos(0.0, 0.0, 45.0, 1000).addPos(0.0, 0.0, 0.0, 75)
               )
               .addBus(
                  "RELOAD_ROT",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 300)
                     .addPos(45.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(45.0, 0.0, 0.0, 500)
                     .addPos(-45.0, 0.0, 0.0, 50)
                     .addPos(-45.0, 0.0, 0.0, 100)
                     .addPos(0.0, 0.0, 0.0, 300)
               )
               .addBus(
                  "RELOAD_MOVE",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 300)
                     .addPos(0.0, -2.5, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, -2.5, 0.0, 500)
                     .addPos(0.0, 0.0, 0.0, 350)
               );
         case JAMMED:
            return new BusAnimation()
               .addBus(
                  "LATCH",
                  new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 500).addPos(0.0, 0.0, 90.0, 300).addPos(0.0, 0.0, 90.0, 1000).addPos(0.0, 0.0, 0.0, 150)
               )
               .addBus(
                  "FRONT",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 500)
                     .addPos(0.0, 0.0, 0.0, 200)
                     .addPos(0.0, 0.0, 45.0, 150)
                     .addPos(0.0, 0.0, 45.0, 1000)
                     .addPos(0.0, 0.0, 0.0, 75)
               )
               .addBus(
                  "RELOAD_ROT",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 500)
                     .addPos(0.0, 0.0, 0.0, 300)
                     .addPos(45.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(45.0, 0.0, 0.0, 500)
                     .addPos(-45.0, 0.0, 0.0, 50)
                     .addPos(-45.0, 0.0, 0.0, 100)
                     .addPos(0.0, 0.0, 0.0, 300)
               )
               .addBus(
                  "RELOAD_MOVE",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 500)
                     .addPos(0.0, 0.0, 0.0, 300)
                     .addPos(0.0, -2.5, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, -2.5, 0.0, 500)
                     .addPos(0.0, 0.0, 0.0, 350)
               );
         default:
            return null;
      }
   };
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_DANI_ANIMS = (stack, type) -> {
      switch (type) {
         case EQUIP:
            return new BusAnimation().addBus("EQUIP", new BusAnimationSequence().addPos(1080.0, 0.0, 0.0, 1000, BusAnimationKeyframe.IType.SIN_DOWN));
         default:
            return LAMBDA_ATLAS_ANIMS.apply(stack, type);
      }
   };

   public static void initConfig() {
      ServerConfig.configMap.put("GUN_LIGHT_REVOLVER_DAMAGE", GUN_LIGHT_REVOLVER_DAMAGE);
      ServerConfig.configMap.put("GUN_ATLAS_DAMAGE", GUN_ATLAS_DAMAGE);
      ServerConfig.configMap.put("GUN_DANI_CELESTIAL_DAMAGE", GUN_DANI_CELESTIAL_DAMAGE);
      ServerConfig.configMap.put("GUN_DANI_LUNAR_DAMAGE", GUN_DANI_LUNAR_DAMAGE);
   }

   public static void init() {
      m357_bp = new BulletConfig().setItem(GunFactory.EnumAmmo.M357_BP).setCasing(ItemEnums.EnumCasingType.SMALL, 16).setDamage(0.75F).setBlackPowder(true);
      m357_sp = new BulletConfig().setItem(GunFactory.EnumAmmo.M357_SP).setCasing(ItemEnums.EnumCasingType.SMALL, 8);
      m357_fmj = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.M357_FMJ)
         .setCasing(ItemEnums.EnumCasingType.SMALL, 8)
         .setDamage(0.8F)
         .setThresholdNegation(2.0F)
         .setArmorPiercing(0.1F);
      m357_jhp = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.M357_JHP)
         .setCasing(ItemEnums.EnumCasingType.SMALL, 8)
         .setDamage(1.5F)
         .setHeadshot(1.5F)
         .setArmorPiercing(-0.25F);
      m357_ap = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.M357_AP)
         .setCasing(ItemEnums.EnumCasingType.SMALL_STEEL, 8)
         .setDoesPenetrate(true)
         .setDamageFalloffByPen(false)
         .setDamage(1.25F)
         .setThresholdNegation(5.0F)
         .setArmorPiercing(0.15F);
      m357_express = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.M357_EXPRESS)
         .setCasing(ItemEnums.EnumCasingType.SMALL, 8)
         .setDoesPenetrate(true)
         .setDamage(1.5F)
         .setThresholdNegation(2.0F)
         .setArmorPiercing(0.1F)
         .setWear(1.5F);
      ModItems.gun_light_revolver = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.A_SIDE,
            new GunConfig()
               .dura(300.0F)
               .draw(4)
               .inspect(23)
               .crosshair(Crosshair.CIRCLE)
               .smoke(Lego.LAMBDA_STANDARD_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_LIGHT_REVOLVER_DAMAGE)
                     .delay(11)
                     .reload(55)
                     .jam(45)
                     .sound("hbm:weapon.fire.pistol", 1.0F, 1.0F)
                     .mag(new MagazineFullReload(0, 6).addConfigs(new BulletConfig[]{m357_bp, m357_sp, m357_fmj, m357_jhp, m357_ap, m357_express}))
                     .offset(0.75, -0.0625, -0.3125)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_ATLAS)
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_ATLAS_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_ATLAS)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.M357_SP, 12)
         .setUnlocalizedName("gun_light_revolver");
      ModItems.gun_light_revolver_atlas = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.B_SIDE,
            new GunConfig()
               .dura(300.0F)
               .draw(4)
               .inspect(23)
               .crosshair(Crosshair.CIRCLE)
               .smoke(Lego.LAMBDA_STANDARD_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_ATLAS_DAMAGE)
                     .delay(11)
                     .reload(55)
                     .jam(45)
                     .sound("hbm:weapon.fire.pistol", 1.0F, 1.0F)
                     .mag(new MagazineFullReload(0, 6).addConfigs(new BulletConfig[]{m357_bp, m357_sp, m357_fmj, m357_jhp, m357_ap, m357_express}))
                     .offset(0.75, -0.0625, -0.3125)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_ATLAS)
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_ATLAS_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_ATLAS)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.M357_JHP, 12)
         .setUnlocalizedName("gun_light_revolver_atlas");
      ModItems.gun_light_revolver_dani = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.LEGENDARY,
            new GunConfig()
               .dura(30000.0F)
               .draw(20)
               .inspect(23)
               .crosshair(Crosshair.CIRCLE)
               .smoke(Lego.LAMBDA_STANDARD_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_DANI_CELESTIAL_DAMAGE)
                     .spreadHipfire(0.0F)
                     .delay(11)
                     .reload(55)
                     .jam(45)
                     .sound("hbm:weapon.fire.pistol", 1.0F, 1.1F)
                     .mag(new MagazineFullReload(0, 6).addConfigs(new BulletConfig[]{m357_bp, m357_sp, m357_fmj, m357_jhp, m357_ap, m357_express}))
                     .offset(0.75, -0.0625, 0.3125)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_DANI)
               )
               .pp(Lego.LAMBDA_STANDARD_CLICK_PRIMARY)
               .pr(Lego.LAMBDA_STANDARD_RELOAD)
               .decider(GunStateDecider.LAMBDA_STANDARD_DECIDER)
               .anim(LAMBDA_DANI_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_DANI),
            new GunConfig()
               .dura(30000.0F)
               .draw(20)
               .inspect(23)
               .crosshair(Crosshair.CIRCLE)
               .smoke(Lego.LAMBDA_STANDARD_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_DANI_LUNAR_DAMAGE)
                     .spreadHipfire(0.0F)
                     .delay(11)
                     .reload(55)
                     .jam(45)
                     .sound("hbm:weapon.fire.pistol", 1.0F, 0.9F)
                     .mag(new MagazineFullReload(1, 6).addConfigs(new BulletConfig[]{m357_bp, m357_sp, m357_fmj, m357_jhp, m357_ap, m357_express}))
                     .offset(0.75, -0.0625, -0.3125)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_DANI)
               )
               .ps(Lego.LAMBDA_STANDARD_CLICK_PRIMARY)
               .pr(Lego.LAMBDA_STANDARD_RELOAD)
               .decider(GunStateDecider.LAMBDA_STANDARD_DECIDER)
               .anim(LAMBDA_DANI_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_DANI)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.M357_EXPRESS, 24)
         .setUnlocalizedName("gun_light_revolver_dani");
   }
}
