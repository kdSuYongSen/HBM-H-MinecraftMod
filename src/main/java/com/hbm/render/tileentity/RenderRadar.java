package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.machine.TileEntityMachineRadarNT;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderRadar extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
      this.bindTexture(ResourceManager.radar_base_tex);
      ResourceManager.radar.renderPart("Base");
      TileEntityMachineRadarNT radar = (TileEntityMachineRadarNT)tileEntity;
      GL11.glRotatef(radar.prevRotation + (radar.rotation - radar.prevRotation) * f, 0.0F, -1.0F, 0.0F);
      GL11.glTranslated(-0.125, 0.0, 0.0);
      this.bindTexture(ResourceManager.radar_dish_tex);
      ResourceManager.radar.renderPart("Dish");
      GL11.glPopMatrix();
   }
}
