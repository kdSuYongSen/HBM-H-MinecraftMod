package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.fusion.TileEntityFusionKlystronCreative;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderFusionKlystronCreative extends TileEntitySpecialRenderer implements IItemRendererProvider {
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

      TileEntityFusionKlystronCreative klystron = (TileEntityFusionKlystronCreative)tile;
      GL11.glTranslated(-1.0, 0.0, 0.0);
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.fusion_klystron_creative_tex);
      ResourceManager.fusion_klystron.renderPart("Klystron");
      GL11.glPushMatrix();
      float rot = klystron.prevFan + (klystron.fan - klystron.prevFan) * interp;
      GL11.glTranslated(0.0, 2.5, 0.0);
      GL11.glRotated(rot, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -2.5, 0.0);
      ResourceManager.fusion_klystron.renderPart("Rotor");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.fusion_klystron_creative);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -3.0, 1.0);
            GL11.glScaled(3.5, 3.5, 3.5);
            GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         }

         @Override
         public void renderCommon() {
            GL11.glScaled(0.5, 0.5, 0.5);
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glShadeModel(7425);
            RenderFusionKlystronCreative.this.bindTexture(ResourceManager.fusion_klystron_creative_tex);
            ResourceManager.fusion_klystron.renderPart("Klystron");
            double rot = System.currentTimeMillis() / 10L % 360.0;
            GL11.glTranslated(0.0, 2.5, 0.0);
            GL11.glRotated(rot, 1.0, 0.0, 0.0);
            GL11.glTranslated(0.0, -2.5, 0.0);
            ResourceManager.fusion_klystron.renderPart("Rotor");
            GL11.glShadeModel(7424);
         }
      };
   }
}
