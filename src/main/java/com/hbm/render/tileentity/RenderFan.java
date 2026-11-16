package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.machine.MachineFan;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderFan extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      GL11.glTranslated(0.0, 0.5, 0.0);
      switch (tile.getBlockMetadata()) {
         case 0:
            GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
         case 1:
         default:
            break;
         case 2:
            GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
            break;
         case 5:
            GL11.glRotatef(-90.0F, 0.0F, 0.0F, 1.0F);
      }

      GL11.glTranslated(0.0, -0.5, 0.0);
      this.bindTexture(ResourceManager.fan_tex);
      ResourceManager.fan.renderPart("Frame");
      MachineFan.TileEntityFan fan = (MachineFan.TileEntityFan)tile;
      float rot = fan.prevSpin + (fan.spin - fan.prevSpin) * interp;
      GL11.glRotated(-rot, 0.0, 1.0, 0.0);
      ResourceManager.fan.renderPart("Blades");
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.fan);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -2.5, 0.0);
            double scale = 5.0;
            GL11.glScaled(scale, scale, scale);
         }

         @Override
         public void renderCommon() {
            GL11.glScaled(2.0, 2.0, 2.0);
            RenderFan.this.bindTexture(ResourceManager.fan_tex);
            ResourceManager.fan.renderAll();
         }
      };
   }
}
