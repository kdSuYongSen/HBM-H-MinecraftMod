package com.hbm.render.entity.rocket;

import com.hbm.main.ResourceManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderMinerRocket extends Render {
   public void doRender(Entity entity, double x, double y, double z, float p_76986_8_, float p_76986_9_) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x, (float)y, (float)z);
      GL11.glDisable(2884);
      this.bindTexture(ResourceManager.bobmazon_tex);
      GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
      ResourceManager.minerRocket.renderAll();
      GL11.glEnable(2884);
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
      return ResourceManager.minerRocket_tex;
   }
}
