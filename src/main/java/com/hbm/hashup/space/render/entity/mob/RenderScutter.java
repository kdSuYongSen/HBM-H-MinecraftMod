// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/entity/mob/RenderScutter.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.entity.mob;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

public class RenderScutter extends RenderLiving {
   public static final ResourceLocation texture = new ResourceLocation("hbmhashup", "textures/entity/scutterfish.png");

   public RenderScutter(ModelBase p_i1252_1_, float p_i1252_2_) {
      super(p_i1252_1_, p_i1252_2_);
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return texture;
   }
}
