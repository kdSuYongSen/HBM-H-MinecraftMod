// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/entity/mob/ai/EntityAISwimAway.java（1:1，仅重写包名）
package com.hbm.hashup.space.entity.mob.ai;

import java.util.List;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;

public class EntityAISwimAway extends EntityAIBase {
   private EntityCreature fish;
   private double speed;
   private EntityPlayer closestPlayer;
   private double randPosY;
   private double randPosX;
   private double randPosZ;

   public EntityAISwimAway(EntityCreature fish, double speed) {
      this.fish = fish;
      this.speed = speed;
   }

   public boolean shouldExecute() {
      List players = this.fish.worldObj.getEntitiesWithinAABB(EntityPlayer.class, this.fish.boundingBox.expand(5.0, 3.0, 5.0));
      if (!players.isEmpty()) {
         this.closestPlayer = (EntityPlayer)players.get(0);
         Vec3 vec3 = RandomPositionGenerator.findRandomTarget(this.fish, 5, 4);
         this.randPosX = vec3.xCoord;
         this.randPosY = vec3.yCoord;
         this.randPosZ = vec3.zCoord;
         return true;
      } else {
         return false;
      }
   }

   public void startExecuting() {
      this.fish.getNavigator().tryMoveToXYZ(this.randPosX, this.randPosY, this.randPosZ, this.speed);
   }

   public boolean continueExecuting() {
      return this.fish.getDistanceToEntity(this.closestPlayer) < 10.0F;
   }
}
