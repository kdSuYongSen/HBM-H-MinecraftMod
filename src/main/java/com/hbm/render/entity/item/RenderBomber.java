package com.hbm.render.entity.item;

import com.hbm.main.ResourceManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderBomber extends Render {
   public void doRender(Entity entity, double x, double y, double z, float f0, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x, (float)y, (float)z);
      GL11.glRotatef(entity.prevRotationYaw + (entity.rotationYaw - entity.prevRotationYaw) * interp - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
      GL11.glRotatef(entity.prevRotationPitch + (entity.rotationPitch - entity.prevRotationPitch) * interp, 0.0F, 0.0F, 1.0F);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      int i = entity.getDataWatcher().getWatchableObjectByte(16);
      switch (i) {
         case 0:
            this.bindTexture(ResourceManager.dornier_1_tex);
            break;
         case 1:
            this.bindTexture(ResourceManager.dornier_1_tex);
            break;
         case 2:
            this.bindTexture(ResourceManager.dornier_2_tex);
            break;
         case 3:
            this.bindTexture(ResourceManager.dornier_1_tex);
            break;
         case 4:
            this.bindTexture(ResourceManager.dornier_4_tex);
            break;
         case 5:
            this.bindTexture(ResourceManager.b29_0_tex);
            break;
         case 6:
            this.bindTexture(ResourceManager.b29_1_tex);
            break;
         case 7:
            this.bindTexture(ResourceManager.b29_2_tex);
            break;
         case 8:
            this.bindTexture(ResourceManager.b29_3_tex);
            break;
         default:
            this.bindTexture(ResourceManager.dornier_1_tex);
      }

      GL11.glRotatef((float)Math.sin((entity.ticksExisted + interp) * 0.05) * 10.0F, 1.0F, 0.0F, 0.0F);
      switch (i) {
         case 0:
         case 1:
         case 2:
         case 3:
         case 4:
            GL11.glScalef(5.0F, 5.0F, 5.0F);
            GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
            ResourceManager.dornier.renderAll();
            break;
         case 5:
         case 6:
         case 7:
         case 8:
            GL11.glScalef(9.67742F, 9.67742F, 9.67742F);
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            ResourceManager.b29.renderAll();
            break;
         default:
            ResourceManager.dornier.renderAll();
      }

      GL11.glEnable(2884);
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
      return ResourceManager.dornier_1_tex;
   }
}
