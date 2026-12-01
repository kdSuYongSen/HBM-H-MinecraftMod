// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/entity/mob/ai/EntityAIBehemothGun.java（1:1，仅重写包名）
package com.hbm.hashup.space.entity.mob.ai;

import com.hbm.entity.projectile.EntityArtilleryShell;
import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.items.weapon.sedna.factory.XFactory762mm;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.Vec3;

public class EntityAIBehemothGun extends EntityAIBase {
   private EntityCreature owner;
   private EntityLivingBase target;
   private int delay;
   private int timer;
   private int switchAttackDistance;
   private boolean artilleryMode;
   private int reloadTimer;
   private int reloadDelay;

   public EntityAIBehemothGun(EntityCreature owner, boolean checkSight, boolean nearbyOnly, int delay, int switchAttackDistance, int reloadDelay) {
      this.owner = owner;
      this.delay = delay;
      this.timer = delay;
      this.switchAttackDistance = switchAttackDistance;
      this.artilleryMode = false;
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
         if (dist > this.switchAttackDistance) {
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
         } else {
            this.fireGatlingBarrage();
         }

         this.timer = this.delay;
      }

      this.owner.rotationYaw = this.owner.rotationYawHead;
   }

   private void fireGatlingBarrage() {
      double xOffset = Math.cos(Math.toRadians(this.owner.rotationYaw)) * 1.5;
      double zOffset = Math.sin(Math.toRadians(this.owner.rotationYaw)) * 1.5;
      double yOffset = 10.0;
      double targetX = this.target.posX - (this.owner.posX + xOffset);
      double targetY = this.target.posY + this.target.getEyeHeight() - (this.owner.posY + yOffset);
      double targetZ = this.target.posZ - (this.owner.posZ + zOffset);
      double distance = Math.sqrt(targetX * targetX + targetY * targetY + targetZ * targetZ);
      targetX /= distance;
      targetY /= distance;
      targetZ /= distance;
      EntityBulletBaseMK4 bullet = new EntityBulletBaseMK4(
         this.owner, XFactory762mm.r762_ap.setKnockback(0.0F), 0.5F, 0.01F, this.owner.posX + xOffset, this.owner.posY + yOffset, this.owner.posZ + zOffset
      );
      bullet.setPosition(this.owner.posX + xOffset, this.owner.posY + yOffset, this.owner.posZ + zOffset);
      bullet.motionX = targetX * 0.5;
      bullet.motionY = targetY * 0.5;
      bullet.motionZ = targetZ * 0.5;
      this.owner.worldObj.spawnEntityInWorld(bullet);
      this.owner.playSound("hbm:weapon.calShoot", 15.0F, 1.0F);
   }

   private void fireArtilleryShell() {
      if (this.reloadTimer <= 0) {
         EntityArtilleryShell grenade = new EntityArtilleryShell(this.owner.worldObj);
         grenade.setType(9);
         grenade.setPosition(this.owner.posX, this.owner.posY + 14.0, this.owner.posZ);
         Vec3 vec = Vec3.createVectorHelper(this.target.posX - this.owner.posX, 0.0, this.target.posZ - this.owner.posZ);
         grenade.motionX = vec.xCoord * 0.05;
         grenade.motionY = 0.5 + this.owner.getRNG().nextDouble() * 0.5;
         grenade.motionZ = vec.zCoord * 0.05;
         grenade.setThrowableHeading(grenade.motionX, grenade.motionY * 6.0, grenade.motionZ, 5.0F, 0.0F);
         grenade.setTarget(this.target.posX, this.target.posZ, this.target.posY);
         this.owner.worldObj.playSoundEffect(this.owner.posX, this.owner.posY, this.owner.posZ, "hbm:turret.jeremy_fire", 25.0F, 1.0F);
         this.owner.worldObj.spawnEntityInWorld(grenade);
         this.reloadTimer = this.reloadDelay;
      } else {
         this.reloadTimer--;
      }
   }
}
