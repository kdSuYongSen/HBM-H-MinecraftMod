package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.util.HorsePronter;
import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.IIcon;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderCatalyticReformer extends TileEntitySpecialRenderer implements IItemRendererProvider {
   private static ResourceLocation extra = new ResourceLocation("hbm", "textures/models/horse/dyx.png");

   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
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

      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.catalytic_reformer_tex);
      ResourceManager.catalytic_reformer.renderAll();
      GL11.glShadeModel(7424);
      if (MainRegistry.polaroidID == 11) {
         GL11.glEnable(32826);
         GL11.glTranslated(-1.125, 1.375, 1.0);
         double s = 0.125;
         GL11.glScaled(s, s, s);
         GL11.glRotated(System.currentTimeMillis() / 5.0 % 360.0, 0.0, -1.0, 0.0);
         GL11.glTranslated(0.0, 0.1, -0.5);
         this.bindTexture(extra);
         HorsePronter.reset();
         double r = 60.0;
         HorsePronter.pose(6, 0.0, -r, 0.0);
         HorsePronter.pose(5, 0.0, 45.0, 90.0);
         HorsePronter.pose(3, 0.0, -90.0 + r, 35.0);
         HorsePronter.pose(4, 0.0, -90.0 + r, -35.0);
         HorsePronter.pose(1, 0.0, r - 10.0, 5.0);
         HorsePronter.pose(2, 0.0, r - 10.0, -5.0);
         HorsePronter.pose(0, 0.0, r, 0.0);
         HorsePronter.enableHorn();
         HorsePronter.enableWings();
         HorsePronter.pront();
         ItemStack stack = new ItemStack(ModItems.cigarette);
         double scale = 0.25;
         GL11.glTranslated(0.02, 1.13, -0.42);
         GL11.glScaled(scale, scale, scale);
         GL11.glRotated(90.0, 0.0, -1.0, 0.0);
         GL11.glRotated(60.0, 0.0, 0.0, -1.0);
         this.bindTexture(TextureMap.locationItemsTexture);
         IIcon icon = stack.getIconIndex();
         ItemRenderer.renderItemIn2D(
            Tessellator.instance, icon.getMaxU(), icon.getMinV(), icon.getMinU(), icon.getMaxV(), icon.getIconWidth(), icon.getIconHeight(), 0.0625F
         );
      }

      GL11.glEnable(2884);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_catalytic_reformer);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -3.0, 0.0);
            GL11.glScaled(3.5, 3.5, 3.5);
         }

         @Override
         public void renderCommon() {
            GL11.glScaled(0.5, 0.5, 0.5);
            GL11.glShadeModel(7425);
            RenderCatalyticReformer.this.bindTexture(ResourceManager.catalytic_reformer_tex);
            ResourceManager.catalytic_reformer.renderAll();
            GL11.glShadeModel(7424);
         }
      };
   }
}
