package com.hbm.entity.projectile;

import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;

public class EntityCoin extends EntityThrowableInterp {
   public EntityCoin(World world) {
      super(world);
      this.setSize(1.0F, 1.0F);
      this.yOffset = 0.5F;
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
   }

   public void setPosition(double x, double y, double z) {
      this.posX = x;
      this.posY = y;
      this.posZ = z;
      float f = this.width / 2.0F;
      this.boundingBox.setBounds(x - f, y - this.yOffset + this.ySize, z - f, x + f, y - this.yOffset + this.ySize + this.height, z + f);
   }

   @Override
   protected void onImpact(MovingObjectPosition mop) {
      if (mop.typeOfHit == MovingObjectType.BLOCK) {
         this.setDead();
      }
   }

   @Override
   protected float getAirDrag() {
      return 1.0F;
   }

   @Override
   public double getGravityVelocity() {
      return 0.02;
   }

   public boolean canBeCollidedWith() {
      return true;
   }

   public boolean canAttackWithItem() {
      return true;
   }
}
