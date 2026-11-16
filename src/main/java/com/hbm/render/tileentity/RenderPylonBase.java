package com.hbm.render.tileentity;

import com.hbm.config.ClientConfig;
import com.hbm.main.ResourceManager;
import com.hbm.tileentity.network.TileEntityPylonBase;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.lwjgl.opengl.GL11;

public abstract class RenderPylonBase extends TileEntitySpecialRenderer {
   public static final int LINE_COLOR = 12268305;

   public void renderLinesGeneric(TileEntityPylonBase pyl, double x, double y, double z) {
      this.bindTexture(pyl.color == 0 ? ResourceManager.wire_tex : ResourceManager.wire_greyscale_tex);
      pyl.getConnected()
         .forEach(
            wire -> {
               TileEntity tile = pyl.getWorldObj().getTileEntity(wire[0], wire[1], wire[2]);
               if (tile instanceof TileEntityPylonBase) {
                  TileEntityPylonBase pylon = (TileEntityPylonBase)tile;
                  Vec3[] m1 = pyl.getMountPos();
                  Vec3[] m2 = pylon.getMountPos();
                  int lineCount = Math.min(m1.length, m2.length);

                  for (int line = 0; line < lineCount; line++) {
                     Vec3 first = m1[line % m1.length];
                     int secondIndex = line % m2.length;
                     if (lineCount == 4
                        && (
                           pyl.getBlockMetadata() - 10 == 5 && pylon.getBlockMetadata() - 10 == 2
                              || pyl.getBlockMetadata() - 10 == 2 && pylon.getBlockMetadata() - 10 == 5
                        )) {
                        secondIndex += 2;
                        secondIndex %= m2.length;
                     }

                     Vec3 second = m2[secondIndex];
                     double sX = second.xCoord + pylon.xCoord - pyl.xCoord;
                     double sY = second.yCoord + pylon.yCoord - pyl.yCoord;
                     double sZ = second.zCoord + pylon.zCoord - pyl.zCoord;
                     this.renderLine(
                        pyl.getWorldObj(),
                        pyl,
                        x,
                        y,
                        z,
                        first.xCoord,
                        first.yCoord,
                        first.zCoord,
                        first.xCoord + (sX - first.xCoord) * 0.5,
                        first.yCoord + (sY - first.yCoord) * 0.5,
                        first.zCoord + (sZ - first.zCoord) * 0.5
                     );
                  }
               }
            }
         );
   }

   public void renderLine(World world, TileEntityPylonBase pyl, double x, double y, double z, double x0, double y0, double z0, double x1, double y1, double z1) {
      GL11.glPushMatrix();
      GL11.glTranslated(x, y, z);
      float count = 10.0F;
      Tessellator tess = Tessellator.instance;
      GL11.glDisable(2896);
      GL11.glDisable(2884);
      tess.startDrawingQuads();
      Vec3 delta = Vec3.createVectorHelper(x0 - x1, y0 - y1, z0 - z1);
      double girth = 0.03125;
      double hyp = Math.sqrt(delta.xCoord * delta.xCoord + delta.zCoord * delta.zCoord);
      double yaw = Math.atan2(delta.xCoord, delta.zCoord);
      double pitch = Math.atan2(delta.yCoord, hyp);
      double rotator = Math.PI / 2;
      double newPitch = pitch + rotator;
      double newYaw = yaw + rotator;
      double iZ = Math.cos(yaw) * Math.cos(newPitch) * girth;
      double iX = Math.sin(yaw) * Math.cos(newPitch) * girth;
      double iY = Math.sin(newPitch) * girth;
      double jZ = Math.cos(newYaw) * girth;
      double jX = Math.sin(newYaw) * girth;
      if (!ClientConfig.RENDER_CABLE_HANG.get()) {
         tess.setColorOpaque_I(pyl.color == 0 ? 16777215 : pyl.color);
         this.drawLineSegment(tess, x0, y0, z0, x1, y1, z1, iX, iY, iZ, jX, jZ);
      } else {
         double hang = Math.min(delta.lengthVector() / 15.0, 2.5);

         for (float j = 0.0F; j < count; j++) {
            float k = j + 1.0F;
            double sagJ = Math.sin(j / count * Math.PI * 0.5) * hang;
            double sagK = Math.sin(k / count * Math.PI * 0.5) * hang;
            double sagMean = (sagJ + sagK) / 2.0;
            double deltaX = x1 - x0;
            double deltaY = y1 - y0;
            double deltaZ = z1 - z0;
            double ja = j + 0.5;
            double ix = pyl.xCoord + x0 + deltaX / count * ja;
            double iy = pyl.yCoord + y0 + deltaY / count * ja - sagMean;
            double iz = pyl.zCoord + z0 + deltaZ / count * ja;
            int brightness = world.getLightBrightnessForSkyBlocks(MathHelper.floor_double(ix), MathHelper.floor_double(iy), MathHelper.floor_double(iz), 0);
            tess.setBrightness(brightness);
            tess.setColorOpaque_I(pyl.color == 0 ? 16777215 : pyl.color);
            this.drawLineSegment(
               tess,
               x0 + deltaX * j / count,
               y0 + deltaY * j / count - sagJ,
               z0 + deltaZ * j / count,
               x0 + deltaX * k / count,
               y0 + deltaY * k / count - sagK,
               z0 + deltaZ * k / count,
               iX,
               iY,
               iZ,
               jX,
               jZ
            );
         }
      }

      tess.draw();
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      GL11.glPopMatrix();
   }

   public void drawLineSegment(
      Tessellator tessellator, double x, double y, double z, double a, double b, double c, double iX, double iY, double iZ, double jX, double jZ
   ) {
      double deltaX = a - x;
      double deltaY = b - y;
      double deltaZ = c - z;
      double length = Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
      int wrap = (int)Math.ceil(length * 8.0);
      if (deltaX + deltaZ < 0.0) {
         wrap *= -1;
         jZ *= -1.0;
         jX *= -1.0;
      }

      tessellator.addVertexWithUV(x + iX, y + iY, z + iZ, 0.0, 0.0);
      tessellator.addVertexWithUV(x - iX, y - iY, z - iZ, 0.0, 1.0);
      tessellator.addVertexWithUV(a - iX, b - iY, c - iZ, wrap, 1.0);
      tessellator.addVertexWithUV(a + iX, b + iY, c + iZ, wrap, 0.0);
      tessellator.addVertexWithUV(x + jX, y, z + jZ, 0.0, 0.0);
      tessellator.addVertexWithUV(x - jX, y, z - jZ, 0.0, 1.0);
      tessellator.addVertexWithUV(a - jX, b, c - jZ, wrap, 1.0);
      tessellator.addVertexWithUV(a + jX, b, c + jZ, wrap, 0.0);
   }
}
