// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/tileentity/RenderOrrery.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.dim.SolarSystem;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.hashup.space.render.util.OrreryPronter;
import com.hbm.hashup.space.util.SpaceRenderUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import com.hbm.render.tileentity.IItemRendererProvider;
import com.hbm.hashup.space.content.SpaceBlocks;

public class RenderOrrery extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      GL11.glTranslated(x + 0.5, y + 0.5, z + 0.5);
      OrreryPronter.render(Minecraft.getMinecraft(), tile.getWorldObj(), interp);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(SpaceBlocks.orrery);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, 3.0, 0.0);
            GL11.glScaled(6.0, 6.0, 6.0);
         }

         @Override
         public void renderCommon() {
            Minecraft.getMinecraft().renderEngine.bindTexture(SolarSystem.kerbol.texture);
            Tessellator.instance.disableColor();
            SpaceRenderUtil.renderBlock(Tessellator.instance, 0.375, 0.625);
         }
      };
   }
}
