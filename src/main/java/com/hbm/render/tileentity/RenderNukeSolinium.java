package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderNukeSolinium extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      switch (tileEntity.getBlockMetadata()) {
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

      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.bomb_solinium_tex);
      ResourceManager.bomb_solinium.renderAll();
      GL11.glShadeModel(7424);
      GL11.glEnable(2884);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.nuke_solinium);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -0.125, 0.0);
            GL11.glScaled(5.0, 5.0, 5.0);
         }

         @Override
         public void renderCommon() {
            GL11.glRotated(90.0, 0.0, 1.0, 0.0);
            GL11.glTranslated(0.0, -0.125, 0.0);
            GL11.glShadeModel(7425);
            GL11.glDisable(2884);
            RenderNukeSolinium.this.bindTexture(ResourceManager.bomb_solinium_tex);
            ResourceManager.bomb_solinium.renderAll();
            GL11.glEnable(2884);
            GL11.glShadeModel(7424);
         }
      };
   }
}
