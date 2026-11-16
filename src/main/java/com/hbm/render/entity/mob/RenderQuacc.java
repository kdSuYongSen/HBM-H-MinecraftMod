package com.hbm.render.entity.mob;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.renderer.entity.RenderChicken;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.passive.EntityChicken;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderQuacc extends RenderChicken {
   public static final ResourceLocation ducc = new ResourceLocation("hbm", "textures/entity/duck.png");

   public RenderQuacc(ModelBase model, float f0) {
      super(model, f0);
   }

   protected ResourceLocation getEntityTexture(EntityChicken DUCC) {
      return ducc;
   }

   protected void preRenderCallback(EntityLivingBase DUCC, float f0) {
      BossStatus.setBossStatus((IBossDisplayData)DUCC, false);
      GL11.glScaled(25.0, 25.0, 25.0);
   }
}
