package com.hbm.render.tileentity;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.main.ResourceManager;
import com.hbm.render.util.BeamPronter;
import com.hbm.tileentity.turret.TileEntityTurretMaxwell;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class RenderTurretMaxwell extends RenderTurretBase {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float interp) {
      TileEntityTurretMaxwell turret = (TileEntityTurretMaxwell)te;
      Vec3 pos = turret.getHorizontalOffset();
      GL11.glPushMatrix();
      GL11.glTranslated(x + pos.xCoord, y, z + pos.zCoord);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      GL11.glShadeModel(7425);
      this.renderConnectors(turret, true, false, Fluids.NONE);
      this.bindTexture(ResourceManager.turret_base_tex);
      ResourceManager.turret_chekhov.renderPart("Base");
      double yaw = -Math.toDegrees(turret.lastRotationYaw + (turret.rotationYaw - turret.lastRotationYaw) * interp) - 90.0;
      double pitch = Math.toDegrees(turret.lastRotationPitch + (turret.rotationPitch - turret.lastRotationPitch) * interp);
      GL11.glRotated(yaw, 0.0, 1.0, 0.0);
      this.bindTexture(ResourceManager.turret_carriage_ciws_tex);
      ResourceManager.turret_howard.renderPart("Carriage");
      GL11.glTranslated(0.0, 1.5, 0.0);
      GL11.glRotated(pitch, 0.0, 0.0, 1.0);
      GL11.glTranslated(0.0, -1.5, 0.0);
      this.bindTexture(ResourceManager.turret_maxwell_tex);
      ResourceManager.turret_maxwell.renderPart("Microwave");
      if (turret.beam > 0) {
         double length = turret.lastDist - turret.getBarrelLength();
         GL11.glPushMatrix();
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glPushAttrib(64);
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
         GL11.glTranslated(turret.getBarrelLength(), 2.0, 0.0);
         GL11.glShadeModel(7425);
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 1);
         GL11.glAlphaFunc(518, 0.0F);
         GL11.glDisable(3008);
         GL11.glDisable(3553);
         GL11.glDepthMask(false);
         GL11.glDepthMask(true);
         GL11.glEnable(3553);
         GL11.glEnable(3008);
         GL11.glAlphaFunc(516, 0.1F);
         GL11.glDisable(3042);
         GL11.glShadeModel(7424);

         for (int i = 0; i < 8; i++) {
            BeamPronter.prontBeam(
               Vec3.createVectorHelper(length, 0.0, 0.0),
               BeamPronter.EnumWaveType.SPIRAL,
               BeamPronter.EnumBeamType.SOLID,
               2105599,
               2105599,
               (int)(((float)te.getWorldObj().getTotalWorldTime() + interp) * -50.0F + i * 45) % 360,
               (int)(turret.lastDist + 1.0),
               0.375F,
               2,
               0.05F
            );
         }

         GL11.glPopAttrib();
         GL11.glPopMatrix();
      }

      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }
}
