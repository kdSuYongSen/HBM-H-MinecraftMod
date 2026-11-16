package com.hbm.render.entity.mob;

import com.hbm.render.loader.HFRWavefrontObject;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

public class RenderWormBody extends Render {
   public static final IModelCustom body = new HFRWavefrontObject(new ResourceLocation("hbm", "models/mobs/bot_prime_body.obj"));
   public static final ResourceLocation texture = new ResourceLocation("hbm", "textures/entity/mark_zero_body.png");

   public RenderWormBody() {
      this.shadowOpaque = 0.0F;
   }

   public void doRender(Entity entity, double x, double y, double z, float f0, float f1) {
      GL11.glPushMatrix();
      GL11.glTranslated(x, y, z);
      GL11.glRotatef(entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * f1 - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * f1 - 90.0F, 0.0F, 0.0F, 1.0F);
      this.bindEntityTexture(entity);
      GL11.glShadeModel(7425);
      GL11.glDisable(2884);
      body.renderAll();
      GL11.glEnable(2884);
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
      return texture;
   }
}
