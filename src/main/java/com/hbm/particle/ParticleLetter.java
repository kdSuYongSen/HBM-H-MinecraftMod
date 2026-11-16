package com.hbm.particle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

public class ParticleLetter extends EntityFX {
   int color;
   char c;

   public ParticleLetter(World world, double x, double y, double z, int color, char c) {
      super(world, x, y, z);
      this.particleMaxAge = 30;
      this.color = color;
      this.c = c;
   }

   public int getFXLayer() {
      return 3;
   }

   public void renderParticle(Tessellator tess, float interp, float x, float y, float z, float tx, float tz) {
      GL11.glPushMatrix();
      GL11.glDisable(2896);
      GL11.glEnable(3042);
      GL11.glAlphaFunc(516, 0.0F);
      GL11.glDepthMask(false);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 0.0F);
      RenderHelper.disableStandardItemLighting();
      Minecraft mc = Minecraft.getMinecraft();
      FontRenderer font = mc.fontRenderer;
      this.rotationYaw = -mc.thePlayer.rotationYaw;
      this.rotationPitch = mc.thePlayer.rotationPitch;
      float pX = (float)(this.prevPosX + (this.posX - this.prevPosX) * interp - interpPosX);
      float pY = (float)(this.prevPosY + (this.posY - this.prevPosY) * interp - interpPosY);
      float pZ = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * interp - interpPosZ);
      GL11.glTranslatef(pX, pY, pZ);
      GL11.glRotatef(this.rotationYaw, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(this.rotationPitch, 1.0F, 0.0F, 0.0F);
      GL11.glScalef(-1.0F, -1.0F, 1.0F);
      float time = (this.particleAge + interp) * 4.0F / this.particleMaxAge;
      double scale = 1.0 - 1.0 / Math.pow(Math.E, time);
      this.particleAlpha = 1.0F - (this.particleAge + interp) / this.particleMaxAge;
      if (this.particleAlpha < 0.0F) {
         this.particleAlpha = 0.0F;
      }

      int alpha = (int)(this.particleAlpha * 255.0F);
      if (alpha > 255) {
         alpha = 255;
      }

      if (alpha < 10) {
         alpha = 10;
      }

      int col = this.color + (alpha << 24);
      GL11.glScaled(scale, scale, scale);
      font.drawString(String.valueOf(this.c), -((int)(font.getStringWidth(String.valueOf(this.c)) * 0.5F)), -((int)(font.FONT_HEIGHT * 0.5F)), col);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glPolygonOffset(0.0F, 0.0F);
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glEnable(2896);
      GL11.glPopMatrix();
   }
}
