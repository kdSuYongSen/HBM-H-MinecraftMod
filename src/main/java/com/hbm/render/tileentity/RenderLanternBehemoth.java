package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.deco.TileEntityLanternBehemoth;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderLanternBehemoth extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      TileEntityLanternBehemoth lantern = (TileEntityLanternBehemoth)tile;
      if (lantern.isBroken) {
         GL11.glRotated(5.0, 1.0, 0.0, 0.0);
         GL11.glRotated(10.0, 0.0, 0.0, 1.0);
      }

      this.bindTexture(ResourceManager.lantern_rusty_tex);
      ResourceManager.lantern.renderPart("Lantern");
      GL11.glPushMatrix();
      GL11.glDisable(3553);
      GL11.glPushAttrib(64);
      GL11.glDisable(2896);
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
      if (lantern.isBroken) {
         float mult = (float)(Math.sin(System.currentTimeMillis() / 200.0) / 2.0 + 0.5);
         GL11.glColor3f(1.0F * mult, 0.0F, 0.0F);
      } else {
         float mult = (float)(Math.sin(System.currentTimeMillis() / 200.0) / 2.0 + 0.5) * 0.5F + 0.5F;
         GL11.glColor3f(0.0F, 1.0F * mult, 0.0F);
      }

      ResourceManager.lantern.renderPart("Light");
      GL11.glColor3f(1.0F, 1.0F, 1.0F);
      GL11.glEnable(2896);
      GL11.glPopAttrib();
      GL11.glEnable(3553);
      GL11.glPopMatrix();
      GL11.glPopMatrix();
   }
}
