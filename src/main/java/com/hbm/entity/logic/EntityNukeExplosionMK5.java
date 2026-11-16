package com.hbm.entity.logic;

import com.hbm.config.BombConfig;
import com.hbm.config.GeneralConfig;
import com.hbm.entity.effect.EntityFalloutRain;
import com.hbm.explosion.ExplosionNukeGeneric;
import com.hbm.explosion.ExplosionNukeRayBatched;
import com.hbm.interfaces.IExplosionRay;
import com.hbm.main.MainRegistry;
import com.hbm.saveddata.satellites.SatelliteDetector;
import com.hbm.util.ContaminationUtil;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.apache.logging.log4j.Level;

public class EntityNukeExplosionMK5 extends EntityExplosionChunkloading {
   public int strength;
   public int speed;
   public int length;
   private long explosionStart;
   public boolean fallout = true;
   private int falloutAdd = 0;
   private IExplosionRay explosion;

   public EntityNukeExplosionMK5(World p_i1582_1_) {
      super(p_i1582_1_);
   }

   public EntityNukeExplosionMK5(World world, int strength, int speed, int length) {
      super(world);
      this.strength = strength;
      this.speed = speed;
      this.length = length;
   }

   public void onUpdate() {
      if (this.strength == 0) {
         this.clearChunkLoader();
         this.setDead();
      } else {
         if (!this.worldObj.isRemote) {
            this.loadChunk((int)Math.floor(this.posX / 16.0), (int)Math.floor(this.posZ / 16.0));
         }

         for (Object player : this.worldObj.playerEntities) {
            ((EntityPlayer)player).triggerAchievement(MainRegistry.achManhattan);
         }

         if (!this.worldObj.isRemote && this.fallout && this.explosion != null && this.ticksExisted < 10 && this.strength >= 75) {
            this.radiate(2500000.0F / (this.ticksExisted * 5 + 1), this.length * 2);
         }

         ExplosionNukeGeneric.dealDamage(this.worldObj, this.posX, this.posY, this.posZ, this.length * 2);
         if (this.explosion == null) {
            this.explosionStart = System.currentTimeMillis();
            this.explosion = new ExplosionNukeRayBatched(this.worldObj, (int)this.posX, (int)this.posY, (int)this.posZ, this.strength, this.speed, this.length);
            SatelliteDetector.reportEvent(this.worldObj, 1200, SatelliteDetector.BurstIntensity.HIGH, this.posX, this.posZ);
         }

         if (!this.explosion.isComplete()) {
            this.explosion.cacheChunksTick(BombConfig.mk5);
            this.explosion.destructionTick(BombConfig.mk5);
         } else {
            if (GeneralConfig.enableExtendedLogging && this.explosionStart != 0L) {
               MainRegistry.logger
                  .log(Level.INFO, "[NUKE] Explosion complete. Time elapsed: {}ms", new Object[]{System.currentTimeMillis() - this.explosionStart});
            }

            if (this.fallout) {
               EntityFalloutRain fallout = new EntityFalloutRain(this.worldObj);
               fallout.posX = this.posX;
               fallout.posY = this.posY;
               fallout.posZ = this.posZ;
               fallout.setScale((int)(this.length * 2.5 + this.falloutAdd) * BombConfig.falloutRange / 100);
               this.worldObj.spawnEntityInWorld(fallout);
            }

            this.clearChunkLoader();
            this.setDead();
         }
      }
   }

   private void radiate(float rads, double range) {
      for (EntityLivingBase e : this.worldObj
         .getEntitiesWithinAABB(
            EntityLivingBase.class, AxisAlignedBB.getBoundingBox(this.posX, this.posY, this.posZ, this.posX, this.posY, this.posZ).expand(range, range, range)
         )) {
         Vec3 vec = Vec3.createVectorHelper(e.posX - this.posX, e.posY + e.getEyeHeight() - this.posY, e.posZ - this.posZ);
         double len = vec.lengthVector();
         vec = vec.normalize();
         float res = 0.0F;

         for (int i = 1; i < len; i++) {
            int ix = (int)Math.floor(this.posX + vec.xCoord * i);
            int iy = (int)Math.floor(this.posY + vec.yCoord * i);
            int iz = (int)Math.floor(this.posZ + vec.zCoord * i);
            res += this.worldObj.getBlock(ix, iy, iz).getExplosionResistance(null);
         }

         if (res < 1.0F) {
            res = 1.0F;
         }

         float var16 = rads / res;
         var16 /= (float)(len * len);
         ContaminationUtil.contaminate(e, ContaminationUtil.HazardType.RADIATION, ContaminationUtil.ContaminationType.RAD_BYPASS, var16);
      }
   }

   public void setDead() {
      if (this.explosion != null) {
         this.explosion.cancel();
      }

      super.setDead();
   }

   protected void readEntityFromNBT(NBTTagCompound nbt) {
      this.ticksExisted = nbt.getInteger("ticksExisted");
   }

   protected void writeEntityToNBT(NBTTagCompound nbt) {
      nbt.setInteger("ticksExisted", this.ticksExisted);
   }

   public static EntityNukeExplosionMK5 statFac(World world, int r, double x, double y, double z) {
      if (GeneralConfig.enableExtendedLogging && !world.isRemote) {
         MainRegistry.logger.log(Level.INFO, "[NUKE] Initialized explosion at {} / {} / {} with strength {}!", new Object[]{x, y, z, r});
      }

      if (r == 0) {
         r = 25;
      }

      r *= 2;
      EntityNukeExplosionMK5 mk5 = new EntityNukeExplosionMK5(world);
      mk5.strength = r;
      mk5.speed = (int)Math.ceil(100000 / mk5.strength);
      mk5.setPosition(x, y, z);
      mk5.length = mk5.strength / 2;
      mk5.loadChunk((int)Math.floor(x / 16.0), (int)Math.floor(z / 16.0));
      return mk5;
   }

   public static EntityNukeExplosionMK5 statFacNoRad(World world, int r, double x, double y, double z) {
      EntityNukeExplosionMK5 mk5 = statFac(world, r, x, y, z);
      mk5.fallout = false;
      return mk5;
   }

   public EntityNukeExplosionMK5 moreFallout(int fallout) {
      this.falloutAdd = fallout;
      return this;
   }
}
