package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.TileEntityMachineCrystallizer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderCrystallizer extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float inter) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      switch (te.getBlockMetadata() - 10) {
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

      TileEntityMachineCrystallizer crys = (TileEntityMachineCrystallizer)te;
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.crystallizer_tex);
      ResourceManager.crystallizer.renderPart("Body");
      GL11.glPushMatrix();
      GL11.glRotatef(crys.prevAngle + (crys.angle - crys.prevAngle) * inter, 0.0F, 1.0F, 0.0F);
      ResourceManager.crystallizer.renderPart("Spinner");
      GL11.glPopMatrix();
      if (crys.prevAngle != crys.angle) {
         GL11.glEnable(3042);
         GL11.glDepthMask(false);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         this.bindTexture(crys.tank.getTankType().getTexture());
         ResourceManager.crystallizer.renderPart("Fluid");
         GL11.glDepthMask(true);
         GL11.glDisable(3042);
      }

      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_crystallizer);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderNonInv() {
            GL11.glScaled(0.5, 0.5, 0.5);
         }

         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -4.0, 0.0);
            GL11.glScaled(2.0, 2.0, 2.0);
         }

         @Override
         public void renderCommon() {
            GL11.glShadeModel(7425);
            RenderCrystallizer.this.bindTexture(ResourceManager.crystallizer_tex);
            ResourceManager.crystallizer.renderPart("Body");
            ResourceManager.crystallizer.renderPart("Spinner");
            GL11.glShadeModel(7424);
         }
      };
   }
}
