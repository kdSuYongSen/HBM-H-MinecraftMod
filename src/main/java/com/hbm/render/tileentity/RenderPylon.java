package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.network.TileEntityPylon;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderPylon extends RenderPylonBase implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      TileEntityPylon pylon = (TileEntityPylon)tile;
      if (tile.getBlockType() == ModBlocks.red_pylon) {
         this.bindTexture(ResourceManager.pylon_tex);
      } else {
         this.bindTexture(ResourceManager.pylon_steel_tex);
      }

      if (tile.getBlockType() == ModBlocks.red_pylon) {
         ResourceManager.pylon.renderPart("Pylon");
      } else {
         ResourceManager.pylon.renderPart("Pylon_steel");
      }

      GL11.glPopMatrix();
      GL11.glPushMatrix();
      this.renderLinesGeneric(pylon, x, y, z);
      GL11.glPopMatrix();
   }

   @Override
   public Item[] getItemsForRenderer() {
      return new Item[]{Item.getItemFromBlock(ModBlocks.red_pylon), Item.getItemFromBlock(ModBlocks.red_pylon_steel)};
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.red_pylon);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -5.0, 0.0);
            GL11.glScaled(2.9, 2.9, 2.9);
         }

         @Override
         public void renderCommonWithStack(ItemStack stack) {
            GL11.glScaled(1.0, 1.0, 1.0);
            if (stack.getItem() == Item.getItemFromBlock(ModBlocks.red_pylon)) {
               RenderPylon.this.bindTexture(ResourceManager.pylon_tex);
            } else {
               RenderPylon.this.bindTexture(ResourceManager.pylon_steel_tex);
            }

            if (stack.getItem() == Item.getItemFromBlock(ModBlocks.red_pylon)) {
               ResourceManager.pylon.renderPart("Pylon");
            } else {
               ResourceManager.pylon.renderPart("Pylon_steel");
            }
         }
      };
   }
}
