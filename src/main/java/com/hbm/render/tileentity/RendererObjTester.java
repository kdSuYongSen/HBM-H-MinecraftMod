package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public class RendererObjTester extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2884);
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.dropship_tex);
      ResourceManager.dropship.renderPart("Pod");

      for (int i = 0; i < 4; i++) {
         GL11.glPushMatrix();
         GL11.glRotated(45 + 90 * i, 0.0, 1.0, 0.0);
         GL11.glTranslated(0.5, 1.75, 0.0);
         GL11.glRotated(150.0, 0.0, 0.0, 1.0);
         GL11.glTranslated(-0.5, -1.75, 0.0);
         ResourceManager.dropship.renderPart("Leg");
         GL11.glPopMatrix();
      }

      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   public void renderTileEntityAt2(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glTranslated(0.0, 4.0, 0.0);
      GL11.glRotated(System.currentTimeMillis() % 3600L / 10.0, 0.0, 0.0, 1.0);
      GL11.glTranslated(0.0, -4.0, 0.0);
      GL11.glRotated(System.currentTimeMillis() % 3600L / 10.0, 0.0, 1.0, 0.0);
      GL11.glShadeModel(7425);
      GL11.glEnable(2884);
      GL11.glEnable(2896);
      RenderHelper.disableStandardItemLighting();
      RenderHelper.enableStandardItemLighting();
      GL11.glColor4d(1.0, 1.0, 1.0, 1.0);
      GL11.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
      float amb = 2.0F;
      float dif = 2.0F;
      float spe = 2.0F;
      float shi = 1.0F;
      FloatBuffer iamb = (FloatBuffer)((Buffer)BufferUtils.createFloatBuffer(8).put(new float[]{amb, amb, amb, 1.0F})).flip();
      FloatBuffer idif = (FloatBuffer)((Buffer)BufferUtils.createFloatBuffer(8).put(new float[]{dif, dif, dif, 1.0F})).flip();
      FloatBuffer ispe = (FloatBuffer)((Buffer)BufferUtils.createFloatBuffer(8).put(new float[]{spe, spe, spe, 1.0F})).flip();
      FloatBuffer mamb = (FloatBuffer)((Buffer)BufferUtils.createFloatBuffer(8).put(new float[]{amb, amb, amb, 1.0F})).flip();
      FloatBuffer mdif = (FloatBuffer)((Buffer)BufferUtils.createFloatBuffer(8).put(new float[]{dif, dif, dif, 1.0F})).flip();
      FloatBuffer mspe = (FloatBuffer)((Buffer)BufferUtils.createFloatBuffer(8).put(new float[]{spe, spe, spe, 1.0F})).flip();
      float msh = 128.0F * shi;
      FloatBuffer mem = (FloatBuffer)((Buffer)BufferUtils.createFloatBuffer(8).put(new float[]{1.0F, 1.0F, 1.0F, 1.0F})).flip();
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      GL11.glLight(16384, 4608, iamb);
      GL11.glLight(16384, 4609, idif);
      GL11.glLight(16384, 4610, ispe);
      GL11.glLight(16385, 4608, iamb);
      GL11.glLight(16385, 4609, idif);
      GL11.glLight(16385, 4610, ispe);
      GL11.glMaterial(1028, 4608, mamb);
      GL11.glMaterial(1028, 4609, mdif);
      GL11.glMaterial(1028, 4610, mspe);
      GL11.glMaterialf(1028, 5633, msh);
      GL11.glMaterial(1028, 5632, mem);
      GL11.glLightModeli(33272, 33274);
      this.bindTexture(ResourceManager.soyuz_module_dome_tex);
      ResourceManager.soyuz_module.renderPart("Dome");
      this.bindTexture(ResourceManager.soyuz_module_lander_tex);
      ResourceManager.soyuz_module.renderPart("Capsule");
      this.bindTexture(ResourceManager.soyuz_module_propulsion_tex);
      ResourceManager.soyuz_module.renderPart("Propulsion");
      this.bindTexture(ResourceManager.soyuz_module_solar_tex);
      ResourceManager.soyuz_module.renderPart("Solar");
      GL11.glShadeModel(7424);
      GL11.glEnable(3553);
      GL11.glColor3f(1.0F, 1.0F, 1.0F);
      GL11.glPopMatrix();
      RenderHelper.enableStandardItemLighting();
   }
}
