package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.TileEntityMachineMixer;
import java.awt.Color;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderMixer extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.mixer_tex);
      ResourceManager.mixer.renderPart("Main");
      TileEntityMachineMixer mixer = (TileEntityMachineMixer)tile;
      GL11.glPushMatrix();
      GL11.glRotatef(mixer.prevRotation + (mixer.rotation - mixer.prevRotation) * interp, 0.0F, -1.0F, 0.0F);
      ResourceManager.mixer.renderPart("Mixer");
      GL11.glPopMatrix();
      int totalFill = 0;
      int totalMax = 0;

      for (FluidTank tank : mixer.tanks) {
         if (tank.getTankType() != Fluids.NONE) {
            totalFill += tank.getFill();
            totalMax += tank.getMaxFill();
         }
      }

      if (totalFill > 0) {
         GL11.glDepthMask(false);
         GL11.glDisable(3553);
         GL11.glEnable(3042);
         GL11.glAlphaFunc(516, 0.0F);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         Color color = new Color(mixer.tanks[2].getTankType().getColor());
         GL11.glColor4f(color.getRed() / 255.0F, color.getGreen() / 255.0F, color.getBlue() / 255.0F, 0.75F);
         GL11.glTranslated(0.0, 1.0, 0.0);
         GL11.glScaled(1.0, (double)totalFill / totalMax * 0.99, 1.0);
         GL11.glTranslated(0.0, -1.0, 0.0);
         ResourceManager.mixer.renderPart("Fluid");
         GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
         GL11.glDepthMask(true);
         GL11.glAlphaFunc(516, 0.1F);
         GL11.glDisable(3042);
         GL11.glEnable(3553);
      }

      GL11.glShadeModel(7424);
      GL11.glEnable(2884);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_mixer);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -5.0, 0.0);
            GL11.glScaled(5.0, 5.0, 5.0);
         }

         @Override
         public void renderCommon() {
            GL11.glRotated(180.0, 0.0, 1.0, 0.0);
            GL11.glDisable(2884);
            GL11.glShadeModel(7425);
            RenderMixer.this.bindTexture(ResourceManager.mixer_tex);
            ResourceManager.mixer.renderPart("Main");
            ResourceManager.mixer.renderPart("Mixer");
            GL11.glShadeModel(7424);
            GL11.glEnable(2884);
         }
      };
   }
}
