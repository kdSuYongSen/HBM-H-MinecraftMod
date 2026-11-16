package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderCoker extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.coker_tex);
      ResourceManager.coker.renderAll();
      GL11.glShadeModel(7424);
      GL11.glEnable(2884);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_coker);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -5.0, 0.0);
            GL11.glScaled(2.75, 2.75, 2.75);
         }

         @Override
         public void renderCommon() {
            GL11.glScaled(0.25, 0.25, 0.25);
            GL11.glDisable(2884);
            GL11.glShadeModel(7425);
            RenderCoker.this.bindTexture(ResourceManager.coker_tex);
            ResourceManager.coker.renderAll();
            GL11.glShadeModel(7424);
            GL11.glEnable(2884);
         }
      };
   }
}
