package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.TileEntityMachinePumpBase;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderPump extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      switch (tile.getBlockMetadata() - 10) {
         case 2:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 5:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
      }

      TileEntityMachinePumpBase engine = (TileEntityMachinePumpBase)tile;
      float angle = engine.lastRotor + (engine.rotor - engine.lastRotor) * interp;
      this.renderCommon(angle, engine.getBlockType() == ModBlocks.pump_steam ? 0 : 1);
      GL11.glPopMatrix();
   }

   private void renderCommon(double rot, int type) {
      GL11.glDisable(2884);
      GL11.glShadeModel(7425);
      if (type == 0) {
         this.bindTexture(ResourceManager.pump_steam_tex);
      } else {
         this.bindTexture(ResourceManager.pump_electric_tex);
      }

      ResourceManager.pump.renderPart("Base");
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 2.25, 0.0);
      GL11.glRotated(rot - 90.0, 0.0, 0.0, 1.0);
      GL11.glTranslated(0.0, -2.25, 0.0);
      ResourceManager.pump.renderPart("Rotor");
      GL11.glPopMatrix();
      double sin = Math.sin(rot * Math.PI / 180.0) * 0.5 - 0.5;
      double cos = Math.cos(rot * Math.PI / 180.0) * 0.5;
      double ang = Math.acos(cos / 2.0);
      double cath = Math.sqrt(1.0 + cos * cos / 2.0);
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.0 - cath + sin, 0.0);
      GL11.glTranslated(0.0, 4.75, 0.0);
      GL11.glRotated(ang * 180.0 / Math.PI - 90.0, 0.0, 0.0, -1.0);
      GL11.glTranslated(0.0, -4.75, 0.0);
      ResourceManager.pump.renderPart("Arms");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.0 - cath + sin, 0.0);
      ResourceManager.pump.renderPart("Piston");
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
      GL11.glEnable(2884);
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.pump_steam);
   }

   @Override
   public Item[] getItemsForRenderer() {
      return new Item[]{Item.getItemFromBlock(ModBlocks.pump_steam), Item.getItemFromBlock(ModBlocks.pump_electric)};
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -3.0, 0.0);
            GL11.glScaled(2.5, 2.5, 2.5);
         }

         @Override
         public void renderCommonWithStack(ItemStack item) {
            RenderPump.this.renderCommon(
               (double)((float)(System.currentTimeMillis() % 3600L) * 0.1F), item.getItem() == Item.getItemFromBlock(ModBlocks.pump_steam) ? 0 : 1
            );
         }
      };
   }
}
