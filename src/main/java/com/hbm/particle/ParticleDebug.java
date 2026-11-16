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
public class ParticleDebug extends EntityFX {
   private static final ResourceLocation power = new ResourceLocation("hbm:textures/particle/debug_power.png");
   private static final ResourceLocation fluid = new ResourceLocation("hbm:textures/particle/debug_fluid.png");
   private TextureManager theRenderEngine;
   private int type;

   public ParticleDebug(TextureManager texman, World world, double x, double y, double z, double motionX, double motionY, double motionZ) {
      super(world, x, y, z);
      this.theRenderEngine = texman;
      this.particleMaxAge = 10;
      this.type = 0;
      this.motionX = motionX;
      this.motionY = motionY;
      this.motionZ = motionZ;
      this.noClip = true;
   }

   public ParticleDebug(TextureManager texman, World world, double x, double y, double z, double motionX, double motionY, double motionZ, int color) {
      this(texman, world, x, y, z, motionX, motionY, motionZ);
      this.type = 1;
      this.particleRed = ((color & 0xFF0000) >> 16) / 255.0F;
      this.particleGreen = ((color & 0xFF00) >> 8) / 255.0F;
      this.particleBlue = (color & 0xFF) / 255.0F;
   }

   public int getFXLayer() {
      return 3;
   }

   public void renderParticle(Tessellator tess, float interp, float x, float y, float z, float tx, float tz) {
      this.theRenderEngine.bindTexture(this.type == 0 ? power : fluid);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      RenderHelper.disableStandardItemLighting();
      tess.startDrawingQuads();
      tess.setNormal(0.0F, 1.0F, 0.0F);
      tess.setBrightness(240);
      float scale = 0.05F;
      tess.setColorRGBA_F(this.particleRed, this.particleGreen, this.particleBlue, this.particleAlpha);
      float pX = (float)(this.prevPosX + (this.posX - this.prevPosX) * interp - interpPosX);
      float pY = (float)(this.prevPosY + (this.posY - this.prevPosY) * interp - interpPosY);
      float pZ = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * interp - interpPosZ);
      tess.addVertexWithUV(pX - x * scale - tx * scale, pY - y * scale, pZ - z * scale - tz * scale, 1.0, 1.0);
      tess.addVertexWithUV(pX - x * scale + tx * scale, pY + y * scale, pZ - z * scale + tz * scale, 1.0, 0.0);
      tess.addVertexWithUV(pX + x * scale + tx * scale, pY + y * scale, pZ + z * scale + tz * scale, 0.0, 0.0);
      tess.addVertexWithUV(pX + x * scale - tx * scale, pY - y * scale, pZ + z * scale - tz * scale, 0.0, 1.0);
      tess.draw();
      GL11.glPolygonOffset(0.0F, 0.0F);
   }
}
