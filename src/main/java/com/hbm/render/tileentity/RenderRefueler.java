package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.TileEntityRefueler;
import java.awt.Color;
import java.nio.Buffer;
import java.nio.DoubleBuffer;
import net.minecraft.client.renderer.GLAllocation;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderRefueler extends TileEntitySpecialRenderer implements IItemRendererProvider {
   private static DoubleBuffer clip = null;

   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      TileEntityRefueler refueler = (TileEntityRefueler)tile;
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      switch (tile.getBlockMetadata()) {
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

      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.refueler_tex);
      ResourceManager.refueler.renderPart("Fueler");
      if (clip == null) {
         clip = GLAllocation.createDirectByteBuffer(32).asDoubleBuffer();
         clip.put(new double[]{0.0, 1.0, 0.0, -0.125});
         ((Buffer)clip).rewind();
      }

      GL11.glEnable(12288);
      GL11.glClipPlane(12288, clip);
      GL11.glEnable(3042);
      GL11.glDisable(3553);
      GL11.glBlendFunc(770, 1);
      double fillLevel = refueler.prevFillLevel + (refueler.fillLevel - refueler.prevFillLevel) * interp;
      GL11.glTranslated(0.0, (1.0 - fillLevel) * -0.625, 0.0);
      Color color = new Color(refueler.tank.getTankType().getColor());
      GL11.glColor4f(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, 0.75F);
      ResourceManager.refueler.renderPart("Fluid");
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glEnable(3553);
      GL11.glDisable(3042);
      GL11.glDisable(12288);
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.refueler);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -3.0, 0.0);
            GL11.glScaled(6.0, 6.0, 6.0);
         }

         @Override
         public void renderCommon() {
            GL11.glScaled(2.0, 2.0, 2.0);
            GL11.glTranslated(0.5, 0.0, 0.0);
            GL11.glShadeModel(7425);
            RenderRefueler.this.bindTexture(ResourceManager.refueler_tex);
            ResourceManager.refueler.renderPart("Fueler");
            GL11.glShadeModel(7424);
         }
      };
   }
}
