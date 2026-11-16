package com.hbm.items.weapon.sedna.factory;

import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.entity.projectile.EntityBulletBaseMK4CL;
import com.hbm.entity.projectile.EntityBulletBeamBase;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.EntityProcessorCrossSmooth;
import com.hbm.explosion.vanillant.standard.ExplosionEffectTiny;
import com.hbm.explosion.vanillant.standard.ExplosionEffectWeapon;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.interfaces.NotableComments;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.GunConfig;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.Receiver;
import com.hbm.items.weapon.sedna.mags.IMagazine;
import com.hbm.main.MainRegistry;
import com.hbm.particle.helper.BlackPowderCreator;
import com.hbm.render.anim.AnimationEnums;
import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationSequence;
import java.util.List;
import java.util.Random;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraftforge.common.util.ForgeDirection;

@NotableComments
public class Lego {
   public static final Random ANIM_RAND = new Random();
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_STANDARD_RELOAD = (stack, ctx) -> {
      EntityPlayer player = ctx.getPlayer();
      Receiver rec = ctx.config.getReceivers(stack)[0];
      ItemGunBaseNT.GunState state = ItemGunBaseNT.getState(stack, ctx.configIndex);
      if (state == ItemGunBaseNT.GunState.IDLE) {
         ItemGunBaseNT.setIsAiming(stack, false);
         IMagazine mag = rec.getMagazine(stack);
         if (mag.canReload(stack, ctx.inventory)) {
            int loaded = mag.getAmount(stack, ctx.inventory);
            mag.setAmountBeforeReload(stack, loaded);
            ItemGunBaseNT.setState(stack, ctx.configIndex, ItemGunBaseNT.GunState.RELOADING);
            ItemGunBaseNT.setTimer(stack, ctx.configIndex, rec.getReloadBeginDuration(stack) + (loaded <= 0 ? rec.getReloadCockOnEmptyPre(stack) : 0));
            ItemGunBaseNT.playAnimation(player, stack, AnimationEnums.GunAnimation.RELOAD, ctx.configIndex);
            if (ctx.config.getReloadChangesType(stack)) {
               mag.initNewType(stack, ctx.inventory);
            }
         } else {
            ItemGunBaseNT.playAnimation(player, stack, AnimationEnums.GunAnimation.INSPECT, ctx.configIndex);
            if (!ctx.config.getInspectCancel(stack)) {
               ItemGunBaseNT.setState(stack, ctx.configIndex, ItemGunBaseNT.GunState.DRAWING);
               ItemGunBaseNT.setTimer(stack, ctx.configIndex, ctx.config.getInspectDuration(stack));
            }
         }
      }
   };
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_STANDARD_CLICK_PRIMARY = (stack, ctx) -> clickReceiver(stack, ctx, 0);
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_STANDARD_CLICK_SECONDARY = (stack, ctx) -> {
      EntityLivingBase entity = ctx.entity;
      int index = ctx.configIndex;
      ItemGunBaseNT.GunState state = ItemGunBaseNT.getState(stack, index);
      if (state == ItemGunBaseNT.GunState.IDLE) {
         int mode = ItemGunBaseNT.getMode(stack, 0);
         ItemGunBaseNT.setMode(stack, index, 1 - mode);
         if (mode == 0) {
            entity.worldObj.playSoundEffect(entity.posX, entity.posY, entity.posZ, "hbm:weapon.switchmode1", 1.0F, 1.0F);
         } else {
            entity.worldObj.playSoundEffect(entity.posX, entity.posY, entity.posZ, "hbm:weapon.switchmode2", 1.0F, 1.0F);
         }
      }
   };
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_STANDARD_SMOKE = (stack, ctx) -> handleStandardSmoke(
      ctx.entity, stack, 2000, 0.025, 1.15, ctx.configIndex
   );
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_TOGGLE_AIM = (stack, ctx) -> ItemGunBaseNT.setIsAiming(
      stack, !ItemGunBaseNT.getIsAiming(stack)
   );
   public static BiFunction<ItemStack, ItemGunBaseNT.LambdaContext, Boolean> LAMBDA_STANDARD_CAN_FIRE = (stack, ctx) -> ctx.config.getReceivers(stack)[0]
         .getMagazine(stack)
         .getAmount(stack, ctx.inventory)
      > 0;
   public static BiFunction<ItemStack, ItemGunBaseNT.LambdaContext, Boolean> LAMBDA_SECOND_CAN_FIRE = (stack, ctx) -> ctx.config.getReceivers(stack)[1]
         .getMagazine(stack)
         .getAmount(stack, ctx.inventory)
      > 0;
   public static BiFunction<ItemStack, ItemGunBaseNT.LambdaContext, Boolean> LAMBDA_LOCKON_CAN_FIRE = (stack, ctx) -> ctx.config.getReceivers(stack)[0]
            .getMagazine(stack)
            .getAmount(stack, ctx.inventory)
         > 0
      && ItemGunBaseNT.getIsLockedOn(stack);
   public static BiFunction<ItemStack, ItemGunBaseNT.LambdaContext, Boolean> LAMBDA_DEBUG_CAN_FIRE = (stack, ctx) -> true;
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_STANDARD_FIRE = (stack, ctx) -> doStandardFire(
      stack, ctx, AnimationEnums.GunAnimation.CYCLE, 0, true
   );
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_SECOND_FIRE = (stack, ctx) -> doStandardFire(
      stack, ctx, AnimationEnums.GunAnimation.CYCLE, 1, true
   );
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_NOWEAR_FIRE = (stack, ctx) -> doStandardFire(
      stack, ctx, AnimationEnums.GunAnimation.CYCLE, 0, false
   );
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_LOCKON_FIRE = (stack, ctx) -> {
      doStandardFire(stack, ctx, AnimationEnums.GunAnimation.CYCLE, 0, true);
      ItemGunBaseNT.setIsLockedOn(stack, false);
   };
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_DEBUG_ANIMS = (stack, type) -> {
      switch (type) {
         case CYCLE:
            return new BusAnimation()
               .addBus("RECOIL", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 50).addPos(0.0, 0.0, -3.0, 50).addPos(0.0, 0.0, 0.0, 250))
               .addBus("HAMMER", new BusAnimationSequence().addPos(0.0, 0.0, 1.0, 50).addPos(0.0, 0.0, 1.0, 400).addPos(0.0, 0.0, 0.0, 200))
               .addBus("DRUM", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 450).addPos(0.0, 0.0, 1.0, 200));
         case CYCLE_DRY:
            return new BusAnimation()
               .addBus("HAMMER", new BusAnimationSequence().addPos(0.0, 0.0, 1.0, 50).addPos(0.0, 0.0, 1.0, 400).addPos(0.0, 0.0, 0.0, 200))
               .addBus("DRUM", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 450).addPos(0.0, 0.0, 1.0, 200));
         case EQUIP:
            return new BusAnimation().addBus("ROTATE", new BusAnimationSequence().addPos(-360.0, 0.0, 0.0, 350));
         case RELOAD:
            return new BusAnimation()
               .addBus(
                  "RELAOD_TILT",
                  new BusAnimationSequence()
                     .addPos(-15.0, 0.0, 0.0, 100)
                     .addPos(65.0, 0.0, 0.0, 100)
                     .addPos(45.0, 0.0, 0.0, 50)
                     .addPos(0.0, 0.0, 0.0, 200)
                     .addPos(0.0, 0.0, 0.0, 1450)
                     .addPos(-80.0, 0.0, 0.0, 100)
                     .addPos(-80.0, 0.0, 0.0, 100)
                     .addPos(0.0, 0.0, 0.0, 200)
               )
               .addBus(
                  "RELOAD_CYLINDER",
                  new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 200).addPos(90.0, 0.0, 0.0, 100).addPos(90.0, 0.0, 0.0, 1700).addPos(0.0, 0.0, 0.0, 70)
               )
               .addBus(
                  "RELOAD_LIFT",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 350)
                     .addPos(-45.0, 0.0, 0.0, 250)
                     .addPos(-45.0, 0.0, 0.0, 350)
                     .addPos(-15.0, 0.0, 0.0, 200)
                     .addPos(-15.0, 0.0, 0.0, 1050)
                     .addPos(0.0, 0.0, 0.0, 100)
               )
               .addBus("RELOAD_JOLT", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 600).addPos(2.0, 0.0, 0.0, 50).addPos(0.0, 0.0, 0.0, 100))
               .addBus(
                  "RELOAD_BULLETS",
                  new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 650).addPos(10.0, 0.0, 0.0, 300).addPos(10.0, 0.0, 0.0, 200).addPos(0.0, 0.0, 0.0, 700)
               )
               .addBus("RELOAD_BULLETS_CON", new BusAnimationSequence().addPos(1.0, 0.0, 0.0, 0).addPos(1.0, 0.0, 0.0, 950).addPos(0.0, 0.0, 0.0, 1));
         case INSPECT:
         case JAMMED:
            return new BusAnimation()
               .addBus(
                  "RELAOD_TILT",
                  new BusAnimationSequence()
                     .addPos(-15.0, 0.0, 0.0, 100)
                     .addPos(65.0, 0.0, 0.0, 100)
                     .addPos(45.0, 0.0, 0.0, 50)
                     .addPos(0.0, 0.0, 0.0, 200)
                     .addPos(0.0, 0.0, 0.0, 200)
                     .addPos(-80.0, 0.0, 0.0, 100)
                     .addPos(-80.0, 0.0, 0.0, 100)
                     .addPos(0.0, 0.0, 0.0, 200)
               )
               .addBus(
                  "RELOAD_CYLINDER",
                  new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 200).addPos(90.0, 0.0, 0.0, 100).addPos(90.0, 0.0, 0.0, 450).addPos(0.0, 0.0, 0.0, 70)
               );
         default:
            return null;
      }
   };

   public static void clickReceiver(ItemStack stack, ItemGunBaseNT.LambdaContext ctx, int receiver) {
      EntityLivingBase entity = ctx.entity;
      EntityPlayer player = ctx.getPlayer();
      Receiver rec = ctx.config.getReceivers(stack)[receiver];
      int index = ctx.configIndex;
      ItemGunBaseNT.GunState state = ItemGunBaseNT.getState(stack, index);
      if (state == ItemGunBaseNT.GunState.IDLE) {
         if (rec.getCanFire(stack).apply(stack, ctx)) {
            rec.getOnFire(stack).accept(stack, ctx);
            if (rec.getFireSound(stack) != null) {
               entity.worldObj
                  .playSoundEffect(entity.posX, entity.posY, entity.posZ, rec.getFireSound(stack), rec.getFireVolume(stack), rec.getFirePitch(stack));
            }

            int remaining = rec.getRoundsPerCycle(stack) - 1;

            for (int i = 0; i < remaining; i++) {
               if (rec.getCanFire(stack).apply(stack, ctx)) {
                  rec.getOnFire(stack).accept(stack, ctx);
               }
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
   }

   public static void handleStandardSmoke(EntityLivingBase entity, ItemStack stack, int smokeDuration, double alphaDecay, double widthGrowth, int index) {
      ItemGunBaseNT gun = (ItemGunBaseNT)stack.getItem();
      long lastShot = gun.lastShot[index];
      List<ItemGunBaseNT.SmokeNode> smokeNodes = gun.getConfig(stack, index).smokeNodes;
      boolean smoking = lastShot + smokeDuration > System.currentTimeMillis();
      if (!smoking && !smokeNodes.isEmpty()) {
         smokeNodes.clear();
      }

      if (smoking) {
         Vec3 prev = Vec3.createVectorHelper(-entity.motionX, -entity.motionY, -entity.motionZ);
         prev.rotateAroundY((float)(entity.rotationYaw * Math.PI / 180.0));
         double accel = 15.0;
         double side = (entity.rotationYaw - entity.prevRotationYawHead) * 0.1;
         double waggle = 0.025;

         for (ItemGunBaseNT.SmokeNode node : smokeNodes) {
            node.forward = node.forward + (-prev.zCoord * accel + entity.worldObj.rand.nextGaussian() * waggle);
            node.lift = node.lift + (prev.yCoord + 1.5);
            node.side = node.side + (prev.xCoord * accel + entity.worldObj.rand.nextGaussian() * waggle + side);
            if (node.alpha > 0.0) {
               node.alpha -= alphaDecay;
            }

            node.width *= widthGrowth;
         }

         double alpha = (double)(System.currentTimeMillis() - lastShot) / smokeDuration;
         alpha = (1.0 - alpha) * 0.5;
         if (ItemGunBaseNT.getState(stack, index) == ItemGunBaseNT.GunState.RELOADING || smokeNodes.size() == 0) {
            alpha = 0.0;
         }

         smokeNodes.add(new ItemGunBaseNT.SmokeNode(alpha));
      }
   }

   public static void doStandardFire(ItemStack stack, ItemGunBaseNT.LambdaContext ctx, AnimationEnums.GunAnimation anim, int receiver, boolean calcWear) {
      EntityLivingBase entity = ctx.entity;
      EntityPlayer player = ctx.getPlayer();
      int index = ctx.configIndex;
      if (anim != null) {
         ItemGunBaseNT.playAnimation(player, stack, anim, ctx.configIndex);
      }

      boolean aim = ItemGunBaseNT.getIsAiming(stack);
      Receiver primary = ctx.config.getReceivers(stack)[receiver];
      IMagazine mag = primary.getMagazine(stack);
      BulletConfig config = (BulletConfig)mag.getType(stack, ctx.inventory);
      Vec3 offset = ItemGunBaseNT.getIsAiming(stack) ? primary.getProjectileOffsetScoped(stack) : primary.getProjectileOffset(stack);
      double forwardOffset = offset.xCoord;
      double heightOffset = offset.yCoord;
      double sideOffset = offset.zCoord;
      int projectiles = config.projectilesMin;
      if (config.projectilesMax > config.projectilesMin) {
         projectiles += entity.getRNG().nextInt(config.projectilesMax - config.projectilesMin + 1);
      }

      projectiles = (int)(projectiles * primary.getSplitProjectiles(stack));

      for (int i = 0; i < projectiles; i++) {
         float damage = calcDamage(ctx, stack, primary, calcWear, index);
         float spread = calcSpread(ctx, stack, primary, config, calcWear, index, aim);
         if (config.pType == BulletConfig.ProjectileType.BULLET) {
            EntityBulletBaseMK4 mk4 = new EntityBulletBaseMK4(entity, config, damage, spread, sideOffset, heightOffset, forwardOffset);
            if (ItemGunBaseNT.getIsLockedOn(stack)) {
               mk4.lockonTarget = entity.worldObj.getEntityByID(ItemGunBaseNT.getLockonTarget(stack));
            }

            if (i == 0 && config.blackPowder) {
               BlackPowderCreator.composeEffect(
                  entity.worldObj, mk4.posX, mk4.posY, mk4.posZ, mk4.motionX, mk4.motionY, mk4.motionZ, 10, 0.25F, 0.5F, 10, 0.25F
               );
            }

            entity.worldObj.spawnEntityInWorld(mk4);
         } else if (config.pType == BulletConfig.ProjectileType.BULLET_CHUNKLOADING) {
            EntityBulletBaseMK4CL mk4x = new EntityBulletBaseMK4CL(entity, config, damage, spread, sideOffset, heightOffset, forwardOffset);
            if (ItemGunBaseNT.getIsLockedOn(stack)) {
               mk4x.lockonTarget = entity.worldObj.getEntityByID(ItemGunBaseNT.getLockonTarget(stack));
            }

            if (i == 0 && config.blackPowder) {
               BlackPowderCreator.composeEffect(
                  entity.worldObj, mk4x.posX, mk4x.posY, mk4x.posZ, mk4x.motionX, mk4x.motionY, mk4x.motionZ, 10, 0.25F, 0.5F, 10, 0.25F
               );
            }

            entity.worldObj.spawnEntityInWorld(mk4x);
         } else if (config.pType == BulletConfig.ProjectileType.BEAM) {
            EntityBulletBeamBase mk4xx = new EntityBulletBeamBase(entity, config, damage, spread, sideOffset, heightOffset, forwardOffset);
            entity.worldObj.spawnEntityInWorld(mk4xx);
         }
      }

      if (player != null) {
         player.addStat(MainRegistry.statBullets, 1);
      }

      mag.useUpAmmo(stack, ctx.inventory, 1);
      if (calcWear) {
         ItemGunBaseNT.setWear(stack, index, Math.min(ItemGunBaseNT.getWear(stack, index) + config.wear, ctx.config.getDurability(stack)));
      }
   }

   public static float getStandardWearSpread(ItemStack stack, GunConfig config, int index) {
      float percent = ItemGunBaseNT.getWear(stack, index) / config.getDurability(stack);
      return percent < 0.5F ? 0.0F : (percent - 0.5F) * 2.0F;
   }

   public static float getStandardWearDamage(ItemStack stack, GunConfig config, int index) {
      float percent = ItemGunBaseNT.getWear(stack, index) / config.getDurability(stack);
      return percent < 0.75F ? 1.0F : 1.0F - (percent - 0.75F) * 2.0F;
   }

   public static float calcDamage(ItemGunBaseNT.LambdaContext ctx, ItemStack stack, Receiver primary, boolean calcWear, int index) {
      return primary.getBaseDamage(stack) * (calcWear ? getStandardWearDamage(stack, ctx.config, index) : 1.0F);
   }

   public static float calcSpread(
      ItemGunBaseNT.LambdaContext ctx, ItemStack stack, Receiver primary, BulletConfig config, boolean calcWear, int index, boolean aim
   ) {
      float spreadInnate = primary.getInnateSpread(stack);
      float spreadAmmo = config.spread * primary.getAmmoSpread(stack);
      float spreadHipfire = aim ? 0.0F : primary.getHipfireSpread(stack);
      float spreadWear = !calcWear ? 0.0F : getStandardWearSpread(stack, ctx.config, index) * primary.getDurabilitySpread(stack);
      return spreadInnate + spreadAmmo + spreadHipfire + spreadWear;
   }

   public static void standardExplode(EntityBulletBaseMK4 bullet, MovingObjectPosition mop, float range) {
      standardExplode(bullet, mop, range, 1.0F);
   }

   public static void standardExplode(EntityBulletBaseMK4 bullet, MovingObjectPosition mop, float range, float damageMod) {
      ExplosionVNT vnt = new ExplosionVNT(bullet.worldObj, mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord, range, bullet.getThrower());
      vnt.setEntityProcessor(
         new EntityProcessorCrossSmooth(1.0, bullet.damage * damageMod).setupPiercing(bullet.config.armorThresholdNegation, bullet.config.armorPiercingPercent)
      );
      vnt.setPlayerProcessor(new PlayerProcessorStandard());
      vnt.setSFX(new ExplosionEffectWeapon(10, 2.5F, 1.0F));
      vnt.explode();
   }

   public static void tinyExplode(EntityBulletBaseMK4 bullet, MovingObjectPosition mop, float range) {
      tinyExplode(bullet, mop, range, 1.0F);
   }

   public static void tinyExplode(EntityBulletBaseMK4 bullet, MovingObjectPosition mop, float range, float damageMod) {
      ForgeDirection dir = ForgeDirection.getOrientation(mop.sideHit);
      double x = mop.hitVec.xCoord + dir.offsetX * 0.25;
      double y = mop.hitVec.yCoord + dir.offsetY * 0.25;
      double z = mop.hitVec.zCoord + dir.offsetZ * 0.25;
      ExplosionVNT vnt = new ExplosionVNT(bullet.worldObj, x, y, z, range, bullet.getThrower());
      vnt.setEntityProcessor(
         new EntityProcessorCrossSmooth(0.5, bullet.damage * damageMod)
            .setupPiercing(bullet.config.armorThresholdNegation, bullet.config.armorPiercingPercent)
            .setKnockback(0.25)
      );
      vnt.setPlayerProcessor(new PlayerProcessorStandard());
      vnt.setSFX(new ExplosionEffectTiny());
      vnt.explode();
   }
}
