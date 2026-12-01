// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/util/RenderUtil.java（1:1，仅重写包名）
package com.hbm.hashup.space.util;

import net.minecraft.client.renderer.Tessellator;

public class SpaceRenderUtil {
   public static void renderBlock(Tessellator tessellator) {
      renderBlock(tessellator, 0.0, 1.0);
   }

   public static void renderBlock(Tessellator tessellator, double uvMin, double uvMax) {
      tessellator.startDrawingQuads();
      tessellator.addVertexWithUV(-0.5, 0.5, -0.5, uvMax, uvMax);
      tessellator.addVertexWithUV(0.5, 0.5, -0.5, uvMin, uvMax);
      tessellator.addVertexWithUV(0.5, -0.5, -0.5, uvMin, uvMin);
      tessellator.addVertexWithUV(-0.5, -0.5, -0.5, uvMax, uvMin);
      tessellator.addVertexWithUV(-0.5, 0.5, 0.5, uvMax, uvMax);
      tessellator.addVertexWithUV(-0.5, 0.5, -0.5, uvMin, uvMax);
      tessellator.addVertexWithUV(-0.5, -0.5, -0.5, uvMin, uvMin);
      tessellator.addVertexWithUV(-0.5, -0.5, 0.5, uvMax, uvMin);
      tessellator.addVertexWithUV(0.5, 0.5, 0.5, uvMax, uvMax);
      tessellator.addVertexWithUV(-0.5, 0.5, 0.5, uvMin, uvMax);
      tessellator.addVertexWithUV(-0.5, -0.5, 0.5, uvMin, uvMin);
      tessellator.addVertexWithUV(0.5, -0.5, 0.5, uvMax, uvMin);
      tessellator.addVertexWithUV(0.5, 0.5, -0.5, uvMax, uvMax);
      tessellator.addVertexWithUV(0.5, 0.5, 0.5, uvMin, uvMax);
      tessellator.addVertexWithUV(0.5, -0.5, 0.5, uvMin, uvMin);
      tessellator.addVertexWithUV(0.5, -0.5, -0.5, uvMax, uvMin);
      tessellator.addVertexWithUV(-0.5, -0.5, -0.5, uvMax, uvMax);
      tessellator.addVertexWithUV(0.5, -0.5, -0.5, uvMin, uvMax);
      tessellator.addVertexWithUV(0.5, -0.5, 0.5, uvMin, uvMin);
      tessellator.addVertexWithUV(-0.5, -0.5, 0.5, uvMax, uvMin);
      tessellator.addVertexWithUV(0.5, 0.5, -0.5, uvMax, uvMax);
      tessellator.addVertexWithUV(-0.5, 0.5, -0.5, uvMin, uvMax);
      tessellator.addVertexWithUV(-0.5, 0.5, 0.5, uvMin, uvMin);
      tessellator.addVertexWithUV(0.5, 0.5, 0.5, uvMax, uvMin);
      tessellator.draw();
   }
}
