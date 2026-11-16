package com.hbm.entity.mob.ai;

import com.hbm.entity.mob.IFlyingCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;

public class EntityAIStartFlying extends EntityAIBase {
   private EntityLivingBase living;
   private IFlyingCreature flying;

   public EntityAIStartFlying(EntityLivingBase living, IFlyingCreature flying) {
      this.living = living;
      this.flying = flying;
   }

   public boolean shouldExecute() {
      return this.flying.getFlyingState() == 0 && (this.living.getAITarget() != null || this.living.isBurning() || this.living.getRNG().nextInt(600) == 0);
   }

   public void startExecuting() {
      this.flying.setFlyingState(1);
   }
}
