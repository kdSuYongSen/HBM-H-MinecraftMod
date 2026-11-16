package com.hbm.render.util;

import java.util.Random;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class RenderSparks {
   public static void renderSpark(int seed, double x, double y, double z, float length, int min, int max, int color1, int color2) {
      GL11.glPushMatrix();
      GL11.glDisable(3553);
      GL11.glDisable(2896);
      GL11.glLineWidth(3.0F);
      Tessellator tessellator = Tessellator.instance;
      Random rand = new Random(seed);
      Vec3 vec = Vec3.createVectorHelper(rand.nextDouble() - 0.5, rand.nextDouble() - 0.5, rand.nextDouble() - 0.5);
      vec = vec.normalize();

      for (int i = 0; i < min + rand.nextInt(max); i++) {
         double prevX = x;
         double prevY = y;
         double prevZ = z;
         Vec3 dir = vec.normalize();
         dir.xCoord = dir.xCoord * (length * rand.nextFloat());
         dir.yCoord = dir.yCoord * (length * rand.nextFloat());
         dir.zCoord = dir.zCoord * (length * rand.nextFloat());
         x += dir.xCoord;
         y += dir.yCoord;
         z += dir.zCoord;
         GL11.glLineWidth(5.0F);
         tessellator.startDrawing(3);
         tessellator.setColorOpaque_I(color1);
         tessellator.addVertex(prevX, prevY, prevZ);
         tessellator.addVertex(x, y, z);
         tessellator.draw();
         GL11.glLineWidth(2.0F);
         tessellator.startDrawing(3);
         tessellator.setColorOpaque_I(color2);
         tessellator.addVertex(prevX, prevY, prevZ);
         tessellator.addVertex(x, y, z);
         tessellator.draw();
      }

      GL11.glEnable(2896);
      GL11.glEnable(3553);
      GL11.glPopMatrix();
   }
}
