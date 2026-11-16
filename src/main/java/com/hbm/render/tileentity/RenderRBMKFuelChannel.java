package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKRod;
import com.hbm.util.ColorUtil;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class RenderRBMKFuelChannel extends TileEntitySpecialRenderer {
   private static final ResourceLocation texture_rods = new ResourceLocation("hbm:textures/blocks/rbmk/rbmk_element_fuel.png");

   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float i) {
      boolean hasRod = false;
      boolean cherenkov = false;
      int color = 0;
      if (te instanceof TileEntityRBMKRod) {
         TileEntityRBMKRod rod = (TileEntityRBMKRod)te;
         if (rod.hasRod) {
            hasRod = true;
         }

         if (rod.fluxQuantity > 5.0) {
            cherenkov = true;
         }

         color = rod.rodColor;
      }

      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      int offset = 1;

      for (int o = 1; o < 16 && te.getWorldObj().getBlock(te.xCoord, te.yCoord + o, te.zCoord) == te.getBlockType(); o++) {
         offset = o;
         int meta = te.getWorldObj().getBlockMetadata(te.xCoord, te.yCoord + o, te.zCoord);
         if (meta > 5 && meta < 12) {
            break;
         }
      }

      GL11.glEnable(2896);
      GL11.glEnable(2884);
      if (hasRod) {
         GL11.glPushMatrix();
         this.bindTexture(texture_rods);
         GL11.glColor3f(ColorUtil.fr(color), ColorUtil.fg(color), ColorUtil.fb(color));

         for (int j = 0; j <= offset; j++) {
            ResourceManager.rbmk_element_rods_vbo.renderPart("Rods");
            GL11.glTranslated(0.0, 1.0, 0.0);
         }

         GL11.glColor3f(1.0F, 1.0F, 1.0F);
         GL11.glPopMatrix();
      }

      if (cherenkov) {
         GL11.glTranslated(0.0, 0.75, 0.0);
         GL11.glDisable(2884);
         GL11.glDisable(2896);
         GL11.glEnable(3042);
         GL11.glDisable(3553);
         GL11.glDisable(3008);
         GL11.glBlendFunc(770, 1);
         Tessellator tess = Tessellator.instance;
         tess.startDrawingQuads();
         tess.setColorRGBA_F(0.4F, 0.9F, 1.0F, 0.1F);

         for (double j = 0.0; j <= offset; j += 0.25) {
            tess.addVertex(-0.5, j, -0.5);
            tess.addVertex(-0.5, j, 0.5);
            tess.addVertex(0.5, j, 0.5);
            tess.addVertex(0.5, j, -0.5);
         }

         tess.draw();
         GL11.glEnable(3008);
         GL11.glEnable(3553);
         GL11.glDisable(3042);
         GL11.glEnable(2896);
         GL11.glEnable(2884);
      }

      GL11.glPopMatrix();
   }
}
