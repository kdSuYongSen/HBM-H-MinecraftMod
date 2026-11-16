package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.TileEntityHeaterFirebox;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderFirebox extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      switch (tile.getBlockMetadata() - 10) {
         case 2:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 5:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      }

      GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
      TileEntityHeaterFirebox firebox = (TileEntityHeaterFirebox)tile;
      this.bindTexture(ResourceManager.heater_firebox_tex);
      ResourceManager.heater_firebox.renderPart("Main");
      GL11.glPushMatrix();
      float door = firebox.prevDoorAngle + (firebox.doorAngle - firebox.prevDoorAngle) * interp;
      GL11.glTranslated(1.375, 0.0, 0.375);
      GL11.glRotatef(door, 0.0F, -1.0F, 0.0F);
      GL11.glTranslated(-1.375, 0.0, -0.375);
      ResourceManager.heater_firebox.renderPart("Door");
      GL11.glPopMatrix();
      if (firebox.wasOn) {
         GL11.glPushMatrix();
         GL11.glPushAttrib(64);
         GL11.glDisable(2896);
         GL11.glDisable(2884);
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
         ResourceManager.heater_firebox.renderPart("InnerBurning");
         GL11.glEnable(2896);
         GL11.glPopAttrib();
         GL11.glPopMatrix();
      } else {
         ResourceManager.heater_firebox.renderPart("InnerEmpty");
      }

      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.heater_firebox);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -1.0, 0.0);
            GL11.glScaled(3.25, 3.25, 3.25);
         }

         @Override
         public void renderCommon() {
            RenderFirebox.this.bindTexture(ResourceManager.heater_firebox_tex);
            ResourceManager.heater_firebox.renderPart("Main");
            ResourceManager.heater_firebox.renderPart("Door");
         }
      };
   }
}
