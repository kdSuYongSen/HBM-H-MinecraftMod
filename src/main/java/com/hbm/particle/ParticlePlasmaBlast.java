package com.hbm.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class ParticlePlasmaBlast extends EntityFX {
   private static final ResourceLocation texture = new ResourceLocation("hbm:textures/particle/shockwave.png");
   private TextureManager theRenderEngine;

   public ParticlePlasmaBlast(TextureManager texman, World world, double x, double y, double z, float r, float g, float b, float pitch, float yaw) {
      super(world, x, y, z);
      this.theRenderEngine = texman;
      this.particleMaxAge = 20;
      this.particleRed = r;
      this.particleGreen = g;
      this.particleBlue = b;
      this.rotationPitch = pitch;
      this.rotationYaw = yaw;
   }

   public void setMaxAge(int maxAge) {
      this.particleMaxAge = maxAge;
   }

   public void setScale(float scale) {
      this.particleScale = scale;
   }

   public int getFXLayer() {
      return 3;
   }

   public void renderParticle(Tessellator tess, float interp, float x, float y, float z, float tx, float tz) {
      this.theRenderEngine.bindTexture(texture);
      GL11.glPushMatrix();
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

      float pX = (float)(this.prevPosX + (this.posX - this.prevPosX) * interp - interpPosX);
      float pY = (float)(this.prevPosY + (this.posY - this.prevPosY) * interp - interpPosY);
      float pZ = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * interp - interpPosZ);
      GL11.glTranslatef(pX, pY, pZ);
      GL11.glRotated(this.rotationYaw, 0.0, 1.0, 0.0);
      GL11.glRotated(this.rotationPitch, 1.0, 0.0, 0.0);
      tess.startDrawingQuads();
      tess.setNormal(0.0F, 1.0F, 0.0F);
      tess.setBrightness(240);
      this.particleAlpha = 1.0F - (this.particleAge + interp) / this.particleMaxAge;
      float scale = (1.0F - (float)Math.pow(Math.E, (this.particleAge + interp) * -0.125)) * this.particleScale;
      tess.setColorRGBA_F(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha);
      tess.addVertexWithUV(-1.0F * scale, 0.0, -1.0F * scale, 1.0, 1.0);
      tess.addVertexWithUV(-1.0F * scale, 0.0, 1.0F * scale, 1.0, 0.0);
      tess.addVertexWithUV(1.0F * scale, 0.0, 1.0F * scale, 0.0, 0.0);
      tess.addVertexWithUV(1.0F * scale, 0.0, -1.0F * scale, 0.0, 1.0);
      tess.draw();
      if (fog) {
         GL11.glEnable(2912);
      }

      GL11.glPolygonOffset(0.0F, 0.0F);
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glEnable(2896);
      GL11.glDepthMask(true);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glPopMatrix();
   }
}
