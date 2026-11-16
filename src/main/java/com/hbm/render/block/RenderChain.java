package com.hbm.render.block;

import com.hbm.blocks.generic.BlockChain;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

public class RenderChain implements ISimpleBlockRenderingHandler {
   public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
   }

   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.instance;
      IIcon iicon = block.getIcon(world, x, y, z, 0);
      tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
      tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      double d0 = iicon.getMinU();
      double d1 = iicon.getMinV();
      double d2 = iicon.getMaxU();
      double d3 = iicon.getMaxV();
      int l = world.getBlockMetadata(x, y, z);
      double scale = 0.0;
      double wallOffset = 0.05;
      if (l == 0) {
         double minU = iicon.getMinU();
         double minV = iicon.getMinV();
         double maxU = iicon.getMaxU();
         double maxV = iicon.getMaxV();
         double minX = x;
         double maxX = x + 1;
         double minY = y;
         double ySize = 1.0;
         double minZ = z + 0;
         double maxZ = z + 1;
         tessellator.addVertexWithUV(minX, minY + ySize, minZ, minU, minV);
         tessellator.addVertexWithUV(minX, minY + 0.0, minZ, minU, maxV);
         tessellator.addVertexWithUV(maxX, minY + 0.0, maxZ, maxU, maxV);
         tessellator.addVertexWithUV(maxX, minY + ySize, maxZ, maxU, minV);
         tessellator.addVertexWithUV(maxX, minY + ySize, maxZ, minU, minV);
         tessellator.addVertexWithUV(maxX, minY + 0.0, maxZ, minU, maxV);
         tessellator.addVertexWithUV(minX, minY + 0.0, minZ, maxU, maxV);
         tessellator.addVertexWithUV(minX, minY + ySize, minZ, maxU, minV);
         tessellator.addVertexWithUV(minX, minY + ySize, maxZ, minU, minV);
         tessellator.addVertexWithUV(minX, minY + 0.0, maxZ, minU, maxV);
         tessellator.addVertexWithUV(maxX, minY + 0.0, minZ, maxU, maxV);
         tessellator.addVertexWithUV(maxX, minY + ySize, minZ, maxU, minV);
         tessellator.addVertexWithUV(maxX, minY + ySize, minZ, minU, minV);
         tessellator.addVertexWithUV(maxX, minY + 0.0, minZ, minU, maxV);
         tessellator.addVertexWithUV(minX, minY + 0.0, maxZ, maxU, maxV);
         tessellator.addVertexWithUV(minX, minY + ySize, maxZ, maxU, minV);
      }

      if (l == 5) {
         tessellator.addVertexWithUV(x + wallOffset, y + 1 + scale, z + 1 + scale, d0, d1);
         tessellator.addVertexWithUV(x + wallOffset, y + 0 - scale, z + 1 + scale, d0, d3);
         tessellator.addVertexWithUV(x + wallOffset, y + 0 - scale, z + 0 - scale, d2, d3);
         tessellator.addVertexWithUV(x + wallOffset, y + 1 + scale, z + 0 - scale, d2, d1);
         tessellator.addVertexWithUV(x + wallOffset, y + 0 - scale, z + 1 + scale, d0, d3);
         tessellator.addVertexWithUV(x + wallOffset, y + 1 + scale, z + 1 + scale, d0, d1);
         tessellator.addVertexWithUV(x + wallOffset, y + 1 + scale, z + 0 - scale, d2, d1);
         tessellator.addVertexWithUV(x + wallOffset, y + 0 - scale, z + 0 - scale, d2, d3);
      }

      if (l == 4) {
         tessellator.addVertexWithUV(x + 1 - wallOffset, y + 0 - scale, z + 1 + scale, d2, d3);
         tessellator.addVertexWithUV(x + 1 - wallOffset, y + 1 + scale, z + 1 + scale, d2, d1);
         tessellator.addVertexWithUV(x + 1 - wallOffset, y + 1 + scale, z + 0 - scale, d0, d1);
         tessellator.addVertexWithUV(x + 1 - wallOffset, y + 0 - scale, z + 0 - scale, d0, d3);
         tessellator.addVertexWithUV(x + 1 - wallOffset, y + 1 + scale, z + 1 + scale, d2, d1);
         tessellator.addVertexWithUV(x + 1 - wallOffset, y + 0 - scale, z + 1 + scale, d2, d3);
         tessellator.addVertexWithUV(x + 1 - wallOffset, y + 0 - scale, z + 0 - scale, d0, d3);
         tessellator.addVertexWithUV(x + 1 - wallOffset, y + 1 + scale, z + 0 - scale, d0, d1);
      }

      if (l == 3) {
         tessellator.addVertexWithUV(x + 1 + scale, y + 0 - scale, z + wallOffset, d2, d3);
         tessellator.addVertexWithUV(x + 1 + scale, y + 1 + scale, z + wallOffset, d2, d1);
         tessellator.addVertexWithUV(x + 0 - scale, y + 1 + scale, z + wallOffset, d0, d1);
         tessellator.addVertexWithUV(x + 0 - scale, y + 0 - scale, z + wallOffset, d0, d3);
         tessellator.addVertexWithUV(x + 1 + scale, y + 1 + scale, z + wallOffset, d2, d1);
         tessellator.addVertexWithUV(x + 1 + scale, y + 0 - scale, z + wallOffset, d2, d3);
         tessellator.addVertexWithUV(x + 0 - scale, y + 0 - scale, z + wallOffset, d0, d3);
         tessellator.addVertexWithUV(x + 0 - scale, y + 1 + scale, z + wallOffset, d0, d1);
      }

      if (l == 2) {
         tessellator.addVertexWithUV(x + 1 + scale, y + 1 + scale, z + 1 - wallOffset, d0, d1);
         tessellator.addVertexWithUV(x + 1 + scale, y + 0 - scale, z + 1 - wallOffset, d0, d3);
         tessellator.addVertexWithUV(x + 0 - scale, y + 0 - scale, z + 1 - wallOffset, d2, d3);
         tessellator.addVertexWithUV(x + 0 - scale, y + 1 + scale, z + 1 - wallOffset, d2, d1);
         tessellator.addVertexWithUV(x + 1 + scale, y + 0 - scale, z + 1 - wallOffset, d0, d3);
         tessellator.addVertexWithUV(x + 1 + scale, y + 1 + scale, z + 1 - wallOffset, d0, d1);
         tessellator.addVertexWithUV(x + 0 - scale, y + 1 + scale, z + 1 - wallOffset, d2, d1);
         tessellator.addVertexWithUV(x + 0 - scale, y + 0 - scale, z + 1 - wallOffset, d2, d3);
      }

      return true;
   }

   public boolean shouldRender3DInInventory(int modelId) {
      return false;
   }

   public int getRenderId() {
      return BlockChain.renderID;
   }
}
