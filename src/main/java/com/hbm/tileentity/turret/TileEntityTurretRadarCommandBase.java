package com.hbm.tileentity.turret;

import com.hbm.lib.Library;
import com.hbm.tileentity.IRadarCommandReceiver;
import com.hbm.util.Vec3NT;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.util.Vec3;

public abstract class TileEntityTurretRadarCommandBase extends TileEntityTurretBaseNT implements IRadarCommandReceiver {
   public boolean radarDesignatedTarget = false;

   @Override
   public boolean sendCommandEntity(Entity target) {
      if (this.target != null || !this.isOn) {
         return false;
      } else if (target != null && target.isEntityAlive()) {
         this.radarDesignatedTarget = true;
         if (this.entityAcceptableTarget(target) && this.entityInLOS(target)) {
            Vec3 pos = this.getTurretPos();
            Vec3 ent = this.getEntityPos(target);
            double dist = pos.distanceTo(ent);
            if (dist > this.getDecetorRange() * 4.0) {
               this.turnTowards(ent);
               return true;
            } else {
               this.target = target;
               return true;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public boolean sendCommandPosition(int x, int y, int z) {
      if (!this.isOn) {
         return false;
      } else {
         this.turnTowards(new Vec3NT(x, y, z));
         return true;
      }
   }

   @Override
   public void updateEntity() {
      if (this.worldObj.isRemote) {
         this.lastRotationPitch = this.rotationPitch;
         this.lastRotationYaw = this.rotationYaw;
         this.rotationPitch = this.syncRotationPitch;
         this.rotationYaw = this.syncRotationYaw;
      }

      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         this.aligned = false;
         if (this.target != null && !this.target.isEntityAlive()) {
            this.target = null;
            this.radarDesignatedTarget = false;
            this.stattrak++;
         }

         if (this.target != null && !this.entityInLOS(this.target)) {
            this.target = null;
            this.radarDesignatedTarget = false;
         }

         if (this.target != null) {
            this.tPos = this.getEntityPos(this.target);
         } else {
            this.tPos = null;
         }

         if (!this.isOn() || !this.hasPower()) {
            this.target = null;
            this.tPos = null;
         } else if (this.tPos != null) {
            this.alignTurret();
         }

         if (this.target != null && !this.target.isEntityAlive()) {
            this.target = null;
            this.tPos = null;
            this.radarDesignatedTarget = false;
            this.stattrak++;
         }

         if (this.isOn() && this.hasPower()) {
            this.searchTimer--;
            this.setPower(this.getPower() - this.getConsumption());
            if (this.searchTimer <= 0) {
               this.searchTimer = this.getDecetorInterval();
               if (this.target == null) {
                  this.seekNewTarget();
               }
            }
         } else {
            this.searchTimer = 0;
         }

         if (this.aligned) {
            this.updateFiringTick();
         }

         this.power = Library.chargeTEFromItems(this.slots, 10, this.power, this.getMaxPower());
         this.networkPackNT(250);
         if (this.usesCasings() && this.casingDelay() > 0) {
            if (this.casingDelay > 0) {
               this.casingDelay--;
            } else {
               this.spawnCasing();
            }
         }
      } else if (Math.abs(this.lastRotationYaw - this.rotationYaw) > Math.PI) {
         if (this.lastRotationYaw < this.rotationYaw) {
            this.lastRotationYaw += Math.PI * 2;
         } else {
            this.lastRotationYaw -= Math.PI * 2;
         }
      }
   }

   @Override
   public boolean entityInLOS(Entity e) {
      if (!e.isDead && e.isEntityAlive()) {
         if (!this.hasThermalVision() && e instanceof EntityLivingBase && ((EntityLivingBase)e).isPotionActive(Potion.invisibility)) {
            return false;
         } else {
            Vec3 pos = this.getTurretPos();
            Vec3 ent = this.getEntityPos(e);
            Vec3 delta = Vec3.createVectorHelper(ent.xCoord - pos.xCoord, ent.yCoord - pos.yCoord, ent.zCoord - pos.zCoord);
            double length = delta.lengthVector();
            if (!(length < this.getDecetorGrace()) && (this.radarDesignatedTarget || !(length > this.getDecetorRange() * 1.1))) {
               delta = delta.normalize();
               double pitch = Math.asin(delta.yCoord / delta.lengthVector());
               double pitchDeg = Math.toDegrees(pitch);
               return !(pitchDeg < -this.getTurretDepression()) && !(pitchDeg > this.getTurretElevation())
                  ? !Library.isObstructedOpaque(this.worldObj, ent.xCoord, ent.yCoord, ent.zCoord, pos.xCoord, pos.yCoord, pos.zCoord)
                  : false;
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }
}
