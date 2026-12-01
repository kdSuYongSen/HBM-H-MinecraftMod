// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/tileentity/RenderVol2.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.tileentity;

import com.hbm.hashup.space.blocks.BlockVolcanoV2;
import com.hbm.hashup.space.render.util.SpaceBeamPronter;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class RenderVol2 extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      switch (tileEntity.getBlockMetadata()) {
         case 0:
            GL11.glTranslated(0.0, 0.5, -0.5);
            GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
            break;
         case 1:
            GL11.glTranslated(0.0, 0.5, 0.5);
            GL11.glRotatef(90.0F, -1.0F, 0.0F, 0.0F);
            break;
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

      GL11.glTranslated(0.0, 0.5, 0.5);
      BlockVolcanoV2.TileEntityLightningVolcano emitter = (BlockVolcanoV2.TileEntityLightningVolcano)tileEntity;
      float scale = emitter.flashd * 1.0F;
      float alphad = 1.0F - Math.min(1.0F, scale / 110.0F);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 771);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, alphad);
      if (emitter.chargetime == 0) {
         SpaceBeamPronter.prontBeam(
            Vec3.createVectorHelper(0.0, 0.0, -100.0F - scale),
            SpaceBeamPronter.EnumWaveType.SPIRAL,
            SpaceBeamPronter.EnumBeamType.SOLID,
            1052704,
            1052704,
            0,
            8,
            0.0F,
            6,
            3.0F * alphad,
            alphad * 2.0F
         );
         SpaceBeamPronter.prontBeam(
            Vec3.createVectorHelper(0.0, 0.0, -100.0F - scale),
            SpaceBeamPronter.EnumWaveType.RANDOM,
            SpaceBeamPronter.EnumBeamType.SOLID,
            2105440,
            2105440,
            (int)(emitter.getWorldObj().getTotalWorldTime() / 2L) % 1000,
            26,
            3.0F,
            2,
            0.125F,
            0.5F * alphad
         );
         SpaceBeamPronter.prontBeam(
            Vec3.createVectorHelper(0.0, 0.0, -100.0F - scale),
            SpaceBeamPronter.EnumWaveType.RANDOM,
            SpaceBeamPronter.EnumBeamType.SOLID,
            2105440,
            2105440,
            (int)(emitter.getWorldObj().getTotalWorldTime() / 4L) % 1000,
            26,
            3.0F,
            2,
            0.125F,
            0.5F * alphad
         );
      }

      GL11.glDisable(3042);
      GL11.glEnable(2896);
      GL11.glPopMatrix();
   }
}
