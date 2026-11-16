package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.machine.TileEntityMachineCyclotron;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderCyclotron extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.cyclotron_tex);
      ResourceManager.cyclotron.renderPart("Body");
      GL11.glShadeModel(7424);
      TileEntityMachineCyclotron cyc = (TileEntityMachineCyclotron)tileEntity;
      boolean plugged = true;
      if (cyc.getPlug(0)) {
         this.bindTexture(ResourceManager.cyclotron_ashes_filled);
      } else {
         this.bindTexture(ResourceManager.cyclotron_ashes);
         plugged = false;
      }

      ResourceManager.cyclotron.renderPart("B1");
      if (cyc.getPlug(1)) {
         this.bindTexture(ResourceManager.cyclotron_book_filled);
      } else {
         this.bindTexture(ResourceManager.cyclotron_book);
         plugged = false;
      }

      ResourceManager.cyclotron.renderPart("B2");
      if (cyc.getPlug(2)) {
         this.bindTexture(ResourceManager.cyclotron_gavel_filled);
      } else {
         this.bindTexture(ResourceManager.cyclotron_gavel);
         plugged = false;
      }

      ResourceManager.cyclotron.renderPart("B3");
      if (cyc.getPlug(3)) {
         this.bindTexture(ResourceManager.cyclotron_coin_filled);
      } else {
         this.bindTexture(ResourceManager.cyclotron_coin);
         plugged = false;
      }

      ResourceManager.cyclotron.renderPart("B4");
      if (plugged) {
         GL11.glPushMatrix();
         RenderHelper.enableStandardItemLighting();
         GL11.glRotated(System.currentTimeMillis() * 0.025 % 360.0, 0.0, 1.0, 0.0);
         GL11.glEnable(3042);
         GL11.glDisable(2896);
         GL11.glBlendFunc(770, 1);
         GL11.glDisable(3008);
         String msg = "plures necat crapula quam gladius";
         GL11.glTranslated(0.0, 2.0, 0.0);
         GL11.glRotated(180.0, 1.0, 0.0, 0.0);
         float rot = 0.0F;

         for (char c : msg.toCharArray()) {
            GL11.glPushMatrix();
            GL11.glRotatef(rot, 0.0F, 1.0F, 0.0F);
            rot -= Minecraft.getMinecraft().fontRenderer.getCharWidth(c) * 2.0F;
            GL11.glTranslated(2.75, 0.0, 0.0);
            GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
            float scale = 0.1F;
            GL11.glScalef(scale, scale, scale);
            GL11.glDisable(2884);
            Minecraft.getMinecraft().standardGalacticFontRenderer.drawString(String.valueOf(c), 0, 0, 6291552);
            GL11.glEnable(2884);
            GL11.glPopMatrix();
         }

         GL11.glEnable(2896);
         GL11.glDisable(3042);
         GL11.glEnable(3553);
         GL11.glPopMatrix();
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         RenderHelper.enableStandardItemLighting();
      }

      GL11.glEnable(2884);
      GL11.glPopMatrix();
   }
}
