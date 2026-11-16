package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.network.TileEntityConnectorSuper;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderConnectorSuper extends RenderPylonBase implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float interp) {
      TileEntityConnectorSuper con = (TileEntityConnectorSuper)te;
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y + 0.5, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      switch (te.getBlockMetadata()) {
         case 0:
            GL11.glRotated(180.0, 1.0, 0.0, 0.0);
         case 1:
         default:
            break;
         case 2:
            GL11.glRotated(90.0, 1.0, 0.0, 0.0);
            GL11.glRotated(180.0, 0.0, 0.0, 1.0);
            break;
         case 3:
            GL11.glRotated(90.0, 1.0, 0.0, 0.0);
            break;
         case 4:
            GL11.glRotated(90.0, 1.0, 0.0, 0.0);
            GL11.glRotated(90.0, 0.0, 0.0, 1.0);
            break;
         case 5:
            GL11.glRotated(90.0, 1.0, 0.0, 0.0);
            GL11.glRotated(270.0, 0.0, 0.0, 1.0);
      }

      GL11.glTranslated(0.0, -0.5, 0.0);
      this.bindTexture(ResourceManager.connector_super_tex);
      ResourceManager.connector_super.renderAll();
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      this.renderLinesGeneric(con, x, y, z);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.red_connector_super);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -5.0, 0.0);
            double scale = 7.0;
            GL11.glScaled(scale, scale, scale);
         }

         @Override
         public void renderCommon() {
            GL11.glScaled(2.0, 2.0, 2.0);
            GL11.glShadeModel(7425);
            RenderConnectorSuper.this.bindTexture(ResourceManager.connector_super_tex);
            ResourceManager.connector_super.renderAll();
            GL11.glShadeModel(7424);
         }
      };
   }
}
