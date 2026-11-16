package com.hbm.items.weapon.sedna.factory;

import com.hbm.config.ClientConfig;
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
import com.hbm.items.weapon.sedna.mods.XWeaponModManager;
import com.hbm.main.MainRegistry;
import com.hbm.main.ResourceManager;
import com.hbm.particle.SpentCasing;
import com.hbm.render.anim.AnimationEnums;
import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationKeyframe;
import com.hbm.render.anim.BusAnimationSequence;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import net.minecraft.item.ItemStack;

public class XFactory22lr {
   public static RunningConfig.ConfigWrapper<Float> GUN_AM180_DAMAGE = new RunningConfig.ConfigWrapper<>(2.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_STARF_DAMAGE = new RunningConfig.ConfigWrapper<>(12.5F);
   public static RunningConfig.ConfigWrapper<Float> GUN_STARF_AKIMBO_LEFT_DAMAGE = new RunningConfig.ConfigWrapper<>(12.5F);
   public static RunningConfig.ConfigWrapper<Float> GUN_STARF_AKIMBO_RIGHT_DAMAGE = new RunningConfig.ConfigWrapper<>(12.5F);
   public static BulletConfig p22_sp;
   public static BulletConfig p22_fmj;
   public static BulletConfig p22_jhp;
   public static BulletConfig p22_ap;
   public static Function<ItemStack, String> LAMBDA_NAME_SILENCED = stack -> XWeaponModManager.hasUpgrade(stack, 0, 201)
      ? stack.getUnlocalizedName() + "_silenced"
      : null;
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_SMOKE = (stack, ctx) -> Lego.handleStandardSmoke(
      ctx.entity, stack, 3000, 0.05, 1.1, ctx.configIndex
   );
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_RECOIL_AM180 = (stack, ctx) -> ItemGunBaseNT.setupRecoil(
      (float)(ctx.getPlayer().getRNG().nextGaussian() * 0.25), (float)(ctx.getPlayer().getRNG().nextGaussian() * 0.25)
   );
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_RECOIL_STAR_F = (stack, ctx) -> ItemGunBaseNT.setupRecoil(
      2.5F, (float)(ctx.getPlayer().getRNG().nextGaussian() * 0.5)
   );
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_AM180_ANIMS = (stack, type) -> {
      if (ClientConfig.GUN_ANIMS_LEGACY.get()) {
         switch (type) {
            case EQUIP:
               return new BusAnimation()
                  .addBus("EQUIP", new BusAnimationSequence().addPos(45.0, 0.0, 0.0, 0).addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL));
            case CYCLE:
               return new BusAnimation()
                  .addBus(
                     "RECOIL",
                     new BusAnimationSequence()
                        .addPos(0.0, 0.0, ItemGunBaseNT.getIsAiming(stack) ? -0.125 : -0.25, 15, BusAnimationKeyframe.IType.SIN_DOWN)
                        .addPos(0.0, 0.0, 0.0, 35, BusAnimationKeyframe.IType.SIN_FULL)
                  );
            case CYCLE_DRY:
               return new BusAnimation()
                  .addBus(
                     "BOLT",
                     new BusAnimationSequence()
                        .addPos(0.0, 0.0, 0.0, 550)
                        .addPos(0.0, 0.0, -1.5, 100, BusAnimationKeyframe.IType.SIN_UP)
                        .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_UP)
                  )
                  .addBus(
                     "TURN",
                     new BusAnimationSequence()
                        .addPos(0.0, 0.0, 0.0, 300)
                        .addPos(0.0, 0.0, 15.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                        .addPos(0.0, 0.0, 15.0, 400)
                        .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                  );
            case RELOAD:
               return new BusAnimation()
                  .addBus(
                     "MAGTURN",
                     new BusAnimationSequence()
                        .addPos(15.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                        .addPos(15.0, 0.0, 0.0, 250)
                        .addPos(15.0, 0.0, 70.0, 300, BusAnimationKeyframe.IType.SIN_FULL)
                        .addPos(15.0, 0.0, 0.0, 0)
                        .addPos(15.0, 0.0, 0.0, 750)
                        .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                  )
                  .addBus(
                     "MAG",
                     new BusAnimationSequence()
                        .addPos(0.0, 0.0, 0.0, 250)
                        .addPos(2.0, 0.0, -4.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                        .addPos(-10.0, 2.0, -4.0, 300, BusAnimationKeyframe.IType.SIN_UP)
                        .addPos(3.0, -6.0, -4.0, 0)
                        .addPos(2.0, 0.0, -4.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
                        .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                  )
                  .addBus(
                     "BOLT",
                     new BusAnimationSequence()
                        .addPos(0.0, 0.0, 0.0, 2250)
                        .addPos(0.0, 0.0, -1.5, 100, BusAnimationKeyframe.IType.SIN_UP)
                        .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_UP)
                  )
                  .addBus(
                     "TURN",
                     new BusAnimationSequence()
                        .addPos(0.0, 0.0, 0.0, 2000)
                        .addPos(0.0, 0.0, 15.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                        .addPos(0.0, 0.0, 15.0, 400)
                        .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                  );
            case JAMMED:
               return new BusAnimation()
                  .addBus(
                     "BOLT",
                     new BusAnimationSequence()
                        .addPos(0.0, 0.0, 0.0, 750)
                        .addPos(0.0, 0.0, -1.5, 100, BusAnimationKeyframe.IType.SIN_UP)
                        .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_UP)
                  )
                  .addBus(
                     "TURN",
                     new BusAnimationSequence()
                        .addPos(0.0, 0.0, 0.0, 500)
                        .addPos(0.0, 0.0, 45.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                        .addPos(0.0, 0.0, 45.0, 400)
                        .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                  );
            case INSPECT:
               return new BusAnimation()
                  .addBus(
                     "MAGTURN",
                     new BusAnimationSequence()
                        .addPos(15.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                        .addPos(15.0, 0.0, 0.0, 1400)
                        .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                  )
                  .addBus(
                     "MAG",
                     new BusAnimationSequence()
                        .addPos(0.0, 0.0, 0.0, 200)
                        .addPos(4.0, -1.0, -4.0, 200, BusAnimationKeyframe.IType.SIN_FULL)
                        .addPos(4.0, -1.5, -4.0, 50)
                        .addPos(4.0, 0.0, -4.0, 100)
                        .addPos(4.0, 6.0, -4.0, 250, BusAnimationKeyframe.IType.SIN_DOWN)
                        .addPos(4.0, 0.0, -4.0, 150, BusAnimationKeyframe.IType.SIN_UP)
                        .addPos(4.0, -1.0, -4.0, 100, BusAnimationKeyframe.IType.SIN_DOWN)
                        .addPos(4.0, -1.0, -4.0, 250)
                        .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                  )
                  .addBus(
                     "MAGSPIN",
                     new BusAnimationSequence()
                        .addPos(0.0, 0.0, 0.0, 600)
                        .addPos(-400.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
                        .addPos(-400.0, 0.0, 0.0, 250)
                        .addPos(-360.0, 0.0, 0.0, 250)
                  );
         }
      } else {
         switch (type) {
            case EQUIP:
               return new BusAnimation()
                  .addBus("EQUIP", new BusAnimationSequence().addPos(45.0, 0.0, 0.0, 0).addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL));
            case CYCLE:
               return ResourceManager.am180_anim.get("Fire");
            case CYCLE_DRY:
               return ResourceManager.am180_anim.get("FireDry");
            case RELOAD:
               return ResourceManager.am180_anim.get("Reload");
            case JAMMED:
               return ResourceManager.am180_anim.get("Jammed");
            case INSPECT:
               return ResourceManager.am180_anim.get("Inspect");
         }
      }

      return null;
   };
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_STAR_F_ANIMS = (stack, type) -> {
      int ammo = ((ItemGunBaseNT)stack.getItem()).getConfig(stack, 0).getReceivers(stack)[0]
         .getMagazine(stack)
         .getAmount(stack, MainRegistry.proxy.me().inventory);
      switch (type) {
         case EQUIP:
            return new BusAnimation()
               .addBus("EQUIP", new BusAnimationSequence().addPos(45.0, 0.0, 0.0, 0).addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_DOWN));
         case CYCLE:
            return new BusAnimation()
               .addBus(
                  "RECOIL",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 50)
                     .addPos(0.0, 0.0, ItemGunBaseNT.getIsAiming(stack) ? -0.125 : -0.5, 15, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 35, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "SLIDE",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 50)
                     .addPos(0.0, 0.0, ItemGunBaseNT.getIsAiming(stack) ? -0.5 : -1.0, 25, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 75, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "HAMMER",
                  new BusAnimationSequence()
                     .addPos(1.0, 0.0, 0.0, 50, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, 0.0, 0.0, 50, BusAnimationKeyframe.IType.SIN_DOWN)
               )
               .addBus(
                  "BULLET",
                  ammo <= 1
                     ? new BusAnimationSequence().setPos(100.0, 0.0, 0.0)
                     : new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 90).addPos(0.0, 0.5, 2.25, 50)
               );
         case CYCLE_DRY:
            return new BusAnimation()
               .addBus(
                  "HAMMER",
                  new BusAnimationSequence()
                     .addPos(1.0, 0.0, 0.0, 50, BusAnimationKeyframe.IType.SIN_UP)
                     .hold(450)
                     .addPos(0.0, 0.0, 0.0, 50, BusAnimationKeyframe.IType.SIN_DOWN)
               )
               .addBus(
                  "SLIDE",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 500)
                     .addPos(0.0, 0.0, ItemGunBaseNT.getIsAiming(stack) ? -0.5 : -1.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(100)
                     .addPos(0.0, 0.0, 0.0, 75, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "EQUIP",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 600)
                     .addPos(-3.0, 0.0, 0.0, 175, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus("BULLET", new BusAnimationSequence().setPos(100.0, 0.0, 0.0));
         case RELOAD:
            return new BusAnimation()
               .addBus(
                  "TILT",
                  new BusAnimationSequence()
                     .addPos(-30.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(1500)
                     .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "SLIDE",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 250)
                     .addPos(0.0, 0.0, -1.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(1125)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "MAG",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 250)
                     .addPos(0.0, -7.0, -1.5, 300, BusAnimationKeyframe.IType.SIN_UP)
                     .hold(400)
                     .addPos(0.0, 0.0, 0.0, 300, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "EQUIP",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 500)
                     .addPos(3.0, 0.0, 0.0, 750, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(-3.0, 0.0, 0.0, 50, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "TURN",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 200)
                     .addPos(0.0, 0.0, 15.0, 300, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(900)
                     .addPos(0.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "BULLET",
                  new BusAnimationSequence().setPos(ammo <= 1 ? 100.0 : 0.0, 0.0, 0.0).hold(750).setPos(0.0, 0.0, 0.0).hold(750).addPos(0.0, 0.5, 2.25, 50)
               );
         case JAMMED:
            return new BusAnimation()
               .addBus(
                  "TILT",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 500)
                     .addPos(-30.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(800)
                     .addPos(0.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "TURN",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 500)
                     .addPos(0.0, 0.0, 25.0, 150, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(800)
                     .addPos(0.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "SLIDE",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 750)
                     .addPos(0.0, 0.0, -0.5, 100, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(100)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_UP)
                     .hold(100)
                     .addPos(0.0, 0.0, -0.5, 100, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(100)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "BULLET",
                  new BusAnimationSequence()
                     .setPos(0.0, 0.5, 2.25)
                     .hold(750)
                     .addPos(0.0, 0.5, 1.25, 100, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(100)
                     .addPos(0.0, 0.5, 2.25, 100, BusAnimationKeyframe.IType.SIN_UP)
                     .hold(100)
                     .addPos(0.0, 0.5, 1.25, 100, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(100)
                     .addPos(0.0, 0.5, 2.25, 100, BusAnimationKeyframe.IType.SIN_UP)
               );
         case INSPECT:
            return new BusAnimation()
               .addBus(
                  "TILT",
                  new BusAnimationSequence()
                     .addPos(-30.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(1500)
                     .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "TURN",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 25.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(1500)
                     .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "SLIDE",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 350)
                     .addPos(0.0, 0.0, -0.5, 100, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(1125)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "BULLET",
                  ammo <= 1
                     ? new BusAnimationSequence().setPos(100.0, 0.0, 0.0)
                     : new BusAnimationSequence()
                        .setPos(0.0, 0.5, 2.25)
                        .hold(350)
                        .addPos(0.0, 0.5, 1.25, 100, BusAnimationKeyframe.IType.SIN_FULL)
                        .hold(1125)
                        .addPos(0.0, 0.5, 2.25, 100, BusAnimationKeyframe.IType.SIN_UP)
               );
         default:
            return null;
      }
   };

   public static void initConfig() {
      ServerConfig.configMap.put("GUN_AM180_DAMAGE", GUN_AM180_DAMAGE);
      ServerConfig.configMap.put("GUN_STARF_DAMAGE", GUN_STARF_DAMAGE);
      ServerConfig.configMap.put("GUN_STARF_AKIMBO_LEFT_DAMAGE", GUN_STARF_AKIMBO_LEFT_DAMAGE);
      ServerConfig.configMap.put("GUN_STARF_AKIMBO_RIGHT_DAMAGE", GUN_STARF_AKIMBO_RIGHT_DAMAGE);
   }

   public static void init() {
      SpentCasing casing22 = new SpentCasing(SpentCasing.CasingType.STRAIGHT).setColor(15450974).setScale(0.5F);
      p22_sp = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.P22_SP)
         .setCasing(ItemEnums.EnumCasingType.SMALL, 24)
         .setKnockback(0.0F)
         .setCasing(casing22.clone().register("p22"));
      p22_fmj = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.P22_FMJ)
         .setCasing(ItemEnums.EnumCasingType.SMALL, 24)
         .setKnockback(0.0F)
         .setDamage(0.8F)
         .setThresholdNegation(1.0F)
         .setArmorPiercing(0.1F)
         .setCasing(casing22.clone().register("p22fmj"));
      p22_jhp = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.P22_JHP)
         .setCasing(ItemEnums.EnumCasingType.SMALL, 24)
         .setKnockback(0.0F)
         .setDamage(1.5F)
         .setHeadshot(1.5F)
         .setArmorPiercing(-0.25F)
         .setCasing(casing22.clone().register("p22jhp"));
      p22_ap = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.P22_AP)
         .setCasing(ItemEnums.EnumCasingType.SMALL_STEEL, 24)
         .setKnockback(0.0F)
         .setDoesPenetrate(true)
         .setDamageFalloffByPen(false)
         .setDamage(1.25F)
         .setThresholdNegation(2.5F)
         .setArmorPiercing(0.15F)
         .setCasing(casing22.clone().setColor(4079166).register("p22ap"));
      ModItems.gun_am180 = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.A_SIDE,
            new GunConfig()
               .dura(4425.0F)
               .draw(15)
               .inspect(38)
               .crosshair(Crosshair.L_CIRCLE)
               .smoke(LAMBDA_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_AM180_DAMAGE)
                     .delay(1)
                     .dry(10)
                     .auto(true)
                     .spread(0.01F)
                     .reload(66)
                     .jam(30)
                     .sound("hbm:weapon.fire.greaseGun", 1.0F, 1.0F)
                     .mag(new MagazineFullReload(0, 177).addConfigs(new BulletConfig[]{p22_sp, p22_fmj, p22_jhp, p22_ap}))
                     .offset(1.0, -0.09375, -0.1875)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_AM180)
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_AM180_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_AM180)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.P22_SP, 35)
         .setNameMutator(LAMBDA_NAME_SILENCED)
         .setUnlocalizedName("gun_am180");
      ModItems.gun_star_f = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.A_SIDE,
            new GunConfig()
               .dura(375.0F)
               .draw(15)
               .inspect(38)
               .crosshair(Crosshair.CIRCLE)
               .smoke(LAMBDA_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_STARF_DAMAGE)
                     .delay(5)
                     .dry(17)
                     .spread(0.01F)
                     .reload(40)
                     .jam(32)
                     .sound("hbm:weapon.fire.pistolLight", 1.0F, 1.0F)
                     .mag(new MagazineFullReload(0, 15).addConfigs(new BulletConfig[]{p22_sp, p22_fmj, p22_jhp, p22_ap}))
                     .offset(1.0, -0.09375, -0.1875)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_STAR_F)
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_STAR_F_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_STAR_F)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.P22_SP, 15)
         .setNameMutator(LAMBDA_NAME_SILENCED)
         .setUnlocalizedName("gun_star_f");
      ModItems.gun_star_f_akimbo = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.B_SIDE,
            new GunConfig()
               .dura(375.0F)
               .draw(15)
               .inspect(38)
               .crosshair(Crosshair.CIRCLE)
               .smoke(LAMBDA_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_STARF_AKIMBO_LEFT_DAMAGE)
                     .delay(5)
                     .dry(17)
                     .spread(0.01F)
                     .reload(40)
                     .jam(32)
                     .sound("hbm:weapon.fire.pistolLight", 1.0F, 1.0F)
                     .mag(new MagazineFullReload(0, 15).addConfigs(new BulletConfig[]{p22_sp, p22_fmj, p22_jhp, p22_ap}))
                     .offset(1.0, -0.09375, 0.25)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_STAR_F)
               )
               .pp(Lego.LAMBDA_STANDARD_CLICK_PRIMARY)
               .pr(Lego.LAMBDA_STANDARD_RELOAD)
               .decider(GunStateDecider.LAMBDA_STANDARD_DECIDER)
               .anim(LAMBDA_STAR_F_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_STAR_F_AKIMBO),
            new GunConfig()
               .dura(375.0F)
               .draw(15)
               .inspect(38)
               .crosshair(Crosshair.CIRCLE)
               .smoke(LAMBDA_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_STARF_AKIMBO_RIGHT_DAMAGE)
                     .delay(5)
                     .dry(17)
                     .spread(0.01F)
                     .reload(40)
                     .jam(32)
                     .sound("hbm:weapon.fire.pistolLight", 1.0F, 1.0F)
                     .mag(new MagazineFullReload(1, 15).addConfigs(new BulletConfig[]{p22_sp, p22_fmj, p22_jhp, p22_ap}))
                     .offset(1.0, -0.09375, -0.25)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_STAR_F)
               )
               .ps(Lego.LAMBDA_STANDARD_CLICK_PRIMARY)
               .pr(Lego.LAMBDA_STANDARD_RELOAD)
               .decider(GunStateDecider.LAMBDA_STANDARD_DECIDER)
               .anim(LAMBDA_STAR_F_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_STAR_F_AKIMBO)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.P22_SP, 30)
         .setUnlocalizedName("gun_star_f_akimbo");
   }
}
