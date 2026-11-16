package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.util.RenderDecoItem;
import com.hbm.tileentity.machine.TileEntityMachineSolderingStation;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderSolderingStation extends TileEntitySpecialRenderer implements IItemRendererProvider {
   private RenderItem itemRenderer = new RenderDecoItem(this);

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

      GL11.glTranslated(-0.5, 0.0, 0.5);
      this.bindTexture(ResourceManager.soldering_station_tex);
      ResourceManager.soldering_station.renderAll();
      TileEntityMachineSolderingStation solderer = (TileEntityMachineSolderingStation)tile;
      if (solderer.display != null) {
         GL11.glPushMatrix();
         GL11.glTranslated(0.15625, 1.125, 0.0);
         GL11.glEnable(2896);
         GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
         GL11.glRotatef(-90.0F, 1.0F, 0.0F, 0.0F);
         if (solderer.display != null) {
            ItemStack stack = solderer.display.copy();
            EntityItem item = new EntityItem(null, 0.0, 0.0, 0.0, stack);
            item.getEntityItem().stackSize = 1;
            item.hoverStart = 0.0F;
            RenderItem.renderInFrame = true;
            GL11.glScaled(1.5, 1.5, 1.5);
            this.itemRenderer.doRender(item, 0.0, 0.0, 0.0, 0.0F, 0.0F);
            RenderItem.renderInFrame = false;
         }

         GL11.glPopMatrix();
      }

      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_soldering_station);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -1.0, 0.0);
            GL11.glScaled(5.0, 5.0, 5.0);
         }

         @Override
         public void renderCommon() {
            RenderSolderingStation.this.bindTexture(ResourceManager.soldering_station_tex);
            ResourceManager.soldering_station.renderAll();
         }
      };
   }
}
