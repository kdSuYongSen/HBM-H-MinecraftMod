package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderFrackingTower extends TileEntitySpecialRenderer {
   public static final ResourceLocation pipe_tex = new ResourceLocation("hbm", "textures/blocks/pipe_silver.png");

   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.fracking_tower_tex);
      ResourceManager.fracking_tower.renderAll();
      GL11.glShadeModel(7424);
      GL11.glTranslated(0.0, 0.5, 0.0);
      this.bindTexture(pipe_tex);
      ResourceManager.pipe_neo.renderPart("pX");
      ResourceManager.pipe_neo.renderPart("nX");
      ResourceManager.pipe_neo.renderPart("pZ");
      ResourceManager.pipe_neo.renderPart("nZ");
      GL11.glEnable(2884);
      GL11.glPopMatrix();
   }
}
