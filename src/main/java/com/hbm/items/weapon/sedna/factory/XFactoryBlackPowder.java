package com.hbm.items.weapon.sedna.factory;

import com.hbm.config.RunningConfig;
import com.hbm.config.ServerConfig;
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

public class XFactoryBlackPowder {
   public static RunningConfig.ConfigWrapper<Float> GUN_PEPPERBOX_DAMAGE = new RunningConfig.ConfigWrapper<>(5.0F);
   public static BulletConfig stone = new BulletConfig()
      .setItem(GunFactory.EnumAmmo.STONE)
      .setBlackPowder(true)
      .setHeadshot(1.0F)
      .setSpread(0.025F)
      .setRicochetAngle(15.0F);
   public static BulletConfig flint = new BulletConfig()
      .setItem(GunFactory.EnumAmmo.STONE_AP)
      .setBlackPowder(true)
      .setHeadshot(1.0F)
      .setSpread(0.01F)
      .setRicochetAngle(5.0F)
      .setDoesPenetrate(true)
      .setDamage(1.5F);
   public static BulletConfig iron = new BulletConfig()
      .setItem(GunFactory.EnumAmmo.STONE_IRON)
      .setBlackPowder(true)
      .setHeadshot(1.0F)
      .setSpread(0.0F)
      .setRicochetAngle(90.0F)
      .setRicochetCount(5)
      .setDoesPenetrate(true)
      .setDamageFalloffByPen(false)
      .setDamage(1.5F);
   public static BulletConfig shot = new BulletConfig()
      .setItem(GunFactory.EnumAmmo.STONE_SHOT)
      .setBlackPowder(true)
      .setHeadshot(1.0F)
      .setSpread(0.1F)
      .setRicochetAngle(45.0F)
      .setProjectiles(6, 6)
      .setDamage(0.16666667F);
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_RECOIL_PEPPERBOX = (stack, ctx) -> ItemGunBaseNT.setupRecoil(
      10.0F, (float)(ctx.getPlayer().getRNG().nextGaussian() * 1.5)
   );
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_PEPPERBOX_ANIMS = (stack, type) -> {
      switch (type) {
         case CYCLE:
            return new BusAnimation()
               .addBus("ROTATE", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 1025).addPos(60.0, 0.0, 0.0, 250))
               .addBus(
                  "RECOIL",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 50)
                     .addPos(45.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(45.0, 0.0, 0.0, 50)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus("HAMMER", new BusAnimationSequence().addPos(80.0, 0.0, 0.0, 25).addPos(80.0, 0.0, 0.0, 1000).addPos(0.0, 0.0, 0.0, 250))
               .addBus("TRIGGER", new BusAnimationSequence().addPos(1.0, 0.0, 0.0, 25).addPos(1.0, 0.0, 0.0, 250).addPos(0.0, 0.0, 0.0, 100));
         case CYCLE_DRY:
            return new BusAnimation()
               .addBus("ROTATE", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 525).addPos(60.0, 0.0, 0.0, 250))
               .addBus("HAMMER", new BusAnimationSequence().addPos(80.0, 0.0, 0.0, 25).addPos(80.0, 0.0, 0.0, 500).addPos(0.0, 0.0, 0.0, 250))
               .addBus("TRIGGER", new BusAnimationSequence().addPos(1.0, 0.0, 0.0, 25).addPos(1.0, 0.0, 0.0, 250).addPos(0.0, 0.0, 0.0, 100));
         case EQUIP:
            return new BusAnimation()
               .addBus("RECOIL", new BusAnimationSequence().addPos(-45.0, 0.0, 0.0, 0).addPos(0.0, 0.0, 0.0, 200, BusAnimationKeyframe.IType.SIN_DOWN));
         case RELOAD:
            return new BusAnimation()
               .addBus(
                  "RECOIL",
                  new BusAnimationSequence()
                     .addPos(90.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(90.0, 0.0, 0.0, 1600)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(-5.0, 0.0, 0.0, 200, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, 0.0, 0.0, 200, BusAnimationKeyframe.IType.SIN_DOWN)
               )
               .addBus(
                  "TRANSLATE",
                  new BusAnimationSequence()
                     .addPos(0.0, -12.0, 5.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, -12.0, 5.0, 700)
                     .addPos(0.0, -13.0, 5.0, 200)
                     .addPos(0.0, -12.0, 5.0, 200)
                     .addPos(0.0, -12.0, 5.0, 500)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "LOADER",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 500)
                     .addPos(0.0, 5.0, -5.0, 0)
                     .addPos(0.0, 0.0, -0.1, 500, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, -1.0, 200)
                     .addPos(0.0, 0.0, -1.0, 200)
                     .addPos(0.0, 0.0, -0.1, 200)
                     .addPos(0.0, 5.0, -5.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 0)
               )
               .addBus("ROTATE", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 2600).addPos(-360.0, 0.0, 0.0, 750, BusAnimationKeyframe.IType.SIN_FULL))
               .addBus("SHOT", new BusAnimationSequence().addPos(1.0, 0.0, 0.0, 1400).addPos(0.0, 0.0, 0.0, 0));
         case INSPECT:
            return new BusAnimation()
               .addBus("ROTATE", new BusAnimationSequence().addPos(-360.0, 0.0, 0.0, 750, BusAnimationKeyframe.IType.SIN_FULL))
               .addBus(
                  "RECOIL",
                  new BusAnimationSequence()
                     .addPos(-5.0, 0.0, 0.0, 200, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, 0.0, 0.0, 200, BusAnimationKeyframe.IType.SIN_DOWN)
               );
         case JAMMED:
            return new BusAnimation()
               .addBus(
                  "ROTATE",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 1300)
                     .addPos(60.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(60.0, 0.0, 0.0, 400)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "TRANSLATE",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 500)
                     .addPos(0.0, -6.0, 0.0, 400, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, -6.0, 0.0, 2000)
                     .addPos(0.0, 0.0, 0.0, 400, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "RECOIL",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 500)
                     .addPos(45.0, 0.0, 0.0, 400, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(45.0, 0.0, 0.0, 2000)
                     .addPos(0.0, 0.0, 0.0, 400, BusAnimationKeyframe.IType.SIN_FULL)
               );
         default:
            return null;
      }
   };

   public static void initConfig() {
      ServerConfig.configMap.put("GUN_PEPPERBOX_DAMAGE", GUN_PEPPERBOX_DAMAGE);
   }

   public static void init() {
      ModItems.gun_pepperbox = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.A_SIDE,
            new GunConfig()
               .dura(300.0F)
               .draw(4)
               .inspect(23)
               .crosshair(Crosshair.CIRCLE)
               .smoke(Lego.LAMBDA_STANDARD_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_PEPPERBOX_DAMAGE)
                     .delay(27)
                     .reload(67)
                     .jam(58)
                     .sound("hbm:weapon.fire.blackPowder", 1.0F, 1.0F)
                     .mag(new MagazineFullReload(0, 6).addConfigs(new BulletConfig[]{stone, flint, iron, shot}))
                     .offset(0.75, -0.0625, -0.1875)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_PEPPERBOX)
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_PEPPERBOX_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_PEPPERBOX)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.STONE, 12)
         .setUnlocalizedName("gun_pepperbox");
   }
}
