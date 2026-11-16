package com.hbm.render.entity.projectile;

import com.hbm.main.ResourceManager;
import java.util.Random;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderFOEQ extends Render {
   public void doRender(Entity p_76986_1_, double p_76986_2_, double p_76986_4_, double p_76986_6_, float p_76986_8_, float p_76986_9_) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)p_76986_2_, (float)p_76986_4_ - 75.0F, (float)p_76986_6_);
      GL11.glRotatef(p_76986_1_.prevRotationYaw + (p_76986_1_.rotationYaw - p_76986_1_.prevRotationYaw) * p_76986_9_ - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(180.0F, 0.0F, 0.0F, 1.0F);
      GL11.glRotatef(p_76986_1_.prevRotationPitch + (p_76986_1_.rotationPitch - p_76986_1_.prevRotationPitch) * p_76986_9_, 0.0F, 0.0F, 1.0F);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      this.bindTexture(ResourceManager.sat_foeq_burning_tex);
      ResourceManager.sat_foeq_burning.renderAll();
      GL11.glDisable(3553);
      GL11.glDisable(2884);
      GL11.glEnable(3042);
      Random rand = new Random(System.currentTimeMillis() / 50L);
      GL11.glScaled(1.15, 0.75, 1.15);
      GL11.glTranslated(0.0, -0.5, 0.3);
      GL11.glDisable(2884);

      for (int i = 0; i < 10; i++) {
         GL11.glBlendFunc(770, 1);
         GL11.glColor3d(1.0, 0.75, 0.25);
         GL11.glRotatef(rand.nextInt(360), 0.0F, 1.0F, 0.0F);
         ResourceManager.sat_foeq_fire.renderAll();
         GL11.glTranslated(0.0, 2.0, 0.0);
         GL11.glColor3d(1.0, 0.5, 0.0);
         GL11.glRotatef(rand.nextInt(360), 0.0F, 1.0F, 0.0F);
         ResourceManager.sat_foeq_fire.renderAll();
         GL11.glTranslated(0.0, 2.0, 0.0);
         GL11.glColor3d(1.0, 0.25, 0.0);
         GL11.glRotatef(rand.nextInt(360), 0.0F, 1.0F, 0.0F);
         ResourceManager.sat_foeq_fire.renderAll();
         GL11.glTranslated(0.0, 2.0, 0.0);
         GL11.glColor3d(1.0, 0.15, 0.0);
         GL11.glRotatef(rand.nextInt(360), 0.0F, 1.0F, 0.0F);
         ResourceManager.sat_foeq_fire.renderAll();
         GL11.glTranslated(0.0, -3.8, 0.0);
         GL11.glScaled(0.95, 1.2, 0.95);
      }

      GL11.glDisable(3042);
      GL11.glEnable(3553);
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
      return ResourceManager.sat_foeq_tex;
   }
}
