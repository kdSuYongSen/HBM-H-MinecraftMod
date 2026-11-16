package com.hbm.render.tileentity;

import com.hbm.items.machine.ItemFELCrystal;
import com.hbm.main.ResourceManager;
import com.hbm.render.util.BeamPronter;
import com.hbm.tileentity.machine.TileEntityFEL;
import java.awt.Color;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class RenderFEL extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      switch (tileEntity.getBlockMetadata() - 10) {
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

      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.fel_tex);
      ResourceManager.fel.renderAll();
      GL11.glShadeModel(7424);
      TileEntityFEL fel = (TileEntityFEL)tileEntity;
      int color = 16777215;
      if (fel.mode.renderedBeamColor == 0) {
         color = Color.HSBtoRGB((float)fel.getWorldObj().getTotalWorldTime() / 50.0F, 0.5F, 0.1F) & 16777215;
      } else {
         color = fel.mode.renderedBeamColor;
      }

      int length = fel.distance - 3;
      GL11.glTranslated(0.0, 1.5, -1.5);
      if (fel.power > 1250.0 * Math.pow(2.0, fel.mode.ordinal()) && fel.isOn && fel.mode != ItemFELCrystal.EnumWavelengths.NULL && length > 0) {
         BeamPronter.prontBeamwithDepth(
            Vec3.createVectorHelper(0.0, 0.0, -length - 1),
            BeamPronter.EnumWaveType.SPIRAL,
            BeamPronter.EnumBeamType.SOLID,
            color,
            color,
            0,
            1,
            0.0F,
            2,
            0.0625F
         );
         BeamPronter.prontBeamwithDepth(
            Vec3.createVectorHelper(0.0, 0.0, -length - 1),
            BeamPronter.EnumWaveType.RANDOM,
            BeamPronter.EnumBeamType.SOLID,
            color,
            color,
            (int)(tileEntity.getWorldObj().getTotalWorldTime() % 1000L / 2L),
            length / 2 + 1,
            0.0625F,
            2,
            0.0625F
         );
      }

      GL11.glPopMatrix();
   }
}
