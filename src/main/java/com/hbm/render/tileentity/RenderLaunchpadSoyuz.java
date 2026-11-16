package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.util.SoyuzPronter;
import com.hbm.tileentity.machine.TileEntityLaunchpadSoyuz;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderLaunchpadSoyuz extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      float rotation = 0.0F;
      switch (tile.getBlockMetadata() - 10) {
         case 2:
            rotation = 90.0F;
            break;
         case 3:
            rotation = 270.0F;
            break;
         case 4:
            rotation = 180.0F;
            break;
         case 5:
            rotation = 0.0F;
      }

      GL11.glRotatef(rotation, 0.0F, 1.0F, 0.0F);
      GL11.glTranslated(-4.0, 0.0, -4.0);
      TileEntityLaunchpadSoyuz launchpad = (TileEntityLaunchpadSoyuz)tile;
      float rotor = MathHelper.clamp_float(launchpad.getInterpPos(6, interp) * -180.0F + 180.0F, 0.0F, 180.0F);
      float carriage = MathHelper.clamp_float(launchpad.getInterpPos(5, interp) * -19.5F + 19.5F, 0.0F, 19.5F);
      float wheels = (float)(carriage * 360.0 / Math.PI);
      float tilt = launchpad.getInterpPos(7, interp) * 1.0F;
      boolean renderSoyuz = launchpad.loadedType >= 0 && launchpad.soyuzStatus != TileEntityLaunchpadSoyuz.SoyuzStatus.ABSENT;
      boolean lockSoyuz = launchpad.soyuzStatus == TileEntityLaunchpadSoyuz.SoyuzStatus.LAUNCHING;
      if (renderSoyuz && lockSoyuz) {
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 4.0, 0.0);
         GL11.glRotatef(rotation, 0.0F, -1.0F, 0.0F);
         SoyuzPronter.prontSoyuz(launchpad.loadedType);
         GL11.glPopMatrix();
      }

      GL11.glEnable(2896);
      GL11.glEnable(2884);
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.launchpad_soyuz_tex);
      ResourceManager.launchpad_soyuz.renderPart("Launchpad");

      for (int i = 1; i <= 5; i++) {
         GL11.glPushMatrix();
         float ext = i == 5 ? 3.0F : 4.5F;
         float strut = MathHelper.clamp_float(launchpad.getInterpPos(i - 1, interp) * -ext + ext, 0.0F, ext);
         GL11.glTranslated(0.0, 0.0, strut);
         ResourceManager.launchpad_soyuz.renderPart("Strut" + i);
         GL11.glPopMatrix();
      }

      GL11.glTranslated(0.0, 0.0, -carriage);
      GL11.glTranslated(0.0, 1.5, -32.0);
      GL11.glRotated(-tilt, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -1.5, 32.0);
      ResourceManager.launchpad_soyuz.renderPart("Carriage");
      double[] wheelsForward = new double[]{17.0, 19.0, 29.0, 31.0};
      double[] wheelsSide = new double[]{6.75, 5.25, -5.25, -6.75};

      for (int i = 1; i <= 4; i++) {
         for (int j = 1; j <= 4; j++) {
            GL11.glPushMatrix();
            double v0 = wheelsForward[i - 1];
            double v1 = wheelsSide[j - 1];
            GL11.glTranslated(v1, 0.0, -v0);
            GL11.glRotated(wheels * (j % 2 == 0 ? -1 : 1), 0.0, 1.0, 0.0);
            GL11.glTranslated(-v1, 0.0, v0);
            ResourceManager.launchpad_soyuz.renderPart("Wheel_" + i + "_" + j);
            GL11.glPopMatrix();
         }
      }

      GL11.glTranslated(0.0, 24.5, -18.0);
      GL11.glRotated(-rotor, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -24.5, 18.0);
      ResourceManager.launchpad_soyuz.renderPart("Rotor");
      GL11.glTranslated(0.0, 24.5, -6.0);
      GL11.glRotated(rotor, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -24.5, 6.0);
      ResourceManager.launchpad_soyuz.renderPart("Mount");
      if (renderSoyuz && !lockSoyuz) {
         GL11.glTranslated(0.0, 4.0, 0.0);
         GL11.glRotatef(rotation, 0.0F, -1.0F, 0.0F);
         SoyuzPronter.prontSoyuz(launchpad.loadedType);
      }

      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.launchpad_soyuz);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(6.0, -1.5, 0.0);
            GL11.glScaled(1.125, 1.125, 1.125);
            GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         }

         @Override
         public void renderCommon() {
            GL11.glScaled(0.25, 0.25, 0.25);
            GL11.glShadeModel(7425);
            RenderLaunchpadSoyuz.this.bindTexture(ResourceManager.launchpad_soyuz_tex);
            ResourceManager.launchpad_soyuz.renderPart("Launchpad");
            GL11.glTranslated(0.0, 0.0, 3.25);
            ResourceManager.launchpad_soyuz.renderPart("Strut1");
            ResourceManager.launchpad_soyuz.renderPart("Strut2");
            ResourceManager.launchpad_soyuz.renderPart("Strut3");
            ResourceManager.launchpad_soyuz.renderPart("Strut4");
            ResourceManager.launchpad_soyuz.renderPart("Strut5");
            GL11.glShadeModel(7424);
         }
      };
   }
}
