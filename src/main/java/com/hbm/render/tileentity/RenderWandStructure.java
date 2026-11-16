package com.hbm.render.tileentity;

import com.hbm.blocks.generic.BlockWandStructure;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderWandStructure extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      if (tile instanceof BlockWandStructure.TileEntityWandStructure) {
         BlockWandStructure.TileEntityWandStructure structure = (BlockWandStructure.TileEntityWandStructure)tile;
         if (tile.getBlockMetadata() == 0) {
            GL11.glPushMatrix();
            double y1 = y + 1.0;
            double x2 = x + structure.sizeX;
            double y2 = y + structure.sizeY + 1.0;
            double z2 = z + structure.sizeZ;
            GL11.glDisable(2896);
            GL11.glDisable(3553);
            GL11.glColor3f(1.0F, 1.0F, 1.0F);
            Tessellator tess = Tessellator.instance;
            tess.startDrawing(1);
            tess.setBrightness(240);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 1.0F);
            tess.addVertex(x, y2, z);
            tess.addVertex(x, y2, z2);
            tess.addVertex(x, y2, z2);
            tess.addVertex(x2, y2, z2);
            tess.addVertex(x2, y2, z2);
            tess.addVertex(x2, y2, z);
            tess.addVertex(x2, y2, z);
            tess.addVertex(x, y2, z);
            tess.addVertex(x, y1, z);
            tess.addVertex(x, y1, z2);
            tess.addVertex(x, y1, z2);
            tess.addVertex(x2, y1, z2);
            tess.addVertex(x2, y1, z2);
            tess.addVertex(x2, y1, z);
            tess.addVertex(x2, y1, z);
            tess.addVertex(x, y1, z);
            tess.addVertex(x, y1, z);
            tess.addVertex(x, y2, z);
            tess.addVertex(x2, y1, z);
            tess.addVertex(x2, y2, z);
            tess.addVertex(x2, y1, z2);
            tess.addVertex(x2, y2, z2);
            tess.addVertex(x, y1, z2);
            tess.addVertex(x, y2, z2);
            tess.draw();
            GL11.glEnable(3553);
            GL11.glDisable(2896);
            GL11.glPopMatrix();
         }
      }
   }
}
