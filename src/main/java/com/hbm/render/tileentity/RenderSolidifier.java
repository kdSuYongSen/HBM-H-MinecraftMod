package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.machine.oil.TileEntityMachineSolidifier;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderSolidifier extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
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

      TileEntityMachineSolidifier liq = (TileEntityMachineSolidifier)tileEntity;
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.solidifier_tex);
      ResourceManager.solidifier.renderPart("Main");
      GL11.glDisable(2896);
      GL11.glDisable(3553);
      if (liq.tank.getFill() > 0) {
         int color = liq.tank.getTankType().getColor();
         GL11.glColor3ub((byte)((color & 0xFF0000) >> 16), (byte)((color & 0xFF00) >> 8), (byte)((color & 0xFF) >> 0));
         double height = (double)liq.tank.getFill() / liq.tank.getMaxFill();
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 1.25, 0.0);
         GL11.glScaled(1.0, height, 1.0);
         GL11.glTranslated(0.0, -1.25, 0.0);
         ResourceManager.solidifier.renderPart("Fluid");
         GL11.glPopMatrix();
      }

      GL11.glEnable(3042);
      GL11.glAlphaFunc(516, 0.0F);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glColor4f(0.75F, 1.0F, 1.0F, 0.15F);
      GL11.glDepthMask(false);
      ResourceManager.solidifier.renderPart("Glass");
      GL11.glDepthMask(true);
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glDisable(3042);
      GL11.glEnable(3553);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glShadeModel(7424);
      GL11.glEnable(2884);
      GL11.glEnable(2896);
      GL11.glPopMatrix();
   }
}
