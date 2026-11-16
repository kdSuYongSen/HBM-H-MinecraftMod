package com.hbm.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class ParticleRBMKSteam extends EntityFX {
   public static final ResourceLocation texture = new ResourceLocation("hbm:textures/particle/rbmk_jet_steam.png");
   private TextureManager theRenderEngine;

   public ParticleRBMKSteam(TextureManager texman, World world, double x, double y, double z) {
      super(world, x, y, z);
      this.theRenderEngine = texman;
      this.particleMaxAge = 10;
      this.particleAlpha = 0.25F;
      this.particleScale = 4.0F;
   }

   public int getFXLayer() {
      return 3;
   }

   public void renderParticle(Tessellator tess, float interp, float x, float y, float z, float tx, float tz) {
      this.theRenderEngine.bindTexture(this.getTexture());
      boolean fog = GL11.glIsEnabled(2912);
      if (fog) {
         GL11.glDisable(2912);
      }

      GL11.glPushMatrix();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDisable(2896);
      GL11.glEnable(3042);
      GL11.glAlphaFunc(516, 0.0F);
      GL11.glDepthMask(false);
      GL11.glBlendFunc(770, 1);
      RenderHelper.disableStandardItemLighting();
      if (this.particleAge > this.particleMaxAge) {
         this.particleAge = this.particleMaxAge;
      }

      int texIndex = (int)((double)this.particleAge / this.particleMaxAge * 20.0) % 20 - 1;
      float f0 = 0.05F;
      float uMin = texIndex * f0;
      float uMax = uMin + f0;
      float vMin = 0.0F;
      float vMax = 1.0F;
      tess.startDrawingQuads();
      tess.setNormal(0.0F, 1.0F, 0.0F);
      tess.setBrightness(240);
      tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, this.particleAlpha);
      EntityPlayer player = Minecraft.getMinecraft().thePlayer;
      double dX = player.lastTickPosX + (player.posX - player.lastTickPosX) * interp;
      double dY = player.lastTickPosY + (player.posY - player.lastTickPosY) * interp;
      double dZ = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * interp;
      float pX = (float)(this.prevPosX + (this.posX - this.prevPosX) * interp - dX);
      float pY = (float)(this.prevPosY + (this.posY - this.prevPosY) * interp - dY);
      float pZ = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * interp - dZ);
      GL11.glTranslatef(pX + x, pY + y, pZ + z);
      GL11.glRotatef(-RenderManager.instance.playerViewY, 0.0F, 1.0F, 0.0F);
      tess.addVertexWithUV(this.particleScale * -0.25 - 0.9375, -0.25, 0.0, uMax, vMax);
      tess.addVertexWithUV(this.particleScale * -0.25 - 0.9375, this.particleScale - 0.25, 0.0, uMax, vMin);
      tess.addVertexWithUV(this.particleScale * 0.25 - 0.9375, this.particleScale - 0.25, 0.0, uMin, vMin);
      tess.addVertexWithUV(this.particleScale * 0.25 - 0.9375, -0.25, 0.0, uMin, vMax);
      tess.draw();
      GL11.glPolygonOffset(0.0F, 0.0F);
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glEnable(2896);
      GL11.glDisable(3042);
      GL11.glPopMatrix();
      if (fog) {
         GL11.glEnable(2912);
      }
   }

   protected ResourceLocation getTexture() {
      return texture;
   }
}
