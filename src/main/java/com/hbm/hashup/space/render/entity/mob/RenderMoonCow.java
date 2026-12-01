// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/entity/mob/RenderMoonCow.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.entity.mob;

import com.hbm.hashup.space.entity.mob.EntityMoonCow;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

public class RenderMoonCow extends RenderLiving {
   public static final ResourceLocation texture = new ResourceLocation("hbmhashup", "textures/entity/moon_cow.png");

   public RenderMoonCow(ModelBase mainModel, float shadowSize) {
      super(mainModel, shadowSize);
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return this.getEntityTexture((EntityMoonCow)entity);
   }

   protected ResourceLocation getEntityTexture(EntityMoonCow entity) {
      return texture;
   }
}
