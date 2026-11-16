package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.TileEntityMachineCompressor;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderCompressor extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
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

      GL11.glDisable(2884);
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.compressor_tex);
      ResourceManager.compressor.renderPart("Compressor");
      TileEntityMachineCompressor compressor = (TileEntityMachineCompressor)tile;
      float lift = compressor.prevPiston + (compressor.piston - compressor.prevPiston) * interp;
      float fan = compressor.prevFanSpin + (compressor.fanSpin - compressor.prevFanSpin) * interp;
      GL11.glPushMatrix();
      GL11.glTranslatef(0.0F, lift * 3.0F - 3.0F, 0.0F);
      ResourceManager.compressor.renderPart("Pump");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.5, 0.0);
      GL11.glRotatef(fan, 1.0F, 0.0F, 0.0F);
      GL11.glTranslated(0.0, -1.5, 0.0);
      ResourceManager.compressor.renderPart("Fan");
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
      GL11.glEnable(2884);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_compressor);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -4.0, 0.0);
            GL11.glScaled(3.0, 3.0, 3.0);
         }

         @Override
         public void renderCommon() {
            GL11.glDisable(2884);
            GL11.glShadeModel(7425);
            GL11.glScaled(0.5, 0.5, 0.5);
            RenderCompressor.this.bindTexture(ResourceManager.compressor_tex);
            ResourceManager.compressor.renderPart("Compressor");
            double lift = System.currentTimeMillis() * 0.005 % 9.0;
            if (lift > 3.0) {
               lift = 3.0 - (lift - 3.0) / 2.0;
            }

            GL11.glPushMatrix();
            GL11.glTranslated(0.0, -lift, 0.0);
            ResourceManager.compressor.renderPart("Pump");
            GL11.glPopMatrix();
            GL11.glPushMatrix();
            GL11.glTranslated(0.0, 1.5, 0.0);
            GL11.glRotated(System.currentTimeMillis() * 0.25 % 360.0, 1.0, 0.0, 0.0);
            GL11.glTranslated(0.0, -1.5, 0.0);
            ResourceManager.compressor.renderPart("Fan");
            GL11.glPopMatrix();
            GL11.glShadeModel(7424);
            GL11.glEnable(2884);
         }
      };
   }
}
