package com.hbm.render.entity.mob;

import com.hbm.entity.mob.EntityHunterChopper;
import com.hbm.render.model.ModelHunterChopper;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.entity.boss.BossStatus;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderHunterChopper extends Render {
   private static final ResourceLocation chopperTexture = new ResourceLocation("hbm:textures/entity/chopper.png");
   private final ModelHunterChopper chopperModel = new ModelHunterChopper();

   public void doRender(Entity entity, double x, double y, double z, float entityYaw, float partialTicks) {
      BossStatus.setBossStatus((EntityHunterChopper)entity, true);
      GL11.glPushMatrix();
      GL11.glTranslated(x, y, z);
      GL11.glTranslatef(0.0F, 2.0F, 0.0F);
      GL11.glTranslatef(0.0F, 0.75F, 0.0F);
      GL11.glScalef(4.0F, 4.0F, 4.0F);
      GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * partialTicks - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * partialTicks, 0.0F, 0.0F, 1.0F);
      this.bindTexture(chopperTexture);
      this.chopperModel.renderAll(0.0625F);
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
      return chopperTexture;
   }
}
