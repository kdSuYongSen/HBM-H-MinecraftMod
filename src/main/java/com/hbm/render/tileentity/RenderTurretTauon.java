package com.hbm.render.tileentity;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.main.ResourceManager;
import com.hbm.render.util.BeamPronter;
import com.hbm.tileentity.turret.TileEntityTurretTauon;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class RenderTurretTauon extends RenderTurretBase {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float interp) {
      TileEntityTurretTauon turret = (TileEntityTurretTauon)te;
      Vec3 off = turret.getHorizontalOffset();
      GL11.glPushMatrix();
      GL11.glTranslated(x + off.xCoord, y, z + off.zCoord);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      GL11.glShadeModel(7425);
      this.renderConnectors(turret, true, false, Fluids.NONE);
      this.bindTexture(ResourceManager.turret_base_tex);
      ResourceManager.turret_chekhov.renderPart("Base");
      double yaw = -Math.toDegrees(turret.lastRotationYaw + (turret.rotationYaw - turret.lastRotationYaw) * interp) - 90.0;
      double pitch = Math.toDegrees(turret.lastRotationPitch + (turret.rotationPitch - turret.lastRotationPitch) * interp);
      GL11.glRotated(yaw, 0.0, 1.0, 0.0);
      this.bindTexture(ResourceManager.turret_carriage_tex);
      ResourceManager.turret_chekhov.renderPart("Carriage");
      GL11.glTranslated(0.0, 1.5, 0.0);
      GL11.glRotated(pitch, 0.0, 0.0, 1.0);
      GL11.glTranslated(0.0, -1.5, 0.0);
      this.bindTexture(ResourceManager.turret_tauon_tex);
      ResourceManager.turret_tauon.renderPart("Cannon");
      if (turret.beam > 0) {
         GL11.glPushMatrix();
         GL11.glPushAttrib(64);
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
         GL11.glTranslated(0.0, 1.5, 0.0);
         BeamPronter.prontBeam(
            Vec3.createVectorHelper(turret.lastDist, 0.0, 0.0),
            BeamPronter.EnumWaveType.RANDOM,
            BeamPronter.EnumBeamType.LINE,
            16753152,
            16764928,
            (int)te.getWorldObj().getTotalWorldTime() / 5 % 360,
            (int)turret.lastDist + 1,
            0.1F,
            0,
            0.0F
         );
         GL11.glPopAttrib();
         GL11.glPopMatrix();
      }

      float rot = turret.lastSpin + (turret.spin - turret.lastSpin) * interp;
      GL11.glTranslated(0.0, 1.375, 0.0);
      GL11.glRotated(rot, -1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -1.375, 0.0);
      ResourceManager.turret_tauon.renderPart("Rotor");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }
}
