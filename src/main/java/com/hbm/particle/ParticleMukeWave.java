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
public class ParticleMukeWave extends EntityFX {
   private static final ResourceLocation texture = new ResourceLocation("hbm:textures/particle/shockwave.png");
   private TextureManager theRenderEngine;
   private float waveScale = 45.0F;

   public ParticleMukeWave(TextureManager texman, World world, double x, double y, double z) {
      super(world, x, y, z);
      this.theRenderEngine = texman;
      this.particleMaxAge = 25;
   }

   public int getFXLayer() {
      return 3;
   }

   public void setup(float scale, int maxAge) {
      this.waveScale = scale;
      this.particleMaxAge = maxAge;
   }

   public void renderParticle(Tessellator tess, float interp, float x, float y, float z, float tx, float tz) {
      this.theRenderEngine.bindTexture(texture);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDisable(2896);
      GL11.glEnable(3042);
      GL11.glAlphaFunc(516, 0.0F);
      GL11.glDepthMask(false);
      GL11.glBlendFunc(770, 1);
      GL11.glDisable(2884);
      RenderHelper.disableStandardItemLighting();
      boolean fog = GL11.glIsEnabled(2912);
      if (fog) {
         GL11.glDisable(2912);
      }

      tess.startDrawingQuads();
      tess.setNormal(0.0F, 1.0F, 0.0F);
      tess.setBrightness(240);
      this.particleAlpha = 1.0F - (this.particleAge + interp) / this.particleMaxAge;
      float scale = (1.0F - (float)Math.pow(Math.E, (this.particleAge + interp) * -0.125)) * this.waveScale;
      tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, this.particleAlpha);
      float pX = (float)(this.prevPosX + (this.posX - this.prevPosX) * interp - interpPosX);
      float pY = (float)(this.prevPosY + (this.posY - this.prevPosY) * interp - interpPosY);
      float pZ = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * interp - interpPosZ);
      tess.addVertexWithUV(pX - 1.0F * scale, pY - 0.25, pZ - 1.0F * scale, 1.0, 1.0);
      tess.addVertexWithUV(pX - 1.0F * scale, pY - 0.25, pZ + 1.0F * scale, 1.0, 0.0);
      tess.addVertexWithUV(pX + 1.0F * scale, pY - 0.25, pZ + 1.0F * scale, 0.0, 0.0);
      tess.addVertexWithUV(pX + 1.0F * scale, pY - 0.25, pZ - 1.0F * scale, 0.0, 1.0);
      tess.draw();
      GL11.glPolygonOffset(0.0F, 0.0F);
      GL11.glEnable(2884);
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glEnable(2896);
      if (fog) {
         GL11.glEnable(2912);
      }
   }
}
