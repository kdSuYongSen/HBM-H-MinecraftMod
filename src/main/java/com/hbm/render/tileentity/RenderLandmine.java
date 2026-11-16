package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.biome.BiomeGenBase;
import org.lwjgl.opengl.GL11;

public class RenderLandmine extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      GL11.glEnable(32826);
      GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
      Block block = tileEntity.getWorldObj().getBlock(tileEntity.xCoord, tileEntity.yCoord, tileEntity.zCoord);
      if (block == ModBlocks.mine_ap) {
         GL11.glScaled(0.375, 0.375, 0.375);
         GL11.glTranslated(0.0, -0.21875, 0.0);
         BiomeGenBase biome = tileEntity.getWorldObj().getBiomeGenForCoords(tileEntity.xCoord, tileEntity.zCoord);
         if (tileEntity.getWorldObj().getHeightValue(tileEntity.xCoord, tileEntity.zCoord) > tileEntity.yCoord + 2) {
            this.bindTexture(ResourceManager.mine_ap_stone_tex);
         } else if (biome.getEnableSnow()) {
            this.bindTexture(ResourceManager.mine_ap_snow_tex);
         } else if (biome.temperature >= 1.5F && biome.rainfall <= 0.1F) {
            this.bindTexture(ResourceManager.mine_ap_desert_tex);
         } else {
            this.bindTexture(ResourceManager.mine_ap_grass_tex);
         }

         ResourceManager.mine_ap.renderAll();
      }

      if (block == ModBlocks.mine_he) {
         GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glShadeModel(7425);
         this.bindTexture(ResourceManager.mine_marelet_tex);
         ResourceManager.mine_marelet.renderAll();
         GL11.glShadeModel(7424);
      }

      if (block == ModBlocks.mine_shrap) {
         GL11.glEnable(32826);
         GL11.glScaled(0.375, 0.375, 0.375);
         GL11.glTranslated(0.0, -0.21875, 0.0);
         this.bindTexture(ResourceManager.mine_shrap_tex);
         ResourceManager.mine_ap.renderAll();
      }

      if (block == ModBlocks.mine_fat) {
         GL11.glScaled(0.25, 0.25, 0.25);
         GL11.glShadeModel(7425);
         this.bindTexture(ResourceManager.mine_fat_tex);
         ResourceManager.mine_fat.renderAll();
         GL11.glShadeModel(7424);
      }

      if (block == ModBlocks.mine_naval) {
         GL11.glScaled(1.0, 1.0, 1.0);
         GL11.glTranslated(0.0, 0.5, 0.0);
         GL11.glShadeModel(7425);
         this.bindTexture(ResourceManager.mine_naval_tex);
         ResourceManager.mine_naval.renderAll();
         GL11.glShadeModel(7424);
      }

      GL11.glEnable(2884);
      GL11.glPopMatrix();
   }
}
