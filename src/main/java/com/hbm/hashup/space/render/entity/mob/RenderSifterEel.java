// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/entity/mob/RenderSifterEel.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.entity.mob;

import com.hbm.hashup.space.entity.mob.EntitySifterEel;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

public class RenderSifterEel extends RenderLiving {
   public static final ResourceLocation texture = new ResourceLocation("hbmhashup", "textures/entity/shifterEel_1.png");

   public RenderSifterEel(ModelBase p_i1252_1_, float p_i1252_2_) {
      super(p_i1252_1_, p_i1252_2_);
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return this.getEntityTexture((EntitySifterEel)entity);
   }

   protected ResourceLocation getEntityTexture(EntitySifterEel entity) {
      return texture;
   }
}
