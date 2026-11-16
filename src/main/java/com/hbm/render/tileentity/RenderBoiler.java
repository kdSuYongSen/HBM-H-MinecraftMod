package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.TileEntityHeatBoiler;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderBoiler extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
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

      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.boiler_tex);
      TileEntityHeatBoiler boiler = (TileEntityHeatBoiler)tile;
      if (!boiler.hasExploded) {
         if (boiler.tanks[1].getFill() > boiler.tanks[1].getMaxFill() * 0.9) {
            double sine = Math.sin(System.currentTimeMillis() / 50.0 % (Math.PI * 2));
            sine *= 0.01;
            GL11.glScaled(1.0 - sine, 1.0 + sine, 1.0 - sine);
         }

         GL11.glEnable(2884);
         ResourceManager.boiler.renderAll();
      } else {
         GL11.glDisable(2884);
         ResourceManager.boiler_burst.renderAll();
         GL11.glEnable(2884);
      }

      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_boiler);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -3.0, 0.0);
            GL11.glScaled(3.0, 3.0, 3.0);
         }

         @Override
         public void renderCommonWithStack(ItemStack item) {
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glShadeModel(7425);
            RenderBoiler.this.bindTexture(ResourceManager.boiler_tex);
            if (item.getItemDamage() == 1) {
               ResourceManager.boiler_burst.renderAll();
            } else {
               ResourceManager.boiler.renderAll();
            }

            GL11.glShadeModel(7424);
         }
      };
   }
}
