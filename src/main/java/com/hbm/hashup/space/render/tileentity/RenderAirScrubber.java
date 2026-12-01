// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/tileentity/RenderAirScrubber.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.hashup.space.tileentity.machine.TileEntityAirScrubber;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import com.hbm.render.tileentity.IItemRendererProvider;
import com.hbm.hashup.space.content.SpaceBlocks;
import com.hbm.hashup.space.content.SpaceResources;

public class RenderAirScrubber extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float interp) {
      if (te instanceof TileEntityAirScrubber) {
         TileEntityAirScrubber scrubber = (TileEntityAirScrubber)te;
         GL11.glPushMatrix();
         GL11.glTranslated(x + 0.5, y, z + 0.5);
         GL11.glEnable(2896);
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

         this.bindTexture(SpaceResources.air_scrubber_tex);
         GL11.glShadeModel(7425);
         SpaceResources.air_scrubber.renderPart("Base");
         float rotation = scrubber.prevRot + (scrubber.rot - scrubber.prevRot) * interp;
         GL11.glRotatef(rotation, 0.0F, 1.0F, 0.0F);
         SpaceResources.air_scrubber.renderPart("Fan");
         GL11.glShadeModel(7424);
         GL11.glPopMatrix();
      }
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -4.0, 0.0);
            GL11.glScaled(4.0, 4.0, 4.0);
         }

         @Override
         public void renderCommon() {
            GL11.glScaled(1.5, 1.5, 1.5);
            GL11.glDisable(2884);
            GL11.glShadeModel(7425);
            RenderAirScrubber.this.bindTexture(SpaceResources.air_scrubber_tex);
            SpaceResources.air_scrubber.renderAll();
            GL11.glShadeModel(7424);
            GL11.glEnable(2884);
         }
      };
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(SpaceBlocks.air_scrubber);
   }
}
