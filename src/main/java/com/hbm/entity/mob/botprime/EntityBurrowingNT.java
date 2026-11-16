package com.hbm.entity.mob.botprime;

import net.minecraft.entity.EntityCreature;
import net.minecraft.world.World;

@Deprecated
public abstract class EntityBurrowingNT extends EntityCreature {
   protected float dragInAir;
   protected float dragInGround;

   public EntityBurrowingNT(World world) {
      super(world);
   }

   protected void fall(float dist) {
   }

   public float getEyeHeight() {
      return this.height * 0.5F;
   }

   public boolean getIsHead() {
      return false;
   }

   protected void updateFallState(double distFallen, boolean onGround) {
   }

   public void moveEntityWithHeading(float strafe, float forward) {
      float drag = this.dragInGround;
      if (!this.isEntityInsideOpaqueBlock() && !this.isInWater() && !this.handleLavaMovement()) {
         drag = this.dragInAir;
      }

      if (!this.getIsHead()) {
         drag *= 0.9F;
      }

      this.moveFlying(strafe, forward, 0.02F);
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.motionX *= drag;
      this.motionY *= drag;
      this.motionZ *= drag;
   }

   public boolean isOnLadder() {
      return false;
   }
}
