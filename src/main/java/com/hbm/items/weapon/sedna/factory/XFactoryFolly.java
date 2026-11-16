package com.hbm.items.weapon.sedna.factory;

import com.hbm.config.RunningConfig;
import com.hbm.entity.effect.EntityNukeTorex;
import com.hbm.entity.logic.EntityNukeExplosionMK5;
import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.entity.projectile.EntityBulletBeamBase;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.Crosshair;
import com.hbm.items.weapon.sedna.GunConfig;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.items.weapon.sedna.Receiver;
import com.hbm.items.weapon.sedna.mags.MagazineSingleReload;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.render.anim.AnimationEnums;
import com.hbm.render.anim.BusAnimation;
import com.hbm.render.anim.BusAnimationKeyframe;
import com.hbm.render.anim.BusAnimationSequence;
import com.hbm.util.ContaminationUtil;
import com.hbm.util.DamageResistanceHandler;
import com.hbm.util.EntityDamageUtil;
import com.hbm.util.Vec3NT;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;

public class XFactoryFolly {
   public static RunningConfig.ConfigWrapper<Float> GUN_FOLLY_DAMAGE = new RunningConfig.ConfigWrapper<>(1000.0F);
   public static BulletConfig folly_sm;
   public static BulletConfig folly_nuke;
   public static Consumer<Entity> LAMBDA_SM_UPDATE = entity -> {
      if (!entity.worldObj.isRemote) {
         EntityBulletBeamBase beam = (EntityBulletBeamBase)entity;
         Vec3NT dir = new Vec3NT(beam.headingX, beam.headingY, beam.headingZ).normalizeSelf();
         if (beam.ticksExisted < 50) {
            double spacing = 10.0;
            double dist = beam.ticksExisted * spacing;
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "plasmablast");
            data.setFloat("r", 0.75F);
            data.setFloat("g", 0.75F);
            data.setFloat("b", 0.75F);
            data.setFloat("pitch", beam.rotationPitch + 90.0F);
            data.setFloat("yaw", -beam.rotationYaw);
            data.setFloat("scale", 2.0F + beam.ticksExisted / (float)(beam.beamLength / spacing) * 3.0F);
            PacketThreading.createAllAroundThreadedPacket(
               new AuxParticlePacketNT(data, beam.posX + dir.xCoord * dist, beam.posY + dir.yCoord * dist, beam.posZ + dir.zCoord * dist),
               new TargetPoint(beam.dimension, beam.posX, beam.posY, beam.posZ, 250.0)
            );
         }

         if (entity.ticksExisted == 2) {
            if (beam.thrower != null) {
               ContaminationUtil.contaminate(beam.thrower, ContaminationUtil.HazardType.RADIATION, ContaminationUtil.ContaminationType.CREATIVE, 150.0F);
            }

            List<Entity> entities = beam.worldObj
               .getEntitiesWithinAABBExcludingEntity(beam, beam.boundingBox.addCoord(beam.headingX, beam.headingY, beam.headingZ).expand(1.0, 1.0, 1.0));

            for (int i = 1; i < beam.beamLength; i += 2) {
               int x = (int)Math.floor(beam.posX + dir.xCoord * i);
               int y = (int)Math.floor(beam.posY + dir.yCoord * i);
               int z = (int)Math.floor(beam.posZ + dir.zCoord * i);

               for (int ix = x - 1; ix <= x + 1; ix++) {
                  for (int iy = y - 1; iy <= y + 1; iy++) {
                     for (int iz = z - 1; iz <= z + 1; iz++) {
                        if (iy > 0 && iy < 256) {
                           beam.worldObj.setBlock(ix, iy, iz, Blocks.air);
                        }

                        AxisAlignedBB aabb = AxisAlignedBB.getBoundingBox(ix - 1, iy - 1, iz - 1, ix + 2, iy + 2, iz + 2);

                        for (Entity e : entities) {
                           if (e != beam.thrower && e.boundingBox.intersectsWith(aabb)) {
                              if (e instanceof EntityLivingBase) {
                                 EntityDamageUtil.attackEntityFromNT(
                                    (EntityLivingBase)e,
                                    BulletConfig.getDamage(beam, beam.thrower, beam.config.dmgClass),
                                    beam.damage,
                                    true,
                                    false,
                                    0.0,
                                    1000.0F,
                                    1.0F
                                 );
                              } else {
                                 EntityDamageUtil.attackEntityFromIgnoreIFrame(e, BulletConfig.getDamage(beam, beam.thrower, beam.config.dmgClass), beam.damage);
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   };
   public static BiConsumer<EntityBulletBaseMK4, MovingObjectPosition> LAMBDA_NUKE_IMPACT = (bullet, mop) -> {
      if (mop.typeOfHit != MovingObjectType.ENTITY || bullet.ticksExisted >= 2) {
         if (!bullet.isDead) {
            bullet.setDead();
            bullet.worldObj.spawnEntityInWorld(EntityNukeExplosionMK5.statFac(bullet.worldObj, 100, mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord));
            EntityNukeTorex.statFacStandard(bullet.worldObj, mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord, 100.0F);
         }
      }
   };
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_TOGGLE_AIM = (stack, ctx) -> {
      if (ItemGunBaseNT.getState(stack, ctx.configIndex) == ItemGunBaseNT.GunState.IDLE) {
         boolean wasAiming = ItemGunBaseNT.getIsAiming(stack);
         ItemGunBaseNT.setIsAiming(stack, !wasAiming);
         if (!wasAiming) {
            ItemGunBaseNT.playAnimation(ctx.getPlayer(), stack, AnimationEnums.GunAnimation.SPINUP, ctx.configIndex);
         }
      }
   };
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_FIRE = (stack, ctx) -> Lego.doStandardFire(
      stack, ctx, AnimationEnums.GunAnimation.CYCLE, 0, false
   );
   public static BiFunction<ItemStack, ItemGunBaseNT.LambdaContext, Boolean> LAMBDA_CAN_FIRE = (stack, ctx) -> {
      if (ctx.entity instanceof EntityPlayer) {
         if (!ItemGunBaseNT.getIsAiming(stack)) {
            return false;
         }

         if (ItemGunBaseNT.getLastAnim(stack, ctx.configIndex) != AnimationEnums.GunAnimation.SPINUP) {
            return false;
         }

         if (ItemGunBaseNT.getAnimTimer(stack, ctx.configIndex) < 100) {
            return false;
         }
      }

      return ctx.config.getReceivers(stack)[0].getMagazine(stack).getAmount(stack, ctx.inventory) > 0;
   };
   public static BiConsumer<ItemStack, ItemGunBaseNT.LambdaContext> LAMBDA_RECOIL_FOLLY = (stack, ctx) -> ItemGunBaseNT.setupRecoil(
      25.0F, (float)(ctx.getPlayer().getRNG().nextGaussian() * 1.5)
   );
   public static BiFunction<ItemStack, AnimationEnums.GunAnimation, BusAnimation> LAMBDA_FOLLY_ANIMS = (stack, type) -> {
      switch (type) {
         case EQUIP:
            return new BusAnimation()
               .addBus(
                  "EQUIP",
                  new BusAnimationSequence()
                     .addPos(-60.0, 0.0, 0.0, 0)
                     .addPos(5.0, 0.0, 0.0, 1500, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_FULL)
               );
         case CYCLE:
            return new BusAnimation()
               .addBus(
                  "RECOIL",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, -4.5, 50)
                     .addPos(0.0, 0.0, -4.5, 500)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_UP)
               )
               .addBus(
                  "LOAD",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 50)
                     .addPos(-25.0, 0.0, 0.0, 250, BusAnimationKeyframe.IType.SIN_DOWN)
                     .addPos(0.0, 0.0, 0.0, 1000, BusAnimationKeyframe.IType.SIN_FULL)
               );
         case RELOAD:
            return new BusAnimation()
               .addBus(
                  "LOAD",
                  new BusAnimationSequence()
                     .addPos(60.0, 0.0, 0.0, 1000, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(60.0, 0.0, 0.0, 6000)
                     .addPos(0.0, 0.0, 0.0, 1000, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "SCREW",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 1000)
                     .addPos(0.0, 0.0, -135.0, 1000, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, -135.0, 4000)
                     .addPos(0.0, 0.0, 0.0, 1000, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "BREECH",
                  new BusAnimationSequence()
                     .addPos(0.0, 0.0, 0.0, 1000)
                     .addPos(0.0, 0.0, -0.5, 1000, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, -4.0, -0.5, 1000, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, -4.0, -0.5, 2000)
                     .addPos(0.0, 0.0, -0.5, 1000, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 1000, BusAnimationKeyframe.IType.SIN_FULL)
               )
               .addBus(
                  "SHELL",
                  new BusAnimationSequence()
                     .addPos(0.0, -4.0, -4.5, 0)
                     .addPos(0.0, -4.0, -4.5, 3000)
                     .addPos(0.0, 0.0, -4.5, 1000, BusAnimationKeyframe.IType.SIN_FULL)
                     .addPos(0.0, 0.0, 0.0, 500, BusAnimationKeyframe.IType.SIN_UP)
               );
         default:
            return null;
      }
   };

   public static void init() {
      folly_sm = new BulletConfig()
         .setItem(GunFactory.EnumAmmoSecret.FOLLY_SM)
         .setupDamageClass(DamageResistanceHandler.DamageClass.SUBATOMIC)
         .setBeam()
         .setLife(100)
         .setVel(2.0F)
         .setGrav(0.015)
         .setRenderRotations(false)
         .setSpectral(true)
         .setDoesPenetrate(true)
         .setOnUpdate(LAMBDA_SM_UPDATE);
      folly_nuke = new BulletConfig()
         .setItem(GunFactory.EnumAmmoSecret.FOLLY_NUKE)
         .setChunkloading()
         .setLife(600)
         .setVel(4.0F)
         .setGrav(0.015)
         .setOnImpact(LAMBDA_NUKE_IMPACT);
      ModItems.gun_folly = new ItemGunBaseNT(
            ItemGunBaseNT.WeaponQuality.SECRET,
            new GunConfig()
               .dura(0.0F)
               .draw(40)
               .crosshair(Crosshair.NONE)
               .rec(
                  new Receiver(0)
                     .dmg(GUN_FOLLY_DAMAGE)
                     .delay(26)
                     .dryfire(false)
                     .reload(160)
                     .jam(0)
                     .sound("hbm:weapon.fire.loudestNoiseOnEarth", 100.0F, 1.0F)
                     .mag(new MagazineSingleReload(0, 1).addConfigs(new BulletConfig[]{folly_sm, folly_nuke}))
                     .offset(0.75, -0.0625, -0.1875)
                     .offsetScoped(0.75, -0.0625, -0.125)
                     .canFire(LAMBDA_CAN_FIRE)
                     .fire(LAMBDA_FIRE)
                     .recoil(LAMBDA_RECOIL_FOLLY)
               )
               .setupStandardConfiguration()
               .pt(LAMBDA_TOGGLE_AIM)
               .anim(LAMBDA_FOLLY_ANIMS)
               .orchestra(Orchestras.ORCHESTRA_FOLLY)
         )
         .setUnlocalizedName("gun_folly");
   }
}
