package com.hbm.render.entity.effect;

import com.hbm.entity.particle.EntityModFX;
import java.util.Random;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class FogRenderer extends Render {
   public void doRender(Entity p_76986_1_, double p_76986_2_, double p_76986_4_, double p_76986_6_, float p_76986_8_, float p_76986_9_) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)p_76986_2_, (float)p_76986_4_, (float)p_76986_6_);
      GL11.glEnable(32826);
      GL11.glDisable(2896);
      GL11.glScalef(7.5F, 7.5F, 7.5F);
      EntityModFX particle = (EntityModFX)p_76986_1_;
      float alpha = 0.0F;
      alpha = (float)Math.sin(particle.particleAge * Math.PI / 400.0) * 0.25F;
      GL11.glEnable(3042);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glColor4f(0.85F, 0.9F, 0.5F, alpha);
      GL11.glDepthMask(false);
      Random rand = new Random(50L);

      for (int i = 0; i < 25; i++) {
         double dX = (rand.nextGaussian() - 1.0) * 0.5;
         double dY = (rand.nextGaussian() - 1.0) * 0.15;
         double dZ = (rand.nextGaussian() - 1.0) * 0.5;
         double size = rand.nextDouble() * 0.5 + 0.25;
         GL11.glTranslatef((float)dX, (float)dY, (float)dZ);
         GL11.glRotatef(180.0F - this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(180.0F - this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
         GL11.glScaled(size, size, size);
         GL11.glPushMatrix();
         this.bindEntityTexture(p_76986_1_);
         Tessellator tess = Tessellator.instance;
         tess.startDrawingQuads();
         tess.addVertexWithUV(-1.0, -1.0, 0.0, 1.0, 0.0);
         tess.addVertexWithUV(-1.0, 1.0, 0.0, 0.0, 0.0);
         tess.addVertexWithUV(1.0, 1.0, 0.0, 0.0, 1.0);
         tess.addVertexWithUV(1.0, -1.0, 0.0, 1.0, 1.0);
         tess.draw();
         GL11.glPopMatrix();
         GL11.glScaled(1.0 / size, 1.0 / size, 1.0 / size);
         GL11.glRotatef(-180.0F + this.renderManager.playerViewX, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(-180.0F + this.renderManager.playerViewY, 0.0F, 1.0F, 0.0F);
         GL11.glTranslatef((float)(-dX), (float)(-dY), (float)(-dZ));
      }

      GL11.glDisable(32826);
      GL11.glEnable(2896);
      GL11.glDepthMask(true);
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
      return new ResourceLocation("hbm:textures/particle/fog.png");
   }
}
