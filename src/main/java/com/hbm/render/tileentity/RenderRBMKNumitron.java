package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKNumitron;
import com.hbm.util.BobMathUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderRBMKNumitron extends TileEntitySpecialRenderer {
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

      TileEntityRBMKNumitron gauge = (TileEntityRBMKNumitron)te;

      for (int i = 0; i < 2; i++) {
         TileEntityRBMKNumitron.DisplayUnit unit = gauge.displays[i];
         if (unit.active) {
            GL11.glPushMatrix();
            GL11.glTranslated(0.25, i * -0.5 + 0.25, 0.0);
            GL11.glColor3f(1.0F, 1.0F, 1.0F);
            this.bindTexture(ResourceManager.rbmk_numitron_tex);
            ResourceManager.rbmk_numitron.renderAll();
            GL11.glPushMatrix();
            RenderArcFurnace.fullbright(true);
            GL11.glEnable(2896);
            this.bindTexture(ResourceManager.rbmk_numitron_lights_tex);
            double scale = 200.0;
            double w = 8.0 / scale;
            double h = 13.0 / scale;
            double yOffset = 0.5625;
            String value = "";
            if (unit.shorten_number) {
               value = BobMathUtil.getShortNumber(unit.value);
            } else if (unit.value > 9999999L) {
               value = "9999999";
            } else if (unit.value < -999999L) {
               value = "-999999";
            } else {
               value = Long.toString(unit.value);
            }

            if (value.length() < 7 && value.charAt(0) == '-' && unit.leading_zeroes) {
               value = value.substring(1);

               while (value.length() < 6) {
                  value = "0" + value;
               }

               value = "-" + value;
            } else {
               String fill_char = unit.leading_zeroes ? "0" : " ";

               while (value.length() < 7) {
                  value = fill_char + value;
               }
            }

            Tessellator tess = Tessellator.instance;
            tess.startDrawingQuads();

            for (int j = 0; j < 7; j++) {
               if ((unit.active_digits & 64L >> j) != 0L) {
                  double zOffset = (j - 3) * 0.1;
                  char c = value.charAt(j);
                  double u = -1.0;
                  double v = 0.0;
                  if (c != ' ') {
                     if (c == '.') {
                        u = 0.9;
                        v = 0.5;
                     }

                     if (c == '-') {
                        u = 0.8;
                        v = 0.5;
                     } else if (c == 'k') {
                        u = 0.0;
                        v = 0.5;
                     } else if (c == 'M') {
                        u = 0.1;
                        v = 0.5;
                     } else if (c == 'G') {
                        u = 0.2;
                        v = 0.5;
                     } else if (c == 'T') {
                        u = 0.3;
                        v = 0.5;
                     } else if (c == 'P') {
                        u = 0.4;
                        v = 0.5;
                     } else if (c == 'E') {
                        u = 0.5;
                        v = 0.5;
                     }

                     int charVal = c - '0';
                     if (charVal >= 0 && charVal <= 9) {
                        u = 0.1 * charVal;
                        v = 0.0;
                     }

                     if (u == -1.0) {
                        u = 0.8;
                        v = 0.5;
                     }

                     tess.setNormal(0.0F, 1.0F, 0.0F);
                     tess.addVertexWithUV(0.03135, -h + yOffset, w - zOffset, u, v + 0.5);
                     tess.addVertexWithUV(0.03135, h + yOffset, w - zOffset, u, v);
                     tess.addVertexWithUV(0.03135, h + yOffset, -w - zOffset, u + 0.1, v);
                     tess.addVertexWithUV(0.03135, -h + yOffset, -w - zOffset, u + 0.1, v + 0.5);
                  }
               }
            }

            tess.draw();
            RenderArcFurnace.fullbright(false);
            GL11.glPopMatrix();
            FontRenderer font = Minecraft.getMinecraft().fontRenderer;
            int height = font.FONT_HEIGHT;
            if (unit.label != null && !unit.label.isEmpty()) {
               GL11.glTranslated(0.01, 0.3125, 0.0);
               int width = font.getStringWidth(unit.label);
               float f3 = Math.min(0.0125F, 0.75F / Math.max(width, 1));
               GL11.glScalef(f3, -f3, f3);
               GL11.glNormal3f(0.0F, 0.0F, -1.0F);
               GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
               RenderArcFurnace.fullbright(true);
               font.drawString(unit.label, -width / 2, -height / 2, 65280);
               RenderArcFurnace.fullbright(false);
            }

            GL11.glPopMatrix();
         }
      }

      GL11.glPopMatrix();
   }
}
