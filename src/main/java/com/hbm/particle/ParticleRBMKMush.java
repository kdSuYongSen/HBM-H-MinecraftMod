package com.hbm.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class ParticleRBMKMush extends EntityFX {
   private static final ResourceLocation texture = new ResourceLocation("hbm:textures/particle/rbmk_mush.png");
   private TextureManager theRenderEngine;
   private int age;
   private int maxAge;

   public ParticleRBMKMush(TextureManager p_i1213_1_, World p_i1218_1_, double p_i1218_2_, double p_i1218_4_, double p_i1218_6_, float scale) {
      super(p_i1218_1_, p_i1218_2_, p_i1218_4_, p_i1218_6_);
      this.theRenderEngine = p_i1213_1_;
      this.maxAge = 50;
      this.particleRed = this.particleGreen = this.particleBlue = 0.0F;
      this.particleScale = scale;
   }

   public ParticleRBMKMush(
      TextureManager p_i1213_1_, World p_i1218_1_, double p_i1218_2_, double p_i1218_4_, double p_i1218_6_, float red, float green, float blue, float scale
   ) {
      super(p_i1218_1_, p_i1218_2_, p_i1218_4_, p_i1218_6_);
      this.theRenderEngine = p_i1213_1_;
      this.maxAge = 50;
      this.particleRed = red;
      this.particleGreen = green;
      this.particleBlue = blue;
      this.particleScale = scale;
   }

   public void onUpdate() {
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      this.age++;
      if (this.age == this.maxAge) {
         this.setDead();
      }
   }

   public int getFXLayer() {
      return 3;
   }

   public void renderParticle(Tessellator tessellator, float p_70539_2_, float x, float y, float z, float sx, float sz) {
      this.theRenderEngine.bindTexture(texture);
      int segs = 30;
      double frame = 1.0 / segs;
      int prog = this.age * segs / this.maxAge;
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDisable(2896);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 1);
      GL11.glAlphaFunc(516, 0.0F);
      GL11.glDepthMask(false);
      RenderHelper.disableStandardItemLighting();
      boolean fog = GL11.glIsEnabled(2912);
      if (fog) {
         GL11.glDisable(2912);
      }

      tessellator.startDrawingQuads();
      tessellator.setNormal(0.0F, 1.0F, 0.0F);
      tessellator.setBrightness(240);
      float scale = this.particleScale;
      float pX = (float)(this.prevPosX + (this.posX - this.prevPosX) * p_70539_2_ - interpPosX);
      float pY = (float)(this.prevPosY + (this.posY - this.prevPosY) * p_70539_2_ - interpPosY) + this.particleScale;
      float pZ = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * p_70539_2_ - interpPosZ);
      tessellator.addVertexWithUV(pX - x * scale - sx * scale, pY - y * scale, pZ - z * scale - sz * scale, 1.0, (prog + 1) * frame);
      tessellator.addVertexWithUV(pX - x * scale + sx * scale, pY + y * scale, pZ - z * scale + sz * scale, 1.0, prog * frame);
      tessellator.addVertexWithUV(pX + x * scale + sx * scale, pY + y * scale, pZ + z * scale + sz * scale, 0.0, prog * frame);
      tessellator.addVertexWithUV(pX + x * scale - sx * scale, pY - y * scale, pZ + z * scale - sz * scale, 0.0, (prog + 1) * frame);
      tessellator.draw();
      if (fog) {
         GL11.glEnable(2912);
      }

      GL11.glPolygonOffset(0.0F, 0.0F);
      GL11.glEnable(2896);
   }
}
