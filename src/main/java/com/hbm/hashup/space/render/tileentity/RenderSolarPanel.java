// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/tileentity/RenderSolarPanel.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.lib.Library;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import com.hbm.render.tileentity.IItemRendererProvider;
import com.hbm.hashup.space.content.SpaceResources;
import com.hbm.hashup.space.content.SpaceMachineBlocks;

public class RenderSolarPanel extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glPushMatrix();
      GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      switch (te.getBlockMetadata() - 10) {
         case 2:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 5:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
      }

      this.bindTexture(SpaceResources.solarp_tex);
      GL11.glShadeModel(7425);
      SpaceResources.solarp.renderPart("solar_panel");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
      int ix = te.xCoord;
      int iy = te.yCoord;
      int iz = te.zCoord;
      if (Library.canConnect(te.getWorldObj(), ix, iy, iz + 1, Library.POS_Z)) {
         SpaceResources.solarp.renderPart("connector_front");
      }

      if (Library.canConnect(te.getWorldObj(), ix, iy, iz - 1, Library.NEG_Z)) {
         SpaceResources.solarp.renderPart("connector_side");
      }

      if (Library.canConnect(te.getWorldObj(), ix + 1, iy, iz, Library.POS_X)) {
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         SpaceResources.solarp.renderPart("connector_front");
         GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
      }

      if (Library.canConnect(te.getWorldObj(), ix - 1, iy, iz, Library.NEG_X)) {
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         SpaceResources.solarp.renderPart("connector_side");
         GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
      }

      if (Library.canConnect(te.getWorldObj(), ix, iy + 1, iz, Library.POS_Y)) {
         SpaceResources.solarp.renderPart("connector_top");
      }

      if (Library.canConnect(te.getWorldObj(), ix, iy - 1, iz, Library.NEG_Y)) {
         SpaceResources.solarp.renderPart("connector_bottom");
      }

      GL11.glPopMatrix();
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, 0.0, 0.0);
            GL11.glScaled(3.75, 3.75, 3.75);
         }

         @Override
         public void renderCommon() {
            GL11.glScaled(1.0, 1.0, 1.0);
            GL11.glDisable(2884);
            GL11.glShadeModel(7425);
            RenderSolarPanel.this.bindTexture(SpaceResources.solarp_tex);
            SpaceResources.solarp.renderAll();
            GL11.glShadeModel(7424);
            GL11.glEnable(2884);
         }
      };
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(SpaceMachineBlocks.machine_solar);
   }
}
