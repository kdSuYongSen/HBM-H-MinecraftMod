package com.hbm.render.block;

import com.hbm.blocks.generic.BlockGrate;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.IBlockAccess;

public class RenderGrate implements ISimpleBlockRenderingHandler {
   public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
   }

   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.instance;
      int meta = world.getBlockMetadata(x, y, z);
      tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
      tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      float fy = ((BlockGrate)block).getY(meta);
      if (fy < 0.0F) {
         fy++;
         y--;
      } else if (fy >= 1.0F) {
         fy--;
         y++;
      }

      renderer.setRenderBounds(0.0, fy, 0.0, 1.0, fy + 0.125, 1.0);
      renderer.renderStandardBlock(block, x, y, z);
      return true;
   }

   public boolean shouldRender3DInInventory(int modelId) {
      return false;
   }

   public int getRenderId() {
      return BlockGrate.renderID;
   }
}
