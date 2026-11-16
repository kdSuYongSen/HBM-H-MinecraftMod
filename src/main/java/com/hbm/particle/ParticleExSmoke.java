package com.hbm.particle;

import com.hbm.main.ModEventHandlerClient;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.world.World;

@SideOnly(Side.CLIENT)
public class ParticleExSmoke extends EntityFX {
   private int age;
   public int maxAge;

   public ParticleExSmoke(TextureManager p_i1213_1_, World p_i1218_1_, double p_i1218_2_, double p_i1218_4_, double p_i1218_6_) {
      super(p_i1218_1_, p_i1218_2_, p_i1218_4_, p_i1218_6_);
      this.particleIcon = ModEventHandlerClient.particleBase;
      this.maxAge = 100 + this.rand.nextInt(40);
   }

   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.particleAlpha = 1.0F - (float)this.age / this.maxAge;
      this.age++;
      if (this.age == this.maxAge) {
         this.setDead();
      }

      this.motionX *= 0.7599999785423279;
      this.motionY *= 0.7599999785423279;
      this.motionZ *= 0.7599999785423279;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
   }

   public int getFXLayer() {
      return 1;
   }

   public void renderParticle(
      Tessellator p_70539_1_, float p_70539_2_, float p_70539_3_, float p_70539_4_, float p_70539_5_, float p_70539_6_, float p_70539_7_
   ) {
      Random urandom = new Random(this.getEntityId());

      for (int i = 0; i < 6; i++) {
         this.particleRed = this.particleGreen = this.particleBlue = urandom.nextFloat() * 0.25F + 0.25F;
         p_70539_1_.setColorRGBA_F(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha);
         p_70539_1_.setNormal(0.0F, 1.0F, 0.0F);
         float scale = urandom.nextFloat() + 0.5F;
         float pX = (float)(this.prevPosX + (this.posX - this.prevPosX) * p_70539_2_ - interpPosX + (urandom.nextGaussian() - 1.0) * 0.75);
         float pY = (float)(this.prevPosY + (this.posY - this.prevPosY) * p_70539_2_ - interpPosY + (urandom.nextGaussian() - 1.0) * 0.75);
         float pZ = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * p_70539_2_ - interpPosZ + (urandom.nextGaussian() - 1.0) * 0.75);
         p_70539_1_.addVertexWithUV(
            pX - p_70539_3_ * scale - p_70539_6_ * scale,
            pY - p_70539_4_ * scale,
            pZ - p_70539_5_ * scale - p_70539_7_ * scale,
            this.particleIcon.getMaxU(),
            this.particleIcon.getMaxV()
         );
         p_70539_1_.addVertexWithUV(
            pX - p_70539_3_ * scale + p_70539_6_ * scale,
            pY + p_70539_4_ * scale,
            pZ - p_70539_5_ * scale + p_70539_7_ * scale,
            this.particleIcon.getMaxU(),
            this.particleIcon.getMinV()
         );
         p_70539_1_.addVertexWithUV(
            pX + p_70539_3_ * scale + p_70539_6_ * scale,
            pY + p_70539_4_ * scale,
            pZ + p_70539_5_ * scale + p_70539_7_ * scale,
            this.particleIcon.getMinU(),
            this.particleIcon.getMinV()
         );
         p_70539_1_.addVertexWithUV(
            pX + p_70539_3_ * scale - p_70539_6_ * scale,
            pY - p_70539_4_ * scale,
            pZ + p_70539_5_ * scale - p_70539_7_ * scale,
            this.particleIcon.getMinU(),
            this.particleIcon.getMaxV()
         );
      }
   }
}
