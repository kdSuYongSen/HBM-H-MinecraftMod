package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.machine.TileEntityMachineRadGen;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import org.lwjgl.opengl.GL11;

public class RenderRadGen extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      TileEntityMachineRadGen radgen = (TileEntityMachineRadGen)tileEntity;
      switch (tileEntity.getBlockMetadata() - 10) {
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

      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.radgen_tex);
      ResourceManager.radgen.renderPart("Base");
      GL11.glPushMatrix();
      if (radgen.isOn) {
         GL11.glTranslated(0.0, 1.5, 0.0);
         GL11.glRotatef((float)(System.currentTimeMillis() % 3600L) * -0.1F, 1.0F, 0.0F, 0.0F);
         GL11.glTranslated(0.0, -1.5, 0.0);
      }

      ResourceManager.radgen.renderPart("Rotor");
      GL11.glPopMatrix();
      GL11.glDisable(3553);
      GL11.glPushAttrib(64);
      GL11.glDisable(2896);
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
      if (radgen.isOn) {
         GL11.glColor3f(0.0F, 1.0F, 0.0F);
      } else {
         GL11.glColor3f(0.0F, 0.1F, 0.0F);
      }

      ResourceManager.radgen.renderPart("Light");
      GL11.glColor3f(1.0F, 1.0F, 1.0F);
      GL11.glEnable(2896);
      GL11.glPopAttrib();
      int brightness = radgen.getWorldObj()
         .getLightBrightnessForSkyBlocks(
            MathHelper.floor_double(radgen.xCoord), MathHelper.floor_double(radgen.yCoord), MathHelper.floor_double(radgen.zCoord), 0
         );
      int lX = brightness % 65536;
      int lY = brightness / 65536;
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lX / 1.0F, lY / 1.0F);
      GL11.glEnable(3042);
      GL11.glAlphaFunc(516, 0.0F);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDepthMask(false);
      GL11.glColor4f(0.5F, 0.75F, 1.0F, 0.3F);
      ResourceManager.radgen.renderPart("Glass");
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDepthMask(true);
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glDisable(3042);
      GL11.glEnable(3553);
      ResourceManager.radgen.renderPart("Glass");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }
}
