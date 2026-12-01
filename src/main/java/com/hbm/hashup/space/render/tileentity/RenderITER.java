// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/tileentity/RenderITER.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.hashup.space.tileentity.machine.TileEntityITER;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;
import com.hbm.hashup.space.content.SpaceResources;

public class RenderITER extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float f) {
      TileEntityITER iter = (TileEntityITER)te;
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x + 0.5F, (float)y - 2.0F, (float)z + 0.5F);
      GL11.glEnable(2884);
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      this.bindTexture(SpaceResources.iter_glass);
      SpaceResources.iter.renderPart("Windows");
      this.bindTexture(SpaceResources.iter_motor);
      SpaceResources.iter.renderPart("Motors");
      this.bindTexture(SpaceResources.iter_rails);
      SpaceResources.iter.renderPart("Rails");
      this.bindTexture(SpaceResources.iter_toroidal);
      SpaceResources.iter.renderPart("Toroidal");
      switch (iter.blanket) {
         case 0:
            this.bindTexture(SpaceResources.iter_torus);
            break;
         case 1:
            this.bindTexture(SpaceResources.iter_torus_tungsten);
            break;
         case 2:
            this.bindTexture(SpaceResources.iter_torus_desh);
            break;
         case 3:
            this.bindTexture(SpaceResources.iter_torus_chlorophyte);
            break;
         case 4:
            this.bindTexture(SpaceResources.iter_torus_vaporwave);
            break;
         default:
            this.bindTexture(SpaceResources.iter_torus);
      }

      SpaceResources.iter.renderPart("Torus");
      GL11.glPushMatrix();
      GL11.glRotated(iter.lastRotor + (iter.rotor - iter.lastRotor) * f, 0.0, 1.0, 0.0);
      this.bindTexture(SpaceResources.iter_solenoid);
      SpaceResources.iter.renderPart("Solenoid");
      GL11.glPopMatrix();
      if (iter.plasma.getFill() > 0) {
         GL11.glPushMatrix();
         GL11.glRotated(System.currentTimeMillis() / 50.0 % 360.0, 0.0, 1.0, 0.0);
         GL11.glDisable(2896);
         GL11.glDisable(3008);
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 1);
         GL11.glDepthMask(false);
         int color = iter.plasma.getTankType().getColor();
         double alpha = (double)iter.plasma.getFill() / iter.plasma.getMaxFill();
         int r = (int)(((color & 0xFF0000) >> 16) / 2 * alpha);
         int g = (int)(((color & 0xFF00) >> 8) / 2 * alpha);
         int b = (int)((color & 0xFF) / 2 * alpha);
         GL11.glColor3b((byte)r, (byte)g, (byte)b);
         GL11.glTranslatef(0.0F, 2.5F, 0.0F);
         GL11.glScaled(1.0, alpha, 1.0);
         GL11.glTranslatef(0.0F, -2.5F, 0.0F);
         this.bindTexture(SpaceResources.iter_plasma);
         SpaceResources.iter.renderPart("Plasma");
         GL11.glEnable(2896);
         GL11.glEnable(3008);
         GL11.glDisable(3042);
         GL11.glDepthMask(true);
         GL11.glPopMatrix();
      }

      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }
}
