package com.hbm.render.util;

import com.hbm.interfaces.Spaghetti;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraftforge.common.util.ForgeDirection;
import org.lwjgl.opengl.GL11;

public class SmallBlockPronter {
   static float pixel = 0.0625F;

   @Deprecated
   @Spaghetti("this is horseshit")
   public static void renderSmolBlockAt(float x, float y, float z) {
      GL11.glPushMatrix();
      GL11.glTranslatef(x - 1.0F, y - 1.0F, z);
      Tessellator tesseract = Tessellator.instance;
      tesseract.startDrawingQuads();
      tesseract.addVertexWithUV(1.0F - 11.0F * pixel / 2.0F, 1.0F - 11.0F * pixel / 2.0F, 1.0F - 11.0F * pixel / 2.0F, 1.0, 0.0);
      tesseract.addVertexWithUV(11.0F * pixel / 2.0F, 1.0F - 11.0F * pixel / 2.0F, 1.0F - 11.0F * pixel / 2.0F, 0.0, 0.0);
      tesseract.addVertexWithUV(11.0F * pixel / 2.0F, 11.0F * pixel / 2.0F, 1.0F - 11.0F * pixel / 2.0F, 0.0, 1.0);
      tesseract.addVertexWithUV(1.0F - 11.0F * pixel / 2.0F, 11.0F * pixel / 2.0F, 1.0F - 11.0F * pixel / 2.0F, 1.0, 1.0);
      tesseract.draw();
      tesseract.startDrawingQuads();
      tesseract.addVertexWithUV(1.0F - 11.0F * pixel / 2.0F, 1.0F - 11.0F * pixel / 2.0F, 11.0F * pixel / 2.0F, 1.0, 0.0);
      tesseract.addVertexWithUV(1.0F - 11.0F * pixel / 2.0F, 1.0F - 11.0F * pixel / 2.0F, 1.0F - 11.0F * pixel / 2.0F, 0.0, 0.0);
      tesseract.addVertexWithUV(1.0F - 11.0F * pixel / 2.0F, 11.0F * pixel / 2.0F, 1.0F - 11.0F * pixel / 2.0F, 0.0, 1.0);
      tesseract.addVertexWithUV(1.0F - 11.0F * pixel / 2.0F, 11.0F * pixel / 2.0F, 11.0F * pixel / 2.0F, 1.0, 1.0);
      tesseract.draw();
      tesseract.startDrawingQuads();
      tesseract.addVertexWithUV(11.0F * pixel / 2.0F, 1.0F - 11.0F * pixel / 2.0F, 11.0F * pixel / 2.0F, 1.0, 0.0);
      tesseract.addVertexWithUV(1.0F - 11.0F * pixel / 2.0F, 1.0F - 11.0F * pixel / 2.0F, 11.0F * pixel / 2.0F, 0.0, 0.0);
      tesseract.addVertexWithUV(1.0F - 11.0F * pixel / 2.0F, 11.0F * pixel / 2.0F, 11.0F * pixel / 2.0F, 0.0, 1.0);
      tesseract.addVertexWithUV(11.0F * pixel / 2.0F, 11.0F * pixel / 2.0F, 11.0F * pixel / 2.0F, 1.0, 1.0);
      tesseract.draw();
      tesseract.startDrawingQuads();
      tesseract.addVertexWithUV(11.0F * pixel / 2.0F, 1.0F - 11.0F * pixel / 2.0F, 1.0F - 11.0F * pixel / 2.0F, 1.0, 0.0);
      tesseract.addVertexWithUV(11.0F * pixel / 2.0F, 1.0F - 11.0F * pixel / 2.0F, 11.0F * pixel / 2.0F, 0.0, 0.0);
      tesseract.addVertexWithUV(11.0F * pixel / 2.0F, 11.0F * pixel / 2.0F, 11.0F * pixel / 2.0F, 0.0, 1.0);
      tesseract.addVertexWithUV(11.0F * pixel / 2.0F, 11.0F * pixel / 2.0F, 1.0F - 11.0F * pixel / 2.0F, 1.0, 1.0);
      tesseract.draw();
      tesseract.startDrawingQuads();
      tesseract.addVertexWithUV(1.0F - 11.0F * pixel / 2.0F, 1.0F - 11.0F * pixel / 2.0F, 11.0F * pixel / 2.0F, 1.0, 0.0);
      tesseract.addVertexWithUV(11.0F * pixel / 2.0F, 1.0F - 11.0F * pixel / 2.0F, 11.0F * pixel / 2.0F, 0.0, 0.0);
      tesseract.addVertexWithUV(11.0F * pixel / 2.0F, 1.0F - 11.0F * pixel / 2.0F, 1.0F - 11.0F * pixel / 2.0F, 0.0, 1.0);
      tesseract.addVertexWithUV(1.0F - 11.0F * pixel / 2.0F, 1.0F - 11.0F * pixel / 2.0F, 1.0F - 11.0F * pixel / 2.0F, 1.0, 1.0);
      tesseract.draw();
      tesseract.startDrawingQuads();
      tesseract.addVertexWithUV(11.0F * pixel / 2.0F, 11.0F * pixel / 2.0F, 11.0F * pixel / 2.0F, 1.0, 0.0);
      tesseract.addVertexWithUV(1.0F - 11.0F * pixel / 2.0F, 11.0F * pixel / 2.0F, 11.0F * pixel / 2.0F, 0.0, 0.0);
      tesseract.addVertexWithUV(1.0F - 11.0F * pixel / 2.0F, 11.0F * pixel / 2.0F, 1.0F - 11.0F * pixel / 2.0F, 0.0, 1.0);
      tesseract.addVertexWithUV(11.0F * pixel / 2.0F, 11.0F * pixel / 2.0F, 1.0F - 11.0F * pixel / 2.0F, 1.0, 1.0);
      tesseract.draw();
      GL11.glPopMatrix();
   }

   public static void startDrawing() {
      GL11.glEnable(3042);
      GL11.glEnable(2884);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 0.75F);
      GL11.glDisable(3008);
      GL11.glDepthMask(false);
      Tessellator.instance.startDrawingQuads();
   }

   public static void draw() {
      Tessellator.instance.draw();
      GL11.glDisable(3042);
      GL11.glEnable(3008);
      GL11.glDepthMask(true);
      GL11.glEnable(2896);
   }

   public static void drawSmolBlockAt(Block b, int meta, float x, float y, float z) {
      Tessellator tesseract = Tessellator.instance;
      IIcon iconTop = b.getIcon(ForgeDirection.UP.ordinal(), meta);
      IIcon iconBottom = b.getIcon(ForgeDirection.DOWN.ordinal(), meta);
      IIcon iconNorth = b.getIcon(ForgeDirection.NORTH.ordinal(), meta);
      IIcon iconSouth = b.getIcon(ForgeDirection.SOUTH.ordinal(), meta);
      IIcon iconEast = b.getIcon(ForgeDirection.EAST.ordinal(), meta);
      IIcon iconWest = b.getIcon(ForgeDirection.WEST.ordinal(), meta);
      tesseract.setNormal(0.0F, 1.0F, 0.0F);
      tesseract.addVertexWithUV(
         x + 1.0F - 11.0F * pixel / 2.0F, y + 1.0F - 11.0F * pixel / 2.0F, z + 1.0F - 11.0F * pixel / 2.0F, iconSouth.getMaxU(), iconSouth.getMinV()
      );
      tesseract.addVertexWithUV(
         x + 11.0F * pixel / 2.0F, y + 1.0F - 11.0F * pixel / 2.0F, z + 1.0F - 11.0F * pixel / 2.0F, iconSouth.getMinU(), iconSouth.getMinV()
      );
      tesseract.addVertexWithUV(x + 11.0F * pixel / 2.0F, y + 11.0F * pixel / 2.0F, z + 1.0F - 11.0F * pixel / 2.0F, iconSouth.getMinU(), iconSouth.getMaxV());
      tesseract.addVertexWithUV(
         x + 1.0F - 11.0F * pixel / 2.0F, y + 11.0F * pixel / 2.0F, z + 1.0F - 11.0F * pixel / 2.0F, iconSouth.getMaxU(), iconSouth.getMaxV()
      );
      tesseract.addVertexWithUV(
         x + 1.0F - 11.0F * pixel / 2.0F, y + 1.0F - 11.0F * pixel / 2.0F, z + 11.0F * pixel / 2.0F, iconEast.getMaxU(), iconEast.getMinV()
      );
      tesseract.addVertexWithUV(
         x + 1.0F - 11.0F * pixel / 2.0F, y + 1.0F - 11.0F * pixel / 2.0F, z + 1.0F - 11.0F * pixel / 2.0F, iconEast.getMinU(), iconEast.getMinV()
      );
      tesseract.addVertexWithUV(
         x + 1.0F - 11.0F * pixel / 2.0F, y + 11.0F * pixel / 2.0F, z + 1.0F - 11.0F * pixel / 2.0F, iconEast.getMinU(), iconEast.getMaxV()
      );
      tesseract.addVertexWithUV(x + 1.0F - 11.0F * pixel / 2.0F, y + 11.0F * pixel / 2.0F, z + 11.0F * pixel / 2.0F, iconEast.getMaxU(), iconEast.getMaxV());
      tesseract.addVertexWithUV(x + 11.0F * pixel / 2.0F, y + 1.0F - 11.0F * pixel / 2.0F, z + 11.0F * pixel / 2.0F, iconNorth.getMaxU(), iconNorth.getMinV());
      tesseract.addVertexWithUV(
         x + 1.0F - 11.0F * pixel / 2.0F, y + 1.0F - 11.0F * pixel / 2.0F, z + 11.0F * pixel / 2.0F, iconNorth.getMinU(), iconNorth.getMinV()
      );
      tesseract.addVertexWithUV(x + 1.0F - 11.0F * pixel / 2.0F, y + 11.0F * pixel / 2.0F, z + 11.0F * pixel / 2.0F, iconNorth.getMinU(), iconNorth.getMaxV());
      tesseract.addVertexWithUV(x + 11.0F * pixel / 2.0F, y + 11.0F * pixel / 2.0F, z + 11.0F * pixel / 2.0F, iconNorth.getMaxU(), iconNorth.getMaxV());
      tesseract.addVertexWithUV(
         x + 11.0F * pixel / 2.0F, y + 1.0F - 11.0F * pixel / 2.0F, z + 1.0F - 11.0F * pixel / 2.0F, iconWest.getMaxU(), iconWest.getMinV()
      );
      tesseract.addVertexWithUV(x + 11.0F * pixel / 2.0F, y + 1.0F - 11.0F * pixel / 2.0F, z + 11.0F * pixel / 2.0F, iconWest.getMinU(), iconWest.getMinV());
      tesseract.addVertexWithUV(x + 11.0F * pixel / 2.0F, y + 11.0F * pixel / 2.0F, z + 11.0F * pixel / 2.0F, iconWest.getMinU(), iconWest.getMaxV());
      tesseract.addVertexWithUV(x + 11.0F * pixel / 2.0F, y + 11.0F * pixel / 2.0F, z + 1.0F - 11.0F * pixel / 2.0F, iconWest.getMaxU(), iconWest.getMaxV());
      tesseract.addVertexWithUV(
         x + 1.0F - 11.0F * pixel / 2.0F, y + 1.0F - 11.0F * pixel / 2.0F, z + 11.0F * pixel / 2.0F, iconTop.getMaxU(), iconTop.getMinV()
      );
      tesseract.addVertexWithUV(x + 11.0F * pixel / 2.0F, y + 1.0F - 11.0F * pixel / 2.0F, z + 11.0F * pixel / 2.0F, iconTop.getMinU(), iconTop.getMinV());
      tesseract.addVertexWithUV(
         x + 11.0F * pixel / 2.0F, y + 1.0F - 11.0F * pixel / 2.0F, z + 1.0F - 11.0F * pixel / 2.0F, iconTop.getMinU(), iconTop.getMaxV()
      );
      tesseract.addVertexWithUV(
         x + 1.0F - 11.0F * pixel / 2.0F, y + 1.0F - 11.0F * pixel / 2.0F, z + 1.0F - 11.0F * pixel / 2.0F, iconTop.getMaxU(), iconTop.getMaxV()
      );
      tesseract.addVertexWithUV(x + 11.0F * pixel / 2.0F, y + 11.0F * pixel / 2.0F, z + 11.0F * pixel / 2.0F, iconBottom.getMaxU(), iconBottom.getMinV());
      tesseract.addVertexWithUV(x + 1.0F - 11.0F * pixel / 2.0F, y + 11.0F * pixel / 2.0F, z + 11.0F * pixel / 2.0F, iconBottom.getMinU(), iconBottom.getMinV());
      tesseract.addVertexWithUV(
         x + 1.0F - 11.0F * pixel / 2.0F, y + 11.0F * pixel / 2.0F, z + 1.0F - 11.0F * pixel / 2.0F, iconBottom.getMinU(), iconBottom.getMaxV()
      );
      tesseract.addVertexWithUV(x + 11.0F * pixel / 2.0F, y + 11.0F * pixel / 2.0F, z + 1.0F - 11.0F * pixel / 2.0F, iconBottom.getMaxU(), iconBottom.getMaxV());
   }
}
