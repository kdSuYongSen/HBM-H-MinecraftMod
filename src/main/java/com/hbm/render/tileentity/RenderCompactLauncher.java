package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.render.util.MissileMultipart;
import com.hbm.render.util.MissilePronter;
import com.hbm.tileentity.bomb.TileEntityCompactLauncher;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderCompactLauncher extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity tileentity, double x, double y, double z, float p_147500_8_) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x + 0.5F, (float)y, (float)z + 0.5F);
      GL11.glEnable(2884);
      this.bindTexture(ResourceManager.compact_launcher_tex);
      ResourceManager.compact_launcher.renderAll();
      TileEntityCompactLauncher launcher = (TileEntityCompactLauncher)tileentity;
      GL11.glTranslatef(0.0F, 1.0625F, 0.0F);
      GL11.glPushMatrix();
      if (launcher.load != null) {
         MissilePronter.prontMissile(MissileMultipart.loadFromStruct(launcher.load), Minecraft.getMinecraft().getTextureManager());
      }

      GL11.glPopMatrix();
      GL11.glPopMatrix();
   }
}
