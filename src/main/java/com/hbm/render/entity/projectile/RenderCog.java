package com.hbm.render.entity.projectile;

import com.hbm.main.ResourceManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderCog extends Render {
   public void doRender(Entity cog, double x, double y, double z, float f0, float f1) {
      GL11.glPushMatrix();
      GL11.glTranslated(x, y, z);
      int orientation = cog.getDataWatcher().getWatchableObjectInt(10);
      switch (orientation % 6) {
         case 2:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 5:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      }

      GL11.glTranslated(0.0, 0.0, -1.0);
      if (orientation < 6) {
         GL11.glRotated(System.currentTimeMillis() % 1080L / 3.0, 0.0, 0.0, -1.0);
      }

      GL11.glTranslated(0.0, -1.375, 0.0);
      this.bindEntityTexture(cog);
      ResourceManager.stirling.renderPart("Cog");
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      int meta = entity.getDataWatcher().getWatchableObjectInt(11);
      return meta == 0 ? ResourceManager.stirling_tex : ResourceManager.stirling_steel_tex;
   }
}
