package com.hbm.render.entity.mob;

import com.hbm.entity.mob.EntityDummy;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.client.renderer.entity.RenderBiped;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.ResourceLocation;

public class RenderDummy extends RenderBiped {
   public RenderDummy() {
      super(new ModelBiped(0.0F), 0.5F, 1.0F);
   }

   protected ResourceLocation getEntityTexture(EntityLiving entity) {
      return this.getEntityTexture((EntityDummy)entity);
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return this.getEntityTexture((EntityDummy)entity);
   }

   protected ResourceLocation getEntityTexture(EntityDummy entity) {
      return new ResourceLocation("hbm:textures/entity/dummy.png");
   }
}
