package com.hbm.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class ParticleHadron extends EntityFX {
   private static final ResourceLocation texture = new ResourceLocation("hbm:textures/particle/hadron.png");
   private TextureManager theRenderEngine;

   public ParticleHadron(TextureManager texman, World world, double x, double y, double z) {
      super(world, x, y, z);
      this.theRenderEngine = texman;
      this.particleMaxAge = 10;
      this.particleScale = 1.0F;
   }

   public int getFXLayer() {
      return 3;
   }

   public ParticleHadron makeSmall(boolean small) {
      if (!small) {
         return this;
      } else {
         this.particleScale = 0.5F;
         this.particleMaxAge = 5;
         return this;
      }
   }

   public void renderParticle(Tessellator tess, float interp, float x, float y, float z, float tx, float tz) {
      this.theRenderEngine.bindTexture(texture);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDisable(2896);
      GL11.glEnable(3042);
      GL11.glAlphaFunc(516, 0.0F);
      GL11.glDepthMask(false);
      GL11.glBlendFunc(770, 1);
      RenderHelper.disableStandardItemLighting();
      tess.startDrawingQuads();
      tess.setNormal(0.0F, 1.0F, 0.0F);
      tess.setBrightness(240);
      this.particleAlpha = 1.0F - (this.particleAge + interp) / this.particleMaxAge;
      float scale = (this.particleAge + interp) * 0.15F * this.particleScale;
      tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, this.particleAlpha);
      EntityPlayer player = Minecraft.getMinecraft().thePlayer;
      double dX = player.lastTickPosX + (player.posX - player.lastTickPosX) * interp;
      double dY = player.lastTickPosY + (player.posY - player.lastTickPosY) * interp;
      double dZ = player.lastTickPosZ + (player.posZ - player.lastTickPosZ) * interp;
      double pX = this.prevPosX + (this.posX - this.prevPosX) * interp - dX;
      double pY = this.prevPosY + (this.posY - this.prevPosY) * interp - dY;
      double pZ = this.prevPosZ + (this.posZ - this.prevPosZ) * interp - dZ;
      tess.addVertexWithUV(pX - x * scale - tx * scale, pY - y * scale, pZ - z * scale - tz * scale, 1.0, 1.0);
      tess.addVertexWithUV(pX - x * scale + tx * scale, pY + y * scale, pZ - z * scale + tz * scale, 1.0, 0.0);
      tess.addVertexWithUV(pX + x * scale + tx * scale, pY + y * scale, pZ + z * scale + tz * scale, 0.0, 0.0);
      tess.addVertexWithUV(pX + x * scale - tx * scale, pY - y * scale, pZ + z * scale - tz * scale, 0.0, 1.0);
      tess.draw();
      GL11.glPolygonOffset(0.0F, 0.0F);
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glDisable(3042);
      GL11.glEnable(2896);
   }
}
