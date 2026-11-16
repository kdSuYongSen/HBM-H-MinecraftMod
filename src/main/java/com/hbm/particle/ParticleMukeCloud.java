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
public class ParticleMukeCloud extends EntityFX {
   private static final ResourceLocation texture = new ResourceLocation("hbm:textures/particle/explosion.png");
   private TextureManager theRenderEngine;
   private float friction;

   public ParticleMukeCloud(TextureManager texman, World world, double x, double y, double z, double mx, double my, double mz) {
      super(world, x, y, z);
      this.theRenderEngine = texman;
      this.motionX = mx;
      this.motionY = my;
      this.motionZ = mz;
      if (this.motionY > 0.0) {
         this.friction = 0.9F;
         if (this.motionY > 0.1) {
            this.particleMaxAge = 92 + this.rand.nextInt(11) + (int)(this.motionY * 20.0);
         } else {
            this.particleMaxAge = 72 + this.rand.nextInt(11);
         }
      } else if (this.motionY == 0.0) {
         this.friction = 0.95F;
         this.particleMaxAge = 52 + this.rand.nextInt(11);
      } else {
         this.friction = 0.85F;
         this.particleMaxAge = 122 + this.rand.nextInt(31);
         this.particleAge = 80;
      }
   }

   public int getFXLayer() {
      return 3;
   }

   public void onUpdate() {
      this.noClip = this.particleAge <= 2;
      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      if (this.particleAge++ >= this.particleMaxAge - 2) {
         this.setDead();
      }

      this.motionY = this.motionY - 0.04 * this.particleGravity;
      this.moveEntity(this.motionX, this.motionY, this.motionZ);
      this.motionX = this.motionX * this.friction;
      this.motionY = this.motionY * this.friction;
      this.motionZ = this.motionZ * this.friction;
      if (this.onGround) {
         this.motionX *= 0.7;
         this.motionZ *= 0.7;
      }
   }

   public void renderParticle(Tessellator tess, float interp, float x, float y, float z, float tx, float tz) {
      this.theRenderEngine.bindTexture(this.getTexture());
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDisable(2896);
      GL11.glEnable(3042);
      GL11.glAlphaFunc(516, 0.0F);
      GL11.glDepthMask(false);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      RenderHelper.disableStandardItemLighting();
      if (this.particleAge > this.particleMaxAge) {
         this.particleAge = this.particleMaxAge;
      }

      int texIndex = this.particleAge * 25 / this.particleMaxAge;
      float f0 = 0.2F;
      float uMin = texIndex % 5 * f0;
      float uMax = uMin + f0;
      float vMin = texIndex / 5 * f0;
      float vMax = vMin + f0;
      tess.startDrawingQuads();
      tess.setNormal(0.0F, 1.0F, 0.0F);
      tess.setBrightness(240);
      this.particleAlpha = 1.0F;
      this.particleScale = 3.0F;
      tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, this.particleAlpha);
      float pX = (float)(this.prevPosX + (this.posX - this.prevPosX) * interp - interpPosX);
      float pY = (float)(this.prevPosY + (this.posY - this.prevPosY) * interp - interpPosY);
      float pZ = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * interp - interpPosZ);
      tess.addVertexWithUV(
         pX - x * this.particleScale - tx * this.particleScale,
         pY - 1.0F * this.particleScale,
         pZ - z * this.particleScale - tz * this.particleScale,
         uMax,
         vMax
      );
      tess.addVertexWithUV(
         pX - x * this.particleScale + tx * this.particleScale,
         pY + 1.0F * this.particleScale,
         pZ - z * this.particleScale + tz * this.particleScale,
         uMax,
         vMin
      );
      tess.addVertexWithUV(
         pX + x * this.particleScale + tx * this.particleScale,
         pY + 1.0F * this.particleScale,
         pZ + z * this.particleScale + tz * this.particleScale,
         uMin,
         vMin
      );
      tess.addVertexWithUV(
         pX + x * this.particleScale - tx * this.particleScale,
         pY - 1.0F * this.particleScale,
         pZ + z * this.particleScale - tz * this.particleScale,
         uMin,
         vMax
      );
      tess.draw();
      GL11.glPolygonOffset(0.0F, 0.0F);
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glEnable(2896);
   }

   protected ResourceLocation getTexture() {
      return texture;
   }
}
