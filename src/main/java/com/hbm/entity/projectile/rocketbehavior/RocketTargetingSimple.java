package com.hbm.entity.projectile.rocketbehavior;

import com.hbm.entity.projectile.EntityArtilleryRocket;
import net.minecraft.entity.Entity;

public class RocketTargetingSimple implements IRocketTargetingBehavior {
   @Override
   public void recalculateTargetPosition(EntityArtilleryRocket rocket, Entity target) {
      rocket.setTarget(target.posX, target.posY - target.yOffset + target.height * 0.5, target.posZ);
   }
}
