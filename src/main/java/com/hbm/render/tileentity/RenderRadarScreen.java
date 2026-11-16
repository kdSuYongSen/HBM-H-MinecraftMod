package com.hbm.render.tileentity;

import api.hbm.entity.RadarEntry;
import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.gui.GUIMachineRadarNT;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.TileEntityMachineRadarScreen;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderRadarScreen extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      switch (tileEntity.getBlockMetadata() - 10) {
         case 2:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 5:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
      }

      TileEntityMachineRadarScreen screen = (TileEntityMachineRadarScreen)tileEntity;
      this.bindTexture(ResourceManager.radar_screen_tex);
      ResourceManager.radar_screen.renderAll();
      this.bindTexture(GUIMachineRadarNT.texture);
      Tessellator tess = Tessellator.instance;
      if (screen.linked) {
         GL11.glDepthMask(false);
         tess.startDrawingQuads();
         double offset = ((float)(tileEntity.getWorldObj().getTotalWorldTime() % 56L) + f) / 30.0;
         tess.setColorRGBA_I(65280, 0);
         tess.addVertex(0.38, 2.0 - offset, 1.375);
         tess.addVertex(0.38, 2.0 - offset, -0.375);
         tess.setColorRGBA_I(65280, 50);
         tess.addVertex(0.38, 2.0 - offset - 0.125, -0.375);
         tess.addVertex(0.38, 2.0 - offset - 0.125, 1.375);
         GL11.glDisable(3553);
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 771);
         GL11.glDisable(3008);
         GL11.glShadeModel(7425);
         tess.draw();
         GL11.glEnable(3553);
         GL11.glDisable(3042);
         GL11.glEnable(3008);
         GL11.glShadeModel(7424);
         if (!screen.entries.isEmpty()) {
            tess.startDrawingQuads();
            tess.setNormal(0.0F, 1.0F, 0.0F);

            for (RadarEntry entry : screen.entries) {
               double sX = (entry.posX - screen.refX) / (screen.range + 1.0) * 0.875;
               double sZ = (entry.posZ - screen.refZ) / (screen.range + 1.0) * 0.875;
               double size = 0.0625;
               tess.addVertexWithUV(0.38, 1.0 - sZ + size, 0.5 - sX + size, 0.84375, (entry.blipLevel * 8.0F + 8.0F) / 256.0F);
               tess.addVertexWithUV(0.38, 1.0 - sZ + size, 0.5 - sX - size, 0.875, (entry.blipLevel * 8.0F + 8.0F) / 256.0F);
               tess.addVertexWithUV(0.38, 1.0 - sZ - size, 0.5 - sX - size, 0.875, entry.blipLevel * 8.0F / 256.0F);
               tess.addVertexWithUV(0.38, 1.0 - sZ - size, 0.5 - sX + size, 0.84375, entry.blipLevel * 8.0F / 256.0F);
            }

            tess.draw();
         }

         GL11.glDepthMask(true);
      } else {
         int offset = 118 + tileEntity.getWorldObj().rand.nextInt(81);
         tess.startDrawingQuads();
         tess.setColorOpaque_I(16777215);
         tess.setNormal(0.0F, 1.0F, 0.0F);
         tess.addVertexWithUV(0.38, 1.875, 1.375, 0.84375, (offset + 40.0F) / 256.0F);
         tess.addVertexWithUV(0.38, 1.875, -0.375, 1.0, (offset + 40.0F) / 256.0F);
         tess.addVertexWithUV(0.38, 0.125, -0.375, 1.0, offset / 256.0F);
         tess.addVertexWithUV(0.38, 0.125, 1.375, 0.84375, offset / 256.0F);
         tess.draw();
      }

      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.radar_screen);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -3.0, 0.0);
            GL11.glScaled(5.5, 5.5, 5.5);
         }

         @Override
         public void renderCommonWithStack(ItemStack item) {
            GL11.glTranslated(0.0, 0.0, -0.5);
            RenderRadarScreen.this.bindTexture(ResourceManager.radar_screen_tex);
            ResourceManager.radar_screen.renderAll();
         }
      };
   }
}
