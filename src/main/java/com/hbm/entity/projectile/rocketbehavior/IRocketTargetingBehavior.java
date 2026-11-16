package com.hbm.entity.projectile.rocketbehavior;

import com.hbm.entity.projectile.EntityArtilleryRocket;
import net.minecraft.entity.Entity;

public interface IRocketTargetingBehavior {
   void recalculateTargetPosition(EntityArtilleryRocket var1, Entity var2);
}
