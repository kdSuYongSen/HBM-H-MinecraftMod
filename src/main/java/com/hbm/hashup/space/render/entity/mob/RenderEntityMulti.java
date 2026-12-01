// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/entity/mob/RenderEntityMulti.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.entity.mob;

import com.hbm.hashup.space.entity.mob.IEntityEnumMulti;
import java.util.Locale;
import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

public class RenderEntityMulti extends RenderLiving {
   private ResourceLocation[] textures;

   public RenderEntityMulti(ModelBase model, Class<? extends Enum> theEnum, float shadowSize) {
      super(model, shadowSize);
      Enum[] order = theEnum.getEnumConstants();
      this.textures = new ResourceLocation[order.length];

      for (int i = 0; i < order.length; i++) {
         this.textures[i] = new ResourceLocation(
            "hbm", "textures/entity/" + theEnum.getSimpleName().toLowerCase(Locale.US) + "_" + order[i].name().toLowerCase(Locale.US) + ".png"
         );
      }
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      Enum entityEnum = ((IEntityEnumMulti)entity).getEnum();
      return this.textures[entityEnum.ordinal()];
   }
}
