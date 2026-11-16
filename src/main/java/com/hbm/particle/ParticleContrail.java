package com.hbm.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class ParticleContrail extends EntityFX {
   private static final ResourceLocation texture = new ResourceLocation("hbm:textures/particle/contrail.png");
   private TextureManager theRenderEngine;
   private int age;
   private int maxAge;

   public ParticleContrail(TextureManager p_i1213_1_, World p_i1218_1_, double p_i1218_2_, double p_i1218_4_, double p_i1218_6_) {
      super(p_i1218_1_, p_i1218_2_, p_i1218_4_, p_i1218_6_);
      this.theRenderEngine = p_i1213_1_;
      this.maxAge = 100 + this.rand.nextInt(40);
      this.particleRed = this.particleGreen = this.particleBlue = 0.0F;
      this.particleScale = 1.0F;
   }

   public ParticleContrail(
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
      this.particleAlpha = 1.0F - (float)this.age / this.maxAge;
      this.age++;
      if (this.age == this.maxAge) {
         this.setDead();
      }
   }

   public int getFXLayer() {
      return 3;
   }

   public void renderParticle(
      Tessellator p_70539_1_, float p_70539_2_, float p_70539_3_, float p_70539_4_, float p_70539_5_, float p_70539_6_, float p_70539_7_
   ) {
      this.theRenderEngine.bindTexture(texture);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDisable(2896);
      GL11.glEnable(3042);
      GL11.glDepthMask(false);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      RenderHelper.disableStandardItemLighting();
      Random urandom = new Random(this.getEntityId());
      EntityPlayer player = Minecraft.getMinecraft().thePlayer;
      double dX = player.lastTickPosX + (player.posX - player.lastTickPosX) * p_70539_2_;
      double dY = player.lastTickPosY + (player.posY - player.lastTickPosY) * p_70539_2_;
      double dZ = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * p_70539_2_;

      for (int i = 0; i < 6; i++) {
         p_70539_1_.startDrawingQuads();
         float mod = urandom.nextFloat() * 0.2F + 0.2F;
         p_70539_1_.setColorRGBA_F(this.particleRed + mod, this.particleGreen + mod, this.particleBlue + mod, this.particleAlpha);
         p_70539_1_.setNormal(0.0F, 1.0F, 0.0F);
         p_70539_1_.setBrightness(240);
         float scale = (this.particleAlpha + 0.5F) * this.particleScale;
         float pX = (float)(this.prevPosX + (this.posX - this.prevPosX) * p_70539_2_ - dX + urandom.nextGaussian() * 0.5 * this.particleScale);
         float pY = (float)(this.prevPosY + (this.posY - this.prevPosY) * p_70539_2_ - dY + urandom.nextGaussian() * 0.5 * this.particleScale);
         float pZ = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * p_70539_2_ - dZ + urandom.nextGaussian() * 0.5 * this.particleScale);
         p_70539_1_.addVertexWithUV(
            pX - p_70539_3_ * scale - p_70539_6_ * scale, pY - p_70539_4_ * scale, pZ - p_70539_5_ * scale - p_70539_7_ * scale, 1.0, 1.0
         );
         p_70539_1_.addVertexWithUV(
            pX - p_70539_3_ * scale + p_70539_6_ * scale, pY + p_70539_4_ * scale, pZ - p_70539_5_ * scale + p_70539_7_ * scale, 1.0, 0.0
         );
         p_70539_1_.addVertexWithUV(
            pX + p_70539_3_ * scale + p_70539_6_ * scale, pY + p_70539_4_ * scale, pZ + p_70539_5_ * scale + p_70539_7_ * scale, 0.0, 0.0
         );
         p_70539_1_.addVertexWithUV(
            pX + p_70539_3_ * scale - p_70539_6_ * scale, pY - p_70539_4_ * scale, pZ + p_70539_5_ * scale - p_70539_7_ * scale, 0.0, 1.0
         );
         p_70539_1_.draw();
      }

      GL11.glPolygonOffset(0.0F, 0.0F);
      GL11.glEnable(2896);
   }
}
