package com.hbm.items.weapon.sedna.factory;

import com.hbm.config.RunningConfig;
import com.hbm.config.ServerConfig;
import com.hbm.entity.effect.EntityFireLingering;
import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.extprop.HbmLivingProps;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.Crosshair;
import com.hbm.items.weapon.sedna.GunConfig;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.Receiver;
import com.hbm.items.weapon.sedna.impl.ItemGunChemthrower;
import com.hbm.items.weapon.sedna.mags.MagazineFluid;
import com.hbm.items.weapon.sedna.mags.MagazineFullReload;
import com.hbm.main.MainRegistry;
import com.hbm.main.ResourceManager;
import com.hbm.particle.helper.FlameCreator;
import com.hbm.render.anim.AnimationEnums;
import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationKeyframe;
import com.hbm.render.anim.BusAnimationSequence;
import com.hbm.util.DamageResistanceHandler;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class XFactoryFlamer {
   public static RunningConfig.ConfigWrapper<Float> GUN_FLAMER_DAMAGE = new RunningConfig.ConfigWrapper<>(1.0F);
   public static RunningConfig.ConfigWrapper<Float> GUN_TOPAZ_DAMAGE = new RunningConfig.ConfigWrapper<>(1.5F);
   public static RunningConfig.ConfigWrapper<Float> GUN_DAYBREAKER_DAMAGE = new RunningConfig.ConfigWrapper<>(25.0F);
   public static BulletConfig flame_nograv;
   public static BulletConfig flame_nograv_bf;
   public static BulletConfig flame_diesel;
   public static BulletConfig flame_gas;
   public static BulletConfig flame_napalm;
   public static BulletConfig flame_balefire;
   public static BulletConfig flame_topaz_diesel;
   public static BulletConfig flame_topaz_gas;
   public static BulletConfig flame_topaz_napalm;
   public static BulletConfig flame_topaz_balefire;
   public static BulletConfig flame_daybreaker_diesel;
   public static BulletConfig flame_daybreaker_gas;
   public static BulletConfig flame_daybreaker_napalm;
   public static BulletConfig flame_daybreaker_balefire;
   public static Consumer<Entity> LAMBDA_FIRE = bullet -> {
      if (bullet.worldObj.isRemote && MainRegistry.proxy.me().getDistanceToEntity(bullet) < 100.0F) {
         FlameCreator.composeEffectClient(bullet.worldObj, bullet.posX, bullet.posY - 0.125, bullet.posZ, FlameCreator.META_FIRE);
      }
   };
   public static Consumer<Entity> LAMBDA_BALEFIRE = bullet -> {
      if (bullet.worldObj.isRemote && MainRegistry.proxy.me().getDistanceToEntity(bullet) < 100.0F) {
         FlameCreator.composeEffectClient(bullet.worldObj, bullet.posX, bullet.posY - 0.125, bullet.posZ, FlameCreator.META_BALEFIRE);
      }
   };
   public static BiConsumer<EntityBulletBaseMK4, MovingObjectPosition> LAMBDA_IGNITE_FIRE = (bullet, mop) -> {
      if (mop.entityHit instanceof EntityLivingBase) {
         HbmLivingProps props = HbmLivingProps.getData((EntityLivingBase)mop.entityHit);
         if (props.fire < 100) {
            props.fire = 100;
         }
      }
   };
   public static BiConsumer<EntityBulletBaseMK4, MovingObjectPosition> LAMBDA_IGNITE_BALEFIRE = (bullet, mop) -> {
      if (mop.entityHit instanceof EntityLivingBase) {
         HbmLivingProps props = HbmLivingProps.getData((EntityLivingBase)mop.entityHit);
         if (props.balefire < 200) {
            props.balefire = 200;
         }
      }
   };
   public static BiConsumer<EntityBulletBaseMK4, MovingObjectPosition> LAMBDA_LINGER_DIESEL = (bullet, mop) -> {
      if (!igniteIfPossible(bullet, mop)) {
         spawnFire(bullet, mop, 2.0F, 1.0F, 100, EntityFireLingering.TYPE_DIESEL);
      }
   };
   public static BiConsumer<EntityBulletBaseMK4, MovingObjectPosition> LAMBDA_LINGER_GAS = (bullet, mop) -> igniteIfPossible(bullet, mop);
   public static BiConsumer<EntityBulletBaseMK4, MovingObjectPosition> LAMBDA_LINGER_NAPALM = (bullet, mop) -> {
      if (!igniteIfPossible(bullet, mop)) {
         spawnFire(bullet, mop, 2.5F, 1.0F, 200, EntityFireLingering.TYPE_DIESEL);
      }
   };
   public static BiConsumer<EntityBulletBaseMK4, MovingObjectPosition> LAMBDA_LINGER_BALEFIRE = (bullet, mop) -> spawnFire(
      bullet, mop, 3.0F, 1.0F, 300, EntityFireLingering.TYPE_BALEFIRE
   );
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_FLAMER_ANIMS = (stack, type) -> {
      switch (type) {
         case EQUIP:
            return new BusAnimation()
               .addBus("EQUIP", new BusAnimationSequence().addPos(-45.0, 0.0, 0.0, 0).addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_DOWN));
         case RELOAD:
            return ResourceManager.flamethrower_anim.get("Reload");
         case INSPECT:
         case JAMMED:
            return new BusAnimation()
               .addBus(
                  "ROTATE",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 45.0, 250, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 45.0, 350)
                     .addPos(0.0, 0.0, -15.0, 150, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 100, BusAnimationKeyframe.IType.SIN_FULL)
               );
         default:
            return null;
      }
   };
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_CHEMTHROWER_ANIMS = (stack, type) -> {
      switch (type) {
         case EQUIP:
            return new BusAnimation()
               .addBus("EQUIP", new BusAnimationSequence().addPos(-45.0, 0.0, 0.0, 0).addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_DOWN));
         default:
            return null;
      }
   };

   public static void initConfig() {
      ServerConfig.configMap.put("GUN_FLAMER_DAMAGE", GUN_FLAMER_DAMAGE);
      ServerConfig.configMap.put("GUN_TOPAZ_DAMAGE", GUN_TOPAZ_DAMAGE);
      ServerConfig.configMap.put("GUN_DAYBREAKER_DAMAGE", GUN_DAYBREAKER_DAMAGE);
   }

   public static boolean igniteIfPossible(EntityBulletBaseMK4 bullet, MovingObjectPosition mop) {
      if (mop.typeOfHit == MovingObjectType.BLOCK) {
         World world = bullet.worldObj;
         Block b = world.getBlock(mop.blockX, mop.blockY, mop.blockZ);
         ForgeDirection dir = ForgeDirection.getOrientation(mop.sideHit);
         if (b.isFlammable(world, mop.blockX, mop.blockY, mop.blockZ, dir.getOpposite())
            && world.getBlock(mop.blockX + dir.offsetX, mop.blockY + dir.offsetY, mop.blockZ + dir.offsetZ)
               .isAir(world, mop.blockX + dir.offsetX, mop.blockY + dir.offsetY, mop.blockZ + dir.offsetZ)) {
            world.setBlock(mop.blockX + dir.offsetX, mop.blockY + dir.offsetY, mop.blockZ + dir.offsetZ, Blocks.fire);
            return true;
         }

         bullet.setDead();
      }

      return false;
   }

   public static void spawnFire(EntityBulletBaseMK4 bullet, MovingObjectPosition mop, float width, float height, int duration, int type) {
      if (mop.typeOfHit == MovingObjectType.BLOCK) {
         List<EntityFireLingering> fires = bullet.worldObj
            .getEntitiesWithinAABB(
               EntityFireLingering.class,
               AxisAlignedBB.getBoundingBox(mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord, mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord)
                  .expand(width / 2.0F + 0.5, height / 2.0F + 0.5, width / 2.0F + 0.5)
            );
         if (fires.isEmpty()) {
            EntityFireLingering fire = new EntityFireLingering(bullet.worldObj).setArea(width, height).setDuration(duration).setType(type);
            fire.setPosition(mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord);
            bullet.worldObj.spawnEntityInWorld(fire);
         }

         bullet.setDead();
      }
   }

   public static void init() {
      flame_diesel = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.FLAME_DIESEL)
         .setCasing(new ItemStack(ModItems.plate_steel, 2), 500)
         .setupDamageClass(DamageResistanceHandler.DamageClass.FIRE)
         .setLife(100)
         .setVel(1.0F)
         .setGrav(0.02)
         .setReloadCount(500)
         .setSelfDamageDelay(20)
         .setKnockback(0.0F)
         .setOnImpact(LAMBDA_IGNITE_FIRE)
         .setOnUpdate(LAMBDA_FIRE)
         .setOnRicochet(LAMBDA_LINGER_DIESEL);
      flame_gas = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.FLAME_GAS)
         .setCasing(new ItemStack(ModItems.plate_steel, 2), 500)
         .setupDamageClass(DamageResistanceHandler.DamageClass.FIRE)
         .setLife(10)
         .setSpread(0.05F)
         .setVel(1.0F)
         .setGrav(0.0)
         .setReloadCount(500)
         .setSelfDamageDelay(20)
         .setKnockback(0.0F)
         .setOnImpact(LAMBDA_IGNITE_FIRE)
         .setOnUpdate(LAMBDA_FIRE)
         .setOnRicochet(LAMBDA_LINGER_GAS);
      flame_napalm = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.FLAME_NAPALM)
         .setCasing(new ItemStack(ModItems.plate_steel, 2), 500)
         .setupDamageClass(DamageResistanceHandler.DamageClass.FIRE)
         .setLife(200)
         .setVel(1.0F)
         .setGrav(0.02)
         .setReloadCount(500)
         .setSelfDamageDelay(20)
         .setKnockback(0.0F)
         .setOnImpact(LAMBDA_IGNITE_FIRE)
         .setOnUpdate(LAMBDA_FIRE)
         .setOnRicochet(LAMBDA_LINGER_NAPALM);
      flame_balefire = new BulletConfig()
         .setItem(GunFactory.EnumAmmo.FLAME_BALEFIRE)
         .setCasing(new ItemStack(ModItems.plate_steel, 2), 500)
         .setupDamageClass(DamageResistanceHandler.DamageClass.FIRE)
         .setLife(200)
         .setVel(1.0F)
         .setGrav(0.02)
         .setReloadCount(500)
         .setSelfDamageDelay(20)
         .setKnockback(0.0F)
         .setOnImpact(LAMBDA_IGNITE_BALEFIRE)
         .setOnUpdate(LAMBDA_BALEFIRE)
         .setOnRicochet(LAMBDA_LINGER_BALEFIRE);
      flame_nograv = flame_diesel.clone().setGrav(0.0);
      flame_nograv_bf = flame_balefire.clone().setGrav(0.0).setLife(100);
      flame_topaz_diesel = flame_diesel.clone().setProjectiles(2).setSpread(0.05F).setLife(60).setGrav(0.0);
      flame_topaz_gas = flame_gas.clone().setProjectiles(2).setSpread(0.05F);
      flame_topaz_napalm = flame_napalm.clone().setProjectiles(2).setSpread(0.05F).setLife(60).setGrav(0.0);
      flame_topaz_balefire = flame_balefire.clone().setProjectiles(2).setSpread(0.05F).setLife(60).setGrav(0.0);
      flame_daybreaker_diesel = flame_diesel.clone().setLife(200).setVel(2.0F).setGrav(0.035).setOnImpact((bullet, mop) -> {
         Lego.standardExplode(bullet, mop, 5.0F);
         spawnFire(bullet, mop, 6.0F, 2.0F, 200, EntityFireLingering.TYPE_DIESEL);
         bullet.setDead();
      });
      flame_daybreaker_gas = flame_gas.clone().setLife(200).setVel(2.0F).setGrav(0.035).setOnImpact((bullet, mop) -> {
         Lego.standardExplode(bullet, mop, 5.0F);
         bullet.setDead();
      });
      flame_daybreaker_napalm = flame_napalm.clone().setLife(200).setVel(2.0F).setGrav(0.035).setOnImpact((bullet, mop) -> {
         Lego.standardExplode(bullet, mop, 7.5F);
         spawnFire(bullet, mop, 6.0F, 2.0F, 300, EntityFireLingering.TYPE_DIESEL);
         bullet.setDead();
      });
      flame_daybreaker_balefire = flame_balefire.clone().setLife(200).setVel(2.0F).setGrav(0.035).setOnImpact((bullet, mop) -> {
         Lego.standardExplode(bullet, mop, 5.0F);
         spawnFire(bullet, mop, 7.5F, 2.5F, 400, EntityFireLingering.TYPE_BALEFIRE);
         bullet.setDead();
      });
      ModItems.gun_flamer = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.A_SIDE,
            new GunConfig()
               .dura(20000.0F)
               .draw(10)
               .inspect(17)
               .crosshair(Crosshair.L_CIRCLE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_FLAMER_DAMAGE)
                     .spreadHipfire(0.0F)
                     .delay(1)
                     .auto(true)
                     .reload(90)
                     .jam(17)
                     .mag(new MagazineFullReload(0, 300).addConfigs(new BulletConfig[]{flame_diesel, flame_gas, flame_napalm, flame_balefire}))
                     .offset(0.75, -0.0625, -0.25)
                     .setupStandardFire()
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_FLAMER_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_FLAMER)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.FLAME_DIESEL, 1)
         .setUnlocalizedName("gun_flamer");
      ModItems.gun_flamer_topaz = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.B_SIDE,
            new GunConfig()
               .dura(20000.0F)
               .draw(10)
               .inspect(17)
               .crosshair(Crosshair.L_CIRCLE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_TOPAZ_DAMAGE)
                     .spreadHipfire(0.0F)
                     .delay(1)
                     .auto(true)
                     .reload(90)
                     .jam(17)
                     .mag(
                        new MagazineFullReload(0, 500)
                           .addConfigs(new BulletConfig[]{flame_topaz_diesel, flame_topaz_gas, flame_topaz_napalm, flame_topaz_balefire})
                     )
                     .offset(0.75, -0.0625, -0.25)
                     .setupStandardFire()
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_FLAMER_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_FLAMER)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.FLAME_DIESEL, 1)
         .setUnlocalizedName("gun_flamer_topaz");
      ModItems.gun_flamer_daybreaker = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.LEGENDARY,
            new GunConfig()
               .dura(20000.0F)
               .draw(10)
               .inspect(17)
               .crosshair(Crosshair.L_CIRCLE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_DAYBREAKER_DAMAGE)
                     .spreadHipfire(0.0F)
                     .delay(10)
                     .auto(true)
                     .reload(90)
                     .jam(17)
                     .sound("hbm:weapon.fire.blackPowder", 1.0F, 1.0F)
                     .mag(
                        new MagazineFullReload(0, 50)
                           .addConfigs(new BulletConfig[]{flame_daybreaker_diesel, flame_daybreaker_gas, flame_daybreaker_napalm, flame_daybreaker_balefire})
                     )
                     .offset(0.75, -0.0625, -0.25)
                     .setupStandardFire()
               )
               .setupStandardConfiguration()
               .anim(LAMBDA_FLAMER_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_FLAMER_DAYBREAKER)
         )
         .setDefaultAmmo(GunFactory.EnumAmmo.FLAME_DIESEL, 1)
         .setUnlocalizedName("gun_flamer_daybreaker");
      ModItems.gun_chemthrower = new ItemGunChemthrower(
            ItemGunBaseNT.WeaponQuality.A_SIDE,
            new GunConfig()
               .dura(90000.0F)
               .draw(10)
               .inspect(17)
               .crosshair(Crosshair.L_CIRCLE)
               .smoke(Lego.LAMBDA_STANDARD_SMOKE)
               .rec(
                  new Receiver(0)
                     .delay(1)
                     .spreadHipfire(0.0F)
                     .auto(true)
                     .mag(new MagazineFluid(0, 3000))
                     .offset(0.75, -0.0625, -0.25)
                     .canFire(ItemGunChemthrower.LAMBDA_CAN_FIRE)
                     .fire(ItemGunChemthrower.LAMBDA_FIRE)
               )
               .pp(Lego.LAMBDA_STANDARD_CLICK_PRIMARY)
               .decider(GunStateDecider.LAMBDA_STANDARD_DECIDER)
               .anim(LAMBDA_CHEMTHROWER_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_CHEMTHROWER)
         )
         .setUnlocalizedName("gun_chemthrower");
   }
}
