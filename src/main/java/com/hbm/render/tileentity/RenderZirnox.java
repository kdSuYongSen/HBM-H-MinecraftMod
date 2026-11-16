package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.machine.TileEntityReactorZirnox;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderZirnox extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      if (((TileEntityReactorZirnox)tileEntity).tilted) {
         GL11.glTranslated(0.0, -0.5, 0.0);
         GL11.glRotated(10.0, 0.0, 0.0, 1.0);
         GL11.glRotated(5.0, 0.0, 1.0, 0.0);
      }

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

      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.zirnox_tex);
      ResourceManager.zirnox.renderAll();
      GL11.glEnable(2884);
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }
}
