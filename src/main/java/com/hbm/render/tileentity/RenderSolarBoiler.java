package com.hbm.render.tileentity;

import com.hbm.config.ClientConfig;
import com.hbm.main.ResourceManager;
import com.hbm.tileentity.machine.TileEntitySolarBoiler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import org.lwjgl.opengl.GL11;

public class RenderSolarBoiler extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glPushMatrix();
      GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      switch (te.getBlockMetadata() - 10) {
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

      this.bindTexture(ResourceManager.solar_tex);
      GL11.glShadeModel(7425);
      ResourceManager.solar_boiler.renderPart("Base");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
      if (te instanceof TileEntitySolarBoiler && Minecraft.getMinecraft().gameSettings.fancyGraphics) {
         TileEntitySolarBoiler boiler = (TileEntitySolarBoiler)te;
         Tessellator tess = Tessellator.instance;
         GL11.glDisable(3553);
         GL11.glDisable(2896);
         GL11.glDisable(2884);
         GL11.glEnable(3042);
         GL11.glShadeModel(7425);
         GL11.glBlendFunc(770, 1);
         GL11.glAlphaFunc(516, 0.0F);
         GL11.glDepthMask(false);
         int beamCount = 0;

         for (ChunkCoordinates co : boiler.secondary) {
            if (++beamCount > ClientConfig.RENDER_HELIOSTAT_BEAM_LIMIT.get()) {
               break;
            }

            int dx = boiler.xCoord - co.posX;
            int dy = boiler.yCoord - co.posY;
            int dz = boiler.zCoord - co.posZ;
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            float min = 0.005F;
            float max = 0.01F;
            GL11.glPushMatrix();
            GL11.glTranslated(-dx, -dy, -dz);
            double pitch = Math.toDegrees(-Math.asin((dy + 0.5) / dist)) + 90.0;
            double yaw = Math.toDegrees(-Math.atan2(dz, dx)) + 180.0;
            GL11.glTranslated(0.0, 1.0, 0.0);
            GL11.glRotated(yaw, 0.0, 1.0, 0.0);
            GL11.glRotated(pitch, 0.0, 0.0, 1.0);
            GL11.glTranslated(0.0, -1.0, 0.0);
            tess.startDrawingQuads();
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, max);
            tess.addVertex(0.5, 1.0625, 0.5);
            tess.addVertex(0.5, 1.0625, -0.5);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, min);
            tess.addVertex(0.5, dist, -0.5);
            tess.addVertex(0.5, dist, 0.5);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, max);
            tess.addVertex(-0.5, 1.0625, 0.5);
            tess.addVertex(-0.5, 1.0625, -0.5);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, min);
            tess.addVertex(-0.5, dist, -0.5);
            tess.addVertex(-0.5, dist, 0.5);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, max);
            tess.addVertex(0.5, 1.0625, 0.5);
            tess.addVertex(-0.5, 1.0625, 0.5);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, min);
            tess.addVertex(-0.5, dist, 0.5);
            tess.addVertex(0.5, dist, 0.5);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, max);
            tess.addVertex(0.5, 1.0625, -0.5);
            tess.addVertex(-0.5, 1.0625, -0.5);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, min);
            tess.addVertex(-0.5, dist, -0.5);
            tess.addVertex(0.5, dist, -0.5);
            tess.draw();
            GL11.glPopMatrix();
         }

         GL11.glDepthMask(true);
         GL11.glAlphaFunc(516, 0.1F);
         GL11.glShadeModel(7424);
         GL11.glDisable(3042);
         GL11.glEnable(2884);
         GL11.glEnable(2896);
         GL11.glEnable(3553);
      }

      GL11.glPopMatrix();
   }
}
