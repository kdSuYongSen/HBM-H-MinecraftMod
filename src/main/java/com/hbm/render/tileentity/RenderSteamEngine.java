package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.TileEntitySteamEngine;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderSteamEngine extends TileEntitySpecialRenderer implements IItemRendererProvider {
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

      TileEntitySteamEngine engine = (TileEntitySteamEngine)tile;
      float angle = engine.lastRotor + (engine.rotor - engine.lastRotor) * interp;
      GL11.glTranslated(2.0, 0.0, 0.0);
      this.renderCommon(angle);
      GL11.glPopMatrix();
   }

   private void renderCommon(double rot) {
      GL11.glDisable(2884);
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.steam_engine_tex);
      ResourceManager.steam_engine.renderPart("Base");
      GL11.glPushMatrix();
      GL11.glTranslated(2.0, 1.375, 0.0);
      GL11.glRotated(rot, 0.0, 0.0, -1.0);
      GL11.glTranslated(-2.0, -1.375, 0.0);
      ResourceManager.steam_engine.renderPart("Flywheel");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.375, -0.5);
      GL11.glRotated(rot * 2.0, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -1.375, 0.5);
      ResourceManager.steam_engine.renderPart("Shaft");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      double sin = Math.sin(rot * Math.PI / 180.0) * 0.25 - 0.25;
      double cos = Math.cos(rot * Math.PI / 180.0) * 0.25;
      double ang = Math.acos(cos / 1.875);
      GL11.glTranslated(sin, cos, 0.0);
      GL11.glTranslated(2.25, 1.375, 0.0);
      GL11.glRotated(ang * 180.0 / Math.PI - 90.0, 0.0, 0.0, -1.0);
      GL11.glTranslated(-2.25, -1.375, 0.0);
      ResourceManager.steam_engine.renderPart("Transmission");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      double cath = Math.sqrt(3.515625 - cos * cos / 2.0);
      GL11.glTranslated(1.875 - cath + sin, 0.0, 0.0);
      ResourceManager.steam_engine.renderPart("Piston");
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
      GL11.glEnable(2884);
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_steam_engine);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glRotatef(90.0F, 0.0F, -1.0F, 0.0F);
            GL11.glTranslated(0.0, -1.5, 0.0);
            double scale = 2.0;
            GL11.glScaled(scale, scale, scale);
         }

         @Override
         public void renderCommonWithStack(ItemStack item) {
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            boolean cog = item.getItemDamage() != 1;
            RenderSteamEngine.this.renderCommon(cog ? System.currentTimeMillis() % 3600L * 0.1 : 0.0);
         }
      };
   }
}
