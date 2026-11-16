package com.hbm.render.entity.projectile;

import com.hbm.entity.projectile.EntitySiegeLaser;
import com.hbm.main.ResourceManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderSiegeLaser extends Render {
   public void doRender(Entity laser, double x, double y, double z, float f0, float f1) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x, (float)y, (float)z);
      GL11.glRotatef(laser.prevRotationYaw + (laser.rotationYaw - laser.prevRotationYaw) * f1 - 90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(laser.prevRotationPitch + (laser.rotationPitch - laser.prevRotationPitch) * f1 + 180.0F, 0.0F, 0.0F, 1.0F);
      this.renderDart((EntitySiegeLaser)laser);
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity entity) {
      return ResourceManager.universal;
   }

   private void renderDart(EntitySiegeLaser laser) {
      GL11.glPushMatrix();
      GL11.glDisable(3553);
      GL11.glDisable(2884);
      GL11.glDisable(2896);
      GL11.glShadeModel(7425);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 1);
      GL11.glDepthMask(false);
      GL11.glScalef(0.25F, 0.125F, 0.125F);
      GL11.glScalef(-1.0F, 1.0F, 1.0F);
      GL11.glScalef(2.0F, 2.0F, 2.0F);
      int color = laser.getColor();
      Tessellator tess = Tessellator.instance;
      tess.startDrawing(4);
      tess.setColorOpaque_I(color);
      tess.addVertex(6.0, 0.0, 0.0);
      tess.setColorRGBA_I(color, 0);
      tess.addVertex(3.0, -1.0, -1.0);
      tess.addVertex(3.0, 1.0, -1.0);
      tess.setColorRGBA_I(color, 0);
      tess.addVertex(3.0, -1.0, 1.0);
      tess.setColorOpaque_I(color);
      tess.addVertex(6.0, 0.0, 0.0);
      tess.setColorRGBA_I(color, 0);
      tess.addVertex(3.0, 1.0, 1.0);
      tess.setColorRGBA_I(color, 0);
      tess.addVertex(3.0, -1.0, -1.0);
      tess.setColorOpaque_I(color);
      tess.addVertex(6.0, 0.0, 0.0);
      tess.setColorRGBA_I(color, 0);
      tess.addVertex(3.0, -1.0, 1.0);
      tess.setColorOpaque_I(color);
      tess.addVertex(6.0, 0.0, 0.0);
      tess.setColorRGBA_I(color, 0);
      tess.addVertex(3.0, 1.0, -1.0);
      tess.setColorRGBA_I(color, 0);
      tess.addVertex(3.0, 1.0, 1.0);
      tess.setColorOpaque_I(color);
      tess.addVertex(6.0, 0.0, 0.0);
      tess.addVertex(4.0, -0.5, -0.5);
      tess.addVertex(4.0, 0.5, -0.5);
      tess.setColorOpaque_I(color);
      tess.addVertex(4.0, -0.5, 0.5);
      tess.addVertex(6.0, 0.0, 0.0);
      tess.addVertex(4.0, 0.5, 0.5);
      tess.setColorOpaque_I(color);
      tess.addVertex(4.0, -0.5, -0.5);
      tess.addVertex(6.0, 0.0, 0.0);
      tess.addVertex(4.0, -0.5, 0.5);
      tess.setColorOpaque_I(color);
      tess.addVertex(6.0, 0.0, 0.0);
      tess.addVertex(4.0, 0.5, -0.5);
      tess.addVertex(4.0, 0.5, 0.5);
      tess.draw();
      tess.startDrawingQuads();
      tess.setColorOpaque_I(color);
      tess.addVertex(4.0, 0.5, -0.5);
      tess.addVertex(4.0, 0.5, 0.5);
      tess.setColorRGBA_I(color, 0);
      tess.addVertex(0.0, 0.5, 0.5);
      tess.addVertex(0.0, 0.5, -0.5);
      tess.setColorOpaque_I(color);
      tess.addVertex(4.0, -0.5, -0.5);
      tess.addVertex(4.0, -0.5, 0.5);
      tess.setColorRGBA_I(color, 0);
      tess.addVertex(0.0, -0.5, 0.5);
      tess.addVertex(0.0, -0.5, -0.5);
      tess.setColorOpaque_I(color);
      tess.addVertex(4.0, -0.5, 0.5);
      tess.addVertex(4.0, 0.5, 0.5);
      tess.setColorRGBA_I(color, 0);
      tess.addVertex(0.0, 0.5, 0.5);
      tess.addVertex(0.0, -0.5, 0.5);
      tess.setColorOpaque_I(color);
      tess.addVertex(4.0, -0.5, -0.5);
      tess.addVertex(4.0, 0.5, -0.5);
      tess.setColorRGBA_I(color, 0);
      tess.addVertex(0.0, 0.5, -0.5);
      tess.addVertex(0.0, -0.5, -0.5);
      tess.draw();
      GL11.glEnable(3553);
      GL11.glDisable(3042);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      GL11.glDepthMask(true);
      GL11.glPopMatrix();
   }
}
