// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/tileentity/RenderTurretBrandon.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.tileentity;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.main.ResourceManager;
import com.hbm.hashup.space.tileentity.turret.TileEntityTurretBrandon;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;
import com.hbm.render.tileentity.RenderTurretBase;
import com.hbm.hashup.space.content.SpaceResources;

public class RenderTurretBrandon extends RenderTurretBase {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float interp) {
      TileEntityTurretBrandon turret = (TileEntityTurretBrandon)te;
      Vec3 pos = turret.getHorizontalOffset();
      GL11.glPushMatrix();
      GL11.glTranslated(x + pos.xCoord, y, z + pos.zCoord);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      GL11.glShadeModel(7425);
      this.renderConnectors(turret, true, false, Fluids.NONE);
      this.bindTexture(ResourceManager.turret_base_tex);
      ResourceManager.turret_chekhov.renderPart("Base");
      double pitch = Math.toDegrees(turret.lastRotationPitch + (turret.rotationPitch - turret.lastRotationPitch) * interp);
      GL11.glTranslated(0.0, 1.5, 0.0);
      GL11.glRotated(pitch, 0.0, 0.0, 1.0);
      GL11.glTranslated(0.0, -1.5, 0.0);
      this.bindTexture(SpaceResources.turret_brandon_tex);
      SpaceResources.turret_brandon.renderPart("Launcher");
      this.bindTexture(SpaceResources.brandon_explosive);
      SpaceResources.turret_brandon.renderPart("Barrel");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }
}
