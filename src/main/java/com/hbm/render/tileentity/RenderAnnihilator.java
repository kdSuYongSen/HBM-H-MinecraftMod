package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderAnnihilator extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glRotated(90.0, 0.0, 1.0, 0.0);
      GL11.glShadeModel(7425);
      switch (tileEntity.getBlockMetadata() - 10) {
         case 2:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 5:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
      }

      this.bindTexture(ResourceManager.annihilator_tex);
      ResourceManager.annihilator.renderPart("Annihilator");
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.75, 0.0);
      GL11.glRotated(System.currentTimeMillis() * 0.15 % 360.0, 0.0, 0.0, -1.0);
      GL11.glTranslated(0.0, -1.75, 0.0);
      ResourceManager.annihilator.renderPart("Roller");
      GL11.glPopMatrix();
      GL11.glMatrixMode(5890);
      GL11.glLoadIdentity();
      this.bindTexture(ResourceManager.annihilator_belt_tex);
      GL11.glTranslated(-System.currentTimeMillis() / 3000.0 % 1.0, 0.0, 0.0);
      ResourceManager.annihilator.renderPart("Belt");
      GL11.glMatrixMode(5890);
      GL11.glLoadIdentity();
      GL11.glMatrixMode(5888);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_annihilator);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -3.0, 0.0);
            GL11.glScaled(2.75, 2.75, 2.75);
         }

         @Override
         public void renderCommonWithStack(ItemStack item) {
            GL11.glScaled(0.5, 0.5, 0.5);
            GL11.glShadeModel(7425);
            RenderAnnihilator.this.bindTexture(ResourceManager.annihilator_tex);
            ResourceManager.annihilator.renderPart("Annihilator");
            ResourceManager.annihilator.renderPart("Roller");
            RenderAnnihilator.this.bindTexture(ResourceManager.annihilator_belt_tex);
            ResourceManager.annihilator.renderPart("Belt");
            GL11.glShadeModel(7424);
         }
      };
   }
}
