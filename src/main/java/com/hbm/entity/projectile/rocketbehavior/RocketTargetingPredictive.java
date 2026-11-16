package com.hbm.entity.projectile.rocketbehavior;

import com.hbm.entity.projectile.EntityArtilleryRocket;
import net.minecraft.entity.Entity;
import net.minecraft.util.Vec3;

public class RocketTargetingPredictive implements IRocketTargetingBehavior {
   private double[][] targetMotion = new double[20][3];

   @Override
   public void recalculateTargetPosition(EntityArtilleryRocket rocket, Entity target) {
      Vec3 speed = Vec3.createVectorHelper(rocket.motionX, rocket.motionY, rocket.motionZ);
      Vec3 delta = Vec3.createVectorHelper(target.posX - rocket.posX, target.posY - rocket.posY, target.posZ - rocket.posZ);
      double eta = delta.lengthVector() - speed.lengthVector();
      double motionX = target.motionX;
      double motionY = target.motionY;
      double motionZ = target.motionZ;

      for (int i = 1; i < 20; i++) {
         this.targetMotion[i - 1] = this.targetMotion[i];
         motionX += this.targetMotion[i][0];
         motionY += this.targetMotion[i][1];
         motionZ += this.targetMotion[i][2];
      }

      this.targetMotion[19][0] = target.motionX;
      this.targetMotion[19][1] = target.motionY;
      this.targetMotion[19][2] = target.motionZ;
      if (eta <= 1.0) {
         rocket.setTarget(target.posX, target.posY - target.yOffset + target.height * 0.5, target.posZ);
      } else {
         double predX = target.posX + motionX / 20.0 * eta;
         double predY = target.posY - target.yOffset + target.height * 0.5 + motionY / 20.0 * eta;
         double predZ = target.posZ + motionZ / 20.0 * eta;
         rocket.setTarget(predX, predY, predZ);
      }
   }
}
