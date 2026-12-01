// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/entity/mob/ai/EntityAITankshell.java（1:1，仅重写包名）
package com.hbm.hashup.space.entity.mob.ai;

import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.handler.CasingEjector;
import com.hbm.items.weapon.sedna.factory.XFactory12ga;
import com.hbm.items.weapon.sedna.factory.XFactoryRocket;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.particle.SpentCasing;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;

public class EntityAITankshell extends EntityAIBase {
   private EntityCreature owner;
   private EntityLivingBase target;
   private int delay;
   private int timer;
   private int AttackDistance;
   private boolean artilleryMode;
   private int reloadTimer;
   private int reloadDelay;
   protected static CasingEjector ejector = new CasingEjector().setMotion(0.0, 0.6, -1.0).setAngleRange(0.1F, 0.1F);
   protected SpentCasing cachedCasingConfig = null;

   public EntityAITankshell(EntityCreature owner, boolean checkSight, boolean nearbyOnly, int delay, int switchAttackDistance, int reloadDelay) {
      this.owner = owner;
      this.delay = delay;
      this.timer = delay;
      this.AttackDistance = switchAttackDistance;
      this.artilleryMode = true;
      this.reloadTimer = reloadDelay;
      this.reloadDelay = reloadDelay;
   }

   public boolean shouldExecute() {
      EntityLivingBase entity = this.owner.getAttackTarget();
      if (entity == null) {
         return false;
      } else {
         this.target = entity;
         double dist = Vec3.createVectorHelper(this.target.posX - this.owner.posX, this.target.posY - this.owner.posY, this.target.posZ - this.owner.posZ)
            .lengthVector();
         if (dist > this.AttackDistance) {
            this.artilleryMode = true;
         } else {
            this.artilleryMode = false;
         }

         return dist > 2.0 && dist < 50.0;
      }
   }

   public boolean continueExecuting() {
      return this.shouldExecute() || !this.owner.getNavigator().noPath();
   }

   public void updateTask() {
      this.timer--;
      if (this.timer <= 0) {
         if (this.artilleryMode) {
            this.fireArtilleryShell();
         }

         this.timer = this.delay;
      }

      this.owner.rotationYaw = this.owner.rotationYawHead;
   }

   protected CasingEjector getEjector() {
      return ejector;
   }

   protected Vec3 getCasingSpawnPos() {
      return Vec3.createVectorHelper(this.owner.posX, this.owner.posY, this.owner.posZ);
   }

   protected void spawnCasing() {
      this.cachedCasingConfig = new SpentCasing(SpentCasing.CasingType.SHOTGUN)
         .setColor(15064320, 7697781)
         .setScale(10.0F)
         .register("TankGa")
         .setupSmoke(0.02F, 0.5, 60, 20)
         .setMaxAge(60);
      if (this.cachedCasingConfig != null) {
         CasingEjector ej = this.getEjector();
         Vec3 spawn = this.getCasingSpawnPos();
         NBTTagCompound data = new NBTTagCompound();
         data.setString("type", "casing");
         data.setFloat("pitch", 0.0F);
         data.setFloat("yaw", this.owner.rotationYawHead);
         data.setBoolean("crouched", false);
         data.setString("name", this.cachedCasingConfig.getName());
         if (ej != null) {
            data.setInteger("ej", ej.getId());
         }

         PacketDispatcher.wrapper
            .sendToAllAround(
               new AuxParticlePacketNT(data, spawn.xCoord, spawn.yCoord, spawn.zCoord),
               new TargetPoint(this.owner.worldObj.provider.dimensionId, this.owner.posX, this.owner.posY, this.owner.posZ, 50.0)
            );
         this.cachedCasingConfig = null;
      }
   }

   private void fireArtilleryShell() {
      if (this.reloadTimer <= 0) {
         double xOffset = Math.cos(Math.toRadians(this.owner.rotationYawHead)) * 0.0;
         double zOffset = Math.sin(Math.toRadians(this.owner.rotationYawHead)) * 1.5;
         double yOffset = 10.0;
         double targetX = this.target.posX - (this.owner.posX + xOffset);
         double targetY = this.target.posY + this.target.getEyeHeight() - (this.owner.posY + yOffset);
         double targetZ = this.target.posZ - (this.owner.posZ + zOffset);
         double distance = Math.sqrt(targetX * targetX + targetY * targetY + targetZ * targetZ);
         targetX /= distance;
         targetY /= distance;
         targetZ /= distance;
         this.spawnCasing();
         if (distance > 30.0) {
            if (this.owner.getHealth() < 30.0F) {
               EntityBulletBaseMK4 bullet = new EntityBulletBaseMK4(
                  this.owner, XFactoryRocket.rocket_qd[3], 4.0F, 0.01F, this.owner.posX, this.owner.posY + 3.0, this.owner.posZ
               );
               bullet.setPosition(this.owner.posX, this.owner.posY + 3.0, this.owner.posZ);
               bullet.motionX = targetX * 0.5;
               bullet.motionZ = targetZ * 0.5;
               bullet.motionY = targetY * 0.1;
               this.owner.worldObj.spawnEntityInWorld(bullet);
            } else {
               EntityBulletBaseMK4 bullet = new EntityBulletBaseMK4(
                  this.owner, XFactoryRocket.rocket_qd[1], 4.0F, 0.01F, this.owner.posX, this.owner.posY + 3.0, this.owner.posZ
               );
               bullet.setPosition(this.owner.posX, this.owner.posY + 3.0, this.owner.posZ);
               bullet.motionX = targetX * 0.5;
               bullet.motionZ = targetZ * 0.5;
               bullet.motionY = targetY * 0.1;
               this.owner.worldObj.spawnEntityInWorld(bullet);
            }
         } else {
            for (int i = 0; i < 8; i++) {
               EntityBulletBaseMK4 bullet = new EntityBulletBaseMK4(
                  this.owner, XFactory12ga.g12_explosive, 4.0F, 0.01F, this.owner.posX, this.owner.posY + 3.0, this.owner.posZ
               );
               bullet.setPosition(this.owner.posX, this.owner.posY + 3.0, this.owner.posZ);
               bullet.motionX = targetX * (0.2 + 0.5 * Math.random());
               bullet.motionZ = targetZ * (0.2 + 0.5 * Math.random());
               bullet.motionY = targetY * 0.1;
               this.owner.worldObj.spawnEntityInWorld(bullet);
            }
         }

         this.owner.worldObj.playSoundEffect(this.owner.posX, this.owner.posY, this.owner.posZ, "hbm:turret.jeremy_fire", 25.0F, 1.0F);
         this.reloadTimer = this.reloadDelay;
      } else {
         this.reloadTimer--;
      }

      if (this.reloadTimer == 20) {
         this.owner.worldObj.playSoundEffect(this.owner.posX, this.owner.posY, this.owner.posZ, "hbm:turret.jeremy_reload", 3.0F, 1.0F);
      }
   }
}
