package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.render.util.BeamPronter;
import com.hbm.tileentity.machine.storage.TileEntityMachineOrbus;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class RenderOrbus extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float interp) {
      TileEntityMachineOrbus orbus = (TileEntityMachineOrbus)te;
      GL11.glPushMatrix();
      GL11.glTranslated(x, y, z);
      switch (te.getBlockMetadata() - 10) {
         case 2:
            GL11.glTranslated(1.0, 0.0, 1.0);
            break;
         case 3:
            GL11.glTranslated(0.0, 0.0, 0.0);
            break;
         case 4:
            GL11.glTranslated(1.0, 0.0, 0.0);
            break;
         case 5:
            GL11.glTranslated(0.0, 0.0, 1.0);
      }

      double scale = (double)orbus.tank.getFill() / orbus.tank.getMaxFill();
      if (orbus.tank.getFill() > 0) {
         GL11.glDisable(2896);
         GL11.glDisable(3553);
         int c = orbus.tank.getTankType().getColor();
         GL11.glColor3ub((byte)((c & 0xFF0000) >> 16), (byte)((c & 0xFF00) >> 8), (byte)(c & 0xFF));
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 2.5 + Math.sin(((float)te.getWorldObj().getTotalWorldTime() + interp) * 0.1 % (Math.PI * 2)) * 0.125 * scale, 0.0);
         GL11.glScaled(scale, scale, scale);
         ResourceManager.sphere_uv.renderAll();
         GL11.glPopMatrix();
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glEnable(3553);
      }

      GL11.glEnable(2896);
      GL11.glEnable(2884);
      this.bindTexture(ResourceManager.orbus_tex);
      GL11.glShadeModel(7425);
      ResourceManager.orbus.renderAll();
      GL11.glShadeModel(7424);
      if (orbus.tank.getFill() > 0) {
         GL11.glTranslated(0.0, 1.0, 0.0);
         BeamPronter.prontBeam(
            Vec3.createVectorHelper(0.0, 3.0, 0.0),
            BeamPronter.EnumWaveType.SPIRAL,
            BeamPronter.EnumBeamType.SOLID,
            1052704,
            1052704,
            0,
            1,
            0.0F,
            6,
            (float)scale * 0.5F
         );
         BeamPronter.prontBeam(
            Vec3.createVectorHelper(0.0, 3.0, 0.0),
            BeamPronter.EnumWaveType.RANDOM,
            BeamPronter.EnumBeamType.SOLID,
            2105440,
            2105440,
            (int)(te.getWorldObj().getTotalWorldTime() / 2L) % 1000,
            6,
            (float)scale,
            2,
            0.0625F * (float)scale
         );
         BeamPronter.prontBeam(
            Vec3.createVectorHelper(0.0, 3.0, 0.0),
            BeamPronter.EnumWaveType.RANDOM,
            BeamPronter.EnumBeamType.SOLID,
            2105440,
            2105440,
            (int)(te.getWorldObj().getTotalWorldTime() / 4L) % 1000,
            6,
            (float)scale,
            2,
            0.0625F * (float)scale
         );
      }

      GL11.glPopMatrix();
   }
}
