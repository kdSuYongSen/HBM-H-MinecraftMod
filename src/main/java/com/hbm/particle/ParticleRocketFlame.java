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
public class ParticleRocketFlame extends EntityFX {
   private int age;
   private int maxAge;

   public ParticleRocketFlame(TextureManager p_i1213_1_, World p_i1218_1_, double p_i1218_2_, double p_i1218_4_, double p_i1218_6_) {
      super(p_i1218_1_, p_i1218_2_, p_i1218_4_, p_i1218_6_);
      this.particleIcon = ModEventHandlerClient.particleBase;
      this.maxAge = 300 + this.rand.nextInt(50);
      this.particleScale = 1.0F;
   }

   public ParticleRocketFlame setScale(float scale) {
      this.particleScale = scale;
      return this;
   }

   public ParticleRocketFlame setMaxAge(int maxAge) {
      this.maxAge = maxAge;
      return this;
   }

   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.age++;
      if (this.age == this.maxAge) {
         this.setDead();
      }

      this.motionX *= 0.91;
      this.motionY *= 0.91;
      this.motionZ *= 0.91;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
   }

   public int getFXLayer() {
      return 1;
   }

   public void renderParticle(Tessellator p_70539_1_, float interp, float sX, float sY, float sZ, float dX, float dZ) {
      Random urandom = new Random(this.getEntityId());

      for (int i = 0; i < 10; i++) {
         float add = urandom.nextFloat() * 0.3F;
         float dark = 1.0F - Math.min(this.age / (this.maxAge * 0.25F), 1.0F);
         this.particleRed = 1.0F * dark + add;
         this.particleGreen = 0.6F * dark + add;
         this.particleBlue = 0.0F + add;
         this.particleAlpha = (float)Math.pow(1.0F - Math.min((float)this.age / this.maxAge, 1.0F), 0.5);
         p_70539_1_.setColorRGBA_F(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha * 0.75F);
         p_70539_1_.setNormal(0.0F, 1.0F, 0.0F);
         p_70539_1_.setBrightness(240);
         float spread = (float)Math.pow((float)this.age / this.maxAge * 4.0F, 1.5) + 1.0F;
         spread *= this.particleScale;
         float sideOffset = (float)(0.25 * this.particleScale);
         float scale = (urandom.nextFloat() * 0.5F + 0.1F + (float)this.age / this.maxAge * 2.0F) * this.particleScale;
         float pX = (float)(this.prevPosX + sideOffset + (this.posX - this.prevPosX) * interp - interpPosX + (urandom.nextGaussian() - 1.0) * 0.2F * spread);
         float pY = (float)(this.prevPosY + (this.posY - this.prevPosY) * interp - interpPosY + (urandom.nextGaussian() - 1.0) * 0.5 * spread);
         float pZ = (float)(this.prevPosZ + sideOffset + (this.posZ - this.prevPosZ) * interp - interpPosZ + (urandom.nextGaussian() - 1.0) * 0.2F * spread);
         p_70539_1_.addVertexWithUV(
            pX - sX * scale - dX * scale, pY - sY * scale, pZ - sZ * scale - dZ * scale, this.particleIcon.getMaxU(), this.particleIcon.getMaxV()
         );
         p_70539_1_.addVertexWithUV(
            pX - sX * scale + dX * scale, pY + sY * scale, pZ - sZ * scale + dZ * scale, this.particleIcon.getMaxU(), this.particleIcon.getMinV()
         );
         p_70539_1_.addVertexWithUV(
            pX + sX * scale + dX * scale, pY + sY * scale, pZ + sZ * scale + dZ * scale, this.particleIcon.getMinU(), this.particleIcon.getMinV()
         );
         p_70539_1_.addVertexWithUV(
            pX + sX * scale - dX * scale, pY - sY * scale, pZ + sZ * scale - dZ * scale, this.particleIcon.getMinU(), this.particleIcon.getMaxV()
         );
      }
   }
}
