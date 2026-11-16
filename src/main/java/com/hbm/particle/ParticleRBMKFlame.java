package com.hbm.particle;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

@SideOnly(Side.CLIENT)
public class ParticleRBMKFlame extends EntityFX {
   public static final ResourceLocation texture = new ResourceLocation("hbm:textures/particle/rbmk_fire.png");
   private TextureManager theRenderEngine;

   public ParticleRBMKFlame(TextureManager texman, World world, double x, double y, double z, int maxAge) {
      super(world, x, y, z);
      this.theRenderEngine = texman;
      this.particleMaxAge = maxAge;
      this.particleScale = this.rand.nextFloat() + 1.0F;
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

      int texIndex = this.particleAge * 5 % 14;
      float f0 = 0.071428575F;
      float uMin = texIndex % 5 * f0;
      float uMax = uMin + f0;
      float vMin = 0.0F;
      float vMax = 1.0F;
      tess.startDrawingQuads();
      tess.setNormal(0.0F, 1.0F, 0.0F);
      tess.setBrightness(240);
      this.particleAlpha = 1.0F;
      if (this.particleAge < 20) {
         this.particleAlpha = this.particleAge / 20.0F;
      }

      if (this.particleAge > this.particleMaxAge - 20) {
         this.particleAlpha = (this.particleMaxAge - this.particleAge) / 20.0F;
      }

      this.particleAlpha *= 0.5F;
      tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, this.particleAlpha);
      float pX = (float)(this.prevPosX + (this.posX - this.prevPosX) * interp - interpPosX);
      float pY = (float)(this.prevPosY + (this.posY - this.prevPosY) * interp - interpPosY);
      float pZ = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * interp - interpPosZ);
      GL11.glTranslatef(pX + x, pY + y, pZ + z);
      GL11.glRotatef(-RenderManager.instance.playerViewY, 0.0F, 1.0F, 0.0F);
      tess.addVertexWithUV(-this.particleScale - 1.0F, -this.particleScale * 2.0F, 0.0, uMax, vMax);
      tess.addVertexWithUV(-this.particleScale - 1.0F, this.particleScale * 2.0F, 0.0, uMax, vMin);
      tess.addVertexWithUV(this.particleScale - 1.0F, this.particleScale * 2.0F, 0.0, uMin, vMin);
      tess.addVertexWithUV(this.particleScale - 1.0F, -this.particleScale * 2.0F, 0.0, uMin, vMax);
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
