package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderICF extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslatef((float)x + 0.5F, (float)y, (float)z + 0.5F);
      GL11.glEnable(2884);
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      switch (te.getBlockMetadata() - 10) {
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

      this.bindTexture(ResourceManager.icf_tex);
      ResourceManager.icf.renderAll();
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.icf);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -1.5, 0.0);
            double scale = 2.125;
            GL11.glScaled(scale, scale, scale);
         }

         @Override
         public void renderCommon() {
            GL11.glScaled(0.5, 0.5, 0.5);
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glShadeModel(7425);
            RenderICF.this.bindTexture(ResourceManager.icf_tex);
            ResourceManager.icf.renderAll();
            GL11.glShadeModel(7424);
         }
      };
   }
}
