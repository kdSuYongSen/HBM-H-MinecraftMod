package com.hbm.render.entity.mob;

import com.hbm.render.model.ModelCrab;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

public class RenderCyberCrab extends RenderLiving {
   public RenderCyberCrab() {
      super(new ModelCrab(), 1.0F);
      this.shadowOpaque = 0.0F;
   }

   protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
      return new ResourceLocation("hbm:textures/entity/Crab.png");
   }
}
