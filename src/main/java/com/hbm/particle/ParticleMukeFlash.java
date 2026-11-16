package com.hbm.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class ParticleMukeFlash extends EntityFX {
   private static final ResourceLocation texture = new ResourceLocation("hbm:textures/particle/flare.png");
   private TextureManager theRenderEngine;
   boolean bf;

   public ParticleMukeFlash(TextureManager texman, World world, double x, double y, double z, boolean bf) {
      super(world, x, y, z);
      this.theRenderEngine = texman;
      this.particleMaxAge = 20;
      this.bf = bf;
   }

   public int getFXLayer() {
      return 3;
   }

   public void onUpdate() {
      super.onUpdate();
      if (this.particleAge == 15) {
         for (double d = 0.0; d <= 1.8; d += 0.1) {
            ParticleMukeCloud cloud = this.getCloud(
               this.theRenderEngine,
               this.worldObj,
               this.posX,
               this.posY,
               this.posZ,
               this.rand.nextGaussian() * 0.05,
               d + this.rand.nextGaussian() * 0.02,
               this.rand.nextGaussian() * 0.05
            );
            Minecraft.getMinecraft().effectRenderer.addEffect(cloud);
         }

         for (int i = 0; i < 100; i++) {
            ParticleMukeCloud cloud = this.getCloud(
               this.theRenderEngine,
               this.worldObj,
               this.posX,
               this.posY + 0.5,
               this.posZ,
               this.rand.nextGaussian() * 0.5,
               this.rand.nextInt(5) == 0 ? 0.02 : 0.0,
               this.rand.nextGaussian() * 0.5
            );
            Minecraft.getMinecraft().effectRenderer.addEffect(cloud);
         }

         for (int i = 0; i < 75; i++) {
            double x = this.rand.nextGaussian() * 0.5;
            double z = this.rand.nextGaussian() * 0.5;
            if (x * x + z * z > 1.5) {
               x *= 0.5;
               z *= 0.5;
            }

            double y = 1.8 + (this.rand.nextDouble() * 3.0 - 1.5) * (0.75 - (x * x + z * z)) * 0.5;
            ParticleMukeCloud cloud = this.getCloud(
               this.theRenderEngine, this.worldObj, this.posX, this.posY, this.posZ, x, y + this.rand.nextGaussian() * 0.02, z
            );
            Minecraft.getMinecraft().effectRenderer.addEffect(cloud);
         }
      }
   }

   private ParticleMukeCloud getCloud(TextureManager texman, World world, double x, double y, double z, double mx, double my, double mz) {
      return (ParticleMukeCloud)(this.bf
         ? new ParticleMukeCloudBF(this.theRenderEngine, world, x, y, z, mx, my, mz)
         : new ParticleMukeCloud(this.theRenderEngine, world, x, y, z, mx, my, mz));
   }

   public void renderParticle(Tessellator tess, float interp, float x, float y, float z, float tx, float tz) {
      this.theRenderEngine.bindTexture(texture);
      boolean fog = GL11.glIsEnabled(2912);
      if (fog) {
         GL11.glDisable(2912);
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDisable(2896);
      GL11.glEnable(3042);
      GL11.glDepthMask(false);
      GL11.glAlphaFunc(516, 0.0F);
      GL11.glBlendFunc(770, 1);
      RenderHelper.disableStandardItemLighting();
      tess.startDrawingQuads();
      tess.setNormal(0.0F, 1.0F, 0.0F);
      tess.setBrightness(240);
      this.particleAlpha = 1.0F - (this.particleAge + interp) / this.particleMaxAge;
      float scale = (this.particleAge + interp) * 3.0F + 1.0F;
      tess.setColorRGBA_F(1.0F, 0.9F, 0.75F, this.particleAlpha * 0.5F);
      float dX = (float)(this.prevPosX + (this.posX - this.prevPosX) * interp - interpPosX);
      float dY = (float)(this.prevPosY + (this.posY - this.prevPosY) * interp - interpPosY);
      float dZ = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * interp - interpPosZ);
      Random rand = new Random();

      for (int i = 0; i < 24; i++) {
         rand.setSeed(i * 31 + 1);
         float pX = (float)(dX + rand.nextDouble() * 15.0 - 7.5);
         float pY = (float)(dY + rand.nextDouble() * 7.5 - 3.75);
         float pZ = (float)(dZ + rand.nextDouble() * 15.0 - 7.5);
         tess.addVertexWithUV(pX - x * scale - tx * scale, pY - y * scale, pZ - z * scale - tz * scale, 1.0, 1.0);
         tess.addVertexWithUV(pX - x * scale + tx * scale, pY + y * scale, pZ - z * scale + tz * scale, 1.0, 0.0);
         tess.addVertexWithUV(pX + x * scale + tx * scale, pY + y * scale, pZ + z * scale + tz * scale, 0.0, 0.0);
         tess.addVertexWithUV(pX + x * scale - tx * scale, pY - y * scale, pZ + z * scale - tz * scale, 0.0, 1.0);
      }

      tess.draw();
      GL11.glPolygonOffset(0.0F, 0.0F);
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glEnable(2896);
      if (fog) {
         GL11.glEnable(2912);
      }
   }
}
