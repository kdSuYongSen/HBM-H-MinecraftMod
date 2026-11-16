package com.hbm.items.weapon.sedna.factory;

import com.hbm.config.RunningConfig;
import com.hbm.config.ServerConfig;
import com.hbm.entity.effect.EntityFireLingering;
import com.hbm.entity.logic.EntityC130;
import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.BlockAllocatorStandard;
import com.hbm.explosion.vanillant.standard.BlockProcessorStandard;
import com.hbm.explosion.vanillant.standard.EntityProcessorCrossSmooth;
import com.hbm.explosion.vanillant.standard.ExplosionEffectWeapon;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.extprop.HbmLivingProps;
import com.hbm.items.ItemEnums;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.Crosshair;
import com.hbm.items.weapon.sedna.GunConfig;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.Receiver;
import com.hbm.items.weapon.sedna.mags.MagazineFullReload;
import com.hbm.items.weapon.sedna.mags.MagazineSingleReload;
import com.hbm.main.MainRegistry;
import com.hbm.main.ResourceManager;
import com.hbm.particle.SpentCasing;
import com.hbm.render.anim.AnimationEnums;
import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationKeyframe;
import com.hbm.render.anim.BusAnimationSequence;
import com.hbm.util.DamageResistanceHandler;
import com.hbm.util.EntityDamageUtil;
import com.hbm.util.TrackerUtil;
import com.hbm.world.WorldUtil;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class XFactory40mm {
   public static RunningConfig.ConfigWrapper<Float> GUN_FLARE_DAMAGE = new RunningConfig.ConfigWrapper<>(15.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_CONGO_LAKE_DAMAGE = new RunningConfig.ConfigWrapper<>(20.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_MK108_DAMAGE = new RunningConfig.ConfigWrapper<>(25.0F);
   public static BulletConfig g26_flare;
   public static BulletConfig g26_flare_supply;
   public static BulletConfig g26_flare_weapon;
   public static BulletConfig g40_he;
   public static BulletConfig g40_heat;
   public static BulletConfig g40_demo;
   public static BulletConfig g40_inc;
   public static BulletConfig g40_phosphorus;
   public static BiConsumer<EntityBulletBaseMK4, MovingObjectPosition> LAMBDA_STANDARD_IGNITE = (bullet, mop) -> {
      if (mop.typeOfHit == MovingObjectType.ENTITY && mop.entityHit instanceof EntityLivingBase) {
         HbmLivingProps props = HbmLivingProps.getData((EntityLivingBase)mop.entityHit);
         props.fire += 200;
      }
   };
   public static BiConsumer<EntityBulletBaseMK4, MovingObjectPosition> LAMBDA_STANDARD_EXPLODE = (bullet, mop) -> {
      Lego.standardExplode(bullet, mop, 5.0F);
      bullet.setDead();
   };
   public static BiConsumer<EntityBulletBaseMK4, MovingObjectPosition> LAMBDA_STANDARD_EXPLODE_HEAT = (bullet, mop) -> {
      if (mop.typeOfHit != MovingObjectType.ENTITY || bullet.ticksExisted >= 3 || mop.entityHit != bullet.getThrower()) {
         Lego.standardExplode(bullet, mop, 3.5F);
         bullet.setDead();
         if (mop.typeOfHit == MovingObjectType.ENTITY && mop.entityHit instanceof EntityLivingBase) {
            EntityLivingBase living = (EntityLivingBase)mop.entityHit;
            EntityDamageUtil.attackEntityFromNT(
               living,
               BulletConfig.getDamage(bullet, bullet.getThrower(), DamageResistanceHandler.DamageClass.EXPLOSIVE),
               bullet.damage * 3.0F,
               true,
               true,
               0.5,
               3.0F,
               0.15F
            );
         } else if (mop.typeOfHit == MovingObjectType.ENTITY) {
            mop.entityHit
               .attackEntityFrom(BulletConfig.getDamage(bullet, bullet.getThrower(), DamageResistanceHandler.DamageClass.EXPLOSIVE), bullet.damage * 3.0F);
         }
      }
   };
   public static BiConsumer<EntityBulletBaseMK4, MovingObjectPosition> LAMBDA_STANDARD_EXPLODE_DEMO = (bullet, mop) -> {
      if (mop.typeOfHit != MovingObjectType.ENTITY || bullet.ticksExisted >= 3 || mop.entityHit != bullet.getThrower()) {
         ExplosionVNT vnt = new ExplosionVNT(bullet.worldObj, mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord, 5.0F, bullet.getThrower());
         vnt.setBlockAllocator(new BlockAllocatorStandard());
         vnt.setBlockProcessor(new BlockProcessorStandard());
         vnt.setEntityProcessor(new EntityProcessorCrossSmooth(1.0, bullet.damage));
         vnt.setPlayerProcessor(new PlayerProcessorStandard());
         vnt.setSFX(new ExplosionEffectWeapon(10, 2.5F, 1.0F));
         vnt.explode();
         bullet.setDead();
      }
   };
   public static BiConsumer<EntityBulletBaseMK4, MovingObjectPosition> LAMBDA_STANDARD_EXPLODE_INC = (bullet, mop) -> spawnFire(bullet, mop, false, 200);
   public static BiConsumer<EntityBulletBaseMK4, MovingObjectPosition> LAMBDA_STANDARD_EXPLODE_PHOSPHORUS = (bullet, mop) -> spawnFire(bullet, mop, true, 400);
   public static Consumer<Entity> LAMBDA_SPAWN_C130_SUPPLIESS = entity -> spawnPlane(entity, EntityC130.C130PayloadType.SUPPLIES);
   public static Consumer<Entity> LAMBDA_SPAWN_C130_WEAPONS = entity -> spawnPlane(entity, EntityC130.C130PayloadType.WEAPONS);
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_SMOKE = (stack, ctx) -> Lego.handleStandardSmoke(
      ctx.entity, stack, 1500, 0.025, 1.05, 0
   );
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_RECOIL_GL = (stack, ctx) -> ItemGunBaseNT.setupRecoil(
      10.0F, (float)(ctx.getPlayer().getRNG().nextGaussian() * 1.5)
   );
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_RECOIL_MK108 = (stack, ctx) -> ItemGunBaseNT.setupRecoil(
      (float)(ctx.getPlayer().getRNG().nextGaussian() * 1.0) + 1.0F, (float)ctx.getPlayer().getRNG().nextGaussian()
   );
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_FLAREGUN_ANIMS = (stack, type) -> {
      switch (type) {
         case EQUIP:
            return new BusAnimation()
               .addBus("EQUIP", new BusAnimationSequence().addPos(-90.0, 0.0, 0.0, 0).addPos(0.0, 0.0, 0.0, 350, BusAnimationKeyframe.IType.SIN_DOWN));
         case CYCLE:
            return new BusAnimation()
               .addBus("RECOIL", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 50).addPos(0.0, 0.0, -3.0, 50).addPos(0.0, 0.0, 0.0, 250))
               .addBus("HAMMER", new BusAnimationSequence().addPos(15.0, 0.0, 0.0, 50).addPos(15.0, 0.0, 0.0, 550).addPos(0.0, 0.0, 0.0, 100));
         case CYCLE_DRY:
            return new BusAnimation()
               .addBus("HAMMER", new BusAnimationSequence().addPos(15.0, 0.0, 0.0, 50).addPos(15.0, 0.0, 0.0, 550).addPos(0.0, 0.0, 0.0, 100));
         case RELOAD:
            return new BusAnimation()
               .addBus(
                  "OPEN",
                  new BusAnimationSequence()
                     .addPos(45.0, 0.0, 0.0, 200, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(45.0, 0.0, 0.0, 750)
                     .addPos(0.0, 0.0, 0.0, 200, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "SHELL",
                  new BusAnimationSequence()
                     .addPos(4.0, -8.0, -4.0, 0)
                     .addPos(4.0, -8.0, -4.0, 200)
                     .addPos(0.0, 0.0, -5.0, 500, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 200, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "FLIP",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 200)
                     .addPos(25.0, 0.0, 0.0, 200, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(25.0, 0.0, 0.0, 800)
                     .addPos(0.0, 0.0, 0.0, 200, BusAnimationKeyframe.IType.SIN_DOWN)
               );
         case JAMMED:
            return new BusAnimation()
               .addBus(
                  "OPEN",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 500)
                     .addPos(45.0, 0.0, 0.0, 200, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(45.0, 0.0, 0.0, 500)
                     .addPos(0.0, 0.0, 0.0, 200, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "FLIP",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 500)
                     .addPos(0.0, 0.0, 0.0, 200)
                     .addPos(25.0, 0.0, 0.0, 200, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(25.0, 0.0, 0.0, 550)
                     .addPos(0.0, 0.0, 0.0, 200, BusAnimationKeyframe.IType.SIN_DOWN)
               );
         case INSPECT:
            return new BusAnimation().addBus("FLIP", new BusAnimationSequence().addPos(-1080.0, 0.0, 0.0, 1500, BusAnimationKeyframe.IType.SIN_FULL));
         default:
            return null;
      }
   };
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_CONGOLAKE_ANIMS = (stack, type) -> {
      int ammo = ((ItemGunBaseNT)stack.getItem()).getConfig(stack, 0).getReceivers(stack)[0]
         .getMagazine(stack)
         .getAmount(stack, MainRegistry.proxy.me().inventory);
      switch (type) {
         case EQUIP:
            return ResourceManager.congolake_anim.get("Equip");
         case CYCLE:
            return ResourceManager.congolake_anim.get(ammo <= 1 ? "FireEmpty" : "Fire");
         case CYCLE_DRY:
         default:
            return null;
         case RELOAD:
            return ResourceManager.congolake_anim.get(ammo == 0 ? "ReloadEmpty" : "ReloadStart");
         case JAMMED:
            return ResourceManager.congolake_anim.get("Jammed");
         case INSPECT:
            return ResourceManager.congolake_anim.get("Inspect");
         case RELOAD_CYCLE:
            return ResourceManager.congolake_anim.get("Reload");
         case RELOAD_END:
            return ResourceManager.congolake_anim.get("ReloadEnd");
      }
   };
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_MK108_ANIMS = (stack, type) -> {
      switch (type) {
         case EQUIP:
            return new BusAnimation()
               .addBus("EQUIP", new BusAnimationSequence().setPos(45.0, 0.0, 0.0).addPos(0.0, 0.0, 0.0, 1000, BusAnimationKeyframe.IType.SIN_DOWN));
         case CYCLE:
            int amount = ((ItemGunBaseNT)stack.getItem()).getConfig(stack, 0).getReceivers(stack)[0].getMagazine(stack).getAmount(stack, null);
            return new BusAnimation()
               .addBus(
                  "RECOIL",
                  new BusAnimationSequence()
                     .hold(50)
                     .addPos(0.0, 0.0, -0.25, 100, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "BARREL",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, -1.0, 100, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus("CYCLE", new BusAnimationSequence().addPos(0.0, 0.0, 0.0, 100).addPos(1.0, 0.0, 0.0, 150))
               .addBus("SHELLS", new BusAnimationSequence().setPos(amount - 1, 0.0, 0.0));
         case CYCLE_DRY:
            return new BusAnimation()
               .addBus("HAMMER", new BusAnimationSequence().addPos(15.0, 0.0, 0.0, 50).addPos(15.0, 0.0, 0.0, 550).addPos(0.0, 0.0, 0.0, 100));
         case RELOAD:
            return new BusAnimation()
               .addBus(
                  "LIFT",
                  new BusAnimationSequence()
                     .addPos(10.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
                     .holdUntil(1250)
                     .addPos(-50.0, 0.0, 0.0, 750, BusAnimationKeyframe.IType.SIN_FULL)
                     .holdUntil(5500)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(500)
                     .addPos(1.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "LID",
                  new BusAnimationSequence()
                     .addPos(60.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
                     .holdUntil(6000)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "BELT",
                  new BusAnimationSequence()
                     .setPos(1.0, 0.0, 0.0)
                     .hold(500)
                     .addPos(0.0, 0.0, 0.0, 750, BusAnimationKeyframe.IType.SIN_UP)
                     .holdUntil(4500)
                     .addPos(1.0, 0.0, 0.0, 750, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "DRUM",
                  new BusAnimationSequence()
                     .hold(2000)
                     .addPos(2.5, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(2.5, -2.0, -8.0, 500, BusAnimationKeyframe.IType.SIN_UP)
                     .setPos(4.0, -3.0, -8.0)
                     .addPos(2.5, 0.0, 0.0, 1000, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_UP)
               );
         case JAMMED:
            return new BusAnimation()
               .addBus(
                  "LID",
                  new BusAnimationSequence()
                     .hold(250)
                     .addPos(45.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "LIFT",
                  new BusAnimationSequence()
                     .hold(1000)
                     .addPos(1.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, 0.0, 0.0, 150, BusAnimationKeyframe.IType.SIN_FULL)
               );
         case INSPECT:
            int yeetHorizontal = 750;
            int untilImpact = yeetHorizontal * 9 / 15;
            int delay = 250;
            int height = 6;
            int arcUp = untilImpact * 5 / 8;
            int arcDown = untilImpact * 3 / 8;
            return new BusAnimation()
               .addBus(
                  "LIFT",
                  new BusAnimationSequence()
                     .hold(untilImpact)
                     .addPos(1.0, 0.0, 0.0, 50, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(delay - 150)
                     .addPos(1.0, 0.0, 0.0, 50, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
                     .hold(delay - 150)
                     .addPos(1.0, 0.0, 0.0, 50, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus("GRENH1", new BusAnimationSequence().setPos(9.0, 0.0, 0.0).addPos(-6.0, 0.0, 0.0, yeetHorizontal))
               .addBus(
                  "GRENV1",
                  new BusAnimationSequence()
                     .setPos(0.0, -2.0, 0.0)
                     .addPos(0.0, height, 0.0, arcUp, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 2.0, 0.0, arcDown, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, 3.0, 0.0, yeetHorizontal - untilImpact, BusAnimationKeyframe.IType.SIN_DOWN)
               )
               .addBus(
                  "GRENS1",
                  new BusAnimationSequence().addPos(720.0, 0.0, 0.0, untilImpact).setPos(0.0, 0.0, 0.0).addPos(360.0, 0.0, 0.0, yeetHorizontal - untilImpact)
               )
               .addBus("GRENH2", new BusAnimationSequence().setPos(9.0, 0.0, 0.0).hold(delay).addPos(-6.0, 0.0, 0.0, yeetHorizontal))
               .addBus(
                  "GRENV2",
                  new BusAnimationSequence()
                     .setPos(0.0, -2.0, 0.0)
                     .hold(delay)
                     .addPos(0.0, height, 0.0, arcUp, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 2.0, 0.0, arcDown, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, 3.0, 0.0, yeetHorizontal - untilImpact, BusAnimationKeyframe.IType.SIN_DOWN)
               )
               .addBus(
                  "GRENS2",
                  new BusAnimationSequence()
                     .hold(delay)
                     .addPos(720.0, 0.0, 0.0, untilImpact)
                     .setPos(0.0, 0.0, 0.0)
                     .addPos(360.0, 0.0, 0.0, yeetHorizontal - untilImpact)
               )
               .addBus("GRENH3", new BusAnimationSequence().setPos(9.0, 0.0, 0.0).hold(delay * 2).addPos(-6.0, 0.0, 0.0, yeetHorizontal))
               .addBus(
                  "GRENV3",
                  new BusAnimationSequence()
                     .setPos(0.0, -2.0, 0.0)
                     .hold(delay * 2)
                     .addPos(0.0, height, 0.0, arcUp, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 2.0, 0.0, arcDown, BusAnimationKeyframe.IType.SIN_UP)
                     .addPos(0.0, 3.0, 0.0, yeetHorizontal - untilImpact, BusAnimationKeyframe.IType.SIN_DOWN)
               )
               .addBus(
                  "GRENS3",
                  new BusAnimationSequence()
                     .hold(delay * 2)
                     .addPos(720.0, 0.0, 0.0, untilImpact)
                     .setPos(0.0, 0.0, 0.0)
                     .addPos(360.0, 0.0, 0.0, yeetHorizontal - untilImpact)
               );
         default:
            return null;
      }
   };

   public static void initConfig() {
      ServerConfig.configMap.put("GUN_FLARE_DAMAGE", GUN_FLARE_DAMAGE);
      ServerConfig.configMap.put("GUN_CONGO_LAKE_DAMAGE", GUN_CONGO_LAKE_DAMAGE);
      ServerConfig.configMap.put("GUN_MK108_DAMAGE", GUN_MK108_DAMAGE);
   }

   public static void spawnFire(EntityBulletBaseMK4 bullet, MovingObjectPosition mop, boolean phosphorus, int duration) {
      if (mop.typeOfHit != MovingObjectType.ENTITY || bullet.ticksExisted >= 3 || mop.entityHit != bullet.getThrower()) {
         World world = bullet.worldObj;
         Lego.standardExplode(bullet, mop, 3.0F);
         EntityFireLingering fire = new EntityFireLingering(world)
            .setArea(5.0F, 2.0F)
            .setDuration(duration)
            .setType(phosphorus ? EntityFireLingering.TYPE_PHOSPHORUS : EntityFireLingering.TYPE_DIESEL);
         fire.setPosition(mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord);
         world.spawnEntityInWorld(fire);
         bullet.setDead();

         for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
               for (int dz = -1; dz <= 1; dz++) {
                  int x = (int)Math.floor(mop.hitVec.xCoord) + dx;
                  int y = (int)Math.floor(mop.hitVec.yCoord) + dy;
                  int z = (int)Math.floor(mop.hitVec.zCoord) + dz;
                  if (world.getBlock(x, y, z).isAir(bullet.worldObj, x, y, z)) {
                     for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
                        if (world.getBlock(x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ)
                           .isFlammable(world, x + dir.offsetX, y + dir.offsetY, z + dir.offsetZ, dir.getOpposite())) {
                           world.setBlock(x, y, z, Blocks.fire);
                           break;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static void spawnPlane(Entity entity, EntityC130.C130PayloadType payload) {
      if (!entity.worldObj.isRemote && entity.ticksExisted == 40) {
         EntityBulletBaseMK4 bullet = (EntityBulletBaseMK4)entity;
         if (bullet.getThrower() != null) {
            bullet.worldObj.playSoundAtEntity(bullet.getThrower(), "hbm:item.techBleep", 1.0F, 1.0F);
         }

         EntityC130 c130 = new EntityC130(bullet.worldObj);
         int x = (int)Math.floor(bullet.posX);
         int z = (int)Math.floor(bullet.posZ);
         int y = bullet.worldObj.getHeightValue(x, z);
         c130.fac(bullet.worldObj, x, y, z, payload);
         WorldUtil.loadAndSpawnEntityInWorld(c130);
         TrackerUtil.setTrackingRange(bullet.worldObj, c130, 250);
      }
   }

   public static void init() {
      g26_flare = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.G26_FLARE)
         .setCasing(ItemEnums.EnumCasingType.LARGE, 4)
         .setLife(100)
         .setVel(2.0F)
         .setGrav(0.015)
         .setRenderRotations(false)
         .setOnImpact(LAMBDA_STANDARD_IGNITE)
         .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT).setColor(10360342).setScale(2.0F).register("g26Flare"));
      g26_flare_supply = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.G26_FLARE_SUPPLY)
         .setCasing(ItemEnums.EnumCasingType.LARGE, 4)
         .setLife(100)
         .setVel(2.0F)
         .setGrav(0.015)
         .setRenderRotations(false)
         .setOnImpact(LAMBDA_STANDARD_IGNITE)
         .setOnUpdate(LAMBDA_SPAWN_C130_SUPPLIESS)
         .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT).setColor(3965168).setScale(2.0F).register("g26FlareSupply"));
      g26_flare_weapon = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.G26_FLARE_WEAPON)
         .setCasing(ItemEnums.EnumCasingType.LARGE, 4)
         .setLife(100)
         .setVel(2.0F)
         .setGrav(0.015)
         .setRenderRotations(false)
         .setOnImpact(LAMBDA_STANDARD_IGNITE)
         .setOnUpdate(LAMBDA_SPAWN_C130_WEAPONS)
         .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT).setColor(2589696).setScale(2.0F).register("g26FlareWeapon"));
      BulletConfig g40_base = new BulletConfig().setLife(200).setVel(2.0F).setGrav(0.035);
      g40_he = g40_base.clone()
         .setItem(GunFactory.EnumAmmo.G40_HE)
         .setCasing(ItemEnums.EnumCasingType.LARGE, 4)
         .setOnImpact(LAMBDA_STANDARD_EXPLODE)
         .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT).setColor(7829367).setScale(2.0F, 2.0F, 1.5F).register("g40"));
      g40_heat = g40_base.clone()
         .setItem(GunFactory.EnumAmmo.G40_HEAT)
         .setCasing(ItemEnums.EnumCasingType.LARGE, 4)
         .setOnImpact(LAMBDA_STANDARD_EXPLODE_HEAT)
         .setDamage(0.5F)
         .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT).setColor(6187092).setScale(2.0F, 2.0F, 1.5F).register("g40heat"));
      g40_demo = g40_base.clone()
         .setItem(GunFactory.EnumAmmo.G40_DEMO)
         .setCasing(ItemEnums.EnumCasingType.LARGE, 4)
         .setOnImpact(LAMBDA_STANDARD_EXPLODE_DEMO)
         .setDamage(0.75F)
         .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT).setColor(14876672).setScale(2.0F, 2.0F, 1.5F).register("g40demo"));
      g40_inc = g40_base.clone()
         .setItem(GunFactory.EnumAmmo.G40_INC)
         .setCasing(ItemEnums.EnumCasingType.LARGE, 4)
         .setOnImpact(LAMBDA_STANDARD_EXPLODE_INC)
         .setDamage(0.75F)
         .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT).setColor(15232800).setScale(2.0F, 2.0F, 1.5F).register("g40inc"));
      g40_phosphorus = g40_base.clone()
         .setItem(GunFactory.EnumAmmo.G40_PHOSPHORUS)
         .setCasing(ItemEnums.EnumCasingType.LARGE, 4)
         .setOnImpact(LAMBDA_STANDARD_EXPLODE_PHOSPHORUS)
         .setDamage(0.75F)
         .setCasing(new SpentCasing(SpentCasing.CasingType.STRAIGHT).setColor(13158600).setScale(2.0F, 2.0F, 1.5F).register("g40phos"));
      ModItems.gun_flaregun = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.A_SIDE,
            new GunConfig()
               .dura(100.0F)
               .draw(7)
               .inspect(39)
               .crosshair(Crosshair.L_CIRCUMFLEX)
               .smoke(LAMBDA_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_FLARE_DAMAGE)
                     .delay(20)
                     .reload(28)
                     .jam(33)
                     .sound("hbm:weapon.hkShoot", 1.0F, 1.0F)
                     .mag(new MagazineSingleReload(0, 1).addConfigs(new BulletConfig[]{g26_flare, g26_flare_supply, g26_flare_weapon}))
                     .offset(0.75, -0.0625, -0.1875)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_GL)
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_FLAREGUN_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_FLAREGUN)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.G26_FLARE, 3)
         .setUnlocalizedName("gun_flaregun");
      ModItems.gun_congolake = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.A_SIDE,
            new GunConfig()
               .dura(400.0F)
               .draw(7)
               .inspect(39)
               .reloadSequential(true)
               .reloadChangeType(true)
               .crosshair(Crosshair.L_CIRCUMFLEX)
               .smoke(LAMBDA_SMOKE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_CONGO_LAKE_DAMAGE)
                     .delay(24)
                     .reload(16, 16, 16, 0)
                     .jam(0)
                     .sound("hbm:weapon.glShoot", 1.0F, 1.0F)
                     .mag(new MagazineSingleReload(0, 4).addConfigs(new BulletConfig[]{g40_he, g40_heat, g40_demo, g40_inc, g40_phosphorus}))
                     .offset(0.75, -0.0625, -0.1875)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_GL)
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_CONGOLAKE_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_CONGOLAKE)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.G40_HE, 8)
         .setUnlocalizedName("gun_congolake");
      ModItems.gun_mk108 = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.A_SIDE,
            new GunConfig()
               .dura(5000.0F)
               .draw(20)
               .inspect(65)
               .crosshair(Crosshair.L_CIRCUMFLEX)
               .hideCrosshair(false)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_MK108_DAMAGE)
                     .delay(10)
                     .auto(true)
                     .dryfireAfterAuto(true)
                     .reload(135)
                     .jam(25)
                     .sound("hbm:weapon.fire.mk108", 1.0F, 1.0F)
                     .mag(new MagazineFullReload(0, 30).addConfigs(new BulletConfig[]{g40_he, g40_heat, g40_demo, g40_inc, g40_phosphorus}))
                     .offset(0.75, -0.125, -0.125)
                     .setupStandardFire()
                     .recoil(LAMBDA_RECOIL_MK108)
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_MK108_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_MK108)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.G40_HE, 50)
         .setUnlocalizedName("gun_mk108");
   }
}
