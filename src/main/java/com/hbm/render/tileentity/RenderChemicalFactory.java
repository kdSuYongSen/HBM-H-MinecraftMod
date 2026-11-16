package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.TileEntityMachineChemicalFactory;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderChemicalFactory extends TileEntitySpecialRenderer implements IItemRendererProvider {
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

      TileEntityMachineChemicalFactory chemplant = (TileEntityMachineChemicalFactory)tileEntity;
      float anim = chemplant.prevAnim + (chemplant.anim - chemplant.prevAnim) * interp;
      this.bindTexture(ResourceManager.chemical_factory_tex);
      ResourceManager.chemical_factory.renderPart("Base");
      if (chemplant.frame) {
         ResourceManager.chemical_factory.renderPart("Frame");
      }

      GL11.glPushMatrix();
      GL11.glTranslated(1.0, 0.0, 0.0);
      GL11.glRotated(-anim * 45.0F % 360.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(-1.0, 0.0, 0.0);
      ResourceManager.chemical_factory.renderPart("Fan1");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(-1.0, 0.0, 0.0);
      GL11.glRotated(-anim * 45.0F % 360.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(1.0, 0.0, 0.0);
      ResourceManager.chemical_factory.renderPart("Fan2");
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_chemical_factory);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -1.5, 0.0);
            GL11.glScaled(3.0, 3.0, 3.0);
         }

         @Override
         public void renderCommonWithStack(ItemStack item) {
            GL11.glScaled(0.75, 0.75, 0.75);
            GL11.glShadeModel(7425);
            RenderChemicalFactory.this.bindTexture(ResourceManager.chemical_factory_tex);
            ResourceManager.chemical_factory.renderPart("Base");
            ResourceManager.chemical_factory.renderPart("Frame");
            ResourceManager.chemical_factory.renderPart("Fan1");
            ResourceManager.chemical_factory.renderPart("Fan2");
            GL11.glShadeModel(7424);
         }
      };
   }
}
