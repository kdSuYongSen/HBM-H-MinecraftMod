package com.hbm.render.tileentity;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.main.ResourceManager;
import com.hbm.tileentity.turret.TileEntityTurretChekhov;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class RenderTurretFriendly extends RenderTurretBase {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float interp) {
      TileEntityTurretChekhov turret = (TileEntityTurretChekhov)te;
      Vec3 pos = turret.getHorizontalOffset();
      GL11.glPushMatrix();
      GL11.glTranslated(x + pos.xCoord, y, z + pos.zCoord);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      GL11.glShadeModel(7425);
      this.renderConnectors(turret, true, false, Fluids.NONE);
      this.bindTexture(ResourceManager.turret_base_friendly_tex);
      ResourceManager.turret_chekhov.renderPart("Base");
      double yaw = -Math.toDegrees(turret.lastRotationYaw + (turret.rotationYaw - turret.lastRotationYaw) * interp) - 90.0;
      double pitch = Math.toDegrees(turret.lastRotationPitch + (turret.rotationPitch - turret.lastRotationPitch) * interp);
      GL11.glRotated(yaw, 0.0, 1.0, 0.0);
      this.bindTexture(ResourceManager.turret_carriage_friendly_tex);
      ResourceManager.turret_chekhov.renderPart("Carriage");
      GL11.glTranslated(0.0, 1.5, 0.0);
      GL11.glRotated(pitch, 0.0, 0.0, 1.0);
      GL11.glTranslated(0.0, -1.5, 0.0);
      this.bindTexture(ResourceManager.turret_chekhov_tex);
      ResourceManager.turret_chekhov.renderPart("Body");
      float rot = turret.lastSpin + (turret.spin - turret.lastSpin) * interp;
      GL11.glTranslated(0.0, 1.5, 0.0);
      GL11.glRotated(rot, -1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -1.5, 0.0);
      this.bindTexture(ResourceManager.turret_chekhov_barrels_tex);
      ResourceManager.turret_chekhov.renderPart("Barrels");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }
}
