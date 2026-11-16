package com.hbm.render.entity.projectile;

import com.hbm.entity.projectile.EntityBoxcar;
import com.hbm.entity.projectile.EntityBuilding;
import com.hbm.entity.projectile.EntityDuchessGambit;
import com.hbm.entity.projectile.EntityTorpedo;
import com.hbm.main.ResourceManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderBoxcar extends Render {
   public void doRender(Entity entity, double x, double y, double z, float f0, float f1) {
      GL11.glPushMatrix();
      GL11.glTranslated(x, y, z);
      GL11.glEnable(2884);
      GL11.glEnable(2896);
      if (entity instanceof EntityBoxcar) {
         GL11.glTranslatef(0.0F, 0.0F, -1.5F);
         GL11.glRotated(180.0, 0.0, 0.0, 1.0);
         GL11.glRotated(90.0, 1.0, 0.0, 0.0);
         this.bindTexture(ResourceManager.boxcar_tex);
         ResourceManager.boxcar.renderAll();
      }

      if (entity instanceof EntityDuchessGambit) {
         GL11.glTranslatef(0.0F, 0.0F, -1.0F);
         this.bindTexture(ResourceManager.duchessgambit_tex);
         ResourceManager.duchessgambit.renderAll();
      }

      if (entity instanceof EntityBuilding) {
         GL11.glDisable(2884);
         this.bindTexture(ResourceManager.building_tex);
         ResourceManager.building.renderAll();
         GL11.glEnable(2884);
      }

      if (entity instanceof EntityTorpedo) {
         float f = entity.ticksExisted + f1;
         GL11.glRotatef(Math.min(85.0F, f * 3.0F), 1.0F, 0.0F, 0.0F);
         GL11.glShadeModel(7425);
         this.bindTexture(ResourceManager.torpedo_tex);
         ResourceManager.torpedo.renderAll();
         GL11.glShadeModel(7424);
      }

      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return ResourceManager.boxcar_tex;
   }
}
