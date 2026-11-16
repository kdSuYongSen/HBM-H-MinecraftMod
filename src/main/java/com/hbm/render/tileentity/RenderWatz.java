package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderWatz extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x + 0.5F, (float)y, (float)z + 0.5F);
      GL11.glDisable(2884);
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.watz_tex);
      ResourceManager.watz.renderAll();
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }
}
