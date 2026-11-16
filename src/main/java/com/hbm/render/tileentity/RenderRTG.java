package com.hbm.render.tileentity;

import com.hbm.lib.Library;
import com.hbm.main.ResourceManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderRTG extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float inter) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
      this.bindTexture(ResourceManager.rtg_tex);
      ResourceManager.rtg.renderPart("Gen");
      int ix = te.xCoord;
      int iy = te.yCoord;
      int iz = te.zCoord;
      if (Library.canConnect(te.getWorldObj(), ix + 1, iy, iz, Library.POS_X)) {
         ResourceManager.rtg.renderPart("Connector");
      }

      if (Library.canConnect(te.getWorldObj(), ix - 1, iy, iz, Library.NEG_X)) {
         GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
         ResourceManager.rtg.renderPart("Connector");
         GL11.glRotatef(-180.0F, 0.0F, 1.0F, 0.0F);
      }

      if (Library.canConnect(te.getWorldObj(), ix, iy, iz - 1, Library.NEG_Z)) {
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         ResourceManager.rtg.renderPart("Connector");
         GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
      }

      if (Library.canConnect(te.getWorldObj(), ix, iy, iz + 1, Library.POS_Z)) {
         GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
         ResourceManager.rtg.renderPart("Connector");
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      }

      GL11.glPopMatrix();
   }
}
