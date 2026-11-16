package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.turret.TileEntityTurretArty;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class RenderTurretArty extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float interp) {
      TileEntityTurretArty turret = (TileEntityTurretArty)te;
      Vec3 pos = turret.getHorizontalOffset();
      GL11.glPushMatrix();
      GL11.glTranslated(x + pos.xCoord, y, z + pos.zCoord);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.turret_arty_tex);
      ResourceManager.turret_arty.renderPart("Base");
      double yaw = -Math.toDegrees(turret.lastRotationYaw + (turret.rotationYaw - turret.lastRotationYaw) * interp) - 90.0;
      double pitch = Math.toDegrees(turret.lastRotationPitch + (turret.rotationPitch - turret.lastRotationPitch) * interp);
      GL11.glRotated(yaw - 90.0, 0.0, 1.0, 0.0);
      ResourceManager.turret_arty.renderPart("Carriage");
      GL11.glTranslated(0.0, 3.0, 0.0);
      GL11.glRotated(pitch, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -3.0, 0.0);
      ResourceManager.turret_arty.renderPart("Cannon");
      double barrel = turret.lastBarrelPos + (turret.barrelPos - turret.lastBarrelPos) * interp;
      double length = 2.5;
      GL11.glTranslated(0.0, 0.0, barrel * length);
      ResourceManager.turret_arty.renderPart("Barrel");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }
}
