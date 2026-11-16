package com.hbm.render.entity.effect;

import com.hbm.entity.effect.EntityCloudSolinium;
import com.hbm.main.ResourceManager;
import com.hbm.util.ColorUtil;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderCloudSolinium extends Render {
   public void doRender(Entity entity, double x, double y, double z, float f0, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x, y, z);
      GL11.glDisable(2896);
      GL11.glDisable(2884);
      GL11.glShadeModel(7425);
      GL11.glDisable(3553);
      int color = 2621402;
      EntityCloudSolinium cloud = (EntityCloudSolinium)entity;
      float scale = cloud.age + interp;
      GL11.glScalef(scale, scale, scale);
      GL11.glColor3f(ColorUtil.fr(color), ColorUtil.fg(color), ColorUtil.fb(color));
      ResourceManager.sphere_new.renderAll();
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 1);
      GL11.glColor4f(ColorUtil.fr(color), ColorUtil.fg(color), ColorUtil.fb(color), 0.125F);
      GL11.glEnable(2884);
      double outerScale = 1.025;

      for (int i = 0; i < 3; i++) {
         GL11.glScaled(outerScale, outerScale, outerScale);
         ResourceManager.sphere_new.renderAll();
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDisable(3042);
      GL11.glEnable(2896);
      GL11.glEnable(3553);
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
      return null;
   }
}
