package com.hbm.render.entity.projectile;

import com.hbm.entity.projectile.EntityShrapnel;
import com.hbm.render.model.ModelShrapnel;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderShrapnel extends Render {
   ModelShrapnel mine = new ModelShrapnel();

   public void doRender(Entity rocket, double p_76986_2_, double p_76986_4_, double p_76986_6_, float p_76986_8_, float p_76986_9_) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)p_76986_2_, (float)p_76986_4_, (float)p_76986_6_);
      GL11.glScalef(1.0F, 1.0F, 1.0F);
      GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
      GL11.glRotatef(rocket.ticksExisted % 360 * 10 + p_76986_9_, 1.0F, 1.0F, 1.0F);
      this.bindTexture(new ResourceLocation("hbm:textures/entity/shrapnel.png"));
      if (rocket instanceof EntityShrapnel && rocket.getDataWatcher().getWatchableObjectByte(16) >= 2) {
         GL11.glScaled(3.0, 3.0, 3.0);
      }

      this.mine.renderAll(0.0625F);
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
      return new ResourceLocation("hbm:textures/models/shrapnel.png");
   }
}
