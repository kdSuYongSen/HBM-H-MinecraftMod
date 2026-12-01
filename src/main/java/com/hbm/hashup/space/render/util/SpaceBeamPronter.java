// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/util/BeamPronter.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.util;

import java.util.Random;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class SpaceBeamPronter {
   public static Random rand = new Random();
   private static boolean depthMask = false;

   public static void prontBeamwithDepth(
      Vec3 skeleton,
      SpaceBeamPronter.EnumWaveType wave,
      SpaceBeamPronter.EnumBeamType beam,
      int outerColor,
      int innerColor,
      int start,
      int segments,
      float size,
      int layers,
      float thickness
   ) {
      prontBeamwithDepth(skeleton, wave, beam, outerColor, innerColor, start, segments, size, layers, thickness, 1.0F);
   }

   public static void prontBeamwithDepth(
      Vec3 skeleton,
      SpaceBeamPronter.EnumWaveType wave,
      SpaceBeamPronter.EnumBeamType beam,
      int outerColor,
      int innerColor,
      int start,
      int segments,
      float size,
      int layers,
      float thickness,
      float alpha
   ) {
      depthMask = true;
      prontBeam(skeleton, wave, beam, outerColor, innerColor, start, segments, size, layers, thickness, alpha);
      depthMask = false;
   }

   public static void prontBeam(
      Vec3 skeleton,
      SpaceBeamPronter.EnumWaveType wave,
      SpaceBeamPronter.EnumBeamType beam,
      int outerColor,
      int innerColor,
      int start,
      int segments,
      float size,
      int layers,
      float thickness
   ) {
      prontBeam(skeleton, wave, beam, outerColor, innerColor, start, segments, size, layers, thickness, 1.0F);
   }

   public static void prontBeam(
      Vec3 skeleton,
      SpaceBeamPronter.EnumWaveType wave,
      SpaceBeamPronter.EnumBeamType beam,
      int outerColor,
      int innerColor,
      int start,
      int segments,
      float size,
      int layers,
      float thickness,
      float alpha
   ) {
      GL11.glPushMatrix();
      GL11.glDepthMask(depthMask);
      float sYaw = (float)(Math.atan2(skeleton.xCoord, skeleton.zCoord) * 180.0 / Math.PI);
      float sqrt = MathHelper.sqrt_double(skeleton.xCoord * skeleton.xCoord + skeleton.zCoord * skeleton.zCoord);
      float sPitch = (float)(Math.atan2(skeleton.yCoord, sqrt) * 180.0 / Math.PI);
      GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(sYaw, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(sPitch - 90.0F, 1.0F, 0.0F, 0.0F);
      GL11.glPushMatrix();
      GL11.glDisable(3553);
      GL11.glDisable(2896);
      if (beam == SpaceBeamPronter.EnumBeamType.SOLID) {
         GL11.glDisable(2884);
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 1);
      }

      Tessellator tessellator = Tessellator.instance;
      Vec3 unit = Vec3.createVectorHelper(0.0, 1.0, 0.0);
      rand.setSeed(start);
      double length = skeleton.lengthVector();
      double segLength = length / segments;
      double lastX = 0.0;
      double lastY = 0.0;
      double lastZ = 0.0;

      for (int i = 0; i <= segments; i++) {
         Vec3 spinner = Vec3.createVectorHelper(size, 0.0, 0.0);
         if (wave == SpaceBeamPronter.EnumWaveType.SPIRAL) {
            spinner.rotateAroundY((float) Math.PI * start / 180.0F);
            spinner.rotateAroundY((float) (Math.PI / 4) * i);
         } else if (wave == SpaceBeamPronter.EnumWaveType.RANDOM) {
            spinner.rotateAroundY((float) (Math.PI * 2) * rand.nextFloat());
            spinner.rotateAroundY((float) (Math.PI * 2) * rand.nextFloat());
         }

         double pX = unit.xCoord * segLength * i + spinner.xCoord;
         double pY = unit.yCoord * segLength * i + spinner.yCoord;
         double pZ = unit.zCoord * segLength * i + spinner.zCoord;
         if (beam == SpaceBeamPronter.EnumBeamType.LINE && i > 0) {
            tessellator.startDrawing(3);
            tessellator.setColorOpaque_I(outerColor);
            tessellator.addVertex(pX, pY, pZ);
            tessellator.addVertex(lastX, lastY, lastZ);
            tessellator.draw();
         }

         if (beam == SpaceBeamPronter.EnumBeamType.SOLID && i > 0) {
            float radius = thickness / layers;

            for (int j = 1; j <= layers; j++) {
               float inter = (float)(j - 1) / (layers - 1);
               int r1 = (outerColor & 0xFF0000) >> 16;
               int g1 = (outerColor & 0xFF00) >> 8;
               int b1 = (outerColor & 0xFF) >> 0;
               int r2 = (innerColor & 0xFF0000) >> 16;
               int g2 = (innerColor & 0xFF00) >> 8;
               int b2 = (innerColor & 0xFF) >> 0;
               int r = (int)(r1 + (r2 - r1) * inter) << 16;
               int g = (int)(g1 + (g2 - g1) * inter) << 8;
               int b = (int)(b1 + (b2 - b1) * inter) << 0;
               int color = r | g | b;
               tessellator.startDrawingQuads();
               setColorWithAlpha(tessellator, color, alpha);
               tessellator.addVertex(lastX + radius * j, lastY, lastZ + radius * j);
               tessellator.addVertex(lastX + radius * j, lastY, lastZ - radius * j);
               tessellator.addVertex(pX + radius * j, pY, pZ - radius * j);
               tessellator.addVertex(pX + radius * j, pY, pZ + radius * j);
               tessellator.draw();
               tessellator.startDrawingQuads();
               setColorWithAlpha(tessellator, color, alpha);
               tessellator.addVertex(lastX - radius * j, lastY, lastZ + radius * j);
               tessellator.addVertex(lastX - radius * j, lastY, lastZ - radius * j);
               tessellator.addVertex(pX - radius * j, pY, pZ - radius * j);
               tessellator.addVertex(pX - radius * j, pY, pZ + radius * j);
               tessellator.draw();
               tessellator.startDrawingQuads();
               setColorWithAlpha(tessellator, color, alpha);
               tessellator.addVertex(lastX + radius * j, lastY, lastZ + radius * j);
               tessellator.addVertex(lastX - radius * j, lastY, lastZ + radius * j);
               tessellator.addVertex(pX - radius * j, pY, pZ + radius * j);
               tessellator.addVertex(pX + radius * j, pY, pZ + radius * j);
               tessellator.draw();
               tessellator.startDrawingQuads();
               setColorWithAlpha(tessellator, color, alpha);
               tessellator.addVertex(lastX + radius * j, lastY, lastZ - radius * j);
               tessellator.addVertex(lastX - radius * j, lastY, lastZ - radius * j);
               tessellator.addVertex(pX - radius * j, pY, pZ - radius * j);
               tessellator.addVertex(pX + radius * j, pY, pZ - radius * j);
               tessellator.draw();
            }
         }

         lastX = pX;
         lastY = pY;
         lastZ = pZ;
      }

      if (beam == SpaceBeamPronter.EnumBeamType.LINE) {
         tessellator.startDrawing(3);
         tessellator.setColorOpaque_I(innerColor);
         tessellator.addVertex(0.0, 0.0, 0.0);
         tessellator.addVertex(0.0, skeleton.lengthVector(), 0.0);
         tessellator.draw();
      }

      if (beam == SpaceBeamPronter.EnumBeamType.SOLID) {
         GL11.glDisable(3042);
         GL11.glEnable(3553);
      }

      GL11.glEnable(2896);
      GL11.glEnable(3553);
      GL11.glPopMatrix();
      GL11.glDepthMask(true);
      GL11.glPopMatrix();
   }

   private static void setColorWithAlpha(Tessellator tessellator, int color, float alpha) {
      float red = (color >> 16 & 0xFF) / 255.0F;
      float green = (color >> 8 & 0xFF) / 255.0F;
      float blue = (color & 0xFF) / 255.0F;
      GL11.glColor4f(red, green, blue, alpha);
   }

   public static enum EnumBeamType {
      SOLID,
      LINE;
   }

   public static enum EnumWaveType {
      RANDOM,
      SPIRAL;
   }
}
