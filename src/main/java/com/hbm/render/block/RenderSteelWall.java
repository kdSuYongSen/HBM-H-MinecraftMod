package com.hbm.render.block;

import com.hbm.blocks.generic.DecoBlock;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL11;

public class RenderSteelWall implements ISimpleBlockRenderingHandler {
   public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.instance;
      GL11.glTranslatef(-0.5F, -0.5F, -0.9375F);
      renderer.setRenderBounds(0.0, 0.0, 0.875, 1.0, 1.0, 1.0);
      tessellator.startDrawingQuads();
      tessellator.setNormal(0.0F, 1.0F, 0.0F);
      renderer.renderFaceYPos(block, 0.0, 0.0, 0.0, block.getIcon(0, 0));
      tessellator.setNormal(0.0F, -1.0F, 0.0F);
      renderer.renderFaceYNeg(block, 0.0, 0.0, 0.0, block.getIcon(0, 0));
      tessellator.setNormal(1.0F, 0.0F, 0.0F);
      renderer.renderFaceXPos(block, 0.0, 0.0, 0.0, block.getIcon(0, 0));
      tessellator.setNormal(-1.0F, 0.0F, 0.0F);
      renderer.renderFaceXNeg(block, 0.0, 0.0, 0.0, block.getIcon(0, 0));
      tessellator.setNormal(0.0F, 0.0F, 1.0F);
      renderer.renderFaceZPos(block, 0.0, 0.0, 0.0, block.getIcon(0, 0));
      tessellator.setNormal(0.0F, 0.0F, -1.0F);
      renderer.renderFaceZNeg(block, 0.0, 0.0, 0.0, block.getIcon(0, 0));
      tessellator.draw();
   }

   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.instance;
      tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
      int meta = world.getBlockMetadata(x, y, z);
      switch (meta) {
         case 2:
            renderer.setRenderBounds(0.0, 0.0, 0.875, 1.0, 1.0, 1.0);
            break;
         case 3:
            renderer.setRenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 0.125);
            break;
         case 4:
            renderer.setRenderBounds(0.875, 0.0, 0.0, 1.0, 1.0, 1.0);
            break;
         case 5:
            renderer.setRenderBounds(0.0, 0.0, 0.0, 0.125, 1.0, 1.0);
      }

      renderer.renderStandardBlock(block, x, y, z);
      return true;
   }

   public boolean shouldRender3DInInventory(int modelId) {
      return true;
   }

   public int getRenderId() {
      return DecoBlock.renderIDWall;
   }
}
