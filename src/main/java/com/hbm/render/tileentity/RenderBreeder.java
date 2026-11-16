package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.render.util.RenderSparks;
import com.hbm.tileentity.machine.TileEntityMachineReactorBreeding;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderBreeder extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      switch (tile.getBlockMetadata() - 10) {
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

      TileEntityMachineReactorBreeding breeder = (TileEntityMachineReactorBreeding)tile;
      if (breeder.progress > 0.0F) {
         for (int i = 0; i < 3; i++) {
            GL11.glPushMatrix();
            GL11.glRotatef((float)(Math.PI * i), 0.0F, 1.0F, 0.0F);
            RenderSparks.renderSpark((int)(System.currentTimeMillis() % 10000L / 100L + i), 0.0, 1.5625, 0.0, 0.15F, 3, 4, 65280, 16777215);
            GL11.glPopMatrix();
         }
      }

      this.bindTexture(ResourceManager.breeder_tex);
      GL11.glShadeModel(7425);
      ResourceManager.breeder.renderAll();
      GL11.glShadeModel(7424);
      GL11.glEnable(2884);
      GL11.glPopMatrix();
   }
}
