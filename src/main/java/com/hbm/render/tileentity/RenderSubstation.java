package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.network.TileEntitySubstation;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderSubstation extends RenderPylonBase {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      switch (tile.getBlockMetadata() - 10) {
         case 2:
         case 3:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
         case 5:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
      }

      GL11.glEnable(2884);
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.substation_tex);
      ResourceManager.substation.renderAll();
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      TileEntitySubstation sub = (TileEntitySubstation)tile;
      this.renderLinesGeneric(sub, x, y, z);
      GL11.glPopMatrix();
   }
}
