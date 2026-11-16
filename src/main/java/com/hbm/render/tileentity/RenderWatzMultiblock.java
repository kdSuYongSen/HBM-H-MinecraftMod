package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.render.util.SmallBlockPronter;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderWatzMultiblock extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x, y, z);
      this.bindTexture(TextureMap.locationBlocksTexture);
      SmallBlockPronter.startDrawing();
      SmallBlockPronter.drawSmolBlockAt(ModBlocks.watz_cooler, 0, 0.0F, 1.0F, 0.0F);
      SmallBlockPronter.drawSmolBlockAt(ModBlocks.watz_cooler, 0, 0.0F, 2.0F, 0.0F);

      for (int i = 0; i < 3; i++) {
         SmallBlockPronter.drawSmolBlockAt(ModBlocks.watz_element, 0, 1.0F, i, 0.0F);
         SmallBlockPronter.drawSmolBlockAt(ModBlocks.watz_element, 0, 2.0F, i, 0.0F);
         SmallBlockPronter.drawSmolBlockAt(ModBlocks.watz_element, 0, 0.0F, i, 1.0F);
         SmallBlockPronter.drawSmolBlockAt(ModBlocks.watz_element, 0, 0.0F, i, 2.0F);
         SmallBlockPronter.drawSmolBlockAt(ModBlocks.watz_element, 0, -1.0F, i, 0.0F);
         SmallBlockPronter.drawSmolBlockAt(ModBlocks.watz_element, 0, -2.0F, i, 0.0F);
         SmallBlockPronter.drawSmolBlockAt(ModBlocks.watz_element, 0, 0.0F, i, -1.0F);
         SmallBlockPronter.drawSmolBlockAt(ModBlocks.watz_element, 0, 0.0F, i, -2.0F);
         SmallBlockPronter.drawSmolBlockAt(ModBlocks.watz_element, 0, 1.0F, i, 1.0F);
         SmallBlockPronter.drawSmolBlockAt(ModBlocks.watz_element, 0, 1.0F, i, -1.0F);
         SmallBlockPronter.drawSmolBlockAt(ModBlocks.watz_element, 0, -1.0F, i, 1.0F);
         SmallBlockPronter.drawSmolBlockAt(ModBlocks.watz_element, 0, -1.0F, i, -1.0F);
         SmallBlockPronter.drawSmolBlockAt(ModBlocks.watz_cooler, 0, 2.0F, i, 1.0F);
         SmallBlockPronter.drawSmolBlockAt(ModBlocks.watz_cooler, 0, 2.0F, i, -1.0F);
         SmallBlockPronter.drawSmolBlockAt(ModBlocks.watz_cooler, 0, 1.0F, i, 2.0F);
         SmallBlockPronter.drawSmolBlockAt(ModBlocks.watz_cooler, 0, -1.0F, i, 2.0F);
         SmallBlockPronter.drawSmolBlockAt(ModBlocks.watz_cooler, 0, -2.0F, i, 1.0F);
         SmallBlockPronter.drawSmolBlockAt(ModBlocks.watz_cooler, 0, -2.0F, i, -1.0F);
         SmallBlockPronter.drawSmolBlockAt(ModBlocks.watz_cooler, 0, 1.0F, i, -2.0F);
         SmallBlockPronter.drawSmolBlockAt(ModBlocks.watz_cooler, 0, -1.0F, i, -2.0F);

         for (int j = -1; j < 2; j++) {
            SmallBlockPronter.drawSmolBlockAt(ModBlocks.watz_end, 1, 3.0F, i, j);
            SmallBlockPronter.drawSmolBlockAt(ModBlocks.watz_end, 1, j, i, 3.0F);
            SmallBlockPronter.drawSmolBlockAt(ModBlocks.watz_end, 1, -3.0F, i, j);
            SmallBlockPronter.drawSmolBlockAt(ModBlocks.watz_end, 1, j, i, -3.0F);
         }

         SmallBlockPronter.drawSmolBlockAt(ModBlocks.watz_end, 1, 2.0F, i, 2.0F);
         SmallBlockPronter.drawSmolBlockAt(ModBlocks.watz_end, 1, 2.0F, i, -2.0F);
         SmallBlockPronter.drawSmolBlockAt(ModBlocks.watz_end, 1, -2.0F, i, 2.0F);
         SmallBlockPronter.drawSmolBlockAt(ModBlocks.watz_end, 1, -2.0F, i, -2.0F);
      }

      SmallBlockPronter.draw();
      GL11.glPopMatrix();
   }
}
