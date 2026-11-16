package com.hbm.render.block;

import com.hbm.blocks.network.BlockConveyor;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL11;

public class RenderConveyor implements ISimpleBlockRenderingHandler {
   public void renderInventoryBlock(Block block, int meta, int modelId, RenderBlocks renderer) {
      GL11.glPushMatrix();
      Tessellator tessellator = Tessellator.instance;
      tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      GL11.glTranslatef(-0.5F, -0.25F, -0.5F);
      renderer.setRenderBounds(0.0, 0.0, 0.0, 1.0, 0.25, 1.0);
      int var6 = 2;
      renderer.uvRotateTop = 3;
      renderer.uvRotateBottom = 0;
      renderer.uvRotateWest = 3;
      tessellator.startDrawingQuads();
      tessellator.setNormal(0.0F, -1.0F, 0.0F);
      renderer.renderFaceYNeg(block, 0.0, 0.0, 0.0, renderer.getBlockIconFromSideAndMetadata(block, 0, var6));
      tessellator.draw();
      tessellator.startDrawingQuads();
      tessellator.setNormal(0.0F, 1.0F, 0.0F);
      renderer.renderFaceYPos(block, 0.0, 0.0, 0.0, renderer.getBlockIconFromSideAndMetadata(block, 1, var6));
      tessellator.draw();
      tessellator.startDrawingQuads();
      tessellator.setNormal(0.0F, 0.0F, -1.0F);
      renderer.renderFaceZNeg(block, 0.0, 0.0, 0.0, renderer.getBlockIconFromSideAndMetadata(block, 2, var6));
      tessellator.draw();
      tessellator.startDrawingQuads();
      tessellator.setNormal(0.0F, 0.0F, 1.0F);
      renderer.renderFaceZPos(block, 0.0, 0.0, 0.0, renderer.getBlockIconFromSideAndMetadata(block, 3, var6));
      tessellator.draw();
      tessellator.startDrawingQuads();
      tessellator.setNormal(-1.0F, 0.0F, 0.0F);
      renderer.renderFaceXNeg(block, 0.0, 0.0, 0.0, renderer.getBlockIconFromSideAndMetadata(block, 4, var6));
      tessellator.draw();
      tessellator.startDrawingQuads();
      tessellator.setNormal(1.0F, 0.0F, 0.0F);
      renderer.renderFaceXPos(block, 0.0, 0.0, 0.0, renderer.getBlockIconFromSideAndMetadata(block, 5, var6));
      tessellator.draw();
      renderer.uvRotateTop = 0;
      renderer.uvRotateBottom = 0;
      renderer.uvRotateNorth = 0;
      renderer.uvRotateSouth = 0;
      renderer.uvRotateEast = 0;
      renderer.uvRotateWest = 0;
      GL11.glPopMatrix();
   }

   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.instance;
      int meta = world.getBlockMetadata(x, y, z);
      tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
      tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      boolean bent = meta > 5;
      if (meta > 9) {
         meta -= 8;
      }

      if (meta > 5) {
         meta -= 4;
      }

      if (meta == 2) {
         renderer.uvRotateTop = 3;
         renderer.uvRotateBottom = 0;
         if (!bent) {
            renderer.uvRotateWest = 3;
         }
      }

      if (meta == 3) {
         renderer.uvRotateTop = 0;
         renderer.uvRotateBottom = 3;
         if (!bent) {
            renderer.uvRotateEast = 3;
         }
      }

      if (meta == 4) {
         renderer.uvRotateTop = 1;
         renderer.uvRotateBottom = 1;
         if (!bent) {
            renderer.uvRotateSouth = 3;
         }
      }

      if (meta == 5) {
         renderer.uvRotateTop = 2;
         renderer.uvRotateBottom = 2;
         if (!bent) {
            renderer.uvRotateNorth = 3;
         }
      }

      renderer.setRenderBounds(0.0, 0.0, 0.0, 1.0, 0.25, 1.0);
      renderer.renderStandardBlock(block, x, y, z);
      renderer.uvRotateTop = 0;
      renderer.uvRotateBottom = 0;
      renderer.uvRotateNorth = 0;
      renderer.uvRotateSouth = 0;
      renderer.uvRotateEast = 0;
      renderer.uvRotateWest = 0;
      return true;
   }

   public boolean shouldRender3DInInventory(int modelId) {
      return true;
   }

   public int getRenderId() {
      return BlockConveyor.renderID;
   }
}
