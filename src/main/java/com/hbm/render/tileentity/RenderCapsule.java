package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderCapsule extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float i) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glTranslatef(0.0F, -0.25F, 0.0F);
      GL11.glRotatef(-25.0F, 0.0F, 1.0F, 0.0F);
      GL11.glRotatef(15.0F, 0.0F, 0.0F, 1.0F);
      if (te.getBlockMetadata() == 3) {
         this.bindTexture(ResourceManager.soyuz_lander_rust_tex);
      } else {
         this.bindTexture(ResourceManager.soyuz_lander_tex);
      }

      GL11.glEnable(2884);
      GL11.glShadeModel(7425);
      ResourceManager.soyuz_lander.renderPart("Capsule");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }
}
