package com.hbm.particle;

import com.hbm.main.ModEventHandlerClient;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.world.World;

@SideOnly(Side.CLIENT)
public class ParticleCoolingTower extends EntityFX {
   private float baseScale = 1.0F;
   private float maxScale = 1.0F;
   private float lift = 0.3F;
   private float strafe = 0.075F;
   private boolean windDir = true;
   private float alphaMod = 0.25F;

   public ParticleCoolingTower(TextureManager texman, World world, double x, double y, double z) {
      super(world, x, y, z);
      this.particleIcon = ModEventHandlerClient.particleBase;
      this.particleRed = this.particleGreen = this.particleBlue = 0.9F + world.rand.nextFloat() * 0.05F;
      this.noClip = true;
   }

   public void setBaseScale(float f) {
      this.baseScale = f;
   }

   public void setMaxScale(float f) {
      this.maxScale = f;
   }

   public void setLift(float f) {
      this.lift = f;
   }

   public void setLife(int i) {
      this.particleMaxAge = i;
   }

   public void setStrafe(float f) {
      this.strafe = f;
   }

   public void noWind() {
      this.windDir = false;
   }

   public void alphaMod(float mod) {
      this.alphaMod = mod;
   }

   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      float ageScale = (float)this.particleAge / this.particleMaxAge;
      this.particleAlpha = this.alphaMod - ageScale * this.alphaMod;
      this.particleScale = this.baseScale + (float)Math.pow(this.maxScale * ageScale - this.baseScale, 2.0);
      this.particleAge++;
      if (this.lift > 0.0F && this.motionY < this.lift) {
         this.motionY += 0.01F;
      }

      if (this.lift < 0.0F && this.motionY > this.lift) {
         this.motionY -= 0.01F;
      }

      this.motionX = this.motionX + this.rand.nextGaussian() * this.strafe * ageScale;
      this.motionZ = this.motionZ + this.rand.nextGaussian() * this.strafe * ageScale;
      if (this.windDir) {
         this.motionX += 0.02 * ageScale;
         this.motionZ -= 0.01 * ageScale;
      }

      if (this.particleAge == this.particleMaxAge) {
         this.setDead();
      }

      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.motionX *= 0.925;
      this.motionY *= 0.925;
      this.motionZ *= 0.925;
   }

   public int getFXLayer() {
      return 1;
   }

   public void renderParticle(Tessellator tess, float interp, float fX, float fY, float fZ, float sX, float sZ) {
      tess.setNormal(0.0F, 1.0F, 0.0F);
      tess.setColorRGBA_F(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha);
      float scale = this.particleScale;
      float pX = (float)(this.prevPosX + (this.posX - this.prevPosX) * interp - interpPosX);
      float pY = (float)(this.prevPosY + (this.posY - this.prevPosY) * interp - interpPosY);
      float pZ = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * interp - interpPosZ);
      tess.addVertexWithUV(
         pX - fX * scale - sX * scale, pY - fY * scale, pZ - fZ * scale - sZ * scale, this.particleIcon.getMaxU(), this.particleIcon.getMaxV()
      );
      tess.addVertexWithUV(
         pX - fX * scale + sX * scale, pY + fY * scale, pZ - fZ * scale + sZ * scale, this.particleIcon.getMaxU(), this.particleIcon.getMinV()
      );
      tess.addVertexWithUV(
         pX + fX * scale + sX * scale, pY + fY * scale, pZ + fZ * scale + sZ * scale, this.particleIcon.getMinU(), this.particleIcon.getMinV()
      );
      tess.addVertexWithUV(
         pX + fX * scale - sX * scale, pY - fY * scale, pZ + fZ * scale - sZ * scale, this.particleIcon.getMinU(), this.particleIcon.getMaxV()
      );
   }
}
