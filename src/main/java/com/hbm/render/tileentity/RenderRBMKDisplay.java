package com.hbm.render.tileentity;

import com.hbm.tileentity.machine.rbmk.TileEntityRBMKConsole;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKDisplay;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderRBMKDisplay extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2884);
      GL11.glEnable(2896);
      switch (te.getBlockMetadata()) {
         case 2:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 5:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
      }

      TileEntityRBMKDisplay display = (TileEntityRBMKDisplay)te;
      GL11.glTranslated(0.0, 0.5, 0.0);
      GL11.glScaled(1.0, 1.1428571428571428, 1.1428571428571428);
      GL11.glTranslated(0.0, -0.5, 0.0);
      Tessellator tess = Tessellator.instance;
      GL11.glDisable(3553);
      tess.startDrawingQuads();
      tess.setBrightness(240);
      tess.setNormal(1.0F, 0.0F, 0.0F);

      for (int i = 0; i < display.columns.length; i++) {
         TileEntityRBMKConsole.RBMKColumn col = display.columns[i];
         if (col != null) {
            double kx = 0.28125;
            double ky = -(i / 7) * 0.125 + 0.875;
            double kz = -(i % 7) * 0.125 + 0.375;
            if (col.data.hasKey("color") && col.data.getByte("color") >= 0) {
               byte color = col.data.getByte("color");
               if (color == 0) {
                  tess.setColorOpaque_I(16711680);
               }

               if (color == 1) {
                  tess.setColorOpaque_I(16776960);
               }

               if (color == 2) {
                  tess.setColorOpaque_I(32768);
               }

               if (color == 3) {
                  tess.setColorOpaque_I(255);
               }

               if (color == 4) {
                  tess.setColorOpaque_I(8388863);
               }
            } else {
               double heat = col.data.getDouble("heat") / col.data.getDouble("maxHeat");
               double colorx = 0.65 + i % 2 * 0.05;
               tess.setColorOpaque_F((float)(colorx + (1.0 - colorx) * heat), (float)colorx, (float)colorx);
            }

            if (col.data.getByte("indicator") > 0) {
               tess.setColorOpaque_F(1.0F, 1.0F, 0.0F);
            }

            this.drawColumn(tess, kx, ky, kz);
            switch (col.type) {
               case FUEL:
               case FUEL_SIM:
                  this.drawFuel(tess, kx + 0.01, ky, kz, col.data.getDouble("enrichment"));
                  break;
               case CONTROL:
                  this.drawControl(tess, kx + 0.01, ky, kz, col.data.getDouble("level"));
                  break;
               case CONTROL_AUTO:
                  this.drawControlAuto(tess, kx + 0.01, ky, kz, col.data.getDouble("level"));
            }
         }
      }

      tess.draw();
      GL11.glEnable(3553);
      GL11.glPopMatrix();
   }

   private void drawColumn(Tessellator tess, double x, double y, double z) {
      double width = 0.046875;
      tess.addVertex(x, y + width, z - width);
      tess.addVertex(x, y + width, z + width);
      tess.addVertex(x, y - width, z + width);
      tess.addVertex(x, y - width, z - width);
   }

   private void drawFuel(Tessellator tess, double x, double y, double z, double enrichment) {
      this.drawDot(tess, x, y, z, 0.0F, 0.25F + (float)(enrichment * 0.75), 0.0F);
   }

   private void drawControl(Tessellator tess, double x, double y, double z, double level) {
      this.drawDot(tess, x, y, z, (float)level, (float)level, 0.0F);
   }

   private void drawControlAuto(Tessellator tess, double x, double y, double z, double level) {
      this.drawDot(tess, x, y, z, (float)level, 0.0F, (float)level);
   }

   private void drawDot(Tessellator tess, double x, double y, double z, float r, float g, float b) {
      double width = 0.03125;
      double edge = 0.022097;
      tess.setColorOpaque_F(r, g, b);
      tess.addVertex(x, y + width, z);
      tess.addVertex(x, y + edge, z + edge);
      tess.addVertex(x, y, z + width);
      tess.addVertex(x, y - edge, z + edge);
      tess.addVertex(x, y + edge, z - edge);
      tess.addVertex(x, y + width, z);
      tess.addVertex(x, y - edge, z - edge);
      tess.addVertex(x, y, z - width);
      tess.addVertex(x, y + width, z);
      tess.addVertex(x, y - edge, z + edge);
      tess.addVertex(x, y - width, z);
      tess.addVertex(x, y - edge, z - edge);
      tess.setColorOpaque_F(1.0F, 1.0F, 1.0F);
   }
}
