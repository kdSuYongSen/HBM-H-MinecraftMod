package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderLantern extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      this.bindTexture(ResourceManager.lantern_tex);
      ResourceManager.lantern.renderPart("Lantern");
      GL11.glPushMatrix();
      GL11.glDisable(3553);
      GL11.glPushAttrib(64);
      GL11.glDisable(2896);
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
      float mult = (float)(Math.sin(System.currentTimeMillis() / 200.0) / 2.0 + 0.5) * 0.1F + 0.9F;
      GL11.glColor3f(1.0F * mult, 1.0F * mult, 0.7F * mult);
      ResourceManager.lantern.renderPart("Light");
      GL11.glColor3f(1.0F, 1.0F, 1.0F);
      GL11.glEnable(2896);
      GL11.glPopAttrib();
      GL11.glEnable(3553);
      GL11.glPopMatrix();
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.lantern);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -5.0, 0.0);
            double scale = 2.75;
            GL11.glScaled(scale, scale, scale);
         }

         @Override
         public void renderCommon() {
            RenderLantern.this.bindTexture(ResourceManager.lantern_tex);
            ResourceManager.lantern.renderPart("Lantern");
            GL11.glDisable(3553);
            float mult = (float)(Math.sin(System.currentTimeMillis() / 200.0) / 2.0 + 0.5) * 0.1F + 0.9F;
            GL11.glColor3f(1.0F * mult, 1.0F * mult, 0.7F * mult);
            ResourceManager.lantern.renderPart("Light");
            GL11.glColor3f(1.0F, 1.0F, 1.0F);
            GL11.glEnable(3553);
         }
      };
   }
}
