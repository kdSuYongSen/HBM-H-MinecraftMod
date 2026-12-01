// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/block/RenderAlgaeFilm.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.block;

import com.hbm.hashup.space.blocks.generic.BlockAlgaeFilm;
import com.hbm.main.ResourceManager;
import com.hbm.render.util.ObjUtil;
import cpw.mods.fml.client.registry.ISimpleBlockRenderingHandler;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.IIcon;
import net.minecraft.world.IBlockAccess;
import org.lwjgl.opengl.GL11;
import com.hbm.hashup.space.content.SpaceResources;

public class RenderAlgaeFilm implements ISimpleBlockRenderingHandler {
   public void renderInventoryBlock(Block block, int metadata, int modelId, RenderBlocks renderer) {
      GL11.glPushMatrix();
      Tessellator tessellator = Tessellator.instance;
      IIcon iicon = block.getIcon(0, 0);
      tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      if (renderer.hasOverrideBlockTexture()) {
         iicon = renderer.overrideBlockTexture;
      }

      GL11.glTranslated(0.0, -0.5, 0.0);
      tessellator.startDrawingQuads();
      ObjUtil.renderWithIcon(SpaceResources.algae_film, iicon, tessellator, 0.0F, false);
      tessellator.draw();
      GL11.glPopMatrix();
   }

   public boolean renderWorldBlock(IBlockAccess world, int x, int y, int z, Block block, int modelId, RenderBlocks renderer) {
      Tessellator tessellator = Tessellator.instance;
      IIcon iicon = block.getIcon(0, world.getBlockMetadata(x, y, z));
      tessellator.setBrightness(block.getMixedBrightnessForBlock(world, x, y, z));
      tessellator.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      if (renderer.hasOverrideBlockTexture()) {
         iicon = renderer.overrideBlockTexture;
      }

      int meta = world.getBlockMetadata(x, y, z);
      float rotation = 0.0F;
      if (meta == 4) {
         rotation = (float) (Math.PI / 2);
      }

      if (meta == 5) {
         rotation = (float) (Math.PI * 3.0 / 2.0);
      }

      if (meta == 3) {
         rotation = (float) Math.PI;
      }

      tessellator.addTranslation(x + 0.5F, y, z + 0.5F);
      ObjUtil.renderWithIcon(SpaceResources.algae_film, iicon, tessellator, rotation, true);
      tessellator.addTranslation(-x - 0.5F, -y, -z - 0.5F);
      return true;
   }

   public boolean shouldRender3DInInventory(int modelId) {
      return true;
   }

   public int getRenderId() {
      return BlockAlgaeFilm.renderID;
   }
}
