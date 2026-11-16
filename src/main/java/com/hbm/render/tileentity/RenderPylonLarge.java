package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.network.TileEntityPylonLarge;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderPylonLarge extends RenderPylonBase {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      switch (tile.getBlockMetadata() - 10) {
         case 2:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(135.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 5:
            GL11.glRotatef(45.0F, 0.0F, 1.0F, 0.0F);
      }

      GL11.glDisable(2884);
      this.bindTexture(ResourceManager.pylon_large_tex);
      ResourceManager.pylon_large.renderAll();
      GL11.glEnable(2884);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      TileEntityPylonLarge pyl = (TileEntityPylonLarge)tile;
      this.renderLinesGeneric(pyl, x, y, z);
      GL11.glPopMatrix();
   }
}
