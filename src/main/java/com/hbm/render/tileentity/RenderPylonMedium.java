package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.network.TileEntityPylonMedium;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderPylonMedium extends RenderPylonBase implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      switch (tile.getBlockMetadata() - 10) {
         case 2:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 5:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      }

      TileEntityPylonMedium pyl = (TileEntityPylonMedium)tile;
      if (tile.getBlockType() != ModBlocks.red_pylon_medium_steel && tile.getBlockType() != ModBlocks.red_pylon_medium_steel_transformer) {
         this.bindTexture(ResourceManager.pylon_medium_tex);
      } else {
         this.bindTexture(ResourceManager.pylon_medium_steel_tex);
      }

      ResourceManager.pylon_medium.renderPart("Pylon");
      if (pyl.hasTransformer()) {
         ResourceManager.pylon_medium.renderPart("Transformer");
      }

      GL11.glPopMatrix();
      GL11.glPushMatrix();
      this.renderLinesGeneric(pyl, x, y, z);
      GL11.glPopMatrix();
   }

   @Override
   public Item[] getItemsForRenderer() {
      return new Item[]{
         Item.getItemFromBlock(ModBlocks.red_pylon_medium_wood),
         Item.getItemFromBlock(ModBlocks.red_pylon_medium_wood_transformer),
         Item.getItemFromBlock(ModBlocks.red_pylon_medium_steel),
         Item.getItemFromBlock(ModBlocks.red_pylon_medium_steel_transformer)
      };
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.red_pylon_medium_wood);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(1.0, -5.0, 0.0);
            GL11.glScaled(4.5, 4.5, 4.5);
         }

         @Override
         public void renderCommonWithStack(ItemStack stack) {
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glScaled(0.5, 0.5, 0.5);
            GL11.glTranslated(0.75, 0.0, 0.0);
            if (stack.getItem() != Item.getItemFromBlock(ModBlocks.red_pylon_medium_steel)
               && stack.getItem() != Item.getItemFromBlock(ModBlocks.red_pylon_medium_steel_transformer)) {
               RenderPylonMedium.this.bindTexture(ResourceManager.pylon_medium_tex);
            } else {
               RenderPylonMedium.this.bindTexture(ResourceManager.pylon_medium_steel_tex);
            }

            ResourceManager.pylon_medium.renderPart("Pylon");
            if (stack.getItem() == Item.getItemFromBlock(ModBlocks.red_pylon_medium_wood_transformer)
               || stack.getItem() == Item.getItemFromBlock(ModBlocks.red_pylon_medium_steel_transformer)) {
               ResourceManager.pylon_medium.renderPart("Transformer");
            }
         }
      };
   }
}
