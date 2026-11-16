package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.TileEntityMachineTapeDrive;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderTapeDrive extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      switch (tile.getBlockMetadata()) {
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

      TileEntityMachineTapeDrive tapeDrive = (TileEntityMachineTapeDrive)tile;
      this.bindTexture(ResourceManager.tape_drive_tex);
      ResourceManager.tape_drive.renderPart("Frame");

      for (int i = 0; i < 12; i++) {
         byte tape = tapeDrive.tapes[i];
         if (tape != 0) {
            GL11.glPushMatrix();
            GL11.glTranslated(0.0, 0.25 - 0.5 * (i / 6), 0.3125 - i % 6 * 0.125);
            ResourceManager.tape_drive.renderPart("Drive");
            GL11.glPopMatrix();
         }
      }

      RenderArcFurnace.fullbright(true);
      GL11.glDisable(3553);

      for (int ix = 0; ix < 12; ix++) {
         byte tape = tapeDrive.tapes[ix];
         if (tape != 0) {
            if (tape == 1) {
               GL11.glColor3f(1.0F, 0.0F, 0.0F);
            }

            if (tape == 2) {
               GL11.glColor3f(1.0F, 0.75F, 0.0F);
            }

            if (tape == 3) {
               GL11.glColor3f(0.0F, 1.0F, 0.0F);
            }

            GL11.glPushMatrix();
            GL11.glTranslated(0.0, 0.25 - 0.5 * (ix / 6), 0.3125 - ix % 6 * 0.125);
            ResourceManager.tape_drive.renderPart("Light");
            GL11.glPopMatrix();
         }
      }

      GL11.glColor3f(1.0F, 1.0F, 1.0F);
      GL11.glEnable(3553);
      RenderArcFurnace.fullbright(false);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_tape_drive);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -3.0, 0.0);
            double scale = 5.0;
            GL11.glScaled(scale, scale, scale);
         }

         @Override
         public void renderCommon() {
            GL11.glScaled(2.0, 2.0, 2.0);
            GL11.glShadeModel(7425);
            RenderTapeDrive.this.bindTexture(ResourceManager.tape_drive_tex);
            ResourceManager.tape_drive.renderPart("Frame");
            GL11.glShadeModel(7424);
         }
      };
   }
}
