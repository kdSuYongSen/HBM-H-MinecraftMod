package com.hbm.render.block;

import com.hbm.blocks.generic.BlockReeds;
import com.hbm.config.ClientConfig;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.init.Blocks;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;

public class RenderReeds implements ISimpleBlockRenderingHandler {
   public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
   }

   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.instance;
      int colorMult = block.colorMultiplier(world, x, y, z);
      float r = (colorMult >> 16 & 0xFF) / 255.0F;
      float g = (colorMult >> 8 & 0xFF) / 255.0F;
      float b = (colorMult & 0xFF) / 255.0F;
      float m = 0.75F;
      tessellator.setColorOpaque_F(r * m, g * m, b * m);
      int depth = 0;
      if (!ClientConfig.RENDER_REEDS.get()) {
         depth = 1;
      } else {
         for (int i = y - 1; i > 0; i--) {
            Block water = world.getBlock(x, i, z);
            depth = y - i;
            if (water != Blocks.water && water != Blocks.flowing_water) {
               break;
            }
         }
      }

      BlockReeds reeds = (BlockReeds)block;

      for (int ix = 0; ix < depth; ix++) {
         int brightness = block.getMixedBrightnessForBlock(world, x, y - ix, z);
         tessellator.setBrightness(brightness);
         IIcon icon = reeds.getIcon(ix == 0 ? 0 : (ix == depth - 1 ? 2 : 1));
         renderer.drawCrossedSquares(icon, x, y - ix, z, 1.0F);
      }

      return true;
   }

   public boolean shouldRender3DInInventory(int modelId) {
      return false;
   }

   public int getRenderId() {
      return BlockReeds.renderID;
   }
}
