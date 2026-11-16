package com.hbm.entity.projectile;

import com.hbm.handler.threading.PacketThreading;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.common.registry.IEntityAdditionalSpawnData;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;

public class EntityBulletBeamBase extends Entity implements IEntityAdditionalSpawnData {
   public EntityLivingBase thrower;
   public BulletConfig config;
   public float damage;
   public double headingX;
   public double headingY;
   public double headingZ;
   public double beamLength;

   public EntityBulletBeamBase(World world) {
      super(world);
      this.ignoreFrustumCheck = true;
      this.renderDistanceWeight = 10.0;
      this.setSize(0.5F, 0.5F);
      this.isImmuneToFire = true;
   }

   public EntityLivingBase getThrower() {
      return this.thrower;
   }

   public EntityBulletBeamBase(World world, BulletConfig config, float baseDamage) {
      this(world);
      this.setBulletConfig(config);
      this.damage = baseDamage * this.config.damageMult;
   }

   public EntityBulletBeamBase(EntityLivingBase entity, BulletConfig config, float baseDamage) {
      this(entity.worldObj, config, baseDamage);
      this.thrower = entity;
   }

   public EntityBulletBeamBase(
      EntityLivingBase entity, BulletConfig config, float baseDamage, float angularInaccuracy, double sideOffset, double heightOffset, double frontOffset
   ) {
      this(entity.worldObj);
      this.thrower = entity;
      this.setBulletConfig(config);
      this.damage = baseDamage * this.config.damageMult;
      this.setLocationAndAngles(
         this.thrower.posX,
         this.thrower.posY + this.thrower.getEyeHeight(),
         this.thrower.posZ,
         this.thrower.rotationYaw + (float)this.rand.nextGaussian() * angularInaccuracy,
         this.thrower.rotationPitch + (float)this.rand.nextGaussian() * angularInaccuracy
      );
      Vec3 offset = Vec3.createVectorHelper(sideOffset, heightOffset, frontOffset);
      offset.rotateAroundX(-this.rotationPitch / 180.0F * (float) Math.PI);
      offset.rotateAroundY(-this.rotationYaw / 180.0F * (float) Math.PI);
      this.posX = this.posX + offset.xCoord;
      this.posY = this.posY + offset.yCoord;
      this.posZ = this.posZ + offset.zCoord;
      this.setPosition(this.posX, this.posY, this.posZ);
      this.headingX = -MathHelper.sin(this.rotationYaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.rotationPitch / 180.0F * (float) Math.PI);
      this.headingZ = MathHelper.cos(this.rotationYaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.rotationPitch / 180.0F * (float) Math.PI);
      this.headingY = -MathHelper.sin(this.rotationPitch / 180.0F * (float) Math.PI);
      double range = 250.0;
      this.headingX *= range;
      this.headingY *= range;
      this.headingZ *= range;
      this.performHitscan();
   }

   public void setRotationsFromVector(Vec3 delta) {
      this.rotationPitch = (float)(-Math.asin(delta.yCoord / delta.lengthVector()) * 180.0 / Math.PI);
      this.rotationYaw = (float)(-Math.atan2(delta.xCoord, delta.zCoord) * 180.0 / Math.PI);
      this.headingX = -MathHelper.sin(this.rotationYaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.rotationPitch / 180.0F * (float) Math.PI);
      this.headingZ = MathHelper.cos(this.rotationYaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.rotationPitch / 180.0F * (float) Math.PI);
      this.headingY = -MathHelper.sin(this.rotationPitch / 180.0F * (float) Math.PI);
   }

   public void performHitscanExternal(double range) {
      this.headingX *= range;
      this.headingY *= range;
      this.headingZ *= range;
      this.performHitscan();
   }

   protected void entityInit() {
      this.dataWatcher.addObject(3, 0);
   }

   public void setBulletConfig(BulletConfig config) {
      this.config = config;
      this.dataWatcher.updateObject(3, config.id);
   }

   public BulletConfig getBulletConfig() {
      int id = this.dataWatcher.getWatchableObjectInt(3);
      return id >= 0 && id <= BulletConfig.configs.size() ? BulletConfig.configs.get(id) : null;
   }

   public void onUpdate() {
      if (this.config == null) {
         this.config = this.getBulletConfig();
      }

      if (this.config == null) {
         this.setDead();
      } else {
         if (this.config.onUpdate != null) {
            this.config.onUpdate.accept(this);
         }

         super.onUpdate();
         if (!this.worldObj.isRemote && this.ticksExisted > this.config.expires) {
            this.setDead();
         }
      }
   }

   protected void performHitscan() {
      Vec3 pos = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
      Vec3 nextPos = Vec3.createVectorHelper(this.posX + this.headingX, this.posY + this.headingY, this.posZ + this.headingZ);
      MovingObjectPosition mop = null;
      if (!this.isSpectral()) {
         mop = this.worldObj.func_147447_a(pos, nextPos, false, true, false);
      }

      pos = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
      nextPos = Vec3.createVectorHelper(this.posX + this.headingX, this.posY + this.headingY, this.posZ + this.headingZ);
      if (mop != null) {
         nextPos = Vec3.createVectorHelper(mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord);
      }

      if (!this.worldObj.isRemote && this.doesImpactEntities()) {
         Entity hitEntity = null;
         List<Entity> list = this.worldObj
            .getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.addCoord(this.headingX, this.headingY, this.headingZ).expand(1.0, 1.0, 1.0));
         double nearest = 0.0;
         MovingObjectPosition nonPenImpact = null;
         MovingObjectPosition coinHit = null;
         double closestCoin = 0.0;
         EntityCoin hitCoin = null;

         for (Entity entity : list) {
            if (!entity.isDead && entity instanceof EntityCoin) {
               double hitbox = 0.3F;
               AxisAlignedBB aabb = entity.boundingBox.expand(hitbox, hitbox, hitbox);
               MovingObjectPosition hitMop = aabb.calculateIntercept(pos, nextPos);
               if (hitMop != null) {
                  double dist = pos.distanceTo(hitMop.hitVec);
                  if (closestCoin == 0.0 || dist < closestCoin) {
                     closestCoin = dist;
                     hitCoin = (EntityCoin)entity;
                     coinHit = hitMop;
                  }
               }
            }
         }

         for (int j = 0; j < list.size(); j++) {
            Entity entityx = list.get(j);
            if (entityx.canBeCollidedWith() && entityx != this.thrower && entityx.isEntityAlive()) {
               double hitbox = 0.3F;
               AxisAlignedBB aabb = entityx.boundingBox.expand(hitbox, hitbox, hitbox);
               MovingObjectPosition hitMop = aabb.calculateIntercept(pos, nextPos);
               if (hitMop != null) {
                  double dist = pos.distanceTo(hitMop.hitVec);
                  if (this.doesPenetrate()) {
                     if (hitCoin == null || dist < closestCoin) {
                        this.onImpact(new MovingObjectPosition(entityx, hitMop.hitVec));
                     }
                  } else if (dist < nearest || nearest == 0.0) {
                     hitEntity = entityx;
                     nearest = dist;
                     nonPenImpact = hitMop;
                  }
               }
            }
         }

         if (!this.doesPenetrate() && hitEntity != null) {
            mop = new MovingObjectPosition(hitEntity, nonPenImpact.hitVec);
         }

         if (hitCoin != null) {
            Vec3 vec = Vec3.createVectorHelper(coinHit.hitVec.xCoord - this.posX, coinHit.hitVec.yCoord - this.posY, coinHit.hitVec.zCoord - this.posZ);
            this.beamLength = vec.lengthVector();
            double range = 50.0;
            List<Entity> targets = this.worldObj
               .getEntitiesWithinAABB(
                  Entity.class,
                  AxisAlignedBB.getBoundingBox(
                        coinHit.hitVec.xCoord,
                        coinHit.hitVec.yCoord,
                        coinHit.hitVec.zCoord,
                        coinHit.hitVec.xCoord,
                        coinHit.hitVec.yCoord,
                        coinHit.hitVec.zCoord
                     )
                     .expand(range, range, range)
               );
            Entity nearestCoin = null;
            Entity nearestPlayer = null;
            Entity nearestMob = null;
            Entity nearestOther = null;
            double coinDist = 0.0;
            double playerDist = 0.0;
            double mobDist = 0.0;
            double otherDist = 0.0;
            hitCoin.setDead();

            for (Entity entityx : targets) {
               if (entityx != this.getThrower() && !entityx.isDead) {
                  double dist = entityx.getDistanceToEntity(hitCoin);
                  if (!(dist > range)) {
                     if (entityx instanceof EntityCoin) {
                        if (coinDist == 0.0 || dist < coinDist) {
                           coinDist = dist;
                           nearestCoin = entityx;
                        }
                     } else if (entityx instanceof EntityPlayer) {
                        if (playerDist == 0.0 || dist < playerDist) {
                           playerDist = dist;
                           nearestPlayer = entityx;
                        }
                     } else if (entityx instanceof EntityMob) {
                        if (mobDist == 0.0 || dist < mobDist) {
                           mobDist = dist;
                           nearestMob = entityx;
                        }
                     } else if (entityx instanceof EntityLivingBase && (otherDist == 0.0 || dist < otherDist)) {
                        otherDist = dist;
                        nearestOther = entityx;
                     }
                  }
               }
            }

            Entity target = nearestCoin != null
               ? nearestCoin
               : (nearestPlayer != null ? nearestPlayer : (nearestMob != null ? nearestMob : (nearestOther != null ? nearestOther : null)));
            if (target != null) {
               EntityBulletBeamBase newBeam = new EntityBulletBeamBase(
                  hitCoin.getThrower() != null ? hitCoin.getThrower() : this.thrower, this.config, this.damage * 1.25F
               );
               newBeam.setPosition(coinHit.hitVec.xCoord, coinHit.hitVec.yCoord, coinHit.hitVec.zCoord);
               Vec3 delta = Vec3.createVectorHelper(target.posX - newBeam.posX, target.posY + target.height / 2.0 - newBeam.posY, target.posZ - newBeam.posZ);
               newBeam.setRotationsFromVector(delta);
               newBeam.performHitscanExternal(250.0);
               this.worldObj.spawnEntityInWorld(newBeam);
            } else {
               EntityBulletBeamBase newBeam = new EntityBulletBeamBase(
                  hitCoin.getThrower() != null ? hitCoin.getThrower() : this.thrower, this.config, this.damage * 1.25F
               );
               newBeam.setPosition(coinHit.hitVec.xCoord, coinHit.hitVec.yCoord, coinHit.hitVec.zCoord);
               newBeam.setRotationsFromVector(Vec3.createVectorHelper(this.rand.nextGaussian() * 0.5, -1.0, this.rand.nextGaussian() * 0.5));
               newBeam.performHitscanExternal(250.0);
               this.worldObj.spawnEntityInWorld(newBeam);
            }

            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "vanillaExt");
            data.setString("mode", "largeexplode");
            data.setFloat("size", 1.5F);
            data.setByte("count", (byte)1);
            PacketThreading.createAllAroundThreadedPacket(
               new AuxParticlePacketNT(data, coinHit.hitVec.xCoord, coinHit.hitVec.yCoord, coinHit.hitVec.zCoord),
               new TargetPoint(this.worldObj.provider.dimensionId, coinHit.hitVec.xCoord, coinHit.hitVec.yCoord, coinHit.hitVec.zCoord, 100.0)
            );
            return;
         }
      }

      if (mop != null) {
         if (mop.typeOfHit == MovingObjectType.BLOCK && this.worldObj.getBlock(mop.blockX, mop.blockY, mop.blockZ) == Blocks.portal) {
            this.setInPortal();
         } else {
            this.onImpact(mop);
         }

         Vec3 vec = Vec3.createVectorHelper(mop.hitVec.xCoord - this.posX, mop.hitVec.yCoord - this.posY, mop.hitVec.zCoord - this.posZ);
         this.beamLength = vec.lengthVector();
      } else {
         Vec3 vec = Vec3.createVectorHelper(nextPos.xCoord - this.posX, nextPos.yCoord - this.posY, nextPos.zCoord - this.posZ);
         this.beamLength = vec.lengthVector();
      }
   }

   protected void onImpact(MovingObjectPosition mop) {
      if (!this.worldObj.isRemote && this.config.onImpactBeam != null) {
         this.config.onImpactBeam.accept(this, mop);
      }
   }

   public boolean doesImpactEntities() {
      return this.config.impactsEntities;
   }

   public boolean doesPenetrate() {
      return this.config.doesPenetrate;
   }

   public boolean isSpectral() {
      return this.config.isSpectral;
   }

   @SideOnly(Side.CLIENT)
   public float getShadowSize() {
      return 0.0F;
   }

   protected void writeEntityToNBT(NBTTagCompound nbt) {
   }

   public boolean writeToNBTOptional(NBTTagCompound nbt) {
      return false;
   }

   public void readEntityFromNBT(NBTTagCompound nbt) {
      this.setDead();
   }

   public void writeSpawnData(ByteBuf buf) {
      buf.writeDouble(this.beamLength);
      buf.writeFloat(this.rotationYaw);
      buf.writeFloat(this.rotationPitch);
   }

   public void readSpawnData(ByteBuf buf) {
      this.beamLength = buf.readDouble();
      this.rotationYaw = buf.readFloat();
      this.rotationPitch = buf.readFloat();
   }

   @SideOnly(Side.CLIENT)
   public boolean canRenderOnFire() {
      return false;
   }
}
