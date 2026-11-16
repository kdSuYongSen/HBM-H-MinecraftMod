package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.machine.TileEntityCharger;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderCharger extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      switch (tile.getBlockMetadata()) {
         case 2:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 5:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
      }

      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.charger_tex);
      ResourceManager.charger.renderPart("Base");
      TileEntityCharger charger = (TileEntityCharger)tile;
      double time = (charger.lastUsingTicks + (charger.usingTicks - charger.lastUsingTicks) * interp) / 20.0;
      double extend = Math.min(1.0, time * 2.0);
      double swivel = Math.max(0.0, (time - 0.5) * 2.0);
      GL11.glPushMatrix();
      GL11.glTranslated(-0.34375, 0.25, 0.0);
      GL11.glRotated(10.0, 0.0, 0.0, 1.0);
      GL11.glTranslated(0.34375, -0.25, 0.0);
      GL11.glTranslated(0.0, -0.25 * extend, 0.0);
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.28, 0.0);
      GL11.glRotated(30.0 * swivel, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -0.28, 0.0);
      ResourceManager.charger.renderPart("Left");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.28, 0.0);
      GL11.glRotated(-30.0 * swivel, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -0.28, 0.0);
      ResourceManager.charger.renderPart("Right");
      GL11.glPopMatrix();
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glPushAttrib(64);
      GL11.glDisable(3553);
      GL11.glDisable(2896);
      GL11.glDisable(2884);
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
      GL11.glColor3f(1.0F, 0.75F, 0.0F);
      ResourceManager.charger.renderPart("Light");
      GL11.glColor3f(1.0F, 1.0F, 1.0F);
      GL11.glTranslated(-0.34375, 0.25, 0.0);
      GL11.glRotated(10.0, 0.0, 0.0, 1.0);
      GL11.glTranslated(0.34375, -0.25, 0.0);
      GL11.glTranslated(0.0, -0.25 * extend, 0.0);
      GL11.glEnable(3553);
      ResourceManager.charger.renderPart("Slide");
      GL11.glEnable(2896);
      GL11.glPopAttrib();
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }
}
