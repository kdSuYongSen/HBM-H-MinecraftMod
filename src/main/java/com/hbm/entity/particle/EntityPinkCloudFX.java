package com.hbm.entity.particle;

import com.hbm.blocks.ModBlocks;
import com.hbm.explosion.ExplosionChaos;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityPinkCloudFX extends EntityModFX {
   public EntityPinkCloudFX(World world) {
      super(world, 0.0, 0.0, 0.0);
   }

   public EntityPinkCloudFX(
      World p_i1225_1_, double p_i1225_2_, double p_i1225_4_, double p_i1225_6_, double p_i1225_8_, double p_i1225_10_, double p_i1225_12_
   ) {
      this(p_i1225_1_, p_i1225_2_, p_i1225_4_, p_i1225_6_, p_i1225_8_, p_i1225_10_, p_i1225_12_, 1.0F);
   }

   public EntityPinkCloudFX(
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
      if (this.maxAge < 900) {
         this.maxAge = this.rand.nextInt(301) + 900;
      }

      if (!this.worldObj.isRemote && this.rand.nextInt(50) == 0) {
         ExplosionChaos.pc(this.worldObj, (int)this.posX, (int)this.posY, (int)this.posZ, 2.0);
      }

      this.particleAge++;
      if (this.particleAge >= this.maxAge) {
         this.setDead();
      }

      this.motionX *= 0.7599999785423279;
      this.motionY *= 0.7599999785423279;
      this.motionZ *= 0.7599999785423279;
      if (this.onGround) {
         this.motionX *= 0.7F;
         this.motionZ *= 0.7F;
      }

      if (this.worldObj.isRaining()
         && this.worldObj.canBlockSeeTheSky(MathHelper.floor_double(this.posX), MathHelper.floor_double(this.posY), MathHelper.floor_double(this.posZ))) {
         this.motionY -= 0.01;
      }

      double subdivisions = 4.0;

      for (int i = 0; i < subdivisions; i++) {
         this.posX = this.posX + this.motionX / subdivisions;
         this.posY = this.posY + this.motionY / subdivisions;
         this.posZ = this.posZ + this.motionZ / subdivisions;
         if (this.worldObj.getBlock((int)this.posX, (int)this.posY, (int)this.posZ) == ModBlocks.radiorec) {
            this.setDead();
            int meta = this.worldObj.getBlockMetadata((int)this.posX, (int)this.posY, (int)this.posZ);
            this.worldObj.setBlock((int)this.posX, (int)this.posY, (int)this.posZ, ModBlocks.broadcaster_pc, meta, 2);
         }

         if (this.worldObj.getBlock((int)this.posX, (int)this.posY, (int)this.posZ).isNormalCube()) {
            if (this.rand.nextInt(5) != 0) {
               this.setDead();
            }

            this.posX = this.posX - this.motionX / subdivisions;
            this.posY = this.posY - this.motionY / subdivisions;
            this.posZ = this.posZ - this.motionZ / subdivisions;
            this.motionX = 0.0;
            this.motionY = 0.0;
            this.motionZ = 0.0;
         }
      }
   }
}
