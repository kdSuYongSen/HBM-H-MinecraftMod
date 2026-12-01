// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/entity/mob/ai/EntityAISwimmingVTwo.java（1:1，仅重写包名）
package com.hbm.hashup.space.entity.mob.ai;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.util.Vec3;

public class EntityAISwimmingVTwo extends EntityAIBase {
   private EntityCreature fish;
   private double xPosition;
   private double yPosition;
   private double zPosition;
   private double speed;

   public EntityAISwimmingVTwo(EntityCreature fish, double speed) {
      this.fish = fish;
      this.speed = speed;
      this.setMutexBits(1);
   }

   public boolean shouldExecute() {
      if (this.fish.getRNG().nextInt(120) != 0) {
         return false;
      } else {
         Vec3 randomTarget = RandomPositionGenerator.findRandomTarget(this.fish, 10, 7);
         if (randomTarget == null) {
            return false;
         } else {
            this.xPosition = randomTarget.xCoord;
            this.yPosition = randomTarget.yCoord;
            this.zPosition = randomTarget.zCoord;
            return true;
         }
      }
   }

   public boolean continueExecuting() {
      return !this.fish.getNavigator().noPath();
   }

   public void startExecuting() {
      this.fish.getNavigator().tryMoveToXYZ(this.xPosition, this.yPosition, this.zPosition, this.speed);
   }
}
