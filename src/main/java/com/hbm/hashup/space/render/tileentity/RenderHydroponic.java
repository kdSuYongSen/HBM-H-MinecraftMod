// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/tileentity/RenderHydroponic.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.hashup.space.tileentity.machine.TileEntityHydroponic;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import com.hbm.render.tileentity.IItemRendererProvider;
import com.hbm.hashup.space.content.SpaceResources;
import com.hbm.hashup.space.content.SpaceMachineBlocks;

public class RenderHydroponic extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      if (tile instanceof TileEntityHydroponic) {
         TileEntityHydroponic hydro = (TileEntityHydroponic)tile;
         GL11.glPushMatrix();
         GL11.glTranslated(x + 0.5, y, z + 0.5);
         GL11.glEnable(2896);
         GL11.glEnable(2884);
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
         this.bindTexture(SpaceResources.hydroponic_tex);
         SpaceResources.hydroponic.renderPart("Base");
         if (hydro.power >= 200L) {
            GL11.glPushAttrib(64);
            OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
            GL11.glDisable(2884);
            GL11.glEnable(3042);
            GL11.glBlendFunc(770, 1);
            GL11.glDepthMask(false);
            SpaceResources.hydroponic.renderPart("Lights");
            GL11.glDepthMask(true);
            GL11.glDisable(3042);
            GL11.glEnable(2884);
            GL11.glPopAttrib();
         }

         GL11.glShadeModel(7424);
         GL11.glPopMatrix();
      }
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(SpaceMachineBlocks.hydrobay);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -1.75, 0.0);
            GL11.glScaled(3.0, 3.0, 3.0);
         }

         @Override
         public void renderCommon() {
            RenderHydroponic.this.bindTexture(SpaceResources.hydroponic_tex);
            SpaceResources.hydroponic.renderAll();
         }
      };
   }
}
