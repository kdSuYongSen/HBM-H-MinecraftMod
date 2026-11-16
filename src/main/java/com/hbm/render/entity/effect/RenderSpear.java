package com.hbm.render.entity.effect;

import com.hbm.entity.effect.EntitySpear;
import com.hbm.main.ResourceManager;
import java.util.Random;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderSpear extends Render {
   public void doRender(Entity entity, double x, double y, double z, float f, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x, (float)y + 15.0F, (float)z);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      GL11.glRotated(180.0, 1.0, 0.0, 0.0);
      GL11.glScaled(2.0, 2.0, 2.0);
      EntitySpear spear = (EntitySpear)entity;
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.lance_tex);
      ResourceManager.lance.renderPart("Spear");
      if (spear.ticksInGround > 0) {
         float occupancy = Math.min((spear.ticksInGround + interp) / 100.0F, 1.0F);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, occupancy);
         GL11.glDisable(2896);
         GL11.glEnable(3042);
         GL11.glAlphaFunc(518, 0.0F);
         GL11.glDisable(3553);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         ResourceManager.lance.renderPart("Spear");
         GL11.glEnable(3553);
         GL11.glAlphaFunc(516, 0.1F);
         GL11.glDisable(3042);
         GL11.glEnable(2896);
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         this.renderFlash((spear.ticksInGround + interp) / 200.0);
      }

      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   private void renderFlash(double intensity) {
      GL11.glScalef(0.2F, 0.2F, 0.2F);
      Tessellator tessellator = Tessellator.instance;
      RenderHelper.disableStandardItemLighting();
      Random random = new Random(432L);
      GL11.glDisable(3553);
      GL11.glShadeModel(7425);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 1);
      GL11.glDisable(3008);
      GL11.glEnable(2884);
      GL11.glDepthMask(false);
      GL11.glPushMatrix();
      float scale = 25.0F;

      for (int i = 0; i < 64; i++) {
         GL11.glRotatef(random.nextFloat() * 360.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(random.nextFloat() * 360.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(random.nextFloat() * 360.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(random.nextFloat() * 360.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(random.nextFloat() * 360.0F, 0.0F, 1.0F, 0.0F);
         float vert1 = (random.nextFloat() * 20.0F + 5.0F + 10.0F) * (float)(intensity * intensity * scale);
         float vert2 = (random.nextFloat() * 2.0F + 1.0F + 2.0F) * (float)(intensity * intensity * scale);
         tessellator.startDrawing(6);
         tessellator.setColorRGBA_F(1.0F, 0.6F, 0.6F, (float)(intensity * intensity) * 2.0F);
         tessellator.addVertex(0.0, 0.0, 0.0);
         tessellator.setColorRGBA_F(1.0F, 0.6F, 0.6F, 0.0F);
         tessellator.addVertex(-0.866 * vert2, vert1, -0.5F * vert2);
         tessellator.addVertex(0.866 * vert2, vert1, -0.5F * vert2);
         tessellator.addVertex(0.0, vert1, 1.0F * vert2);
         tessellator.addVertex(-0.866 * vert2, vert1, -0.5F * vert2);
         tessellator.draw();
      }

      GL11.glPopMatrix();
      GL11.glDepthMask(true);
      GL11.glDisable(2884);
      GL11.glDisable(3042);
      GL11.glShadeModel(7424);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glEnable(3553);
      GL11.glEnable(3008);
      RenderHelper.enableStandardItemLighting();
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return ResourceManager.lance_tex;
   }
}
