package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKConsole;
import com.hbm.util.i18n.I18nUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderRBMKConsole extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x + 0.5F, (float)y, (float)z + 0.5F);
      GL11.glEnable(2884);
      GL11.glEnable(2896);
      switch (te.getBlockMetadata() - 10) {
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

      GL11.glTranslated(0.5, 0.0, 0.0);
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.rbmk_console_tex);
      ResourceManager.rbmk_console.renderAll();
      GL11.glShadeModel(7424);
      TileEntityRBMKConsole console = (TileEntityRBMKConsole)te;
      Tessellator tess = Tessellator.instance;
      GL11.glDisable(3553);
      tess.startDrawingQuads();
      tess.setBrightness(240);
      tess.setNormal(1.0F, 0.0F, 0.0F);

      for (int i = 0; i < console.columns.length; i++) {
         TileEntityRBMKConsole.RBMKColumn col = console.columns[i];
         if (col != null) {
            double kx = -0.3725;
            double ky = -(i / 15) * 0.125 + 3.625;
            double kz = -(i % 15) * 0.125 + 0.875;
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

            this.drawColumn(tess, kx, ky, kz, 0.0F, 0.0);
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
      FontRenderer font = Minecraft.getMinecraft().fontRenderer;
      GL11.glTranslatef(-0.42F, 3.5F, 1.75F);
      GL11.glDepthMask(false);
      GL11.glEnable(32826);

      for (int ix = 0; ix < console.screens.length; ix++) {
         GL11.glPushMatrix();
         if (ix % 2 == 1) {
            GL11.glTranslatef(0.0F, 0.0F, -3.5F);
         }

         GL11.glTranslatef(0.0F, -0.75F * (ix / 2), 0.0F);
         TileEntityRBMKConsole.RBMKScreen screen = console.screens[ix];
         String text = screen.display;
         if (text != null && !text.isEmpty()) {
            String[] parts = text.split("=");
            if (parts.length == 2) {
               text = I18nUtil.resolveKey(parts[0], parts[1]);
            }

            int width = font.getStringWidth(text);
            int height = font.FONT_HEIGHT;
            float f3 = Math.min(0.03F, 0.8F / Math.max(width, 1));
            GL11.glScalef(f3, -f3, f3);
            GL11.glNormal3f(0.0F, 0.0F, -1.0F);
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            font.drawString(text, -width / 2, -height / 2, 65280);
         }

         GL11.glPopMatrix();
      }

      GL11.glDepthMask(true);
      GL11.glDisable(32826);
      GL11.glPopMatrix();
   }

   private void drawColumn(Tessellator tess, double x, double y, double z, float color, double heat) {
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
