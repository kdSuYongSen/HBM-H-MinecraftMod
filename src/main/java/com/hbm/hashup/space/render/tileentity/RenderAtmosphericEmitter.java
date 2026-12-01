// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/tileentity/RenderAtmosphericEmitter.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.hashup.space.tileentity.machine.TileEntityAtmosphericEmitter;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import com.hbm.render.tileentity.IItemRendererProvider;
import com.hbm.hashup.space.content.SpaceBlocks;
import com.hbm.hashup.space.content.SpaceResources;

public class RenderAtmosphericEmitter extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      switch (tileEntity.getBlockMetadata() - 10) {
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

      GL11.glTranslated(-0.5, 0.0, 0.5);
      TileEntityAtmosphericEmitter compressor = (TileEntityAtmosphericEmitter)tileEntity;
      this.bindTexture(SpaceResources.atmo_emitter_tex);
      SpaceResources.atmo_emitter.renderPart("Base");
      float rot = compressor.prevFan + (compressor.fan - compressor.prevFan) * f;
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, 0.0);
      GL11.glRotatef(-rot, 0.0F, 1.0F, 0.0F);
      GL11.glTranslated(0.0, 0.0, 0.0);
      SpaceResources.atmo_emitter.renderPart("Fan");
      GL11.glPopMatrix();
      GL11.glEnable(2884);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(SpaceBlocks.machine_atmo_emitter);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glScaled(4.0, 4.0, 4.0);
            GL11.glTranslated(0.0, -1.0, 0.0);
         }

         @Override
         public void renderCommon() {
            RenderAtmosphericEmitter.this.bindTexture(SpaceResources.atmo_emitter_tex);
            SpaceResources.atmo_emitter.renderAll();
         }
      };
   }
}
