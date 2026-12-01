// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/tileentity/RenderDysonConverterAnatmogenesis.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.hashup.space.tileentity.machine.TileEntityDysonConverterAnatmogenesis;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import com.hbm.render.tileentity.IItemRendererProvider;
import com.hbm.hashup.space.content.SpaceResources;
import com.hbm.hashup.space.content.SpaceMachineBlocks;

public class RenderDysonConverterAnatmogenesis extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      TileEntityDysonConverterAnatmogenesis converter = (TileEntityDysonConverterAnatmogenesis)tileEntity;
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

      GL11.glShadeModel(7425);
      this.bindTexture(SpaceResources.dyson_anatmogenesis_tex);
      SpaceResources.dyson_anatmogenesis.renderPart("Anatmogenesis");
      if (converter.isConverting) {
         float t = (float)tileEntity.getWorldObj().getTotalWorldTime() + f;
         GL11.glTranslated(0.0, Math.sin(t * 0.1) * 0.025 + tileEntity.getWorldObj().rand.nextFloat() * 0.02, 0.0);
      }

      SpaceResources.dyson_anatmogenesis.renderPart("Coils");
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -2.0, 0.0);
            GL11.glScaled(2.5, 2.5, 2.5);
         }

         @Override
         public void renderCommon() {
            GL11.glScaled(0.55, 0.55, 0.55);
            GL11.glShadeModel(7425);
            RenderDysonConverterAnatmogenesis.this.bindTexture(SpaceResources.dyson_anatmogenesis_tex);
            SpaceResources.dyson_anatmogenesis.renderAll();
            GL11.glShadeModel(7424);
         }
      };
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(SpaceMachineBlocks.dyson_converter_anatmogenesis);
   }
}
