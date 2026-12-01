// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/block/RenderCoral.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.block;

import com.hbm.hashup.space.blocks.BlockCoral;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

public class RenderCoral implements ISimpleBlockRenderingHandler {
   private static final ForgeDirection[] directions = new ForgeDirection[]{
      ForgeDirection.NORTH, ForgeDirection.SOUTH, ForgeDirection.WEST, ForgeDirection.EAST, ForgeDirection.UP, ForgeDirection.DOWN
   };

   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      Tessellator tess = Tessellator.instance;
      int colorMult = block.colorMultiplier(world, x, y, z);
      float r = (colorMult >> 16 & 0xFF) / 255.0F;
      float g = (colorMult >> 8 & 0xFF) / 255.0F;
      float b = (colorMult & 0xFF) / 255.0F;
      tess.setColorOpaque_F(r, g, b);
      int brightness = block.getMixedBrightnessForBlock(world, x, y, z);
      tess.setBrightness(brightness);
      IIcon icon = block.getIcon(world, x, y, z, 0);
      this.renderCrossedSquares(icon, x, y, z, 1.0, this.getAttachment(world, x, y, z));
      return true;
   }

   private ForgeDirection getAttachment(IBlockAccess world, int x, int y, int z) {
      for (ForgeDirection dir : directions) {
         int ox = x + dir.offsetX;
         int oy = y + dir.offsetY;
         int oz = z + dir.offsetZ;
         if (world.getBlock(ox, oy, oz).isBlockSolid(world, ox, oy, oz, dir.ordinal())) {
            return dir;
         }
      }

      return ForgeDirection.DOWN;
   }

   private void renderCrossedSquares(IIcon icon, double x, double y, double z, double height, ForgeDirection dir) {
      Tessellator tess = Tessellator.instance;
      double minU = icon.getMinU();
      double minV = icon.getMinV();
      double maxU = icon.getMaxU();
      double maxV = icon.getMaxV();
      double factor = 0.45 * height;
      double minY = 0.0;
      double minX = 0.5 - factor;
      double maxX = 0.5 + factor;
      double minZ = 0.5 - factor;
      double maxZ = 0.5 + factor;
      double x0 = minX;
      double x1 = minX;
      double x2 = maxX;
      double x3 = maxX;
      double y0 = minY;
      double y1 = height;
      double y2 = height;
      double y3 = minY;
      double z0 = minZ;
      double z1 = minZ;
      double z2 = maxZ;
      double z3 = maxZ;
      double x4 = maxX;
      double x5 = maxX;
      double x6 = minX;
      double x7 = minX;
      double y4 = minY;
      double y5 = height;
      double y6 = height;
      double y7 = minY;
      double z4 = minZ;
      double z5 = minZ;
      double z6 = maxZ;
      double z7 = maxZ;
      switch (dir) {
         case UP:
            y0 = 1.0 - minY;
            y1 = 1.0 - height;
            y2 = 1.0 - height;
            y3 = 1.0 - minY;
            y4 = 1.0 - minY;
            y5 = 1.0 - height;
            y6 = 1.0 - height;
            y7 = 1.0 - minY;
            break;
         case NORTH:
            y0 = minZ;
            y1 = minZ;
            y2 = maxZ;
            y3 = maxZ;
            z0 = minY;
            z1 = height;
            z2 = height;
            z3 = minY;
            y4 = minZ;
            y5 = minZ;
            y6 = maxZ;
            y7 = maxZ;
            z4 = minY;
            z5 = height;
            z6 = height;
            z7 = minY;
            break;
         case SOUTH:
            y0 = minZ;
            y1 = minZ;
            y2 = maxZ;
            y3 = maxZ;
            z0 = 1.0 - minY;
            z1 = 1.0 - height;
            z2 = 1.0 - height;
            z3 = 1.0 - minY;
            y4 = minZ;
            y5 = minZ;
            y6 = maxZ;
            y7 = maxZ;
            z4 = 1.0 - minY;
            z5 = 1.0 - height;
            z6 = 1.0 - height;
            z7 = 1.0 - minY;
            break;
         case WEST:
            y0 = minX;
            y1 = minX;
            y2 = maxX;
            y3 = maxX;
            x0 = minY;
            x1 = height;
            x2 = height;
            x3 = minY;
            y4 = maxX;
            y5 = maxX;
            y6 = minX;
            y7 = minX;
            x4 = minY;
            x5 = height;
            x6 = height;
            x7 = minY;
            break;
         case EAST:
            y0 = minX;
            y1 = minX;
            y2 = maxX;
            y3 = maxX;
            x0 = 1.0 - minY;
            x1 = 1.0 - height;
            x2 = 1.0 - height;
            x3 = 1.0 - minY;
            y4 = maxX;
            y5 = maxX;
            y6 = minX;
            y7 = minX;
            x4 = 1.0 - minY;
            x5 = 1.0 - height;
            x6 = 1.0 - height;
            x7 = 1.0 - minY;
      }

      tess.addVertexWithUV(x + x0, y + y0, z + z0, maxU, maxV);
      tess.addVertexWithUV(x + x1, y + y1, z + z1, maxU, minV);
      tess.addVertexWithUV(x + x2, y + y2, z + z2, minU, minV);
      tess.addVertexWithUV(x + x3, y + y3, z + z3, minU, maxV);
      tess.addVertexWithUV(x + x3, y + y3, z + z3, maxU, maxV);
      tess.addVertexWithUV(x + x2, y + y2, z + z2, maxU, minV);
      tess.addVertexWithUV(x + x1, y + y1, z + z1, minU, minV);
      tess.addVertexWithUV(x + x0, y + y0, z + z0, minU, maxV);
      tess.addVertexWithUV(x + x4, y + y4, z + z4, maxU, maxV);
      tess.addVertexWithUV(x + x5, y + y5, z + z5, maxU, minV);
      tess.addVertexWithUV(x + x6, y + y6, z + z6, minU, minV);
      tess.addVertexWithUV(x + x7, y + y7, z + z7, minU, maxV);
      tess.addVertexWithUV(x + x7, y + y7, z + z7, maxU, maxV);
      tess.addVertexWithUV(x + x6, y + y6, z + z6, maxU, minV);
      tess.addVertexWithUV(x + x5, y + y5, z + z5, minU, minV);
      tess.addVertexWithUV(x + x4, y + y4, z + z4, minU, maxV);
   }

   public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
   }

   public boolean shouldRender3DInInventory(int modelId) {
      return false;
   }

   public int getRenderId() {
      return BlockCoral.renderID;
   }
}
