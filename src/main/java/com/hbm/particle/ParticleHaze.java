package com.hbm.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class ParticleHaze extends EntityFX {
   private static final ResourceLocation texture = new ResourceLocation("hbm:textures/particle/haze.png");
   private final TextureManager theRenderEngine;
   private final int maxAge;

   public ParticleHaze(TextureManager p_i1213_1_, World p_i1218_1_, double p_i1218_2_, double p_i1218_4_, double p_i1218_6_) {
      super(p_i1218_1_, p_i1218_2_, p_i1218_4_, p_i1218_6_);
      this.theRenderEngine = p_i1213_1_;
      this.maxAge = 600 + this.rand.nextInt(100);
      this.particleRed = this.particleGreen = this.particleBlue = 0.0F;
      this.particleScale = 10.0F;
   }

   public ParticleHaze(
      TextureManager p_i1213_1_, World p_i1218_1_, double p_i1218_2_, double p_i1218_4_, double p_i1218_6_, float red, float green, float blue, float scale
   ) {
      super(p_i1218_1_, p_i1218_2_, p_i1218_4_, p_i1218_6_);
      this.theRenderEngine = p_i1213_1_;
      this.maxAge = 100 + this.rand.nextInt(40);
      this.particleRed = red;
      this.particleGreen = green;
      this.particleBlue = blue;
      this.particleScale = scale;
   }

   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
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

      int x = (int)Math.floor(this.posX) + this.rand.nextInt(15) - 7;
      int z = (int)Math.floor(this.posZ) + this.rand.nextInt(15) - 7;
      int y = this.worldObj.getHeightValue(x, z);
      this.worldObj.spawnParticle("lava", x + this.rand.nextDouble(), y + 0.1, z + this.rand.nextDouble(), 0.0, 0.0, 0.0);
   }

   public int getFXLayer() {
      return 3;
   }

   public void renderParticle(Tessellator tess, float p_70539_2_, float p_70539_3_, float p_70539_4_, float p_70539_5_, float p_70539_6_, float p_70539_7_) {
      this.theRenderEngine.bindTexture(texture);
      float alpha = 0.0F;
      alpha = (float)Math.sin(this.particleAge * Math.PI / 400.0) * 0.25F;
      GL11.glColor4f(1.0F, 1.0F, 1.0F, alpha * 0.1F);
      GL11.glDisable(2896);
      GL11.glEnable(3042);
      GL11.glEnable(32826);
      GL11.glAlphaFunc(516, 0.0F);
      GL11.glDepthMask(false);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      RenderHelper.disableStandardItemLighting();
      Random rand = new Random(50L);
      GL11.glPushMatrix();

      for (int i = 0; i < 25; i++) {
         double dX = rand.nextGaussian() * 2.5;
         double dY = rand.nextGaussian() * 0.15;
         double dZ = rand.nextGaussian() * 2.5;
         double size = (rand.nextDouble() * 0.25 + 0.75) * this.particleScale;
         GL11.glTranslatef((float)dX, (float)dY, (float)dZ);
         float pX = (float)(this.prevPosX + (this.posX - this.prevPosX) * p_70539_2_ - interpPosX + rand.nextGaussian() * 0.5);
         float pY = (float)(this.prevPosY + (this.posY - this.prevPosY) * p_70539_2_ - interpPosY + rand.nextGaussian() * 0.5);
         float pZ = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * p_70539_2_ - interpPosZ + rand.nextGaussian() * 0.5);
         tess.startDrawingQuads();
         tess.setNormal(0.0F, 1.0F, 0.0F);
         tess.setBrightness(240);
         tess.addVertexWithUV(pX - p_70539_3_ * size - p_70539_6_ * size, pY - p_70539_4_ * size, pZ - p_70539_5_ * size - p_70539_7_ * size, 1.0, 1.0);
         tess.addVertexWithUV(pX - p_70539_3_ * size + p_70539_6_ * size, pY + p_70539_4_ * size, pZ - p_70539_5_ * size + p_70539_7_ * size, 1.0, 0.0);
         tess.addVertexWithUV(pX + p_70539_3_ * size + p_70539_6_ * size, pY + p_70539_4_ * size, pZ + p_70539_5_ * size + p_70539_7_ * size, 0.0, 0.0);
         tess.addVertexWithUV(pX + p_70539_3_ * size - p_70539_6_ * size, pY - p_70539_4_ * size, pZ + p_70539_5_ * size - p_70539_7_ * size, 0.0, 1.0);
         tess.draw();
      }

      GL11.glPopMatrix();
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glDisable(32826);
      GL11.glEnable(2896);
      GL11.glDepthMask(true);
      GL11.glPolygonOffset(0.0F, 0.0F);
      GL11.glEnable(2896);
   }
}
