// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/entity/mob/RenderSiegeUFO.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.entity.mob;

import com.hbm.hashup.space.entity.mob.siege.EntitySiegeUFO;
import com.hbm.entity.mob.siege.SiegeTier;
import com.hbm.main.ResourceManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderSiegeUFO extends Render {
   public void doRender(Entity entity, double x, double y, double z, float f0, float f1) {
      GL11.glPushMatrix();
      GL11.glTranslated(x, y + 0.25, z);
      EntitySiegeUFO ufo = (EntitySiegeUFO)entity;
      this.bindTexture(this.getEntityTexture(entity));
      double rot = (entity.ticksExisted + f1) * 5.0F % 360.0;
      GL11.glRotated(rot, 0.0, 1.0, 0.0);
      if (!ufo.isEntityAlive()) {
         float tilt = ufo.deathTime + f1;
         GL11.glRotatef(tilt * 5.0F, 1.0F, 0.0F, 1.0F);
      } else if (entity.hurtResistantTime > 0) {
         GL11.glRotated(Math.sin(System.currentTimeMillis() * 0.01) * (entity.hurtResistantTime - f1), 1.0, 0.0, 0.0);
      }

      GL11.glShadeModel(7425);
      GL11.glDisable(2884);
      ResourceManager.mini_ufo.renderAll();
      GL11.glEnable(2884);
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return this.getEntityTexture((EntitySiegeUFO)entity);
   }

   protected ResourceLocation getEntityTexture(EntitySiegeUFO entity) {
      SiegeTier tier = entity.getTier();
      return new ResourceLocation("hbmhashup:textures/entity/ufo_siege_" + tier.name + ".png");
   }
}
