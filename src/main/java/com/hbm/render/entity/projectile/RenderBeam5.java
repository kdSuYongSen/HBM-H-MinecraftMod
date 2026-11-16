package com.hbm.render.entity.projectile;

import java.util.Random;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderBeam5 extends Render {
   Random rand = new Random();

   public void doRender(Entity rocket, double x, double y, double z, float p_76986_8_, float p_76986_9_) {
      float radius = 0.175F;
      int distance = 2;
      Tessellator tessellator = Tessellator.instance;
      GL11.glPushMatrix();
      GL11.glDisable(3553);
      GL11.glDisable(2884);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 1);
      GL11.glTranslatef((float)x, (float)y, (float)z);
      GL11.glRotatef(rocket.rotationYaw, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(-rocket.rotationPitch, 1.0F, 0.0F, 0.0F);
      boolean red = false;
      boolean green = false;
      boolean blue = true;

      for (float o = 0.0F; o <= radius; o += radius / 8.0F) {
         float color = 1.0F - o * 8.333F;
         if (color < 0.0F) {
            color = 0.0F;
         }

         tessellator.startDrawingQuads();
         tessellator.setColorRGBA_F(red ? 1.0F : color, green ? 1.0F : color, blue ? 1.0F : color, 1.0F);
         tessellator.addVertex(0.0F + o, 0.0F - o, 0.0);
         tessellator.addVertex(0.0F + o, 0.0F + o, 0.0);
         tessellator.addVertex(0.0F + o, 0.0F + o, 0 + distance);
         tessellator.addVertex(0.0F + o, 0.0F - o, 0 + distance);
         tessellator.draw();
         tessellator.startDrawingQuads();
         tessellator.setColorRGBA_F(red ? 1.0F : color, green ? 1.0F : color, blue ? 1.0F : color, 1.0F);
         tessellator.addVertex(0.0F - o, 0.0F - o, 0.0);
         tessellator.addVertex(0.0F + o, 0.0F - o, 0.0);
         tessellator.addVertex(0.0F + o, 0.0F - o, 0 + distance);
         tessellator.addVertex(0.0F - o, 0.0F - o, 0 + distance);
         tessellator.draw();
         tessellator.startDrawingQuads();
         tessellator.setColorRGBA_F(red ? 1.0F : color, green ? 1.0F : color, blue ? 1.0F : color, 1.0F);
         tessellator.addVertex(0.0F - o, 0.0F + o, 0.0);
         tessellator.addVertex(0.0F - o, 0.0F - o, 0.0);
         tessellator.addVertex(0.0F - o, 0.0F - o, 0 + distance);
         tessellator.addVertex(0.0F - o, 0.0F + o, 0 + distance);
         tessellator.draw();
         tessellator.startDrawingQuads();
         tessellator.setColorRGBA_F(red ? 1.0F : color, green ? 1.0F : color, blue ? 1.0F : color, 1.0F);
         tessellator.addVertex(0.0F + o, 0.0F + o, 0.0);
         tessellator.addVertex(0.0F - o, 0.0F + o, 0.0);
         tessellator.addVertex(0.0F - o, 0.0F + o, 0 + distance);
         tessellator.addVertex(0.0F + o, 0.0F + o, 0 + distance);
         tessellator.draw();
      }

      GL11.glDisable(3042);
      GL11.glEnable(3553);
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
      return new ResourceLocation("hbm:textures/models/PlasmaBeam.png");
   }
}
