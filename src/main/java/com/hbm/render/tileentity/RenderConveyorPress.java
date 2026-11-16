package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.TileEntityConveyorPress;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderConveyorPress extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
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

      TileEntityConveyorPress press = (TileEntityConveyorPress)tile;
      this.bindTexture(ResourceManager.conveyor_press_tex);
      ResourceManager.conveyor_press.renderPart("Press");
      if (press.syncStack != null) {
         GL11.glPushMatrix();
         double piston = press.lastPress + (press.renderPress - press.lastPress) * interp;
         GL11.glTranslated(0.0, -piston * 0.75, 0.0);
         ResourceManager.conveyor_press.renderPart("Piston");
         GL11.glPopMatrix();
      }

      this.bindTexture(ResourceManager.conveyor_press_belt_tex);
      GL11.glMatrixMode(5890);
      GL11.glLoadIdentity();
      int ticks = (int)(tile.getWorldObj().getTotalWorldTime() % 16L) - 2;
      GL11.glTranslated(0.0, ticks / 16.0, 0.0);
      GL11.glMatrixMode(5888);
      ResourceManager.conveyor_press.renderPart("Belt");
      GL11.glMatrixMode(5890);
      GL11.glLoadIdentity();
      GL11.glMatrixMode(5888);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_conveyor_press);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -4.0, 0.0);
            GL11.glScaled(4.5, 4.5, 4.5);
         }

         @Override
         public void renderCommon() {
            RenderConveyorPress.this.bindTexture(ResourceManager.conveyor_press_tex);
            ResourceManager.conveyor_press.renderPart("Press");
            ResourceManager.conveyor_press.renderPart("Piston");
            RenderConveyorPress.this.bindTexture(ResourceManager.conveyor_press_belt_tex);
            ResourceManager.conveyor_press.renderPart("Belt");
         }
      };
   }
}
