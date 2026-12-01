// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/tileentity/RenderAntimatter.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.hashup.space.render.util.SpaceBeamPronter;
import com.hbm.hashup.space.tileentity.bomb.TileEntityAntimatter;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;
import com.hbm.hashup.space.content.SpaceResources;

public class RenderAntimatter extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float f) {
      TileEntityAntimatter amat = (TileEntityAntimatter)te;
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      switch (te.getBlockMetadata()) {
         case 2:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 5:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
      }

      double scale = 0.1;
      if (amat.hasAmatCore()) {
         GL11.glDisable(3553);
         int c = 65793;
         GL11.glColor3ub((byte)((c & 0xFF0000) >> 16), (byte)((c & 0xFF00) >> 8), (byte)(c & 0xFF));
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 2.4 + Math.sin(((float)te.getWorldObj().getTotalWorldTime() + f) * 0.1 % (Math.PI * 2)) * 0.125 * scale, 0.0);
         GL11.glScaled(scale, scale, scale);
         ResourceManager.sphere_uv.renderAll();
         GL11.glPopMatrix();
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glEnable(3553);
      }

      GL11.glShadeModel(7425);
      this.bindTexture(SpaceResources.Antimatter_tex);
      SpaceResources.Antimatter.renderAll();
      if (amat.hasAmatCore()) {
         GL11.glTranslated(0.0, 1.0, 0.0);
         SpaceBeamPronter.prontBeam(
            Vec3.createVectorHelper(0.0, 2.5, 0.0),
            SpaceBeamPronter.EnumWaveType.SPIRAL,
            SpaceBeamPronter.EnumBeamType.SOLID,
            1052704,
            1052704,
            0,
            1,
            0.0F,
            6,
            (float)scale * 0.1F,
            0.5F
         );
         SpaceBeamPronter.prontBeam(
            Vec3.createVectorHelper(0.0, 2.5, 0.0),
            SpaceBeamPronter.EnumWaveType.RANDOM,
            SpaceBeamPronter.EnumBeamType.SOLID,
            2105440,
            2105440,
            (int)(te.getWorldObj().getTotalWorldTime() / 2L) % 1000,
            6,
            (float)scale,
            2,
            0.0625F * (float)scale,
            0.5F
         );
         SpaceBeamPronter.prontBeam(
            Vec3.createVectorHelper(0.0, 2.5, 0.0),
            SpaceBeamPronter.EnumWaveType.RANDOM,
            SpaceBeamPronter.EnumBeamType.SOLID,
            2105440,
            2105440,
            (int)(te.getWorldObj().getTotalWorldTime() / 4L) % 1000,
            6,
            (float)scale,
            2,
            0.0625F * (float)scale,
            0.5F
         );
      }

      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }
}
