package com.hbm.items.weapon.sedna.factory;

import com.hbm.config.RunningConfig;
import com.hbm.config.ServerConfig;
import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.Crosshair;
import com.hbm.items.weapon.sedna.GunConfig;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.Receiver;
import com.hbm.items.weapon.sedna.mags.MagazineBelt;
import com.hbm.items.weapon.sedna.mags.MagazineFullReload;
import com.hbm.main.MainRegistry;
import com.hbm.particle.SpentCasing;
import com.hbm.render.anim.AnimationEnums;
import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationKeyframe;
import com.hbm.render.anim.BusAnimationSequence;
import com.hbm.util.DamageResistanceHandler;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;

public class XFactory762mm {
   public static RunningConfig.ConfigWrapper<Float> GUN_CARBINE_DAMAGE = new RunningConfig.ConfigWrapper<>(15.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_CARBINE_BAYONET_DAMAGE = new RunningConfig.ConfigWrapper<>(15.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_MINIGUN_DAMAGE = new RunningConfig.ConfigWrapper<>(6.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_LACUNAE_DAMAGE = new RunningConfig.ConfigWrapper<>(12.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_MINIGUN_DUAL_LEFT_DAMAGE = new RunningConfig.ConfigWrapper<>(6.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_MINIGUN_DUAL_RIGHT_DAMAGE = new RunningConfig.ConfigWrapper<>(6.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_SOUTH_STAR_DAMAGE = new RunningConfig.ConfigWrapper<>(30.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_SOUTH_STAR_BAYONET_DAMAGE = new RunningConfig.ConfigWrapper<>(15.0F);
   public static BulletConfig r762_sp;
   public static BulletConfig r762_fmj;
   public static BulletConfig r762_jhp;
   public static BulletConfig r762_ap;
   public static BulletConfig r762_du;
   public static BulletConfig r762_he;
   public static BulletConfig energy_lacunae;
   public static BulletConfig energy_lacunae_overcharge;
   public static BulletConfig energy_lacunae_ir;
   public static BiConsumer<EntityBulletBaseMK4, MovingObjectPosition> LAMBDA_TINY_EXPLODE = (bullet, mop) -> {
      if (mop.typeOfHit != MovingObjectType.ENTITY || bullet.ticksExisted >= 3 || mop.entityHit != bullet.getThrower()) {
         Lego.tinyExplode(bullet, mop, 1.5F);
         bullet.setDead();
      }
   };
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_SECOND_MINIGUN = (stack, ctx) -> {
      int index = ctx.configIndex;
      ItemGunBaseNT.GunState lastState = ItemGunBaseNT.getState(stack, index);
      GunStateDecider.deciderStandardFinishDraw(stack, lastState, index);
      GunStateDecider.deciderStandardClearJam(stack, lastState, index);
      GunStateDecider.deciderStandardReload(stack, ctx, lastState, 0, index);
      GunStateDecider.deciderAutoRefire(
         stack, ctx, lastState, 0, index, () -> ItemGunBaseNT.getSecondary(stack, index) && ItemGunBaseNT.getMode(stack, ctx.configIndex) == 0
      );
   };
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_SMOKE = (stack, ctx) -> Lego.handleStandardSmoke(
      ctx.entity, stack, 1500, 0.075, 1.1, 0
   );
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_RECOIL_CARBINE = (stack, ctx) -> ItemGunBaseNT.setupRecoil(
      5.0F, (float)(ctx.getPlayer().getRNG().nextGaussian() * 0.5)
   );
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_RECOIL_MINIGUN = (stack, ctx) -> ItemGunBaseNT.setupRecoil(
      (float)(ctx.getPlayer().getRNG().nextGaussian() * 0.5), (float)(ctx.getPlayer().getRNG().nextGaussian() * 0.5)
   );
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_RECOIL_LACUNAE = (stack, ctx) -> {};
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_CARBINE_ANIMS = (stack, type) -> {
      int ammo = ((ItemGunBaseNT)stack.getItem()).getConfig(stack, 0).getReceivers(stack)[0]
         .getMagazine(stack)
         .getAmount(stack, MainRegistry.proxy.me().inventory);
      switch (type) {
         case EQUIP:
            return new BusAnimation()
               .addBus("EQUIP", new BusAnimationSequence().addPos(45.0, 0.0, 0.0, 0).addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL));
         case CYCLE:
            return new BusAnimation()
               .addBus(
                  "RECOIL",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, ItemGunBaseNT.getIsAiming(stack) ? -0.25 : -0.5, 50, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "SLIDE",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, -1.0, 50, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  ammo <= 1 ? "NULL" : "REL",
                  new BusAnimationSequence().addPos(0.0, 0.0, 0.25, 50).addPos(0.0, 0.125, 1.25, 100, BusAnimationKeyframe.IType.SIN_UP)
               );
         case CYCLE_DRY:
            return new BusAnimation()
               .addBus(
                  "SLIDE",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 500)
                     .addPos(0.0, 0.0, -1.0, 100, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, -1.0, 50)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_UP)
               );
         case RELOAD:
            return new BusAnimation()
               .addBus(
                  "MAG",
                  new BusAnimationSequence()
                     .addPos(0.0, -4.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, -4.0, 0.0, 750)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_DOWN)
               )
               .addBus(
                  "LIFT",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 500)
                     .addPos(-25.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(-25.0, 0.0, 0.0, 1000)
               )
               .addBus("BULLET", new BusAnimationSequence().addPos(ammo == 0 ? 1.0 : 0.0, 0.0, 0.0, 0).addPos(0.0, 0.0, 0.0, 1000));
         case JAMMED:
            return new BusAnimation()
               .addBus(
                  "LIFT",
                  new BusAnimationSequence()
                     .addPos(-25.0, 0.0, 0.0, 0)
                     .addPos(-25.0, 0.0, 0.0, 750)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 250)
                     .addPos(-25.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(-25.0, 0.0, 0.0, 750)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "SLIDE",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 250)
                     .addPos(0.0, 0.0, -1.0, 100, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, -1.0, 50)
                     .addPos(0.0, 0.0, -0.25, 100, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, 0.0, -0.25, 1250)
                     .addPos(0.0, 0.0, -1.0, 100, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, -1.0, 50)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "REL",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 250)
                     .addPos(0.0, 0.0, 0.25, 150)
                     .addPos(0.0, 0.125, 1.0, 100, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, 0.125, 1.0, 1250)
                     .addPos(0.0, 0.125, 0.25, 100, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.125, 1.0, 100, BusAnimationKeyframe.IType.SIN_UP)
               );
         case INSPECT:
            return new BusAnimation()
               .addBus(
                  "LIFT",
                  new BusAnimationSequence()
                     .addPos(-25.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(-25.0, 0.0, 0.0, 1500)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "SLIDE",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 500)
                     .addPos(0.0, 0.0, -0.75, 150, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, -0.75, 1000)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  ammo == 0 ? "NULL" : "REL",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.125, 1.25, 0)
                     .addPos(0.0, 0.125, 1.25, 500)
                     .addPos(0.0, 0.125, 0.5, 150, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.125, 0.5, 1000)
                     .addPos(0.0, 0.125, 1.25, 100, BusAnimationKeyframe.IType.SIN_UP)
               );
         case RELOAD_END:
            return new BusAnimation()
               .addBus(
                  "LIFT",
                  new BusAnimationSequence()
                     .addPos(-25.0, 0.0, 0.0, 0)
                     .addPos(-25.0, 0.0, 0.0, 750)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "SLIDE",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 250)
                     .addPos(0.0, 0.0, -1.0, 100, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, -1.0, 50)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "REL",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 250)
                     .addPos(0.0, 0.0, 0.25, 150)
                     .addPos(0.0, 0.125, 1.25, 100, BusAnimationKeyframe.IType.SIN_UP)
               );
         default:
            return null;
      }
   };
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_MINIGUN_ANIMS = (stack, type) -> {
      switch (type) {
         case EQUIP:
            return new BusAnimation()
               .addBus("EQUIP", new BusAnimationSequence().addPos(45.0, 0.0, 0.0, 0).addPos(0.0, 0.0, 0.0, 1000, BusAnimationKeyframe.IType.SIN_FULL));
         case CYCLE:
            return new BusAnimation()
               .addBus(
                  "RECOIL",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, ItemGunBaseNT.getIsAiming(stack) ? -0.25 : -0.5, 0)
                     .addPos(0.0, 0.0, ItemGunBaseNT.getIsAiming(stack) ? -0.25 : -0.5, 100)
                     .addPos(0.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus("ROTATE", new BusAnimationSequence().addPos(0.0, 0.0, 60.0, 50).addPos(0.0, 0.0, 720.0, 1000, BusAnimationKeyframe.IType.SIN_DOWN));
         case CYCLE_DRY:
            return new BusAnimation()
               .addBus("ROTATE", new BusAnimationSequence().addPos(0.0, 0.0, 60.0, 50).addPos(0.0, 0.0, 720.0, 1000, BusAnimationKeyframe.IType.SIN_DOWN));
         case RELOAD:
            return new BusAnimation()
               .addBus(
                  "EQUIP",
                  new BusAnimationSequence()
                     .addPos(-15.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus("ROTATE", new BusAnimationSequence().addPos(0.0, 0.0, 60.0, 50).addPos(0.0, 0.0, 720.0, 1000, BusAnimationKeyframe.IType.SIN_DOWN));
         case JAMMED:
         default:
            return null;
         case INSPECT:
            return new BusAnimation()
               .addBus(
                  "EQUIP",
                  new BusAnimationSequence()
                     .addPos(3.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus("ROTATE", new BusAnimationSequence().addPos(0.0, 0.0, -720.0, 1000, BusAnimationKeyframe.IType.SIN_DOWN));
      }
   };
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_MAS36_ANIMS = (stack, type) -> {
      int mag = ((ItemGunBaseNT)stack.getItem()).getConfig(stack, 0).getReceivers(stack)[0]
         .getMagazine(stack)
         .getAmount(stack, MainRegistry.proxy.me().inventory);
      double turn = -90.0;
      double pullAmount = ItemGunBaseNT.getIsAiming(stack) ? -1.0 : -1.5;
      switch (type) {
         case EQUIP:
            return new BusAnimation()
               .addBus("STOCK", new BusAnimationSequence().setPos(-158.0, 0.0, 0.0).hold(500).addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL))
               .addBus(
                  "EQUIP",
                  new BusAnimationSequence()
                     .setPos(45.0, 0.0, 0.0)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(500)
                     .addPos(1.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
               );
         case CYCLE:
            return new BusAnimation()
               .addBus(
                  "RECOIL",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, -0.5, 50, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus("BOLT_TURN", new BusAnimationSequence().hold(250).addPos(0.0, 0.0, turn, 150).hold(700).addPos(0.0, 0.0, 0.0, 150))
               .addBus(
                  "BOLT_PULL",
                  new BusAnimationSequence()
                     .hold(350)
                     .addPos(0.0, 0.0, pullAmount, 250, BusAnimationKeyframe.IType.SIN_UP)
                     .hold(250)
                     .addPos(0.0, 0.0, 0.0, 200, BusAnimationKeyframe.IType.LINEAR)
               )
               .addBus(
                  "LIFT",
                  new BusAnimationSequence()
                     .hold(600)
                     .addPos(-3.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_DOWN)
                     .hold(300)
                     .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "BULLET",
                  mag <= 1
                     ? new BusAnimationSequence().setPos(-100.0, 0.0, 0.0)
                     : new BusAnimationSequence().hold(850).addPos(0.0, 0.1875, 1.5, 200, BusAnimationKeyframe.IType.LINEAR)
               );
         case CYCLE_DRY:
            return new BusAnimation()
               .addBus("BOLT_TURN", new BusAnimationSequence().hold(250).addPos(0.0, 0.0, turn, 150).hold(700).addPos(0.0, 0.0, 0.0, 150))
               .addBus(
                  "BOLT_PULL",
                  new BusAnimationSequence()
                     .hold(350)
                     .addPos(0.0, 0.0, pullAmount, 250, BusAnimationKeyframe.IType.SIN_UP)
                     .hold(250)
                     .addPos(0.0, 0.0, 0.0, 200, BusAnimationKeyframe.IType.LINEAR)
               )
               .addBus(
                  "LIFT",
                  new BusAnimationSequence()
                     .hold(600)
                     .addPos(-3.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_DOWN)
                     .hold(300)
                     .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus("BULLET", new BusAnimationSequence().setPos(-100.0, 0.0, 0.0));
         case RELOAD:
            return new BusAnimation()
               .addBus("BOLT_TURN", new BusAnimationSequence().addPos(0.0, 0.0, turn, 150).holdUntil(2000).addPos(0.0, 0.0, 0.0, 150))
               .addBus(
                  "BOLT_PULL",
                  new BusAnimationSequence()
                     .hold(100)
                     .addPos(0.0, 0.0, -1.5, 250, BusAnimationKeyframe.IType.SIN_UP)
                     .holdUntil(1800)
                     .addPos(0.0, 0.0, 0.0, 200, BusAnimationKeyframe.IType.LINEAR)
               )
               .addBus(
                  "BULLET",
                  new BusAnimationSequence()
                     .setPos(-100.0, 0.0, 0.0)
                     .holdUntil(1200)
                     .setPos(0.0, 0.0, 0.0)
                     .hold(600)
                     .addPos(0.0, 0.1875, 1.5, 200, BusAnimationKeyframe.IType.LINEAR)
               )
               .addBus(
                  "LIFT",
                  new BusAnimationSequence()
                     .hold(200)
                     .addPos(30.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
                     .holdUntil(1200)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus("SHOW_CLIP", new BusAnimationSequence().setPos(1.0, 1.0, 1.0))
               .addBus(
                  "CLIP",
                  new BusAnimationSequence()
                     .setPos(2.0, -3.0, 0.0)
                     .hold(250)
                     .addPos(0.5, 1.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(400)
                     .addPos(-0.5, 0.5, 0.0, 150)
                     .addPos(-3.0, -3.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "BULLETS",
                  new BusAnimationSequence()
                     .setPos(2.0, -3.0, 0.0)
                     .hold(250)
                     .addPos(0.5, 1.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(150)
                     .addPos(0.0, -1.5, 0.0, 250, BusAnimationKeyframe.IType.SIN_DOWN)
               );
         case JAMMED:
            return new BusAnimation()
               .addBus(
                  "LIFT",
                  new BusAnimationSequence()
                     .hold(250)
                     .addPos(-15.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
                     .holdUntil(1650)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus("BOLT_TURN", new BusAnimationSequence().hold(250).addPos(0.0, 0.0, turn, 150).holdUntil(1250).addPos(0.0, 0.0, 0.0, 150))
               .addBus(
                  "BOLT_PULL",
                  new BusAnimationSequence()
                     .hold(350)
                     .addPos(0.0, 0.0, pullAmount, 250, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, 0.0, 0.0, 200, BusAnimationKeyframe.IType.LINEAR)
                     .addPos(0.0, 0.0, pullAmount, 250, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, 0.0, 0.0, 200, BusAnimationKeyframe.IType.LINEAR)
               );
         case INSPECT:
            return new BusAnimation()
               .addBus(
                  "LIFT",
                  new BusAnimationSequence()
                     .hold(350)
                     .addPos(-3.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_DOWN)
                     .holdUntil(1050)
                     .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus("BOLT_TURN", new BusAnimationSequence().addPos(0.0, 0.0, turn, 150).holdUntil(1050).addPos(0.0, 0.0, 0.0, 150))
               .addBus(
                  "BOLT_PULL",
                  new BusAnimationSequence()
                     .hold(100)
                     .addPos(0.0, 0.0, -1.0, 250, BusAnimationKeyframe.IType.SIN_UP)
                     .hold(500)
                     .addPos(0.0, 0.0, 0.0, 200, BusAnimationKeyframe.IType.LINEAR)
               )
               .addBus(
                  "BULLET",
                  mag == 0
                     ? new BusAnimationSequence().setPos(-100.0, 0.0, 0.0)
                     : new BusAnimationSequence()
                        .setPos(0.0, 0.1875, 1.5)
                        .hold(100)
                        .addPos(0.0, 0.125, 0.5, 250, BusAnimationKeyframe.IType.SIN_UP)
                        .hold(500)
                        .addPos(0.0, 0.1875, 1.5, 200, BusAnimationKeyframe.IType.LINEAR)
               );
         default:
            return null;
      }
   };

   public static void initConfig() {
      ServerConfig.configMap.put("GUN_CARBINE_DAMAGE", GUN_CARBINE_DAMAGE);
      ServerConfig.configMap.put("GUN_CARBINE_BAYONET_DAMAGE", GUN_CARBINE_BAYONET_DAMAGE);
      ServerConfig.configMap.put("GUN_MINIGUN_DAMAGE", GUN_MINIGUN_DAMAGE);
      ServerConfig.configMap.put("GUN_LACUNAE_DAMAGE", GUN_LACUNAE_DAMAGE);
      ServerConfig.configMap.put("GUN_MINIGUN_DUAL_LEFT_DAMAGE", GUN_MINIGUN_DUAL_LEFT_DAMAGE);
      ServerConfig.configMap.put("GUN_MINIGUN_DUAL_RIGHT_DAMAGE", GUN_MINIGUN_DUAL_RIGHT_DAMAGE);
      ServerConfig.configMap.put("GUN_SOUTH_STAR_DAMAGE", GUN_SOUTH_STAR_DAMAGE);
      ServerConfig.configMap.put("GUN_SOUTH_STAR_BAYONET_DAMAGE", GUN_SOUTH_STAR_BAYONET_DAMAGE);
   }

   public static void init() {
      SpentCasing casing762 = new SpentCasing(SpentCasing.CasingType.BOTTLENECK).setColor(15450974);
      r762_sp = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.R762_SP)
         .setCasing(ItemEnums.EnumCasingType.SMALL, 6)
         .setCasing(casing762.clone().register("r762"));
      r762_fmj = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.R762_FMJ)
         .setCasing(ItemEnums.EnumCasingType.SMALL, 6)
         .setDamage(0.8F)
         .setThresholdNegation(5.0F)
         .setArmorPiercing(0.1F)
         .setCasing(casing762.clone().register("r762fmj"));
      r762_jhp = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.R762_JHP)
         .setCasing(ItemEnums.EnumCasingType.SMALL, 6)
         .setDamage(1.5F)
         .setHeadshot(1.5F)
         .setArmorPiercing(-0.25F)
         .setCasing(casing762.clone().register("r762jhp"));
      r762_ap = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.R762_AP)
         .setCasing(ItemEnums.EnumCasingType.SMALL_STEEL, 6)
         .setDoesPenetrate(true)
         .setDamageFalloffByPen(false)
         .setDamage(1.25F)
         .setThresholdNegation(12.5F)
         .setArmorPiercing(0.15F)
         .setCasing(casing762.clone().setColor(4079166).register("r762ap"));
      r762_du = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.R762_DU)
         .setCasing(ItemEnums.EnumCasingType.SMALL_STEEL, 6)
         .setDoesPenetrate(true)
         .setDamageFalloffByPen(false)
         .setDamage(1.5F)
         .setThresholdNegation(15.0F)
         .setArmorPiercing(0.25F)
         .setCasing(casing762.clone().setColor(4079166).register("r762du"));
      r762_he = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.R762_HE)
         .setCasing(ItemEnums.EnumCasingType.SMALL_STEEL, 6)
         .setWear(3.0F)
         .setDamage(1.75F)
         .setOnImpact(LAMBDA_TINY_EXPLODE)
         .setCasing(casing762.clone().setColor(4079166).register("r762he"));
      energy_lacunae = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.CAPACITOR)
         .setCasing(new ItemStack(ModItems.ingot_polymer, 2), 160)
         .setupDamageClass(DamageResistanceHandler.DamageClass.LASER)
         .setBeam()
         .setReloadCount(40)
         .setSpread(0.0F)
         .setLife(5)
         .setRenderRotations(false)
         .setOnBeamImpact(BulletConfig.LAMBDA_STANDARD_BEAM_HIT);
      energy_lacunae_overcharge = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.CAPACITOR_OVERCHARGE)
         .setCasing(new ItemStack(ModItems.ingot_polymer, 2), 160)
         .setupDamageClass(DamageResistanceHandler.DamageClass.LASER)
         .setBeam()
         .setReloadCount(40)
         .setSpread(0.0F)
         .setLife(5)
         .setRenderRotations(false)
         .setDoesPenetrate(true)
         .setOnBeamImpact(BulletConfig.LAMBDA_STANDARD_BEAM_HIT);
      energy_lacunae_ir = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.CAPACITOR_IR)
         .setCasing(new ItemStack(ModItems.ingot_polymer, 2), 160)
         .setupDamageClass(DamageResistanceHandler.DamageClass.FIRE)
         .setBeam()
         .setReloadCount(40)
         .setSpread(0.0F)
         .setLife(5)
         .setRenderRotations(false)
         .setOnBeamImpact(XFactoryEnergy.LAMBDA_IR_HIT);
      ModItems.gun_carbine = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.A_SIDE,
            new GunConfig()
               .dura(3000.0F)
               .draw(10)
               .inspect(31)
               .reloadSequential(true)
               .crosshair(Crosshair.CIRCLE)
               .smoke(LAMBDA_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_CARBINE_DAMAGE)
                     .delay(5)
                     .dry(15)
                     .spread(0.0F)
                     .reload(30, 0, 15, 0)
                     .jam(60)
                     .sound("hbm:weapon.fire.blackPowder", 1.0F, 1.0F)
                     .mag(new MagazineFullReload(0, 14).addConfigs(new BulletConfig[]{r762_sp, r762_fmj, r762_jhp, r762_ap, r762_du, r762_he}))
                     .offset(1.0, -0.15625, -0.25)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_CARBINE)
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_CARBINE_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_CARBINE)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.R762_SP, 14)
         .setUnlocalizedName("gun_carbine");
      ModItems.gun_minigun = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.A_SIDE,
            new GunConfig()
               .dura(50000.0F)
               .draw(20)
               .inspect(20)
               .crosshair(Crosshair.L_CIRCLE)
               .smoke(LAMBDA_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_MINIGUN_DAMAGE)
                     .delay(1)
                     .auto(true)
                     .dry(15)
                     .spread(0.01F)
                     .sound("hbm:weapon.calShoot", 1.0F, 1.0F)
                     .mag(new MagazineBelt().addConfigs(r762_sp, r762_fmj, r762_jhp, r762_ap, r762_du, r762_he))
                     .offset(1.0, -0.15625, -0.25)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_MINIGUN)
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_MINIGUN_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_MINIGUN)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.R762_FMJ, 30)
         .setUnlocalizedName("gun_minigun");
      ModItems.gun_minigun_lacunae = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.LEGENDARY,
            new GunConfig()
               .dura(50000.0F)
               .draw(20)
               .inspect(20)
               .crosshair(Crosshair.L_CIRCLE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_LACUNAE_DAMAGE)
                     .delay(1)
                     .auto(true)
                     .dry(15)
                     .reload(15)
                     .spread(0.01F)
                     .sound("hbm:weapon.fire.laserGatling", 1.0F, 1.0F)
                     .mag(new MagazineFullReload(0, 200).addConfigs(new BulletConfig[]{energy_lacunae, energy_lacunae_overcharge, energy_lacunae_ir}))
                     .offset(1.0, -0.15625, -0.25)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_LACUNAE)
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_MINIGUN_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_MINIGUN)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.CAPACITOR, 15)
         .setUnlocalizedName("gun_minigun_lacunae");
      ModItems.gun_minigun_dual = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.DEBUG,
            new GunConfig()
               .dura(50000.0F)
               .draw(20)
               .inspect(20)
               .crosshair(Crosshair.L_CIRCLE)
               .smoke(LAMBDA_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_MINIGUN_DUAL_LEFT_DAMAGE)
                     .delay(1)
                     .auto(true)
                     .dry(15)
                     .spread(0.01F)
                     .sound("hbm:weapon.calShoot", 1.0F, 1.0F)
                     .mag(new MagazineBelt().addConfigs(r762_sp, r762_fmj, r762_jhp, r762_ap, r762_du, r762_he))
                     .offset(1.0, -0.15625, 0.25)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_MINIGUN)
               )
               .pp(Lego.LAMBDA_STANDARD_CLICK_PRIMARY)
               .pr(Lego.LAMBDA_STANDARD_RELOAD)
               .decider(GunStateDecider.LAMBDA_STANDARD_DECIDER)
               .anim(LAMBDA_MINIGUN_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_MINIGUN_DUAL),
            new GunConfig()
               .dura(50000.0F)
               .draw(20)
               .inspect(20)
               .crosshair(Crosshair.L_CIRCLE)
               .smoke(LAMBDA_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_MINIGUN_DUAL_RIGHT_DAMAGE)
                     .delay(1)
                     .auto(true)
                     .dry(15)
                     .spread(0.01F)
                     .sound("hbm:weapon.calShoot", 1.0F, 1.0F)
                     .mag(new MagazineBelt().addConfigs(r762_sp, r762_fmj, r762_jhp, r762_ap, r762_du, r762_he))
                     .offset(1.0, -0.15625, -0.25)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_MINIGUN)
               )
               .ps(Lego.LAMBDA_STANDARD_CLICK_PRIMARY)
               .pr(Lego.LAMBDA_STANDARD_RELOAD)
               .decider(LAMBDA_SECOND_MINIGUN)
               .anim(LAMBDA_MINIGUN_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_MINIGUN_DUAL)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.R762_SP, 50)
         .setUnlocalizedName("gun_minigun_dual");
      ModItems.gun_mas36 = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.LEGENDARY,
            new GunConfig()
               .dura(5000.0F)
               .draw(20)
               .inspect(31)
               .reloadSequential(true)
               .crosshair(Crosshair.CIRCLE)
               .smoke(LAMBDA_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_SOUTH_STAR_DAMAGE)
                     .delay(25)
                     .dry(25)
                     .spread(0.0F)
                     .reload(43)
                     .jam(43)
                     .sound("hbm:weapon.fire.rifleHeavy", 1.0F, 1.0F)
                     .mag(new MagazineFullReload(0, 7).addConfigs(new BulletConfig[]{r762_sp, r762_fmj, r762_jhp, r762_ap, r762_du, r762_he}))
                     .offset(1.0, -0.09375, -0.25)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_CARBINE)
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_MAS36_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_MAS36)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.R762_AP, 14)
         .setUnlocalizedName("gun_mas36");
   }
}
