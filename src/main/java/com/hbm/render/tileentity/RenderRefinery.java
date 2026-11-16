package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.machine.oil.TileEntityMachineRefinery;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderRefinery extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
      this.bindTexture(ResourceManager.refinery_tex);
      TileEntityMachineRefinery refinery = (TileEntityMachineRefinery)tileEntity;
      if (refinery.tilted) {
         GL11.glTranslated(0.0, -0.25, 0.0);
         GL11.glRotated(10.0, 0.0, 0.0, 1.0);
         GL11.glRotated(5.0, 0.0, 1.0, 0.0);
      }

      GL11.glShadeModel(7425);
      if (refinery.hasExploded) {
         ResourceManager.refinery_exploded.renderAll();
      } else {
         ResourceManager.refinery.renderAll();
      }

      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }
}
