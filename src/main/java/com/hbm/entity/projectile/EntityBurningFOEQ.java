package com.hbm.entity.projectile;

import com.hbm.explosion.ExplosionLarge;
import com.hbm.explosion.ExplosionNukeGeneric;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityBurningFOEQ extends EntityThrowable {
   public EntityBurningFOEQ(World p_i1582_1_) {
      super(p_i1582_1_);
      this.ignoreFrustumCheck = true;
   }

   public void onUpdate() {
      this.lastTickPosX = this.prevPosX = this.posX;
      this.lastTickPosY = this.prevPosY = this.posY;
      this.lastTickPosZ = this.prevPosZ = this.posZ;
      this.setPosition(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
      if (this.motionY > -4.0) {
         this.motionY -= 0.1;
      }

      this.rotation();
      if (this.worldObj.getBlock((int)this.posX, (int)this.posY, (int)this.posZ) != Blocks.air) {
         if (!this.worldObj.isRemote) {
            for (int i = 0; i < 25; i++) {
               ExplosionLarge.explode(
                  this.worldObj,
                  this.posX + 0.5 + this.rand.nextGaussian() * 5.0,
                  this.posY + 0.5 + this.rand.nextGaussian() * 5.0,
                  this.posZ + 0.5 + this.rand.nextGaussian() * 5.0,
                  10.0F,
                  this.rand.nextBoolean(),
                  false,
                  false
               );
            }

            ExplosionNukeGeneric.waste(this.worldObj, (int)this.posX, (int)this.posY, (int)this.posZ, 35);
         }

         this.setDead();
      }
   }

   public void rotation() {
      float f2 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
      this.rotationYaw = (float)(Math.atan2(this.motionX, this.motionZ) * 180.0 / Math.PI);
      this.rotationPitch = (float)(Math.atan2(this.motionY, f2) * 180.0 / Math.PI) - 90.0F;

      while (this.rotationPitch - this.prevRotationPitch < -180.0F) {
         this.prevRotationPitch -= 360.0F;
      }

      while (this.rotationPitch - this.prevRotationPitch >= 180.0F) {
         this.prevRotationPitch += 360.0F;
      }

      while (this.rotationYaw - this.prevRotationYaw < -180.0F) {
         this.prevRotationYaw -= 360.0F;
      }

      while (this.rotationYaw - this.prevRotationYaw >= 180.0F) {
         this.prevRotationYaw += 360.0F;
      }
   }

   protected void onImpact(MovingObjectPosition p_70184_1_) {
   }

   @SideOnly(Side.CLIENT)
   public boolean isInRangeToRenderDist(double distance) {
      return distance < 100000.0;
   }

   @SideOnly(Side.CLIENT)
   public int getBrightnessForRender(float p_70070_1_) {
      return 15728880;
   }

   public float getBrightness(float p_70013_1_) {
      return 1.0F;
   }
}
