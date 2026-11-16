package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKGraph;
import com.hbm.util.BobMathUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderRBMKGraph extends TileEntitySpecialRenderer {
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

      TileEntityRBMKGraph gauge = (TileEntityRBMKGraph)te;

      for (int i = 0; i < 2; i++) {
         TileEntityRBMKGraph.GraphUnit unit = gauge.graphs[i];
         if (unit.active) {
            GL11.glPushMatrix();
            GL11.glTranslated(0.25, i * -0.5 + 0.25, 0.0);
            GL11.glColor3f(1.0F, 1.0F, 1.0F);
            this.bindTexture(ResourceManager.rbmk_numitron_tex);
            ResourceManager.rbmk_numitron.renderAll();
            GL11.glPushMatrix();
            RenderArcFurnace.fullbright(true);
            GL11.glDisable(3553);
            GL11.glLineWidth(2.0F);
            FontRenderer font = Minecraft.getMinecraft().fontRenderer;
            int height = font.FONT_HEIGHT;
            long lowest = unit.minBound ? unit.min : BobMathUtil.min(unit.values);
            long highest = unit.maxBound ? unit.max : BobMathUtil.max(unit.values);
            Tessellator tess = Tessellator.instance;
            tess.startDrawing(1);
            tess.setColorOpaque_I(65280);
            long range = highest - lowest;

            for (int v = 0; v < unit.values.length - 1; v++) {
               for (int j = 0; j < 2; j++) {
                  int k = v + j;
                  long flux = unit.values[k];
                  if (flux < lowest) {
                     flux = lowest;
                  }

                  if (flux > highest) {
                     flux = highest;
                  }

                  double dx = 0.03225;
                  double dy = 0.46875 + (flux - lowest) * 0.1875 / Math.max(range, 1L);
                  double dz = 0.375 - k * 0.75 / (unit.values.length - 1);
                  tess.addVertex(dx, dy, dz);
               }
            }

            tess.draw();
            GL11.glEnable(3553);
            GL11.glPushMatrix();
            String labelLower = "" + lowest;
            String labelUpper = "" + highest;
            double lineScale = 0.0025;
            GL11.glTranslated(0.032, 0.453125, -0.34375);
            GL11.glScaled(lineScale, -lineScale, lineScale);
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            font.drawString("" + labelLower, -font.getStringWidth(labelLower), -height / 2, 65280);
            GL11.glTranslated(0.0, -0.21875 / lineScale, 0.0);
            font.drawString("" + labelUpper, -font.getStringWidth(labelUpper), -height / 2, 65280);
            GL11.glPopMatrix();
            RenderArcFurnace.fullbright(false);
            GL11.glPopMatrix();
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
