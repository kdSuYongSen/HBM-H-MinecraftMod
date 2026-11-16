package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.machine.TileEntityFurnaceIron;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderFurnaceIron extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      switch (tileEntity.getBlockMetadata() - 10) {
         case 2:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 5:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      }

      GL11.glTranslated(-0.5, 0.0, -0.5);
      TileEntityFurnaceIron furnace = (TileEntityFurnaceIron)tileEntity;
      this.bindTexture(ResourceManager.furnace_iron_tex);
      ResourceManager.furnace_iron.renderPart("Main");
      if (furnace.wasOn) {
         GL11.glPushMatrix();
         GL11.glPushAttrib(64);
         GL11.glDisable(2896);
         GL11.glDisable(2884);
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
         ResourceManager.furnace_iron.renderPart("On");
         GL11.glEnable(2896);
         GL11.glPopAttrib();
         GL11.glPopMatrix();
      } else {
         ResourceManager.furnace_iron.renderPart("Off");
      }

      GL11.glPopMatrix();
   }
}
