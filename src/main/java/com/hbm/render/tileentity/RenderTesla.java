package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.render.util.BeamPronter;
import com.hbm.tileentity.machine.TileEntityTesla;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class RenderTesla extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
      this.bindTexture(ResourceManager.tesla_tex);
      ResourceManager.tesla.renderAll();
      GL11.glEnable(2884);
      TileEntityTesla tesla = (TileEntityTesla)tileEntity;
      double sx = tesla.xCoord + 0.5;
      double sy = tesla.yCoord + TileEntityTesla.offset;
      double sz = tesla.zCoord + 0.5;
      GL11.glTranslated(0.0, TileEntityTesla.offset, 0.0);

      for (double[] target : tesla.targets) {
         double length = Math.sqrt(Math.pow(target[0] - sx, 2.0) + Math.pow(target[1] - sy, 2.0) + Math.pow(target[2] - sz, 2.0));
         BeamPronter.prontBeam(
            Vec3.createVectorHelper(-target[0] + sx, target[1] - sy, -target[2] + sz),
            BeamPronter.EnumWaveType.RANDOM,
            BeamPronter.EnumBeamType.SOLID,
            4210752,
            4210752,
            (int)tileEntity.getWorldObj().getTotalWorldTime() % 1000 + 1,
            (int)(length * 5.0),
            0.125F,
            2,
            0.03125F
         );
      }

      GL11.glPopMatrix();
   }
}
