package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.TileEntityCondenserPowered;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderCondenser extends TileEntitySpecialRenderer implements IItemRendererProvider {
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

      TileEntityCondenserPowered condenser = (TileEntityCondenserPowered)tileEntity;
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.condenser_tex);
      ResourceManager.condenser.renderPart("Condenser");
      float rot = condenser.lastSpin + (condenser.spin - condenser.lastSpin) * f;
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.5, 0.0);
      GL11.glRotatef(rot, 1.0F, 0.0F, 0.0F);
      GL11.glTranslated(0.0, -1.5, 0.0);
      ResourceManager.condenser.renderPart("Fan1");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.5, 0.0);
      GL11.glRotatef(rot, -1.0F, 0.0F, 0.0F);
      GL11.glTranslated(0.0, -1.5, 0.0);
      ResourceManager.condenser.renderPart("Fan2");
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
      GL11.glEnable(2884);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_condenser_powered);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(-1.0, -1.0, 0.0);
            GL11.glScaled(2.75, 2.75, 2.75);
         }

         @Override
         public void renderCommon() {
            GL11.glScaled(0.75, 0.75, 0.75);
            GL11.glTranslated(0.5, 0.0, 0.0);
            GL11.glShadeModel(7425);
            RenderCondenser.this.bindTexture(ResourceManager.condenser_tex);
            ResourceManager.condenser.renderAll();
            GL11.glShadeModel(7424);
         }
      };
   }
}
