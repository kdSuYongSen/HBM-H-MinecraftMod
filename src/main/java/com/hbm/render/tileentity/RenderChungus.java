package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.machine.TileEntityChungus;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderChungus extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      switch (tile.getBlockMetadata() - 10) {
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

      TileEntityChungus turbine = (TileEntityChungus)tile;
      GL11.glTranslated(0.0, 0.0, -3.0);
      this.bindTexture(ResourceManager.chungus_tex);
      GL11.glShadeModel(7425);
      ResourceManager.chungus.renderPart("Body");
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, 4.5);
      GL11.glRotatef(15 - (turbine.tanks[0].getTankType().ordinal() - 2) * 10, 1.0F, 0.0F, 0.0F);
      GL11.glTranslated(0.0, 0.0, -4.5);
      ResourceManager.chungus.renderPart("Lever");
      GL11.glPopMatrix();
      GL11.glTranslated(0.0, 2.5, 0.0);
      GL11.glRotatef(turbine.lastRotor + (turbine.rotor - turbine.lastRotor) * f, 0.0F, 0.0F, -1.0F);
      GL11.glTranslated(0.0, -2.5, 0.0);
      ResourceManager.chungus.renderPart("Blades");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }
}
