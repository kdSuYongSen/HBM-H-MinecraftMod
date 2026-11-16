package com.hbm.particle;

import com.hbm.main.ModEventHandlerClient;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.world.World;

@SideOnly(Side.CLIENT)
public class ParticleFoam extends EntityFX {
   private int age;
   public int maxAge;
   private float baseScale = 1.0F;
   private float maxScale = 1.5F;
   private List<ParticleFoam.TrailPoint> trail = new ArrayList<>();
   private int trailLength = 15;
   private float initialVelocity;
   private float buoyancy = 0.05F;
   private float jitter = 0.15F;
   private float drag = 0.96F;
   private int explosionPhase;

   public ParticleFoam(TextureManager p_i1213_1_, World p_i1218_1_, double p_i1218_2_, double p_i1218_4_, double p_i1218_6_) {
      super(p_i1218_1_, p_i1218_2_, p_i1218_4_, p_i1218_6_);
      this.particleIcon = ModEventHandlerClient.particleBase;
      this.maxAge = 60 + this.rand.nextInt(60);
      this.particleGravity = 0.005F + this.rand.nextFloat() * 0.015F;
      this.initialVelocity = 2.0F + this.rand.nextFloat() * 3.0F;
      this.motionY = this.initialVelocity;
      double angle = this.rand.nextDouble() * Math.PI * 2.0;
      double strength = this.rand.nextDouble() * 0.5;
      this.motionX = Math.cos(angle) * strength;
      this.motionZ = Math.sin(angle) * strength;
      this.explosionPhase = 0;
      this.particleScale = 0.3F + this.rand.nextFloat() * 0.7F;
   }

   public void setBaseScale(float f) {
      this.baseScale = f;
   }

   public void setMaxScale(float f) {
      this.maxScale = f;
   }

   public void setTrailLength(int length) {
      this.trailLength = length;
   }

   public void setBuoyancy(float buoyancy) {
      this.buoyancy = buoyancy;
   }

   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.trail.add(0, new ParticleFoam.TrailPoint(this.posX, this.posY, this.posZ, this.particleAlpha));

      while (this.trail.size() > this.trailLength) {
         this.trail.remove(this.trail.size() - 1);
      }

      this.age++;
      if (this.age == this.maxAge) {
         this.setDead();
      }

      float phaseRatio = (float)this.age / this.maxAge;
      if (phaseRatio < 0.3F) {
         this.explosionPhase = 0;
         if (phaseRatio < 0.15F) {
            this.motionY = this.motionY + this.buoyancy * 6.0F;
         } else {
            this.motionY = this.motionY + this.buoyancy * (1.0F - phaseRatio / 0.3F) * 2.0F;
         }

         this.particleScale = this.baseScale + (this.maxScale - this.baseScale) * (phaseRatio / 0.3F);
      } else if (phaseRatio < 0.6F) {
         this.explosionPhase = 1;
         this.motionY *= 0.98F;
         this.particleScale = this.maxScale;
      } else {
         this.explosionPhase = 2;
         this.motionY = this.motionY - this.particleGravity;
         this.particleScale = this.maxScale * (1.0F - (phaseRatio - 0.6F) / 0.4F * 0.7F);
      }

      this.particleAlpha = 0.8F * (1.0F - phaseRatio * phaseRatio);
      this.motionX = this.motionX + (this.rand.nextFloat() - 0.5F) * this.jitter;
      this.motionZ = this.motionZ + (this.rand.nextFloat() - 0.5F) * this.jitter;
      this.motionX = this.motionX * this.drag;
      this.motionY = this.motionY * this.drag;
      this.motionZ = this.motionZ * this.drag;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      if (this.onGround || this.isInWeb) {
         this.setDead();
      }
   }

   public int getFXLayer() {
      return 1;
   }

   public void renderParticle(
      Tessellator p_70539_1_, float p_70539_2_, float p_70539_3_, float p_70539_4_, float p_70539_5_, float p_70539_6_, float p_70539_7_
   ) {
      this.renderFoamBubbles(
         p_70539_1_,
         p_70539_2_,
         p_70539_3_,
         p_70539_4_,
         p_70539_5_,
         p_70539_6_,
         p_70539_7_,
         this.posX,
         this.posY,
         this.posZ,
         this.particleScale,
         this.particleAlpha
      );

      for (int i = 1; i < this.trail.size(); i++) {
         ParticleFoam.TrailPoint point = this.trail.get(i);
         float trailScale = this.particleScale * (1.0F - (float)i / this.trailLength);
         float trailAlpha = this.particleAlpha * (1.0F - (float)i / this.trailLength) * 0.7F;
         this.renderFoamBubbles(
            p_70539_1_, p_70539_2_, p_70539_3_, p_70539_4_, p_70539_5_, p_70539_6_, p_70539_7_, point.x, point.y, point.z, trailScale, trailAlpha
         );
      }
   }

   private void renderFoamBubbles(
      Tessellator tessellator,
      float p_70539_2_,
      float p_70539_3_,
      float p_70539_4_,
      float p_70539_5_,
      float p_70539_6_,
      float p_70539_7_,
      double x,
      double y,
      double z,
      float scale,
      float alpha
   ) {
      Random urandom = new Random(this.getEntityId() + (long)(x * 100.0) + (long)(y * 10.0) + (long)z);
      int bubbleCount = this.explosionPhase == 0 ? 8 : (this.explosionPhase == 1 ? 6 : 4);

      for (int i = 0; i < bubbleCount; i++) {
         float whiteness = 0.9F + urandom.nextFloat() * 0.1F;
         tessellator.setColorRGBA_F(whiteness, whiteness, whiteness, alpha);
         tessellator.setNormal(0.0F, 1.0F, 0.0F);
         float bubbleScale = scale * (urandom.nextFloat() * 0.5F + 0.75F);
         float offset = this.explosionPhase == 0 ? 0.4F : (this.explosionPhase == 1 ? 0.6F : 0.9F);
         float pX = (float)(x - interpPosX + urandom.nextGaussian() * offset);
         float pY = (float)(y - interpPosY + urandom.nextGaussian() * offset * 0.7F);
         float pZ = (float)(z - interpPosZ + urandom.nextGaussian() * offset);
         tessellator.addVertexWithUV(
            pX - p_70539_3_ * bubbleScale - p_70539_6_ * bubbleScale,
            pY - p_70539_4_ * bubbleScale,
            pZ - p_70539_5_ * bubbleScale - p_70539_7_ * bubbleScale,
            this.particleIcon.getMaxU(),
            this.particleIcon.getMaxV()
         );
         tessellator.addVertexWithUV(
            pX - p_70539_3_ * bubbleScale + p_70539_6_ * bubbleScale,
            pY + p_70539_4_ * bubbleScale,
            pZ - p_70539_5_ * bubbleScale + p_70539_7_ * bubbleScale,
            this.particleIcon.getMaxU(),
            this.particleIcon.getMinV()
         );
         tessellator.addVertexWithUV(
            pX + p_70539_3_ * bubbleScale + p_70539_6_ * bubbleScale,
            pY + p_70539_4_ * bubbleScale,
            pZ + p_70539_5_ * bubbleScale + p_70539_7_ * bubbleScale,
            this.particleIcon.getMinU(),
            this.particleIcon.getMinV()
         );
         tessellator.addVertexWithUV(
            pX + p_70539_3_ * bubbleScale - p_70539_6_ * bubbleScale,
            pY - p_70539_4_ * bubbleScale,
            pZ + p_70539_5_ * bubbleScale - p_70539_7_ * bubbleScale,
            this.particleIcon.getMinU(),
            this.particleIcon.getMaxV()
         );
      }
   }

   private static class TrailPoint {
      double x;
      double y;
      double z;

      public TrailPoint(double x, double y, double z, float alpha) {
         this.x = x;
         this.y = y;
         this.z = z;
      }
   }
}
