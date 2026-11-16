package com.hbm.render.entity.projectile;

import com.hbm.entity.projectile.EntityRBMKDebris;
import com.hbm.main.ResourceManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderRBMKDebris extends Render {
   public static final ResourceLocation tex_base = new ResourceLocation("hbm:textures/blocks/rbmk/rbmk_side.png");
   public static final ResourceLocation tex_element = new ResourceLocation("hbm:textures/blocks/rbmk/rbmk_fuel.png");
   public static final ResourceLocation tex_control = new ResourceLocation("hbm:textures/blocks/rbmk/rbmk_control.png");
   public static final ResourceLocation tex_blank = new ResourceLocation("hbm:textures/blocks/rbmk/rbmk_blank_side.png");
   public static final ResourceLocation tex_lid = new ResourceLocation("hbm:textures/blocks/rbmk/rbmk_blank_cover_top.png");
   public static final ResourceLocation tex_graphite = new ResourceLocation("hbm:textures/blocks/block_graphite.png");

   public void doRender(Entity entity, double x, double y, double z, float f0, float f1) {
      GL11.glPushMatrix();
      GL11.glTranslated(x, y + 0.125, z);
      EntityRBMKDebris debris = (EntityRBMKDebris)entity;
      GL11.glRotatef(debris.getEntityId() % 360, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(debris.lastRot + (debris.rot - debris.lastRot) * f1, 1.0F, 1.0F, 1.0F);
      EntityRBMKDebris.DebrisType type = debris.getType();
      switch (type) {
         case BLANK:
            this.bindTexture(tex_blank);
            ResourceManager.deb_blank.renderAll();
            break;
         case ELEMENT:
            this.bindTexture(tex_base);
            ResourceManager.deb_element.renderAll();
            break;
         case FUEL:
            this.bindTexture(tex_element);
            ResourceManager.deb_fuel.renderAll();
            break;
         case GRAPHITE:
            this.bindTexture(tex_graphite);
            ResourceManager.deb_graphite.renderAll();
            break;
         case LID:
            this.bindTexture(tex_lid);
            ResourceManager.deb_lid.renderAll();
            break;
         case ROD:
            this.bindTexture(tex_control);
            ResourceManager.deb_rod.renderAll();
      }

      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return tex_base;
   }
}
