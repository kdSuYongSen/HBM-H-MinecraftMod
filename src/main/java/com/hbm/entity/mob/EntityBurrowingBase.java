package com.hbm.entity.mob;

import net.minecraft.entity.EntityCreature;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public abstract class EntityBurrowingBase extends EntityCreature {
   protected float airDrag;
   protected float airDragY;
   protected float groundDrag;
   protected float groundDragY;

   public EntityBurrowingBase(World world) {
      super(world);
      this.noClip = true;
      this.airDrag = 0.995F;
      this.airDragY = 0.997F;
      this.groundDrag = 0.98F;
      this.groundDragY = 0.995F;
   }

   public float getEyeHeight() {
      return this.height * 0.5F;
   }

   public boolean attackEntityFrom(DamageSource source, float amount) {
      return !this.isEntityInvulnerable() && source != DamageSource.drown && source != DamageSource.inWall ? super.attackEntityFrom(source, amount) : false;
   }

   protected void fall(float dist) {
   }

   protected void updateFallState(double distFallen, boolean onGround) {
   }

   protected void updateEntityActionState() {
   }

   public void moveEntityWithHeading(float strafe, float forward) {
      float drag = this.groundDrag;
      float dragY = this.groundDragY;
      if (!this.isEntityInsideOpaqueBlock() && !this.isInWater() && !this.handleLavaMovement()) {
         drag = this.airDrag;
         dragY = this.airDragY;
      }

      this.moveFlying(strafe, forward, 0.02F);
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.motionX *= drag;
      this.motionY *= dragY;
      this.motionZ *= drag;
   }

   public boolean isOnLadder() {
      return false;
   }

   public boolean canFly() {
      return false;
   }

   protected boolean isAIEnabled() {
      return true;
   }

   protected boolean canSupportMovement() {
      return this.isEntityInsideOpaqueBlock() || this.canFly();
   }
}
