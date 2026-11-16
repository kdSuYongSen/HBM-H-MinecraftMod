package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.TileEntityMachineCentrifuge;
import com.hbm.tileentity.machine.TileEntityMachineGasCent;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderCentrifuge extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      switch (tileEntity.getBlockMetadata() - 10) {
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
      if (tileEntity instanceof TileEntityMachineCentrifuge) {
         this.bindTexture(ResourceManager.centrifuge_tex);
         ResourceManager.centrifuge.renderAll();
      }

      if (tileEntity instanceof TileEntityMachineGasCent) {
         GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
         this.bindTexture(ResourceManager.gascent_tex);
         ResourceManager.gascent.renderPart("Centrifuge");
         ResourceManager.gascent.renderPart("Flag");
      }

      GL11.glShadeModel(7424);
      GL11.glEnable(2884);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_centrifuge);
   }

   @Override
   public Item[] getItemsForRenderer() {
      return new Item[]{Item.getItemFromBlock(ModBlocks.machine_centrifuge), Item.getItemFromBlock(ModBlocks.machine_gascent)};
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -4.0, 0.0);
            GL11.glScaled(3.5, 3.5, 3.5);
         }

         @Override
         public void renderCommonWithStack(ItemStack item) {
            GL11.glShadeModel(7425);
            if (item.getItem() == Item.getItemFromBlock(ModBlocks.machine_gascent)) {
               RenderCentrifuge.this.bindTexture(ResourceManager.gascent_tex);
               ResourceManager.gascent.renderPart("Centrifuge");
            } else {
               RenderCentrifuge.this.bindTexture(ResourceManager.centrifuge_tex);
               ResourceManager.centrifuge.renderAll();
            }

            GL11.glShadeModel(7424);
         }
      };
   }
}
