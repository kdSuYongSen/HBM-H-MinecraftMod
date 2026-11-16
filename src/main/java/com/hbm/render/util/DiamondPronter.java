package com.hbm.render.util;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class DiamondPronter {
   private static final ResourceLocation texture = new ResourceLocation("hbm:textures/models/misc/danger_diamond.png");

   public static void pront(int poison, int flammability, int reactivity, EnumSymbol symbol) {
      GL11.glPushMatrix();
      Minecraft.getMinecraft().renderEngine.bindTexture(texture);
      float p = 0.00390625F;
      float s = 0.007194245F;
      Tessellator tess = Tessellator.instance;
      GL11.glEnable(3042);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      tess.startDrawingQuads();
      tess.addVertexWithUV(0.0, 0.5, -0.5, p * 144.0F, p * 45.0F);
      tess.addVertexWithUV(0.0, 0.5, 0.5, p * 5.0F, p * 45.0F);
      tess.addVertexWithUV(0.0, -0.5, 0.5, p * 5.0F, p * 184.0F);
      tess.addVertexWithUV(0.0, -0.5, -0.5, p * 144.0F, p * 184.0F);
      tess.draw();
      float width = 10.0F * s;
      float height = 14.0F * s;
      if (poison >= 0 && poison < 6) {
         float oY = 0.0F;
         float oZ = 33.0F * s;
         int x = 5 + (poison - 1) * 24;
         int y = 5;
         if (poison == 0) {
            x = 125;
         }

         tess.startDrawingQuads();
         tess.addVertexWithUV(0.01, height + oY, -width + oZ, (x + 20) * p, y * p);
         tess.addVertexWithUV(0.01, height + oY, width + oZ, x * p, y * p);
         tess.addVertexWithUV(0.01, -height + oY, width + oZ, x * p, (y + 28) * p);
         tess.addVertexWithUV(0.01, -height + oY, -width + oZ, (x + 20) * p, (y + 28) * p);
         tess.draw();
      }

      if (flammability >= 0 && flammability < 6) {
         float oY = 33.0F * s;
         float oZ = 0.0F;
         int x = 5 + (flammability - 1) * 24;
         int y = 5;
         if (flammability == 0) {
            x = 125;
         }

         tess.startDrawingQuads();
         tess.addVertexWithUV(0.01, height + oY, -width + oZ, (x + 20) * p, y * p);
         tess.addVertexWithUV(0.01, height + oY, width + oZ, x * p, y * p);
         tess.addVertexWithUV(0.01, -height + oY, width + oZ, x * p, (y + 28) * p);
         tess.addVertexWithUV(0.01, -height + oY, -width + oZ, (x + 20) * p, (y + 28) * p);
         tess.draw();
      }

      if (reactivity >= 0 && reactivity < 6) {
         float oY = 0.0F;
         float oZ = -33.0F * s;
         int x = 5 + (reactivity - 1) * 24;
         int y = 5;
         if (reactivity == 0) {
            x = 125;
         }

         tess.startDrawingQuads();
         tess.addVertexWithUV(0.01, height + oY, -width + oZ, (x + 20) * p, y * p);
         tess.addVertexWithUV(0.01, height + oY, width + oZ, x * p, y * p);
         tess.addVertexWithUV(0.01, -height + oY, width + oZ, x * p, (y + 28) * p);
         tess.addVertexWithUV(0.01, -height + oY, -width + oZ, (x + 20) * p, (y + 28) * p);
         tess.draw();
      }

      float symSize = 29.5F * s;
      if (symbol != EnumSymbol.NONE) {
         float oY = -33.0F * s;
         float oZ = 0.0F;
         int x = symbol.x;
         int y = symbol.y;
         tess.startDrawingQuads();
         tess.addVertexWithUV(0.01, symSize + oY, -symSize + oZ, (x + 59) * p, y * p);
         tess.addVertexWithUV(0.01, symSize + oY, symSize + oZ, x * p, y * p);
         tess.addVertexWithUV(0.01, -symSize + oY, symSize + oZ, x * p, (y + 59) * p);
         tess.addVertexWithUV(0.01, -symSize + oY, -symSize + oZ, (x + 59) * p, (y + 59) * p);
         tess.draw();
      }

      GL11.glDisable(3042);
      GL11.glPopMatrix();
   }
}
