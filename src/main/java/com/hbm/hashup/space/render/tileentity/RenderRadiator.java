// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/tileentity/RenderRadiator.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import com.hbm.render.tileentity.IItemRendererProvider;
import com.hbm.hashup.space.content.SpaceResources;
import com.hbm.hashup.space.content.SpaceMachineBlocks;

public class RenderRadiator extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y + 0.5, z + 0.5);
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

      GL11.glTranslatef(-0.5F, 0.0F, 0.0F);
      GL11.glRotatef(-90.0F, 0.0F, 0.0F, 1.0F);
      GL11.glShadeModel(7425);
      this.bindTexture(SpaceResources.radiator_tex);
      SpaceResources.radiator.renderAll();
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(SpaceMachineBlocks.machine_radiator);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -5.0, 0.0);
            GL11.glScaled(1.2, 1.2, 1.2);
         }

         @Override
         public void renderCommon() {
            GL11.glScaled(0.75, 0.75, 0.75);
            GL11.glShadeModel(7425);
            RenderRadiator.this.bindTexture(SpaceResources.radiator_tex);
            SpaceResources.radiator.renderAll();
            GL11.glShadeModel(7424);
         }
      };
   }
}
