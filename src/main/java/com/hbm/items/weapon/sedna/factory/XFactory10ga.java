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
import com.hbm.items.weapon.sedna.mags.MagazineFullReload;
import com.hbm.particle.SpentCasing;
import com.hbm.render.anim.AnimationEnums;
import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationKeyframe;
import com.hbm.render.anim.BusAnimationSequence;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;

public class XFactory10ga {
   public static RunningConfig.ConfigWrapper<Float> GUN_DOUBLE_BARREL_DAMAGE = new RunningConfig.ConfigWrapper<>(30.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_SACRED_DRAGON_DAMAGE = new RunningConfig.ConfigWrapper<>(45.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_HERETIC_DAMAGE = new RunningConfig.ConfigWrapper<>(100.0F);
   public static BulletConfig g10;
   public static BulletConfig g10_shrapnel;
   public static BulletConfig g10_du;
   public static BulletConfig g10_slug;
   public static BulletConfig g10_explosive;
   public static BiConsumer<EntityBulletBaseMK4, MovingObjectPosition> LAMBDA_TINY_EXPLODE = (bullet, mop) -> {
      if (mop.typeOfHit != MovingObjectType.ENTITY || bullet.ticksExisted >= 3 || mop.entityHit != bullet.getThrower()) {
         Lego.tinyExplode(bullet, mop, 1.5F);
         bullet.setDead();
      }
   };
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_RECOIL_DOUBLE_BARREL = (stack, ctx) -> ItemGunBaseNT.setupRecoil(
      10.0F, (float)(ctx.getPlayer().getRNG().nextGaussian() * 1.5)
   );
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_DOUBLE_SECONDARY = (stack, ctx) -> {
      EntityLivingBase entity = ctx.entity;
      EntityPlayer player = ctx.getPlayer();
      Receiver rec = ctx.config.getReceivers(stack)[0];
      int index = ctx.configIndex;
      ItemGunBaseNT.GunState state = ItemGunBaseNT.getState(stack, index);
      if (state == ItemGunBaseNT.GunState.IDLE) {
         if (rec.getCanFire(stack).apply(stack, ctx)) {
            rec.getOnFire(stack).accept(stack, ctx);
            if (rec.getFireSound(stack) != null) {
               entity.worldObj
                  .playSoundEffect(entity.posX, entity.posY, entity.posZ, rec.getFireSound(stack), rec.getFireVolume(stack), rec.getFirePitch(stack));
            }

            ItemGunBaseNT.setState(stack, index, ItemGunBaseNT.GunState.COOLDOWN);
            ItemGunBaseNT.setTimer(stack, index, rec.getDelayAfterFire(stack));
         } else if (rec.getDoesDryFire(stack)) {
            ItemGunBaseNT.playAnimation(player, stack, AnimationEnums.GunAnimation.CYCLE_DRY, index);
            ItemGunBaseNT.setState(stack, index, rec.getRefireAfterDry(stack) ? ItemGunBaseNT.GunState.COOLDOWN : ItemGunBaseNT.GunState.DRAWING);
            ItemGunBaseNT.setTimer(stack, index, rec.getDelayAfterDryFire(stack));
         }
      }

      if (state == ItemGunBaseNT.GunState.RELOADING) {
         ItemGunBaseNT.setReloadCancel(stack, true);
      }
   };
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_DOUBLE_BARREL_ANIMS = (stack, type) -> {
      switch (type) {
         case EQUIP:
            return new BusAnimation()
               .addBus("EQUIP", new BusAnimationSequence().addPos(-60.0, 0.0, 0.0, 0).addPos(0.0, 0.0, -3.0, 500, BusAnimationKeyframe.IType.SIN_DOWN));
         case CYCLE:
            return new BusAnimation()
               .addBus("RECOIL", new BusAnimationSequence().addPos(0.0, 0.0, -1.0, 50).addPos(0.0, 0.0, 0.0, 250))
               .addBus("BUCKLE", new BusAnimationSequence().addPos(0.0, -60.0, 0.0, 50).addPos(0.0, 0.0, 0.0, 250));
         case RELOAD:
            return new BusAnimation()
               .addBus(
                  "TURN",
                  new BusAnimationSequence()
                     .addPos(0.0, 30.0, 0.0, 350, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 30.0, 0.0, 1150)
                     .addPos(0.0, 0.0, 0.0, 350, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "LEVER",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 250)
                     .addPos(0.0, 0.0, -90.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, -90.0, 1300)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "BARREL",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 300)
                     .addPos(60.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(60.0, 0.0, 0.0, 1150)
                     .addPos(0.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "LIFT",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 350)
                     .addPos(-5.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 700)
                     .addPos(-5.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(45.0, 0.0, 0.0, 150)
                     .addPos(45.0, 0.0, 0.0, 150)
                     .addPos(-5.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "SHELLS",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 450)
                     .addPos(0.0, 0.0, -2.5, 100)
                     .addPos(0.0, -5.0, -5.0, 350, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, -3.0, -2.0, 0)
                     .addPos(0.0, 0.0, -2.0, 250)
                     .addPos(0.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus("SHELL_FLIP", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 450).addPos(-360.0, 0.0, 0.0, 450).addPos(0.0, 0.0, 0.0, 0));
         case INSPECT:
            return new BusAnimation()
               .addBus(
                  "LEVER",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 250)
                     .addPos(0.0, 0.0, -90.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, -90.0, 800)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "BARREL",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 300)
                     .addPos(60.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(60.0, 0.0, 0.0, 650)
                     .addPos(0.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "LIFT",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 350)
                     .addPos(-5.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 200)
                     .addPos(-5.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(45.0, 0.0, 0.0, 150)
                     .addPos(45.0, 0.0, 0.0, 150)
                     .addPos(-5.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
               );
         default:
            return null;
      }
   };

   public static void initConfig() {
      ServerConfig.configMap.put("GUN_DOUBLE_BARREL_DAMAGE", GUN_DOUBLE_BARREL_DAMAGE);
      ServerConfig.configMap.put("GUN_SACRED_DRAGON_DAMAGE", GUN_SACRED_DRAGON_DAMAGE);
      ServerConfig.configMap.put("GUN_HERETIC_DAMAGE", GUN_HERETIC_DAMAGE);
   }

   public static void init() {
      float buckshotSpread = 0.035F;
      g10 = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.G10)
         .setCasing(ItemEnums.EnumCasingType.BUCKSHOT_ADVANCED, 4)
         .setProjectiles(10)
         .setDamage(0.1F)
         .setSpread(buckshotSpread)
         .setRicochetAngle(15.0F)
         .setThresholdNegation(5.0F)
         .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN).setColor(11873067, 7697781).setScale(1.0F).register("10GA"));
      g10_shrapnel = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.G10_SHRAPNEL)
         .setCasing(ItemEnums.EnumCasingType.BUCKSHOT_ADVANCED, 4)
         .setProjectiles(10)
         .setDamage(0.1F)
         .setSpread(buckshotSpread)
         .setRicochetAngle(90.0F)
         .setRicochetCount(15)
         .setThresholdNegation(5.0F)
         .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN).setColor(15064320, 7697781).setScale(1.0F).register("10GAShrapnel"));
      g10_du = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.G10_DU)
         .setCasing(ItemEnums.EnumCasingType.BUCKSHOT_ADVANCED, 4)
         .setProjectiles(10)
         .setDamage(0.25F)
         .setSpread(buckshotSpread)
         .setRicochetAngle(15.0F)
         .setThresholdNegation(10.0F)
         .setArmorPiercing(0.2F)
         .setDoesPenetrate(true)
         .setDamageFalloffByPen(false)
         .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN).setColor(5475667, 7697781).setScale(1.0F).register("10GADU"));
      g10_slug = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.G10_SLUG)
         .setCasing(ItemEnums.EnumCasingType.BUCKSHOT_ADVANCED, 4)
         .setRicochetAngle(15.0F)
         .setThresholdNegation(10.0F)
         .setArmorPiercing(0.1F)
         .setDoesPenetrate(true)
         .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN).setColor(8421504, 7697781).setScale(1.0F).register("10GASlug"));
      g10_explosive = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.G10_EXPLOSIVE)
         .setCasing(ItemEnums.EnumCasingType.BUCKSHOT_ADVANCED, 4)
         .setWear(3.0F)
         .setProjectiles(10)
         .setDamage(0.25F)
         .setSpread(buckshotSpread)
         .setCasing(new SpentCasing(SpentCasing.CasingType.SHOTGUN).setColor(16435523, 7697781).setScale(1.0F).register("10GAEXP"))
         .setOnImpact(LAMBDA_TINY_EXPLODE);
      ModItems.gun_double_barrel = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.SPECIAL,
            new GunConfig()
               .dura(1000.0F)
               .draw(10)
               .inspect(39)
               .crosshair(Crosshair.L_CIRCLE)
               .smoke(Lego.LAMBDA_STANDARD_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_DOUBLE_BARREL_DAMAGE)
                     .rounds(2)
                     .delay(10)
                     .reload(41)
                     .reloadOnEmpty(true)
                     .sound("hbm:weapon.fire.shotgun", 1.0F, 0.9F)
                     .mag(new MagazineFullReload(0, 2).addConfigs(new BulletConfig[]{g10, g10_shrapnel, g10_du, g10_slug, g10_explosive}))
                     .offset(0.75, -0.0625, -0.1875)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_DOUBLE_BARREL)
               )
               .setupStandardConfiguration()
               .ps(LAMBDA_DOUBLE_SECONDARY)
               .anim(LAMBDA_DOUBLE_BARREL_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_DOUBLE_BARREL)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.G10, 6)
         .setUnlocalizedName("gun_double_barrel");
      ModItems.gun_double_barrel_sacred_dragon = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.B_SIDE,
            new GunConfig()
               .dura(6000.0F)
               .draw(10)
               .inspect(39)
               .crosshair(Crosshair.L_CIRCLE)
               .smoke(Lego.LAMBDA_STANDARD_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_SACRED_DRAGON_DAMAGE)
                     .spreadAmmo(1.35F)
                     .rounds(2)
                     .delay(10)
                     .reload(41)
                     .reloadOnEmpty(true)
                     .sound("hbm:weapon.fire.shotgun", 1.0F, 0.9F)
                     .mag(new MagazineFullReload(0, 2).addConfigs(new BulletConfig[]{g10, g10_shrapnel, g10_du, g10_slug, g10_explosive}))
                     .offset(0.75, -0.0625, -0.1875)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_DOUBLE_BARREL)
               )
               .setupStandardConfiguration()
               .ps(LAMBDA_DOUBLE_SECONDARY)
               .anim(LAMBDA_DOUBLE_BARREL_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_DOUBLE_BARREL)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.G10_DU, 6)
         .setUnlocalizedName("gun_double_barrel_sacred_dragon");
      ModItems.gun_autoshotgun_heretic = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.DEBUG,
            new GunConfig()
               .draw(20)
               .inspect(65)
               .reloadSequential(true)
               .inspectCancel(false)
               .crosshair(Crosshair.L_CIRCLE)
               .hideCrosshair(false)
               .smoke(Lego.LAMBDA_STANDARD_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_HERETIC_DAMAGE)
                     .delay(3)
                     .auto(true)
                     .dryfireAfterAuto(true)
                     .reload(110)
                     .jam(19)
                     .sound("hbm:weapon.fire.shotgunAuto", 1.0F, 1.0F)
                     .mag(new MagazineFullReload(0, 250).addConfigs(new BulletConfig[]{g10, g10_shrapnel, g10_du, g10_slug, g10_explosive}))
                     .offset(0.75, -0.125, -0.25)
                     .canFire(Lego.LAMBDA_STANDARD_CAN_FIRE)
                     .fire(Lego.LAMBDA_NOWEAR_FIRE)
                     .recoil(XFactory12ga.LAMBDA_RECOIL_SEXY)
               )
               .setupStandardConfiguration()
               .anim(XFactory12ga.LAMBDA_SEXY_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_SHREDDER_SEXY)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.G10, 50)
         .setUnlocalizedName("gun_autoshotgun_heretic");
   }
}
