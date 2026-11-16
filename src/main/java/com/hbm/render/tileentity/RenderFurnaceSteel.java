package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.TileEntityFurnaceSteel;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderFurnaceSteel extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      switch (tileEntity.getBlockMetadata() - 10) {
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

      GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
      this.bindTexture(ResourceManager.furnace_steel_tex);
      ResourceManager.furnace_steel.renderAll();
      TileEntityFurnaceSteel furnace = (TileEntityFurnaceSteel)tileEntity;
      if (furnace.wasOn) {
         GL11.glDisable(3553);
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 1);
         float col = (float)Math.sin(System.currentTimeMillis() * 0.001);
         Tessellator tess = Tessellator.instance;
         tess.startDrawingQuads();
         tess.setColorRGBA_F(0.875F + col * 0.125F, 0.625F + col * 0.375F, 0.0F, 0.5F);
         tess.setBrightness(240);

         for (int i = 0; i < 4; i++) {
            tess.setNormal(1.0F, 0.0F, 0.0F);
            tess.addVertex(1.0 + i * 0.0625, 1.0, -1.0);
            tess.addVertex(1.0 + i * 0.0625, 1.0, 1.0);
            tess.addVertex(1.0 + i * 0.0625, 0.5, 1.0);
            tess.addVertex(1.0 + i * 0.0625, 0.5, -1.0);
         }

         tess.draw();
         GL11.glDisable(3042);
         GL11.glEnable(3553);
      }

      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.furnace_steel);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -1.5, 0.0);
            GL11.glScaled(3.25, 3.25, 3.25);
         }

         @Override
         public void renderCommon() {
            RenderFurnaceSteel.this.bindTexture(ResourceManager.furnace_steel_tex);
            ResourceManager.furnace_steel.renderAll();
         }
      };
   }
}
