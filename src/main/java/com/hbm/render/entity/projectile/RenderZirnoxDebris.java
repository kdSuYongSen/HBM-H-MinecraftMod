package com.hbm.render.entity.projectile;

import com.hbm.entity.projectile.EntityZirnoxDebris;
import com.hbm.main.ResourceManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderZirnoxDebris extends Render {
   private static final ResourceLocation tex_graphite = new ResourceLocation("hbm:textures/blocks/block_graphite.png");
   private static final ResourceLocation tex_rod = new ResourceLocation("hbm:textures/models/machines/zirnox_deb_element.png");

   public void doRender(Entity entity, double x, double y, double z, float f0, float f1) {
      GL11.glPushMatrix();
      GL11.glTranslated(x, y + 0.125, z);
      EntityZirnoxDebris debris = (EntityZirnoxDebris)entity;
      GL11.glRotatef(debris.getEntityId() % 360, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(debris.lastRot + (debris.rot - debris.lastRot) * f1, 1.0F, 1.0F, 1.0F);
      EntityZirnoxDebris.DebrisType type = debris.getType();
      GL11.glDisable(2884);
      switch (type) {
         case BLANK:
            this.bindTexture(ResourceManager.zirnox_tex);
            ResourceManager.deb_zirnox_blank.renderAll();
            break;
         case ELEMENT:
            this.bindTexture(tex_rod);
            ResourceManager.deb_zirnox_element.renderAll();
            break;
         case SHRAPNEL:
            this.bindTexture(ResourceManager.zirnox_tex);
            ResourceManager.deb_zirnox_shrapnel.renderAll();
            break;
         case GRAPHITE:
            this.bindTexture(tex_graphite);
            ResourceManager.deb_graphite.renderAll();
            break;
         case CONCRETE:
            this.bindTexture(ResourceManager.zirnox_destroyed_tex);
            ResourceManager.deb_zirnox_concrete.renderAll();
            break;
         case EXCHANGER:
            this.bindTexture(ResourceManager.zirnox_tex);
            ResourceManager.deb_zirnox_exchanger.renderAll();
      }

      GL11.glEnable(2884);
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return tex_graphite;
   }
}
