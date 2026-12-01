// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/tileentity/RenderOrbitalComputer.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.hashup.space.tileentity.machine.TileEntityOrbitalStationComputer;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import com.hbm.render.tileentity.IItemRendererProvider;
import com.hbm.hashup.space.content.SpaceBlocks;
import com.hbm.hashup.space.content.SpaceResources;

public class RenderOrbitalComputer extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float interp) {
      if (te instanceof TileEntityOrbitalStationComputer) {
         TileEntityOrbitalStationComputer computer = (TileEntityOrbitalStationComputer)te;
         GL11.glPushMatrix();
         GL11.glTranslated(x + 0.5, y, z + 0.5);
         GL11.glEnable(2896);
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

         GL11.glShadeModel(7425);
         this.bindTexture(SpaceResources.orbital_computer_tex);
         SpaceResources.orbital_computer.renderAllExcept(new String[]{"Drive"});
         if (computer.hasDrive) {
            this.bindTexture(SpaceResources.orbital_computer_tex);
            SpaceResources.orbital_computer.renderPart("Drive");
         }

         GL11.glShadeModel(7424);
         GL11.glPopMatrix();
      }
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -2.5, 0.0);
            GL11.glScaled(6.0, 6.0, 6.0);
         }

         @Override
         public void renderCommon() {
            GL11.glDisable(2884);
            GL11.glShadeModel(7425);
            RenderOrbitalComputer.this.bindTexture(SpaceResources.orbital_computer_tex);
            SpaceResources.orbital_computer.renderAllExcept(new String[]{"Drive"});
            GL11.glShadeModel(7424);
            GL11.glEnable(2884);
         }
      };
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(SpaceBlocks.orbital_station_computer);
   }
}
