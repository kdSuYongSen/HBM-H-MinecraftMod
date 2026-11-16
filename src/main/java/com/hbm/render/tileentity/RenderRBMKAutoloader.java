package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.rbmk.TileEntityRBMKAutoloader;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderRBMKAutoloader extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2884);
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.rbmk_autoloader_tex);
      ResourceManager.rbmk_autoloader.renderPart("Base");
      TileEntityRBMKAutoloader press = (TileEntityRBMKAutoloader)tile;
      double p = press.lastPiston + (press.renderPiston - press.lastPiston) * interp;
      GL11.glTranslated(0.0, p * -4.0, 0.0);
      GL11.glTranslated(0.0, 4.0, 0.0);
      ResourceManager.rbmk_autoloader.renderPart("Piston");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.rbmk_autoloader);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -6.0, 0.0);
            GL11.glScaled(1.75, 1.75, 1.75);
         }

         @Override
         public void renderCommon() {
            GL11.glRotated(180.0, 0.0, 1.0, 0.0);
            GL11.glDisable(2884);
            GL11.glShadeModel(7425);
            RenderRBMKAutoloader.this.bindTexture(ResourceManager.rbmk_autoloader_tex);
            ResourceManager.rbmk_autoloader.renderPart("Base");
            ResourceManager.rbmk_autoloader.renderPart("Piston");
            GL11.glShadeModel(7424);
            GL11.glEnable(2884);
         }
      };
   }
}
