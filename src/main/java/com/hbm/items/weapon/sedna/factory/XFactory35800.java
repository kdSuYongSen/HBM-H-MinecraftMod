package com.hbm.items.weapon.sedna.factory;

import com.hbm.config.RunningConfig;
import com.hbm.config.ServerConfig;
import com.hbm.entity.effect.EntityFireLingering;
import com.hbm.entity.projectile.EntityBulletBeamBase;
import com.hbm.extprop.HbmLivingProps;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.Crosshair;
import com.hbm.items.weapon.sedna.GunConfig;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.Receiver;
import com.hbm.items.weapon.sedna.mags.MagazineFullReload;
import com.hbm.particle.SpentCasing;
import com.hbm.render.anim.AnimationEnums;
import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationKeyframe;
import com.hbm.render.anim.BusAnimationSequence;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;

public class XFactory35800 {
   public static RunningConfig.ConfigWrapper<Float> GUN_ABERRATOR_DAMAGE = new RunningConfig.ConfigWrapper<>(100.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_EOTT_LEFT_DAMAGE = new RunningConfig.ConfigWrapper<>(100.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_EOTT_RIGHT_DAMAGE = new RunningConfig.ConfigWrapper<>(100.0F);
   public static BulletConfig p35800;
   public static BulletConfig p35800_bl;
   public static BiConsumer<EntityBulletBeamBase, MovingObjectPosition> LAMBDA_BLACK_IMPACT = (bullet, mop) -> {
      if (mop.typeOfHit == MovingObjectType.ENTITY) {
         Entity hit = mop.entityHit;
         if (hit instanceof EntityLivingBase) {
            HbmLivingProps.getData((EntityLivingBase)hit).blackFire += 200;
         }
      }

      if (mop.typeOfHit == MovingObjectType.BLOCK) {
         EntityFireLingering fire = new EntityFireLingering(bullet.worldObj).setArea(7.5F, 2.0F).setDuration(200).setType(EntityFireLingering.TYPE_BLACK);
         fire.setPosition(mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord);
         bullet.worldObj.spawnEntityInWorld(fire);
      }

      BulletConfig.LAMBDA_STANDARD_BEAM_HIT.accept(bullet, mop);
   };
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_RECOIL_ABERRATOR = (stack, ctx) -> ItemGunBaseNT.setupRecoil(
      10.0F, (float)(ctx.getPlayer().getRNG().nextGaussian() * 1.5)
   );
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_ABERRATOR = (stack, type) -> {
      boolean aim = ItemGunBaseNT.getIsAiming(stack);
      int ammo = ((ItemGunBaseNT)stack.getItem()).getConfig(stack, 0).getReceivers(stack)[0].getMagazine(stack).getAmount(stack, null);
      switch (type) {
         case EQUIP:
            return new BusAnimation()
               .addBus("EQUIP", new BusAnimationSequence().addPos(360.0, 0.0, 0.0, 0).addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL))
               .addBus("RISE", new BusAnimationSequence().addPos(0.0, -3.0, 0.0, 0).addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL));
         case CYCLE:
            return new BusAnimation()
               .addBus(
                  "RECOIL",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 50)
                     .addPos(aim ? -15.0 : -25.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "SIGHT",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 50)
                     .addPos(aim ? 5.0 : 15.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "SLIDE",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 50)
                     .addPos(0.0, 0.0, -1.125, 50, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, -1.125, 50)
                     .addPos(0.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  ammo <= 1 ? "NULL" : "BULLET",
                  new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 150).addPos(0.0, 0.375, 1.125, 150, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "HAMMER",
                  new BusAnimationSequence()
                     .addPos(45.0, 0.0, 0.0, 50)
                     .addPos(-45.0, 0.0, -1.125, 50, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(-20.0, 0.0, -1.125, 50)
                     .addPos(0.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_UP)
               );
         case CYCLE_DRY:
            return new BusAnimation()
               .addBus(
                  "RECOIL",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 700)
                     .addPos(-5.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "SLIDE",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 550)
                     .addPos(0.0, 0.0, -1.125, 150, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, -1.125, 50)
                     .addPos(0.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "HAMMER",
                  new BusAnimationSequence()
                     .addPos(45.0, 0.0, 0.0, 50)
                     .addPos(45.0, 0.0, 0.0, 500)
                     .addPos(-45.0, 0.0, -1.125, 150, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(-20.0, 0.0, -1.125, 50)
                     .addPos(0.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_UP)
               );
         case RELOAD:
            return new BusAnimation()
               .addBus(
                  "ROLL",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 20.0, 150, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 20.0, 50)
                     .addPos(0.0, 0.0, -45.0, 150, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "MAG",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 350)
                     .addPos(0.0, -2.0, 0.0, 0)
                     .addPos(-15.0, -5.0, 0.0, 350)
                     .addPos(-15.0, 0.0, 0.0, 0)
                     .addPos(-15.0, 0.0, 0.0, 700)
                     .addPos(3.0, 3.0, 0.0, 0)
                     .addPos(0.0, -2.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, -2.0, 0.0, 50)
                     .addPos(0.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_DOWN)
               )
               .addBus("MAGROLL", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 350).addPos(0.0, 0.0, -180.0, 250).addPos(0.0, 0.0, 0.0, 0))
               .addBus(
                  "EQUIP",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 750)
                     .addPos(5.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(-190.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(-190.0, 0.0, 0.0, 450)
                     .addPos(-360.0, 0.0, 0.0, 350, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 0)
               )
               .addBus(
                  "RECOIL",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 2350)
                     .addPos(-5.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "SLIDE",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 2200)
                     .addPos(0.0, 0.0, -1.125, 150, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, -1.125, 50)
                     .addPos(0.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "HAMMER",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 2250)
                     .addPos(-45.0, 0.0, -1.125, 100, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(-20.0, 0.0, -1.125, 50)
                     .addPos(0.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "BULLET",
                  new BusAnimationSequence()
                     .addPos(ammo > 0 ? 0.0 : -100.0, 0.0, 0.0, 0)
                     .addPos(ammo > 0 ? 0.0 : -100.0, 0.0, 0.0, 2400)
                     .addPos(0.0, 0.0, 0.0, 0)
                     .addPos(0.0, 0.375, 1.125, 150, BusAnimationKeyframe.IType.SIN_UP)
               );
         case INSPECT:
            return new BusAnimation()
               .addBus(
                  "EQUIP",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 0)
                     .addPos(-720.0, 0.0, 0.0, 1000, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(-720.0, 0.0, 0.0, 250)
                     .addPos(0.0, 0.0, 0.0, 1000, BusAnimationKeyframe.IType.SIN_FULL)
               );
         default:
            return null;
      }
   };

   public static void initConfig() {
      ServerConfig.configMap.put("GUN_ABERRATOR_DAMAGE", GUN_ABERRATOR_DAMAGE);
      ServerConfig.configMap.put("GUN_EOTT_LEFT_DAMAGE", GUN_EOTT_LEFT_DAMAGE);
      ServerConfig.configMap.put("GUN_EOTT_RIGHT_DAMAGE", GUN_EOTT_RIGHT_DAMAGE);
   }

   public static void init() {
      p35800 = new BulletConfig()
         .setItem(GunFactory.EnumAmmoSecret.P35_800)
         .setArmorPiercing(0.5F)
         .setThresholdNegation(50.0F)
         .setBeam()
         .setSpread(0.0F)
         .setLife(3)
         .setRenderRotations(false)
         .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT).setColor(13547406).register("35-800"))
         .setOnBeamImpact(BulletConfig.LAMBDA_STANDARD_BEAM_HIT);
      p35800_bl = new BulletConfig()
         .setItem(GunFactory.EnumAmmoSecret.P35_800_BL)
         .setArmorPiercing(0.5F)
         .setThresholdNegation(50.0F)
         .setBeam()
         .setSpread(0.0F)
         .setLife(3)
         .setRenderRotations(false)
         .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT).setColor(13547406).register("35-800"))
         .setOnBeamImpact(LAMBDA_BLACK_IMPACT);
      ModItems.gun_aberrator = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.SECRET,
            new GunConfig()
               .dura(2000.0F)
               .draw(10)
               .inspect(26)
               .crosshair(Crosshair.CIRCLE)
               .smoke(Lego.LAMBDA_STANDARD_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_ABERRATOR_DAMAGE)
                     .delay(13)
                     .dry(21)
                     .reload(51)
                     .sound("hbm:weapon.fire.aberrator", 1.0F, 1.0F)
                     .mag(new MagazineFullReload(0, 5).addConfigs(new BulletConfig[]{p35800, p35800_bl}))
                     .offset(0.75, -0.09375, -0.1875)
                     .canFire(Lego.LAMBDA_STANDARD_CAN_FIRE)
                     .fire(Lego.LAMBDA_NOWEAR_FIRE)
                     .recoil(LAMBDA_RECOIL_ABERRATOR)
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_ABERRATOR)
               .orchestra(Orchestras.ORCHESTRA_ABERRATOR)
         )
         .setUnlocalizedName("gun_aberrator");
      ModItems.gun_aberrator_eott = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.SECRET,
            new GunConfig()
               .dura(2000.0F)
               .draw(10)
               .inspect(26)
               .crosshair(Crosshair.CIRCLE)
               .smoke(Lego.LAMBDA_STANDARD_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_EOTT_LEFT_DAMAGE)
                     .spreadHipfire(0.0F)
                     .delay(13)
                     .dry(21)
                     .reload(51)
                     .sound("hbm:weapon.fire.aberrator", 1.0F, 1.0F)
                     .mag(new MagazineFullReload(0, 5).addConfigs(new BulletConfig[]{p35800, p35800_bl}))
                     .offset(0.75, -0.09375, 0.1875)
                     .canFire(Lego.LAMBDA_STANDARD_CAN_FIRE)
                     .fire(Lego.LAMBDA_NOWEAR_FIRE)
                     .recoil(LAMBDA_RECOIL_ABERRATOR)
               )
               .pp(Lego.LAMBDA_STANDARD_CLICK_PRIMARY)
               .pr(Lego.LAMBDA_STANDARD_RELOAD)
               .decider(GunStateDecider.LAMBDA_STANDARD_DECIDER)
               .anim(LAMBDA_ABERRATOR)
               .orchestra(Orchestras.ORCHESTRA_ABERRATOR),
            new GunConfig()
               .dura(2000.0F)
               .draw(10)
               .inspect(26)
               .crosshair(Crosshair.CIRCLE)
               .smoke(Lego.LAMBDA_STANDARD_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_EOTT_RIGHT_DAMAGE)
                     .spreadHipfire(0.0F)
                     .delay(13)
                     .dry(21)
                     .reload(51)
                     .sound("hbm:weapon.fire.aberrator", 1.0F, 1.0F)
                     .mag(new MagazineFullReload(1, 5).addConfigs(new BulletConfig[]{p35800, p35800_bl}))
                     .offset(0.75, -0.09375, -0.1875)
                     .canFire(Lego.LAMBDA_STANDARD_CAN_FIRE)
                     .fire(Lego.LAMBDA_NOWEAR_FIRE)
                     .recoil(LAMBDA_RECOIL_ABERRATOR)
               )
               .ps(Lego.LAMBDA_STANDARD_CLICK_PRIMARY)
               .pr(Lego.LAMBDA_STANDARD_RELOAD)
               .decider(GunStateDecider.LAMBDA_STANDARD_DECIDER)
               .anim(LAMBDA_ABERRATOR)
               .orchestra(Orchestras.ORCHESTRA_ABERRATOR)
         )
         .setUnlocalizedName("gun_aberrator_eott");
   }
}
