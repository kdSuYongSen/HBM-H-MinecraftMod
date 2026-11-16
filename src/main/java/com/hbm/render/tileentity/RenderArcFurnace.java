package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.TileEntityMachineArcFurnaceLarge;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderArcFurnace extends TileEntitySpecialRenderer implements IItemRendererProvider {
   private static float lastX;
   private static float lastY;

   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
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

      TileEntityMachineArcFurnaceLarge arc = (TileEntityMachineArcFurnaceLarge)tile;
      float lift = arc.prevLid + (arc.lid - arc.prevLid) * interp;
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.arc_furnace_tex);
      ResourceManager.arc_furnace.renderPart("Furnace");
      if (!arc.liquids.isEmpty()) {
         fullbright(true);
         GL11.glTranslated(0.0, -1.75 + TileEntityMachineArcFurnaceLarge.getStackAmount(arc.liquids) * 1.75 / TileEntityMachineArcFurnaceLarge.maxLiquid, 0.0);
         ResourceManager.arc_furnace.renderPart("ContentsHot");
         fullbright(false);
      } else if (arc.hasMaterial) {
         ResourceManager.arc_furnace.renderPart("ContentsCold");
      }

      GL11.glTranslated(0.0, 2.0F * lift, 0.0);
      if (arc.isProgressing) {
         GL11.glTranslated(0.0, 0.0, Math.sin((float)arc.getWorldObj().getTotalWorldTime() + interp) * 0.005);
      }

      ResourceManager.arc_furnace.renderPart("Lid");
      if (arc.electrodes[0] != 0) {
         ResourceManager.arc_furnace.renderPart("Ring1");
      }

      if (arc.electrodes[1] != 0) {
         ResourceManager.arc_furnace.renderPart("Ring2");
      }

      if (arc.electrodes[2] != 0) {
         ResourceManager.arc_furnace.renderPart("Ring3");
      }

      if (arc.electrodes[0] == 1) {
         ResourceManager.arc_furnace.renderPart("Electrode1");
      }

      if (arc.electrodes[1] == 1) {
         ResourceManager.arc_furnace.renderPart("Electrode2");
      }

      if (arc.electrodes[2] == 1) {
         ResourceManager.arc_furnace.renderPart("Electrode3");
      }

      fullbright(true);
      if (arc.electrodes[0] == 2) {
         ResourceManager.arc_furnace.renderPart("Electrode1Hot");
      }

      if (arc.electrodes[1] == 2) {
         ResourceManager.arc_furnace.renderPart("Electrode2Hot");
      }

      if (arc.electrodes[2] == 2) {
         ResourceManager.arc_furnace.renderPart("Electrode3Hot");
      }

      if (arc.electrodes[0] == 3) {
         ResourceManager.arc_furnace.renderPart("Electrode1Short");
      }

      if (arc.electrodes[1] == 3) {
         ResourceManager.arc_furnace.renderPart("Electrode2Short");
      }

      if (arc.electrodes[2] == 3) {
         ResourceManager.arc_furnace.renderPart("Electrode3Short");
      }

      fullbright(false);
      if (arc.electrodes[0] != 0) {
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 5.5, 0.5);
         if (arc.isProgressing) {
            GL11.glRotated(Math.sin(((float)arc.getWorldObj().getTotalWorldTime() + interp) / 2.0F) * 30.0, 1.0, 0.0, 0.0);
         }

         GL11.glTranslated(0.0, -5.5, -0.5);
         ResourceManager.arc_furnace.renderPart("Cable1");
         GL11.glPopMatrix();
      }

      if (arc.electrodes[1] != 0) {
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 5.5, 0.0);
         if (arc.isProgressing) {
            GL11.glRotated(Math.sin(((float)arc.getWorldObj().getTotalWorldTime() + interp) / 2.0F) * 30.0, 1.0, 0.0, 0.0);
         }

         GL11.glTranslated(0.0, -5.5, 0.0);
         ResourceManager.arc_furnace.renderPart("Cable2");
         GL11.glPopMatrix();
      }

      if (arc.electrodes[2] != 0) {
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 5.5, -0.5);
         if (arc.isProgressing) {
            GL11.glRotated(Math.sin(((float)arc.getWorldObj().getTotalWorldTime() + interp) / 2.0F) * 30.0, 1.0, 0.0, 0.0);
         }

         GL11.glTranslated(0.0, -5.5, 0.5);
         ResourceManager.arc_furnace.renderPart("Cable3");
         GL11.glPopMatrix();
      }

      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   public static void fullbright(boolean on) {
      if (on) {
         lastX = OpenGlHelper.lastBrightnessX;
         lastY = OpenGlHelper.lastBrightnessY;
         GL11.glPushMatrix();
         GL11.glPushAttrib(64);
         GL11.glDisable(2896);
         GL11.glDisable(2884);
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
      } else {
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, lastX, lastY);
         GL11.glEnable(2896);
         GL11.glPopAttrib();
         GL11.glPopMatrix();
      }
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_arc_furnace);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -3.0, 0.0);
            GL11.glScaled(3.5, 3.5, 3.5);
         }

         @Override
         public void renderCommon() {
            GL11.glScaled(0.5, 0.5, 0.5);
            GL11.glShadeModel(7425);
            RenderArcFurnace.this.bindTexture(ResourceManager.arc_furnace_tex);
            ResourceManager.arc_furnace.renderPart("Furnace");
            ResourceManager.arc_furnace.renderPart("Lid");
            ResourceManager.arc_furnace.renderPart("Ring1");
            ResourceManager.arc_furnace.renderPart("Ring2");
            ResourceManager.arc_furnace.renderPart("Ring3");
            ResourceManager.arc_furnace.renderPart("Electrode1");
            ResourceManager.arc_furnace.renderPart("Electrode2");
            ResourceManager.arc_furnace.renderPart("Electrode3");
            ResourceManager.arc_furnace.renderPart("Cable1");
            ResourceManager.arc_furnace.renderPart("Cable2");
            ResourceManager.arc_furnace.renderPart("Cable3");
            GL11.glShadeModel(7424);
         }
      };
   }
}
