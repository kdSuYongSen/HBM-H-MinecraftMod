package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.TileEntityMachineHephaestus;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderHephaestus extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.hephaestus_tex);
      ResourceManager.hephaestus.renderPart("Main");
      TileEntityMachineHephaestus geo = (TileEntityMachineHephaestus)tile;
      float movement = geo.prevRot + (geo.rot - geo.prevRot) * interp;
      boolean isOn = geo.bufferedHeat > 0;
      GL11.glPushMatrix();
      GL11.glRotatef(movement, 0.0F, 1.0F, 0.0F);

      for (int i = 0; i < 3; i++) {
         ResourceManager.hephaestus.renderPart("Rotor");
         GL11.glRotated(120.0, 0.0, 1.0, 0.0);
      }

      GL11.glEnable(2884);
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      if (isOn) {
         this.bindTexture(RenderCrucible.lava);
         GL11.glPushAttrib(64);
         GL11.glDisable(2896);
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
      } else {
         this.bindTexture(RenderExcavator.cobble);
         GL11.glColor3f(0.5F, 0.5F, 0.5F);
      }

      GL11.glMatrixMode(5890);
      GL11.glLoadIdentity();
      GL11.glScalef(0.5F, 0.5F, 0.5F);
      GL11.glTranslatef(0.0F, movement / 10.0F, 0.0F);
      ResourceManager.hephaestus.renderPart("Core");
      GL11.glMatrixMode(5890);
      GL11.glLoadIdentity();
      GL11.glMatrixMode(5888);
      if (isOn) {
         GL11.glEnable(2896);
         GL11.glPopAttrib();
      } else {
         GL11.glColor3f(1.0F, 1.0F, 1.0F);
      }

      GL11.glPopMatrix();
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_hephaestus);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -4.5, 0.0);
            GL11.glScaled(2.25, 2.25, 2.25);
         }

         @Override
         public void renderCommon() {
            GL11.glScaled(0.5, 0.5, 0.5);
            GL11.glDisable(2884);
            GL11.glShadeModel(7425);
            RenderHephaestus.this.bindTexture(ResourceManager.hephaestus_tex);
            ResourceManager.hephaestus.renderPart("Main");
            GL11.glPushMatrix();

            for (int i = 0; i < 3; i++) {
               ResourceManager.hephaestus.renderPart("Rotor");
               GL11.glRotated(120.0, 0.0, 1.0, 0.0);
            }

            GL11.glEnable(2884);
            GL11.glShadeModel(7424);
            GL11.glPopMatrix();
            RenderHephaestus.this.bindTexture(RenderExcavator.cobble);
            ResourceManager.hephaestus.renderPart("Core");
         }
      };
   }
}
