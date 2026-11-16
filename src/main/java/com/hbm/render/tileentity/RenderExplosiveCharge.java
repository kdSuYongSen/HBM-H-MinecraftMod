package com.hbm.render.tileentity;

import com.hbm.tileentity.bomb.TileEntityCharge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderExplosiveCharge extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y + 0.5, z + 0.5);
      switch (tile.getBlockMetadata()) {
         case 0:
            GL11.glRotated(180.0, 0.0, 0.0, 1.0);
         case 1:
         default:
            break;
         case 2:
            GL11.glRotated(90.0, 0.0, 1.0, 0.0);
            GL11.glRotated(-90.0, 0.0, 0.0, 1.0);
            break;
         case 3:
            GL11.glRotated(-90.0, 0.0, 1.0, 0.0);
            GL11.glRotated(-90.0, 0.0, 0.0, 1.0);
            break;
         case 4:
            GL11.glRotated(180.0, 0.0, 1.0, 0.0);
            GL11.glRotated(-90.0, 0.0, 0.0, 1.0);
            break;
         case 5:
            GL11.glRotated(-90.0, 0.0, 0.0, 1.0);
      }

      TileEntityCharge charge = (TileEntityCharge)tile;
      String text = charge.getMinutes() + ":" + charge.getSeconds();
      FontRenderer font = Minecraft.getMinecraft().fontRenderer;
      GL11.glEnable(32826);
      float f3 = 0.0125F;
      GL11.glTranslatef(-0.05F, -0.185F, 0.15F);
      GL11.glScalef(f3, -f3, f3);
      GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
      GL11.glDepthMask(false);
      font.drawString(text, 0, 0, 65280);
      GL11.glDepthMask(true);
      GL11.glDisable(32826);
      GL11.glPopMatrix();
   }
}
