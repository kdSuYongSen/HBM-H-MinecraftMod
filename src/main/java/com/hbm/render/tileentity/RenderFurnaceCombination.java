package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.TileEntityFurnaceCombination;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderFurnaceCombination extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public static final ResourceLocation texture = new ResourceLocation("hbm:textures/particle/rbmk_fire.png");

   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      this.bindTexture(ResourceManager.combination_oven_tex);
      ResourceManager.combination_oven.renderAll();
      TileEntityFurnaceCombination furnace = (TileEntityFurnaceCombination)tileEntity;
      if (furnace.wasOn) {
         this.bindTexture(texture);
         GL11.glPushMatrix();
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glDisable(2896);
         GL11.glEnable(3042);
         GL11.glAlphaFunc(518, 0.0F);
         GL11.glDepthMask(false);
         GL11.glBlendFunc(770, 1);
         RenderHelper.disableStandardItemLighting();
         int texIndex = (int)(furnace.getWorldObj().getTotalWorldTime() / 2L % 14L);
         float f0 = 0.071428575F;
         float uMin = texIndex % 5 * f0;
         float uMax = uMin + f0;
         float vMin = 0.0F;
         float vMax = 1.0F;
         Tessellator tess = Tessellator.instance;
         tess.startDrawingQuads();
         tess.setNormal(0.0F, 1.0F, 0.0F);
         tess.setBrightness(240);
         tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glTranslated(0.0, 1.75, 0.0);
         GL11.glRotatef(-RenderManager.instance.playerViewY, 0.0F, 1.0F, 0.0F);
         double scaleH = 1.0;
         double scaleV = 3.0;
         tess.addVertexWithUV(-scaleH, 0.0, 0.0, uMax, vMax);
         tess.addVertexWithUV(-scaleH, scaleV, 0.0, uMax, vMin);
         tess.addVertexWithUV(scaleH, scaleV, 0.0, uMin, vMin);
         tess.addVertexWithUV(scaleH, 0.0, 0.0, uMin, vMax);
         tess.draw();
         GL11.glAlphaFunc(516, 0.1F);
         GL11.glEnable(2896);
         GL11.glDisable(3042);
         GL11.glDepthFunc(515);
         GL11.glDepthMask(true);
         GL11.glPopMatrix();
         RenderHelper.enableStandardItemLighting();
      }

      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.furnace_combination);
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
            RenderFurnaceCombination.this.bindTexture(ResourceManager.combination_oven_tex);
            ResourceManager.combination_oven.renderAll();
         }
      };
   }
}
