// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/entity/mob/ai/EntityAIStepTowardsTarget.java（1:1，仅重写包名）
package com.hbm.hashup.space.entity.mob.ai;

import java.util.Random;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.MathHelper;

public class EntityAIStepTowardsTarget extends EntityAIBase {
   private final EntityCreature entity;
   private final double stepDistance;
   private final double speed;
   private final int stepDuration;
   private final int stepCooldown;
   private final double minDistance;
   private int stepTimer;
   private final Random random = new Random();

   public EntityAIStepTowardsTarget(EntityCreature entity, double stepDistance, double speed, int stepDuration, int stepCooldown, double minDistance) {
      this.entity = entity;
      this.stepDistance = stepDistance;
      this.speed = speed;
      this.stepDuration = stepDuration;
      this.stepCooldown = stepCooldown;
      this.minDistance = minDistance;
      this.stepTimer = 0;
      this.setMutexBits(0);
   }

   public boolean shouldExecute() {
      return true;
   }

   public void startExecuting() {
      this.stepTimer = 0;
   }

   public boolean continueExecuting() {
      return true;
   }

   public void updateTask() {
      if (this.stepTimer > 0) {
         this.stepTimer--;
      } else {
         EntityLivingBase target = this.entity.getAttackTarget();
         if (target != null && target.isEntityAlive()) {
            double dx = target.posX - this.entity.posX;
            double dz = target.posZ - this.entity.posZ;
            double distance = Math.sqrt(dx * dx + dz * dz);
            this.entity.playSound("hbmhashup:entity.beep", 1.0F, 1.0F);
            if (distance > this.minDistance) {
               dx = dx / distance * this.stepDistance;
               dz = dz / distance * this.stepDistance;
               this.entity.getNavigator().tryMoveToXYZ(this.entity.posX + dx, this.entity.posY, this.entity.posZ + dz, this.speed);
            }
         } else {
            int randomX = MathHelper.floor_double(this.entity.posX) + this.random.nextInt(10) - 5;
            int randomZ = MathHelper.floor_double(this.entity.posZ) + this.random.nextInt(10) - 5;
            int randomY = MathHelper.floor_double(this.entity.posY);
            this.entity.getNavigator().tryMoveToXYZ(randomX, randomY, randomZ, this.speed);
         }

         this.stepTimer = this.stepDuration + this.stepCooldown;
      }
   }
}
