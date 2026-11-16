package com.hbm.render.block;

import com.hbm.blocks.generic.DecoBlock;
import com.hbm.render.util.RenderBlocksNT;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL11;

public class RenderSteelCorner implements ISimpleBlockRenderingHandler {
   public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.instance;
      GL11.glTranslatef(-0.5F, -0.5F, -0.5F);
      tessellator.startDrawingQuads();
      renderer.setRenderBounds(0.0, 0.0, 0.875, 0.75, 1.0, 1.0);
      tessellator.setNormal(0.0F, 1.0F, 0.0F);
      renderer.renderFaceYPos(block, 0.0, 0.0, 0.0, block.getIcon(0, 0));
      tessellator.setNormal(0.0F, -1.0F, 0.0F);
      renderer.renderFaceYNeg(block, 0.0, 0.0, 0.0, block.getIcon(0, 0));
      tessellator.setNormal(-1.0F, 0.0F, 0.0F);
      renderer.renderFaceXNeg(block, 0.0, 0.0, 0.0, block.getIcon(0, 0));
      tessellator.setNormal(0.0F, 0.0F, 1.0F);
      renderer.renderFaceZPos(block, 0.0, 0.0, 0.0, block.getIcon(0, 0));
      tessellator.setNormal(0.0F, 0.0F, -1.0F);
      renderer.renderFaceZNeg(block, 0.0, 0.0, 0.0, block.getIcon(0, 0));
      renderer.setRenderBounds(0.75, 0.0, 0.75, 1.0, 1.0, 1.0);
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
      renderer.setRenderBounds(0.875, 0.0, 0.0, 1.0, 1.0, 0.75);
      tessellator.setNormal(0.0F, 1.0F, 0.0F);
      renderer.renderFaceYPos(block, 0.0, 0.0, 0.0, block.getIcon(0, 0));
      tessellator.setNormal(0.0F, -1.0F, 0.0F);
      renderer.renderFaceYNeg(block, 0.0, 0.0, 0.0, block.getIcon(0, 0));
      tessellator.setNormal(1.0F, 0.0F, 0.0F);
      renderer.renderFaceXPos(block, 0.0, 0.0, 0.0, block.getIcon(0, 0));
      tessellator.setNormal(-1.0F, 0.0F, 0.0F);
      renderer.renderFaceXNeg(block, 0.0, 0.0, 0.0, block.getIcon(0, 0));
      tessellator.setNormal(0.0F, 0.0F, -1.0F);
      renderer.renderFaceZNeg(block, 0.0, 0.0, 0.0, block.getIcon(0, 0));
      tessellator.draw();
   }

   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.instance;
      tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
      int meta = world.getBlockMetadata(x, y, z);
      RenderBlocks var10 = RenderBlocksNT.INSTANCE.setWorld(world);
      switch (meta) {
         case 2:
            var10.setRenderBounds(0.25, 0.0, 0.875, 1.0, 1.0, 1.0);
            var10.renderStandardBlock(block, x, y, z);
            var10.setRenderBounds(0.0, 0.0, 0.75, 0.25, 1.0, 1.0);
            var10.renderStandardBlock(block, x, y, z);
            var10.setRenderBounds(0.0, 0.0, 0.0, 0.125, 1.0, 0.75);
            var10.renderStandardBlock(block, x, y, z);
            break;
         case 3:
            var10.setRenderBounds(0.0, 0.0, 0.0, 0.75, 1.0, 0.125);
            var10.renderStandardBlock(block, x, y, z);
            var10.setRenderBounds(0.75, 0.0, 0.0, 1.0, 1.0, 0.25);
            var10.renderStandardBlock(block, x, y, z);
            var10.setRenderBounds(0.875, 0.0, 0.25, 1.0, 1.0, 1.0);
            var10.renderStandardBlock(block, x, y, z);
            break;
         case 4:
            var10.setRenderBounds(0.875, 0.0, 0.0, 1.0, 1.0, 0.75);
            var10.renderStandardBlock(block, x, y, z);
            var10.setRenderBounds(0.75, 0.0, 0.75, 1.0, 1.0, 1.0);
            var10.renderStandardBlock(block, x, y, z);
            var10.setRenderBounds(0.0, 0.0, 0.875, 0.75, 1.0, 1.0);
            var10.renderStandardBlock(block, x, y, z);
            break;
         case 5:
            var10.setRenderBounds(0.0, 0.0, 0.25, 0.125, 1.0, 1.0);
            var10.renderStandardBlock(block, x, y, z);
            var10.setRenderBounds(0.0, 0.0, 0.0, 0.25, 1.0, 0.25);
            var10.renderStandardBlock(block, x, y, z);
            var10.setRenderBounds(0.25, 0.0, 0.0, 1.0, 1.0, 0.125);
            var10.renderStandardBlock(block, x, y, z);
      }

      return true;
   }

   public boolean shouldRender3DInInventory(int modelId) {
      return true;
   }

   public int getRenderId() {
      return DecoBlock.renderIDCorner;
   }
}
