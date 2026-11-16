package com.hbm.entity.particle;

import net.minecraft.world.World;

public class EntityFogFX extends EntityModFX {
   public EntityFogFX(World world) {
      super(world, 0.0, 0.0, 0.0);
   }

   public EntityFogFX(World p_i1225_1_, double p_i1225_2_, double p_i1225_4_, double p_i1225_6_, double p_i1225_8_, double p_i1225_10_, double p_i1225_12_) {
      this(p_i1225_1_, p_i1225_2_, p_i1225_4_, p_i1225_6_, p_i1225_8_, p_i1225_10_, p_i1225_12_, 1.0F);
   }

   public EntityFogFX(
      World p_i1226_1_, double p_i1226_2_, double p_i1226_4_, double p_i1226_6_, double p_i1226_8_, double p_i1226_10_, double p_i1226_12_, float p_i1226_14_
   ) {
      super(p_i1226_1_, p_i1226_2_, p_i1226_4_, p_i1226_6_, 0.0, 0.0, 0.0);
      this.motionX *= 0.1F;
      this.motionY *= 0.1F;
      this.motionZ *= 0.1F;
      this.motionX += p_i1226_8_;
      this.motionY += p_i1226_10_;
      this.motionZ += p_i1226_12_;
      this.particleRed = this.particleGreen = this.particleBlue = (float)(Math.random() * 0.3F);
      this.particleScale *= 0.75F;
      this.particleScale *= p_i1226_14_;
      this.smokeParticleScale = this.particleScale;
      this.noClip = false;
   }

   @Override
   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      if (this.maxAge < 400) {
         this.maxAge = 400;
      }

      this.particleAge++;
      if (this.particleAge >= this.maxAge) {
         this.setDead();
      }

      this.motionX *= 0.96F;
      this.motionY *= 0.96F;
      this.motionZ *= 0.96F;
      if (this.onGround) {
         this.motionX *= 0.7F;
         this.motionZ *= 0.7F;
      }
   }
}
