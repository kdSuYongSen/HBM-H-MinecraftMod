package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.machine.rbmk.TileEntityCraneConsole;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderCraneConsole extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x + 0.5F, (float)y, (float)z + 0.5F);
      GL11.glDisable(2884);
      GL11.glEnable(2896);
      int teFacing = 0;
      switch (te.getBlockMetadata() - 10) {
         case 2:
            teFacing = 90;
            break;
         case 3:
            teFacing = 270;
            break;
         case 4:
            teFacing = 180;
            break;
         case 5:
            teFacing = 0;
      }

      GL11.glRotatef(teFacing, 0.0F, 1.0F, 0.0F);
      TileEntityCraneConsole console = (TileEntityCraneConsole)te;
      GL11.glTranslated(0.5, 0.0, 0.0);
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.rbmk_crane_console_tex);
      ResourceManager.rbmk_crane_console.renderPart("Console_Coonsole");
      GL11.glPushMatrix();
      GL11.glTranslated(0.75, 1.0, 0.0);
      GL11.glRotated(console.lastTiltFront + (console.tiltFront - console.lastTiltFront) * interp, 0.0, 0.0, 1.0);
      GL11.glRotated(console.lastTiltLeft + (console.tiltLeft - console.lastTiltLeft) * interp, 1.0, 0.0, 0.0);
      GL11.glTranslated(-0.75, -1.015, 0.0);
      ResourceManager.rbmk_crane_console.renderPart("JoyStick");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.25, 0.75);
      double heat = console.loadedHeat;
      GL11.glRotated(Math.sin(System.currentTimeMillis() * 0.01 % 360.0) * 180.0 / Math.PI * 0.05 + 135.0 - 270.0 * heat, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -1.25, -0.75);
      ResourceManager.rbmk_crane_console.renderPart("Meter1");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.25, 0.25);
      double enrichment = console.loadedEnrichment;
      GL11.glRotated(Math.sin(System.currentTimeMillis() * 0.01 % 360.0) * 180.0 / Math.PI * 0.05 + 135.0 - 270.0 * enrichment, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -1.25, -0.25);
      ResourceManager.rbmk_crane_console.renderPart("Meter2");
      GL11.glPopMatrix();
      GL11.glDisable(3553);
      GL11.glPushAttrib(64);
      GL11.glDisable(2896);
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
      if (console.isCraneLoading()) {
         GL11.glColor3f(0.8F, 0.8F, 0.0F);
      } else if (console.hasItemLoaded()) {
         GL11.glColor3f(0.0F, 1.0F, 0.0F);
      } else {
         GL11.glColor3f(0.0F, 0.1F, 0.0F);
      }

      ResourceManager.rbmk_crane_console.renderPart("Lamp1");
      if (console.isAboveValidTarget()) {
         GL11.glColor3f(0.0F, 1.0F, 0.0F);
      } else {
         GL11.glColor3f(1.0F, 0.0F, 0.0F);
      }

      ResourceManager.rbmk_crane_console.renderPart("Lamp2");
      GL11.glEnable(2896);
      GL11.glPopAttrib();
      GL11.glEnable(3553);
      GL11.glColor3f(1.0F, 1.0F, 1.0F);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      if (console.setUpCrane) {
         GL11.glTranslated(x + 0.5, y - 1.0, z + 0.5);
         this.bindTexture(ResourceManager.rbmk_crane_tex);
         int height = console.height - 6;
         double cranePosX = -te.xCoord + console.centerX;
         double cranePosY = -te.yCoord + console.centerY + 1;
         double cranePosZ = -te.zCoord + console.centerZ;
         GL11.glTranslated(cranePosX, cranePosY, cranePosZ);
         GL11.glRotatef(teFacing, 0.0F, 1.0F, 0.0F);
         double posX = console.lastPosFront + (console.posFront - console.lastPosFront) * interp;
         double posZ = console.lastPosLeft + (console.posLeft - console.lastPosLeft) * interp;
         GL11.glTranslated(-posX, 0.0, posZ);
         int craneRotationOffset = ((TileEntityCraneConsole)te).craneRotationOffset;
         GL11.glRotatef(craneRotationOffset, 0.0F, 1.0F, 0.0F);
         GL11.glPushMatrix();
         int girderSpan = 0;
         GL11.glRotatef(-craneRotationOffset, 0.0F, 1.0F, 0.0F);
         switch (craneRotationOffset) {
            case 0:
               girderSpan = console.spanF + console.spanB + 1;
               GL11.glTranslated(posX + console.spanB, 0.0, 0.0);
               break;
            case 90:
               girderSpan = console.spanL + console.spanR + 1;
               GL11.glTranslated(0.0, 0.0, -posZ - console.spanR);
               break;
            case 180:
               girderSpan = console.spanF + console.spanB + 1;
               GL11.glTranslated(posX - console.spanF, 0.0, 0.0);
               break;
            case 270:
               girderSpan = console.spanL + console.spanR + 1;
               GL11.glTranslated(0.0, 0.0, -posZ + console.spanL);
         }

         GL11.glRotatef(craneRotationOffset, 0.0F, 1.0F, 0.0F);

         for (int i = 0; i < girderSpan; i++) {
            ResourceManager.rbmk_crane.renderPart("Girder");
            GL11.glTranslated(-1.0, 0.0, 0.0);
         }

         GL11.glPopMatrix();
         ResourceManager.rbmk_crane.renderPart("Main");
         GL11.glPushMatrix();

         for (int i = 0; i < height; i++) {
            ResourceManager.rbmk_crane.renderPart("Tube");
            GL11.glTranslated(0.0, 1.0, 0.0);
         }

         GL11.glTranslated(0.0, -1.0, 0.0);
         ResourceManager.rbmk_crane.renderPart("Carriage");
         GL11.glPopMatrix();
         GL11.glTranslated(0.0, -3.25 * (1.0 - (console.lastProgress + (console.progress - console.lastProgress) * interp)), 0.0);
         ResourceManager.rbmk_crane.renderPart("Lift");
      }

      GL11.glShadeModel(7424);
      GL11.glEnable(2884);
      GL11.glPopMatrix();
   }
}
