package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.albion.TileEntityPABeamline;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderPABeamline extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      switch (tile.getBlockMetadata() - 10) {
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

      TileEntityPABeamline beamline = (TileEntityPABeamline)tile;
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.pa_beamline_tex);
      if (!beamline.window) {
         ResourceManager.pa_beamline.renderPart("Beamline");
      } else {
         ResourceManager.pa_beamline.renderPart("BeamlineWindow");
         float flash = beamline.prevLight + (beamline.light - beamline.prevLight) * f;
         GL11.glColor3f(0.9F * flash, 0.9F * flash, 1.0F * flash);
         GL11.glDisable(3553);
         RenderArcFurnace.fullbright(true);
         ResourceManager.pa_beamline.renderPart("BeamlineGlass");
         RenderArcFurnace.fullbright(false);
         GL11.glEnable(3553);
         GL11.glColor3f(1.0F, 1.0F, 1.0F);
      }

      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.pa_beamline);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            double scale = 4.0;
            GL11.glScaled(scale, scale, scale);
         }

         @Override
         public void renderCommon() {
            GL11.glRotated(90.0, 0.0, 1.0, 0.0);
            GL11.glShadeModel(7425);
            RenderPABeamline.this.bindTexture(ResourceManager.pa_beamline_tex);
            ResourceManager.pa_beamline.renderPart("Beamline");
            GL11.glShadeModel(7424);
         }
      };
   }
}
