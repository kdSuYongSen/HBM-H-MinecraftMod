// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/tileentity/RenderAtmosphericCompressor.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.hashup.space.tileentity.machine.TileEntityAtmosphericCompressor;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;
import com.hbm.hashup.space.content.SpaceResources;

public class RenderAtmosphericCompressor extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.0, y, z + 0.0);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
      TileEntityAtmosphericCompressor atmo = (TileEntityAtmosphericCompressor)tileEntity;
      switch (tileEntity.getBlockMetadata() - 10) {
         case 2:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(0.0F, 0.0F, -1.0F);
            break;
         case 3:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(1.0F, 0.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glTranslatef(1.0F, 0.0F, -1.0F);
            break;
         case 5:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
      }

      GL11.glShadeModel(7425);
      this.bindTexture(SpaceResources.atmo_vent_tex);
      SpaceResources.atmo_vent.renderPart("Body_Cylinder");
      float rot = atmo.prevRot + (atmo.rot - atmo.prevRot) * f;
      GL11.glTranslated(-0.19, 0.0, 0.19);
      GL11.glRotated(rot, 0.0, -1.0, 0.0);
      GL11.glTranslated(0.19, 0.0, -0.19);
      SpaceResources.atmo_vent.renderPart("Fan_Cylinder.001");
      GL11.glPopMatrix();
   }
}
