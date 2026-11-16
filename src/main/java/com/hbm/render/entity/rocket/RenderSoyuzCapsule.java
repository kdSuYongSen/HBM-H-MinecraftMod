package com.hbm.render.entity.rocket;

import com.hbm.main.ResourceManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderSoyuzCapsule extends Render {
   public void doRender(Entity entity, double x, double y, double z, float i, float j) {
      GL11.glPushMatrix();
      GL11.glTranslated(x, y, z);
      GL11.glEnable(2884);
      GL11.glShadeModel(7425);
      double intlet = j * 0.05;
      long worldtime = entity.worldObj.getTotalWorldTime();
      double time = worldtime * 0.05 % (Math.PI * 2) + intlet;
      double sine = Math.sin(time) * 5.0;
      double sin3 = Math.sin(time + (Math.PI / 2)) * 5.0;
      int height = 7;
      GL11.glTranslated(0.0, height, 0.0);
      GL11.glRotated(sine, 0.0, 0.0, 1.0);
      GL11.glRotated(sin3, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -height, 0.0);
      this.bindTexture(ResourceManager.soyuz_lander_tex);
      ResourceManager.soyuz_lander.renderPart("Capsule");
      this.bindTexture(ResourceManager.soyuz_chute_tex);
      ResourceManager.soyuz_lander.renderPart("Chute");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
      return ResourceManager.soyuz_lander_tex;
   }
}
