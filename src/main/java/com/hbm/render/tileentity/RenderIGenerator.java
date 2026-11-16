package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderIGenerator extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      switch (te.getBlockMetadata() - 10) {
         case 2:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 5:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      }

      GL11.glTranslated(0.0, 0.0, -1.0);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      GL11.glShadeModel(7425);
      GL11.glEnable(32826);
      GL11.glTranslated(0.0, 0.0, 1.0);
      GL11.glScaled(0.16666666666666666, 0.16666666666666666, 0.16666666666666666);
      GL11.glTranslated(0.0, 0.0, -0.5);
      this.bindTexture(ResourceManager.igen_tex);
      ResourceManager.igen.renderPart("Body");
      ResourceManager.igen.renderPart("Rotor");
      GL11.glDisable(32826);
      GL11.glPopMatrix();
   }
}
