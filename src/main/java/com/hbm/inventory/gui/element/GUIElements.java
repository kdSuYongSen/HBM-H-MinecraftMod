package com.hbm.inventory.gui.element;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.util.ColorUtil;
import com.hbm.util.Vec3NT;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class GUIElements {
   private static Vec3NT tip = new Vec3NT();
   private static Vec3NT left = new Vec3NT();
   private static Vec3NT right = new Vec3NT();
   private static Vec3NT Bleft = new Vec3NT();
   private static Vec3NT Bright = new Vec3NT();
   public static final int STANDARD_COLOR_BACKGROUND = -267386864;
   public static final int STANDARD_COLOR_LINE0 = 1347420415;
   public static final int STANDARD_COLOR_LINE1 = 1344798847;
   public static final int RECIPE_COLOR_LINE0 = -32768;
   public static final int RECIPE_COLOR_LINE1 = -256;
   public static final int STANDARD_HEADER_OFFSET = 2;
   public static final int STANDARD_LINE_DIST = 10;

   @Deprecated
   public static void renderGauge(GUIElements.Gauge gauge, double x, double y, double z, double progress) {
      Minecraft.getMinecraft().renderEngine.bindTexture(gauge.texture);
      int frameNum = (int)Math.round((gauge.count - 1) * progress);
      double singleFrame = 1.0 / gauge.count;
      double frameOffset = singleFrame * frameNum;
      Tessellator tess = Tessellator.instance;
      tess.startDrawingQuads();
      tess.addVertexWithUV(x, y + gauge.height, z, 0.0, frameOffset + singleFrame);
      tess.addVertexWithUV(x + gauge.width, y + gauge.height, z, 1.0, frameOffset + singleFrame);
      tess.addVertexWithUV(x + gauge.width, y, z, 1.0, frameOffset);
      tess.addVertexWithUV(x, y, z, 0.0, frameOffset);
      tess.draw();
   }

   public static void drawSmoothGauge(int x, int y, double z, double progress, double tipLength, double backLength, double backSide, int color) {
      drawSmoothGauge(x, y, z, progress, tipLength, backLength, backSide, color, 0);
   }

   public static void drawSmoothGauge(int x, int y, double z, double progress, double tipLength, double backLength, double backSide, int color, int colorOuter) {
      GL11.glDisable(3553);
      progress = MathHelper.clamp_double(progress, 0.0, 1.0);
      float angle = (float)Math.toRadians(-progress * 270.0 - 45.0);
      tip.setComponents(0.0, tipLength, 0.0);
      left.setComponents(backSide, -backLength, 0.0);
      right.setComponents(-backSide, -backLength, 0.0);
      tip.rotateAroundZ(angle);
      left.rotateAroundZ(angle);
      right.rotateAroundZ(angle);
      Tessellator tess = Tessellator.instance;
      tess.startDrawing(4);
      tess.setColorOpaque_I(colorOuter);
      double mult = 1.5;
      tess.addVertex(x + tip.xCoord * mult, y + tip.yCoord * mult, z);
      tess.addVertex(x + left.xCoord * mult, y + left.yCoord * mult, z);
      tess.addVertex(x + right.xCoord * mult, y + right.yCoord * mult, z);
      tess.setColorOpaque_I(color);
      tess.addVertex(x + tip.xCoord, y + tip.yCoord, z);
      tess.addVertex(x + left.xCoord, y + left.yCoord, z);
      tess.addVertex(x + right.xCoord, y + right.yCoord, z);
      tess.draw();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glEnable(3553);
   }

   public static void drawSmoothLinearGauge(
      int x, int y, double z, double progress, double tipLength, double backLength, double backSide, double scale, float rotation, int color
   ) {
      drawSmoothLinearGauge(x, y, z, progress, tipLength, backLength, backSide, scale, rotation, color, 0);
   }

   public static void drawSmoothLinearGauge(
      int x, int y, double z, double progress, double tipLength, double backLength, double backSide, double scale, float rotation, int color, int colorOuter
   ) {
      GL11.glDisable(3553);
      scale = Math.max(scale, 1.0);
      progress = MathHelper.clamp_double(progress, 0.0, 1.0) * scale;
      tip.setComponents(0.0, -tipLength, 0.0);
      right.setComponents(-backSide, 0.0, 0.0);
      Bright.setComponents(-backSide, backLength, 0.0);
      Bleft.setComponents(backSide, backLength, 0.0);
      left.setComponents(backSide, 0.0, 0.0);
      float angle = (float)Math.toRadians(-rotation);
      tip.rotateAroundZ(angle);
      right.rotateAroundZ(angle);
      Bright.rotateAroundZ(angle);
      Bleft.rotateAroundZ(angle);
      left.rotateAroundZ(angle);
      double deltaX = progress * MathHelper.cos(angle);
      double deltaY = progress * MathHelper.sin(angle);
      Tessellator tess = Tessellator.instance;
      tess.startDrawing(9);
      tess.setColorOpaque_I(colorOuter);
      double mult = 1.5;
      tess.addVertex(x + deltaX + tip.xCoord * mult, y + deltaY + tip.yCoord * mult, z);
      tess.addVertex(x + deltaX + right.xCoord * mult, y + deltaY + right.yCoord * mult, z);
      tess.addVertex(x + deltaX + Bright.xCoord * mult, y + deltaY + Bright.yCoord, z);
      tess.addVertex(x + deltaX + Bleft.xCoord * mult, y + deltaY + Bleft.yCoord, z);
      tess.addVertex(x + deltaX + left.xCoord * mult, y + deltaY + left.yCoord * mult, z);
      tess.draw();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      tess.startDrawing(9);
      tess.setColorOpaque_I(color);
      tess.addVertex(x + deltaX + tip.xCoord, y + deltaY + tip.yCoord, z);
      tess.addVertex(x + deltaX + right.xCoord, y + deltaY + right.yCoord, z);
      tess.addVertex(x + deltaX + Bright.xCoord, y + deltaY + Bright.yCoord, z);
      tess.addVertex(x + deltaX + Bleft.xCoord, y + deltaY + Bleft.yCoord, z);
      tess.addVertex(x + deltaX + left.xCoord, y + deltaY + left.yCoord, z);
      tess.draw();
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glEnable(3553);
   }

   public static void drawSmoothTextureModalCircle(int xDraw, int yDraw, float zDraw, int xStart, int yStart, int xDelta, int yDelta, double progress) {
      float var7x = 0.00390625F;
      float var8 = 0.00390625F;
      progress = MathHelper.clamp_double(progress, 0.0, 1.0);
      float angle = (float)(-progress * 270.0);
      double theta = Math.toRadians(angle - 135.0F);
      int addons = 0;
      double xTarget = 0.0;
      double yTarget = 0.0;
      if (angle >= -180.0F && angle < -90.0F) {
         addons = 1;
      } else if (angle >= -270.0F && angle < -180.0F) {
         addons = 2;
      }

      if (angle >= -90.0F) {
         xTarget = -1.0;
         yTarget = -Math.tan(theta);
      } else if (angle > -135.0F && angle < -90.0F) {
         xTarget = Math.tan((Math.PI / 2) - theta);
         yTarget = 1.0;
      } else if (angle > -180.0F && angle < -135.0F) {
         xTarget = Math.tan((Math.PI / 2) - theta);
         yTarget = 1.0;
      } else if (angle <= -180.0F) {
         xTarget = 1.0;
         yTarget = Math.tan(theta);
      } else if (angle == -135.0F) {
         xTarget = 0.0;
         yTarget = 1.0;
      }

      double xMid = xDelta / 2.0;
      double yMid = yDelta / 2.0;
      xTarget *= xMid;
      yTarget *= yMid;
      Tessellator tess = Tessellator.instance;
      tess.startDrawing(4);
      tess.addVertexWithUV(xDraw, yDraw + yDelta, zDraw, xStart * var7x, (yStart + yDelta) * var8);
      tess.addVertexWithUV(xDraw + xMid, yDraw + yMid, zDraw, (float)(xStart + xMid) * var7x, (float)(yStart + yMid) * var8);
      if (addons == 2 || addons == 1) {
         tess.addVertexWithUV(xDraw, yDraw, zDraw, xStart * var7x, yStart * var8);
         tess.draw();
         tess.startDrawing(4);
         tess.addVertexWithUV(xDraw, yDraw, zDraw, xStart * var7x, yStart * var8);
         tess.addVertexWithUV(xDraw + xMid, yDraw + yMid, zDraw, (float)(xStart + xMid) * var7x, (float)(yStart + yMid) * var8);
      }

      if (addons == 2) {
         tess.addVertexWithUV(xDraw + xDelta, yDraw, zDraw, (xStart + xDelta) * var7x, yStart * var8);
         tess.draw();
         tess.startDrawing(4);
         tess.addVertexWithUV(xDraw + xDelta, yDraw, zDraw, (xStart + xDelta) * var7x, yStart * var8);
         tess.addVertexWithUV(xDraw + xMid, yDraw + yMid, zDraw, (float)(xStart + xMid) * var7x, (float)(yStart + yMid) * var8);
      }

      tess.addVertexWithUV(
         xDraw + xTarget + xMid, yDraw - yTarget + yMid, zDraw, (float)(xStart + xTarget + xMid) * var7x, (float)(yStart - yTarget + yMid) * var8
      );
      tess.draw();
   }

   public static void drawHoveringText(List lines, int x, int y, FontRenderer font, RenderItem itemRender, int guiWidth, int guiHeight) {
      drawHoveringText(lines, x, y, font, itemRender, guiWidth, guiHeight, 2, 10, -267386864, -267386864, 1347420415, 1344798847);
   }

   public static void drawHoveringTextRecipe(List lines, int x, int y, FontRenderer font, RenderItem itemRender, int guiWidth, int guiHeight) {
      drawHoveringText(lines, x, y, font, itemRender, guiWidth, guiHeight, 6, 10, -267386864, -267386864, -32768, -256);
   }

   public static void drawHoveringTextFluid(List lines, int x, int y, FontRenderer font, RenderItem itemRender, int guiWidth, int guiHeight, FluidType type) {
      int color0 = type.getColor();
      int r = ColorUtil.ir(color0);
      int g = ColorUtil.ig(color0);
      int b = ColorUtil.ib(color0);
      int add = (r + g + b) / 3 > 128 ? -64 : 64;
      int color1 = ColorUtil.color(MathHelper.clamp_int(r + add, 0, 255), MathHelper.clamp_int(g + add, 0, 255), MathHelper.clamp_int(b + add, 0, 255));
      color0 |= -16777216;
      color1 |= -16777216;
      drawHoveringText(lines, x, y, font, itemRender, guiWidth, guiHeight, 6, 10, -267386864, -267386864, color0, color1);
   }

   public static void drawHoveringText(
      List lines,
      int x,
      int y,
      FontRenderer font,
      RenderItem itemRender,
      int guiWidth,
      int guiHeight,
      int headerOffset,
      int lineDist,
      int colBG0,
      int colBG1,
      int colLine0,
      int colLine1
   ) {
      if (!lines.isEmpty()) {
         GL11.glDisable(32826);
         RenderHelper.disableStandardItemLighting();
         GL11.glDisable(2896);
         GL11.glDisable(2929);
         int width = 0;

         for (String line : (List<String>) lines) {
            int lineLength = font.getStringWidth(line);
            if (lineLength > width) {
               width = lineLength;
            }
         }

         int boundX = x + 12;
         int boundY = y - 12;
         int height = 6 + headerOffset;
         if (lines.size() > 1) {
            height += 2 + (lines.size() - 1) * lineDist;
         }

         if (boundX + width + 4 > guiWidth) {
            boundX -= 28 + width;
         }

         if (boundY + height + 6 > guiHeight) {
            boundY = guiHeight - height - 6;
         }

         if (boundX < 4) {
            boundX = 4;
         }

         if (boundY < 4) {
            boundY = 4;
         }

         itemRender.zLevel = 300.0F;
         drawGradientRect(boundX - 3, boundY - 4, boundX + width + 3, boundY - 3, colBG0, colBG0);
         drawGradientRect(boundX - 3, boundY + height + 3, boundX + width + 3, boundY + height + 4, colBG1, colBG1);
         drawGradientRect(boundX - 3, boundY - 3, boundX + width + 3, boundY + height + 3, colBG0, colBG1);
         drawGradientRect(boundX - 4, boundY - 3, boundX - 3, boundY + height + 3, colBG0, colBG1);
         drawGradientRect(boundX + width + 3, boundY - 3, boundX + width + 4, boundY + height + 3, colBG0, colBG1);
         drawGradientRect(boundX - 3, boundY - 3 + 1, boundX - 3 + 1, boundY + height + 3 - 1, colLine0, colLine1);
         drawGradientRect(boundX + width + 2, boundY - 3 + 1, boundX + width + 3, boundY + height + 3 - 1, colLine0, colLine1);
         drawGradientRect(boundX - 3, boundY - 3, boundX + width + 3, boundY - 3 + 1, colLine0, colLine0);
         drawGradientRect(boundX - 3, boundY + height + 2, boundX + width + 3, boundY + height + 3, colLine1, colLine1);

         for (int i = 0; i < lines.size(); i++) {
            String linex = (String)lines.get(i);
            font.drawStringWithShadow(linex, boundX, boundY, -1);
            if (i == 0) {
               boundY += headerOffset;
            }

            boundY += lineDist;
         }

         itemRender.zLevel = 0.0F;
         GL11.glEnable(2896);
         GL11.glEnable(2929);
         RenderHelper.enableStandardItemLighting();
         GL11.glEnable(32826);
      }
   }

   protected static void drawGradientRect(int x0, int y0, int x1, int y1, int col0, int col1) {
      float a0 = (col0 >> 24 & 0xFF) / 255.0F;
      float r0 = (col0 >> 16 & 0xFF) / 255.0F;
      float g0 = (col0 >> 8 & 0xFF) / 255.0F;
      float b0 = (col0 & 0xFF) / 255.0F;
      float a1 = (col1 >> 24 & 0xFF) / 255.0F;
      float r1 = (col1 >> 16 & 0xFF) / 255.0F;
      float g1 = (col1 >> 8 & 0xFF) / 255.0F;
      float b1 = (col1 & 0xFF) / 255.0F;
      GL11.glDisable(3553);
      GL11.glEnable(3042);
      GL11.glDisable(3008);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glShadeModel(7425);
      Tessellator tessellator = Tessellator.instance;
      tessellator.startDrawingQuads();
      tessellator.setColorRGBA_F(r0, g0, b0, a0);
      tessellator.addVertex(x1, y0, 300.0);
      tessellator.addVertex(x0, y0, 300.0);
      tessellator.setColorRGBA_F(r1, g1, b1, a1);
      tessellator.addVertex(x0, y1, 300.0);
      tessellator.addVertex(x1, y1, 300.0);
      tessellator.draw();
      GL11.glShadeModel(7424);
      GL11.glDisable(3042);
      GL11.glEnable(3008);
      GL11.glEnable(3553);
   }

   @Deprecated
   public static enum Gauge {
      ROUND_SMALL("small_round", 18, 18, 13);

      ResourceLocation texture;
      int width;
      int height;
      int count;

      private Gauge(String texture, int width, int height, int count) {
         this.texture = new ResourceLocation("hbm:textures/gui/gauges/" + texture + ".png");
         this.width = width;
         this.height = height;
         this.count = count;
      }
   }
}
