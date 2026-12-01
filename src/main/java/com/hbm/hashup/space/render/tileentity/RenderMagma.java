// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/tileentity/RenderMagma.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.tileentity;

import com.hbm.blocks.BlockDummyable;
import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.hashup.space.tileentity.machine.TileEntityMachineMagma;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import com.hbm.render.tileentity.IItemRendererProvider;
import com.hbm.hashup.space.content.SpaceResources;
import com.hbm.hashup.space.content.SpaceMachineBlocks;

public class RenderMagma extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      Tessellator tessellator = Tessellator.instance;
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      switch (tile.getBlockMetadata() - 10) {
         case 2:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 5:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      }

      GL11.glTranslated(0.0, -((BlockDummyable)SpaceMachineBlocks.machine_magma).getHeightOffset(), 0.0);
      TileEntityMachineMagma drill = (TileEntityMachineMagma)tile;
      GL11.glShadeModel(7425);
      this.bindTexture(SpaceResources.magma_drill_tex);
      SpaceResources.magma_drill.renderAllExcept(new String[]{"DrillHead", "Blades"});
      float drillRotation = drill.prevDrillRotation + (drill.drillRotation - drill.prevDrillRotation) * interp;
      float lavaHeight = drill.prevLavaHeight + (drill.lavaHeight - drill.prevLavaHeight) * interp;
      GL11.glPushMatrix();
      GL11.glRotatef(drillRotation, 0.0F, 1.0F, 0.0F);
      SpaceResources.magma_drill.renderPart("DrillHead");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotatef(-drillRotation, 0.0F, 1.0F, 0.0F);
      SpaceResources.magma_drill.renderPart("Blades");
      GL11.glPopMatrix();
      if (lavaHeight > 0.01F) {
         IIcon lava = Blocks.lava.getIcon(0, 0);
         RenderBlocks renderer = RenderBlocks.getInstance();
         this.bindTexture(TextureMap.locationBlocksTexture);
         tessellator.startDrawingQuads();
         renderer.setRenderBounds(0.0, 0.0, 0.0, 1.0, lavaHeight, 1.0);
         tessellator.setNormal(0.0F, 1.0F, 0.0F);

         for (int ox = -1; ox <= 1; ox++) {
            for (int oz = -1; oz <= 1; oz++) {
               renderer.renderFaceYPos(Blocks.lava, ox - 0.5, 0.0, oz - 0.5, lava);
            }
         }

         tessellator.draw();
      }

      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(SpaceMachineBlocks.machine_magma);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -2.0, 0.0);
            GL11.glScaled(3.0, 3.0, 3.0);
         }

         @Override
         public void renderCommon() {
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glScaled(0.5, 0.5, 0.5);
            GL11.glShadeModel(7425);
            RenderMagma.this.bindTexture(SpaceResources.magma_drill_tex);
            SpaceResources.magma_drill.renderAll();
            GL11.glShadeModel(7424);
         }
      };
   }
}
