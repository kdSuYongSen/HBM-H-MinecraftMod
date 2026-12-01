// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/block/RenderRubberCactus.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.block;

import com.hbm.hashup.space.blocks.generic.BlockRubberCacti;
import com.hbm.main.ResourceManager;
import com.hbm.render.util.ObjUtil;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import com.hbm.hashup.space.content.SpaceResources;

public class RenderRubberCactus implements ISimpleBlockRenderingHandler {
   public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.instance;
      IIcon iicon = block.getIcon(0, 0);
      if (renderer.hasOverrideBlockTexture()) {
         iicon = renderer.overrideBlockTexture;
      }

      tessellator.startDrawingQuads();
      ObjUtil.renderWithIcon(SpaceResources.spike_plant, iicon, tessellator, 0.0F, false);
      tessellator.draw();
      tessellator.startDrawingQuads();
      ObjUtil.renderWithIcon(SpaceResources.spike_plant, iicon, tessellator, 0.0F, false);
      tessellator.draw();
   }

   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.instance;
      IIcon iicon = block.getIcon(0, world.getBlockMetadata(x, y, z));
      tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
      if (renderer.hasOverrideBlockTexture()) {
         iicon = renderer.overrideBlockTexture;
      }

      float rotation = (float) -Math.PI;
      tessellator.addTranslation(x + 0.5F, y, z + 0.5F);
      ObjUtil.renderWithIcon(SpaceResources.spike_plant, iicon, tessellator, rotation, false);
      tessellator.addTranslation(-x - 0.5F, -y, -z - 0.5F);
      tessellator.addTranslation(x + 0.5F, y, z + 0.5F);
      ObjUtil.renderWithIcon(SpaceResources.spike_plant, iicon, tessellator, rotation + (float) Math.PI, false);
      tessellator.addTranslation(-x - 0.5F, -y, -z - 0.5F);
      return true;
   }

   public boolean shouldRender3DInInventory(int modelId) {
      return true;
   }

   public int getRenderId() {
      return BlockRubberCacti.renderID;
   }
}
