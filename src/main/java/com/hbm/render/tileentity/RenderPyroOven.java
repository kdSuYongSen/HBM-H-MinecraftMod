package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.oil.TileEntityMachinePyroOven;
import com.hbm.util.BobMathUtil;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderPyroOven extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      switch (tile.getBlockMetadata() - 10) {
         case 2:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 5:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      }

      TileEntityMachinePyroOven pyro = (TileEntityMachinePyroOven)tile;
      float anim = pyro.prevAnim + (pyro.anim - pyro.prevAnim) * f;
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.pyrooven_tex);
      ResourceManager.pyrooven.renderPart("Oven");
      GL11.glPushMatrix();
      GL11.glTranslated(BobMathUtil.sps(anim * 0.125) / 2.0 - 0.5, 0.0, 0.0);
      ResourceManager.pyrooven.renderPart("Slider");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(1.5, 0.0, 1.5);
      GL11.glRotated(anim * 45.0 % 360.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(-1.5, 0.0, -1.5);
      ResourceManager.pyrooven.renderPart("Fan");
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_pyrooven);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -1.0, 0.0);
            GL11.glScaled(3.5, 3.5, 3.5);
         }

         @Override
         public void renderCommon() {
            GL11.glScaled(0.5, 0.5, 0.5);
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glShadeModel(7425);
            RenderPyroOven.this.bindTexture(ResourceManager.pyrooven_tex);
            ResourceManager.pyrooven.renderAll();
            GL11.glShadeModel(7424);
         }
      };
   }
}
