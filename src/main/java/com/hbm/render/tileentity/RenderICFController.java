package com.hbm.render.tileentity;

import com.hbm.render.util.BeamPronter;
import com.hbm.tileentity.machine.TileEntityICFController;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class RenderICFController extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float f) {
      TileEntityICFController controller = (TileEntityICFController)tile;
      if (controller.laserLength > 0) {
         GL11.glPushMatrix();
         GL11.glTranslated(x + 0.5, y + 0.5, z + 0.5);
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         switch (tile.getBlockMetadata()) {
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

         GL11.glDisable(3553);
         GL11.glPushAttrib(64);
         GL11.glDisable(2896);
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
         BeamPronter.prontBeam(
            Vec3.createVectorHelper(controller.laserLength, 0.0, 0.0),
            BeamPronter.EnumWaveType.SPIRAL,
            BeamPronter.EnumBeamType.SOLID,
            2105376,
            1048576,
            0,
            1,
            0.0F,
            10,
            0.125F
         );
         GL11.glEnable(2896);
         GL11.glPopAttrib();
         GL11.glEnable(3553);
         GL11.glPopMatrix();
      }
   }
}
