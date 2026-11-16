package com.hbm.particle;

import com.hbm.main.ResourceManager;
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
public class ParticleRift extends EntityFX {
   private static final ResourceLocation texture = new ResourceLocation("hbm:textures/particle/hadron.png");
   private TextureManager theRenderEngine;

   public ParticleRift(TextureManager texman, World world, double x, double y, double z) {
      super(world, x, y, z);
      this.theRenderEngine = texman;
      this.particleMaxAge = 10;
   }

   public int getFXLayer() {
      return 3;
   }

   public void renderParticle(Tessellator tess, float interp, float x, float y, float z, float tx, float tz) {
      this.theRenderEngine.bindTexture(texture);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDisable(2896);
      GL11.glEnable(3042);
      GL11.glAlphaFunc(516, 0.0F);
      GL11.glDepthMask(false);
      OpenGlHelper.glBlendFunc(775, 769, 1, 0);
      RenderHelper.disableStandardItemLighting();
      float pX = (float)(this.prevPosX + (this.posX - this.prevPosX) * interp - interpPosX);
      float pY = (float)(this.prevPosY + (this.posY - this.prevPosY) * interp - interpPosY);
      float pZ = (float)(this.prevPosZ + (this.posZ - this.prevPosZ) * interp - interpPosZ);
      float scale = (this.particleAge + interp) * 0.5F;
      GL11.glDisable(3553);
      GL11.glPushMatrix();
      GL11.glTranslated(pX, pY, pZ);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glEnable(2884);
      GL11.glScalef(scale, scale, scale);
      ResourceManager.sphere_uv.renderAll();
      GL11.glScalef(1.02F, 1.02F, 1.02F);
      ResourceManager.sphere_uv.renderAll();
      GL11.glScalef(1.05F, 1.05F, 1.05F);
      ResourceManager.sphere_uv.renderAll();
      GL11.glScalef(1.02F, 1.02F, 1.02F);
      ResourceManager.sphere_uv.renderAll();
      GL11.glScalef(1.05F, 1.05F, 1.05F);
      ResourceManager.sphere_uv.renderAll();
      GL11.glPopMatrix();
      GL11.glEnable(3553);
      GL11.glPolygonOffset(0.0F, 0.0F);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glEnable(2896);
   }
}
