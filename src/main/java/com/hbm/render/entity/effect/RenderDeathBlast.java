package com.hbm.render.entity.effect;

import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.model.AdvancedModelLoader;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

public class RenderDeathBlast extends Render {
   private static final IModelCustom sphere = AdvancedModelLoader.loadModel(new ResourceLocation("hbm", "models/Sphere.obj"));

   public void doRender(Entity entity, double x, double y, double z, float f0, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x, y, z);
      GL11.glDisable(2896);
      GL11.glEnable(2884);
      GL11.glDisable(3553);
      GL11.glShadeModel(7425);
      GL11.glDepthMask(false);
      GL11.glPushMatrix();
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 1);
      GL11.glColor3f(0.0F, 1.0F, 0.0F);
      Vec3 vector = Vec3.createVectorHelper(0.5, 0.0, 0.0);
      Tessellator tessellator = Tessellator.instance;
      RenderHelper.disableStandardItemLighting();

      for (int i = 0; i < 8; i++) {
         tessellator.startDrawing(6);
         tessellator.addVertex(vector.xCoord, 250.0, vector.zCoord);
         tessellator.addVertex(vector.xCoord, 0.0, vector.zCoord);
         vector.rotateAroundY(45.0F);
         tessellator.addVertex(vector.xCoord, 0.0, vector.zCoord);
         tessellator.addVertex(vector.xCoord, 250.0, vector.zCoord);
         tessellator.draw();
      }

      GL11.glColor3f(1.0F, 0.0F, 1.0F);

      for (int i = 0; i < 8; i++) {
         tessellator.startDrawing(6);
         tessellator.addVertex(vector.xCoord / 2.0, 250.0, vector.zCoord / 2.0);
         tessellator.addVertex(vector.xCoord / 2.0, 0.0, vector.zCoord / 2.0);
         vector.rotateAroundY(45.0F);
         tessellator.addVertex(vector.xCoord / 2.0, 0.0, vector.zCoord / 2.0);
         tessellator.addVertex(vector.xCoord / 2.0, 250.0, vector.zCoord / 2.0);
         tessellator.draw();
      }

      GL11.glPopMatrix();
      GL11.glDepthMask(true);
      GL11.glDisable(2884);
      GL11.glDisable(3042);
      GL11.glEnable(3553);
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
      this.renderOrb(entity, x, y, z, f0, interp);
   }

   public void renderOrb(Entity entity, double x, double y, double z, float f0, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x, (float)y, (float)z);
      GL11.glDisable(2896);
      GL11.glEnable(2884);
      GL11.glDisable(3553);
      GL11.glAlphaFunc(518, 0.0F);
      double scale = 10.0 - 10.0 * (((double)entity.ticksExisted + interp) / 60.0);
      double alpha = ((double)entity.ticksExisted + interp) / 60.0;
      if (scale < 0.0) {
         scale = 0.0;
      }

      GL11.glColor4d(0.05, 1.0, 0.05, alpha);
      GL11.glEnable(3042);
      GL11.glScaled(scale, scale, scale);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      sphere.renderAll();
      GL11.glBlendFunc(770, 1);
      GL11.glScaled(1.25, 1.25, 1.25);
      GL11.glColor4d(0.0, 1.0, 0.0, alpha * 0.125);

      for (int i = 0; i < 8; i++) {
         sphere.renderAll();
         GL11.glScaled(1.05, 1.05, 1.05);
      }

      GL11.glDisable(3042);
      GL11.glEnable(2896);
      GL11.glEnable(3553);
      GL11.glDisable(2884);
      GL11.glAlphaFunc(518, 0.1F);
      GL11.glColor4d(1.0, 1.0, 1.0, 1.0);
      GL11.glPopMatrix();
   }

   protected ResourceLocation getEntityTexture(Entity p_110775_1_) {
      return null;
   }
}
