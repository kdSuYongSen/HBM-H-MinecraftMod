package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.machine.TileEntityMicrowave;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderMicrowave extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y - 0.785, z + 0.5);
      GL11.glEnable(2896);
      switch (tileEntity.getBlockMetadata()) {
         case 2:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 5:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
      }

      GL11.glTranslated(-0.5, 0.0, 0.65);
      TileEntityMicrowave mic = (TileEntityMicrowave)tileEntity;
      this.bindTexture(ResourceManager.microwave_tex);
      ResourceManager.microwave.renderPart("mainbody_Cube.001");
      ResourceManager.microwave.renderPart("window_Cube.002");
      double rot = System.currentTimeMillis() * mic.speed / 10.0 % 360.0;
      if (mic.time > 0) {
         GL11.glTranslated(0.575, 0.0, -0.45);
         GL11.glRotated(rot, 0.0, 1.0, 0.0);
         GL11.glTranslated(-0.575, 0.0, 0.45);
      }

      ResourceManager.microwave.renderPart("plate_Cylinder");
      GL11.glPopMatrix();
   }
}
