package com.hbm.render.entity.effect;

import com.hbm.entity.effect.EntityCloudFleija;
import com.hbm.main.ResourceManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderCloudFleija extends Render {
   public void doRender(Entity entity, double x, double y, double z, float f0, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x, y, z);
      GL11.glDisable(2896);
      GL11.glEnable(2884);
      GL11.glShadeModel(7425);
      GL11.glDisable(3553);
      EntityCloudFleija cloud = (EntityCloudFleija)entity;
      double baseScale = (cloud.age + interp) * 2.0F;
      double ageScale = baseScale / cloud.getMaxAge();
      GL11.glPushMatrix();
      double scale = ageScale * 1.2;
      if (scale > 1.0) {
         scale = Math.max(1.0 - (scale - 1.0) * 5.0, 0.0);
      }

      scale *= 2.0 * baseScale;
      GL11.glScaled(scale, scale, scale);
      GL11.glColor3f(0.0F, 1.0F, 1.0F);
      ResourceManager.sphere_new.renderAll();
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 1);
      GL11.glColor3f(0.0F, 0.125F, 0.125F);
      double outerScale = 1.05;

      for (int i = 0; i < 3; i++) {
         GL11.glScaled(outerScale, outerScale, outerScale);
         ResourceManager.sphere_new.renderAll();
      }

      GL11.glPopMatrix();
      GL11.glPushMatrix();
      scale = 5.0 * baseScale;
      GL11.glScaled(scale, scale, scale);
      float shockTint = (1.0F - (float)ageScale) * 0.75F;
      GL11.glColor3f(shockTint, shockTint, shockTint);
      ResourceManager.sphere_new.renderAll();
      GL11.glPopMatrix();
      GL11.glDisable(3042);
      GL11.glEnable(3553);
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return null;
   }
}
