package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.machine.pile.TileEntityPileControl;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderPileControl extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      switch (te.getBlockMetadata() % 4) {
         case 0:
            GL11.glRotated(90.0, 0.0, 1.0, 0.0);
            break;
         case 1:
            GL11.glRotated(270.0, 0.0, 1.0, 0.0);
            break;
         case 2:
            GL11.glRotated(180.0, 0.0, 1.0, 0.0);
            break;
         case 3:
            GL11.glRotated(0.0, 0.0, 1.0, 0.0);
      }

      TileEntityPileControl control = (TileEntityPileControl)te;
      double level = control.lastLevel + (control.level - control.lastLevel) * interp;
      this.bindTexture(ResourceManager.pile_control_tex);
      ResourceManager.pile_control.renderPart("Base");
      GL11.glTranslated(0.0, level * 0.75, 0.0);
      ResourceManager.pile_control.renderPart("Rod");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }
}
