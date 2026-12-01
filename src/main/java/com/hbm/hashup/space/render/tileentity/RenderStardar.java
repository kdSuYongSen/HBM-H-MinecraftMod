// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/tileentity/RenderStardar.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.hashup.space.tileentity.machine.TileEntityMachineStardar;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import com.hbm.render.tileentity.IItemRendererProvider;
import com.hbm.hashup.space.content.SpaceResources;
import com.hbm.hashup.space.content.SpaceMachineBlocks;

public class RenderStardar extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float interp) {
      if (te instanceof TileEntityMachineStardar) {
         TileEntityMachineStardar stardar = (TileEntityMachineStardar)te;
         GL11.glPushMatrix();
         GL11.glTranslated(x + 0.5, y - 3.0, z + 0.5);
         GL11.glEnable(2896);
         GL11.glPushMatrix();
         GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
         switch (te.getBlockMetadata() - 10) {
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

         this.bindTexture(SpaceResources.stardar_tex);
         GL11.glShadeModel(7425);
         SpaceResources.stardar.renderPart("base");
         GL11.glPopMatrix();
         float dishYaw = stardar.prevDishYaw + (stardar.dishYaw - stardar.prevDishYaw) * interp;
         float dishPitch = stardar.prevDishPitch + (stardar.dishPitch - stardar.prevDishPitch) * interp;
         float dishOffset = 10.6F;
         GL11.glRotatef(dishYaw, 0.0F, 1.0F, 0.0F);
         SpaceResources.stardar.renderPart("rotation");
         GL11.glShadeModel(7424);
         GL11.glTranslatef(0.0F, dishOffset, 0.0F);
         GL11.glRotatef(dishPitch, 1.0F, 0.0F, 0.0F);
         GL11.glTranslatef(0.0F, -dishOffset, 0.0F);
         SpaceResources.stardar.renderPart("pitch");
         GL11.glPopMatrix();
      }
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -5.0, 0.0);
            GL11.glScaled(1.5, 1.5, 1.5);
         }

         @Override
         public void renderCommon() {
            GL11.glScaled(0.55, 0.55, 0.55);
            GL11.glDisable(2884);
            GL11.glShadeModel(7425);
            RenderStardar.this.bindTexture(SpaceResources.stardar_tex);
            SpaceResources.stardar.renderAll();
            GL11.glShadeModel(7424);
            GL11.glEnable(2884);
         }
      };
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(SpaceMachineBlocks.machine_stardar);
   }
}
