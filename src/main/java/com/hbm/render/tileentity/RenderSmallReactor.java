package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.machine.TileEntityReactorResearch;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderSmallReactor extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
      TileEntityReactorResearch reactor = (TileEntityReactorResearch)tileEntity;
      this.bindTexture(ResourceManager.reactor_small_base_tex);
      ResourceManager.reactor_small_base.renderAll();
      double level = reactor.lastLevel + (reactor.level - reactor.lastLevel) * f;
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, level, 0.0);
      this.bindTexture(ResourceManager.reactor_small_rods_tex);
      ResourceManager.reactor_small_rods.renderAll();
      GL11.glPopMatrix();
      if (reactor.totalFlux > 10 && reactor.isSubmerged()) {
         GL11.glDisable(3553);
         GL11.glEnable(3042);
         GL11.glDisable(2896);
         GL11.glBlendFunc(770, 1);
         GL11.glDisable(3008);
         Tessellator tess = Tessellator.instance;

         for (double d = 0.285; d < 0.7; d += 0.025) {
            tess.startDrawingQuads();
            tess.setColorRGBA_F(0.4F, 0.9F, 1.0F, 0.025F + (float)(Math.random() * 0.015F) + 0.125F * reactor.totalFlux / 1000.0F);
            double top = 1.375;
            double bottom = 1.375;
            tess.addVertex(d, bottom - d, -d);
            tess.addVertex(d, top + d, -d);
            tess.addVertex(d, top + d, d);
            tess.addVertex(d, bottom - d, d);
            tess.addVertex(-d, bottom - d, -d);
            tess.addVertex(-d, top + d, -d);
            tess.addVertex(-d, top + d, d);
            tess.addVertex(-d, bottom - d, d);
            tess.addVertex(-d, bottom - d, d);
            tess.addVertex(-d, top + d, d);
            tess.addVertex(d, top + d, d);
            tess.addVertex(d, bottom - d, d);
            tess.addVertex(-d, bottom - d, -d);
            tess.addVertex(-d, top + d, -d);
            tess.addVertex(d, top + d, -d);
            tess.addVertex(d, bottom - d, -d);
            tess.addVertex(-d, top + d, -d);
            tess.addVertex(-d, top + d, d);
            tess.addVertex(d, top + d, d);
            tess.addVertex(d, top + d, -d);
            tess.addVertex(-d, bottom - d, -d);
            tess.addVertex(-d, bottom - d, d);
            tess.addVertex(d, bottom - d, d);
            tess.addVertex(d, bottom - d, -d);
            tess.draw();
         }

         GL11.glEnable(2896);
         GL11.glDisable(3042);
         GL11.glEnable(3553);
         GL11.glEnable(3008);
      }

      GL11.glEnable(2884);
      GL11.glPopMatrix();
   }
}
