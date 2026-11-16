package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.storage.TileEntityFileCabinet;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderFileCabinet extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      switch (tile.getBlockMetadata() >> 2) {
         case 0:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 1:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 2:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      }

      switch (tile.getBlockMetadata() & 3) {
         case 1:
            this.bindTexture(ResourceManager.file_cabinet_steel_tex);
            break;
         default:
            this.bindTexture(ResourceManager.file_cabinet_tex);
      }

      TileEntityFileCabinet cabinet = (TileEntityFileCabinet)tile;
      ResourceManager.file_cabinet.renderPart("Cabinet");
      GL11.glPushMatrix();
      float lower = cabinet.prevLowerExtent + (cabinet.lowerExtent - cabinet.prevLowerExtent) * interp;
      GL11.glTranslated(0.0, 0.0, 0.6875F * lower);
      ResourceManager.file_cabinet.renderPart("LowerDrawer");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      float upper = cabinet.prevUpperExtent + (cabinet.upperExtent - cabinet.prevUpperExtent) * interp;
      GL11.glTranslated(0.0, 0.0, 0.6875F * upper);
      ResourceManager.file_cabinet.renderPart("UpperDrawer");
      GL11.glPopMatrix();
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.filing_cabinet);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(-1.0, 0.5, -1.0);
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            GL11.glScalef(4.0F, 4.0F, 4.0F);
         }

         @Override
         public void renderCommonWithStack(ItemStack stack) {
            GL11.glTranslated(0.0, -1.25, 0.0);
            GL11.glScaled(2.75, 2.75, 2.75);
            switch (stack.getItemDamage()) {
               case 1:
                  RenderFileCabinet.this.bindTexture(ResourceManager.file_cabinet_steel_tex);
                  break;
               default:
                  RenderFileCabinet.this.bindTexture(ResourceManager.file_cabinet_tex);
            }

            ResourceManager.file_cabinet.renderAll();
         }
      };
   }
}
