package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.recipes.FusionRecipe;
import com.hbm.main.MainRegistry;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.fusion.TileEntityFusionTorus;
import com.hbm.util.BobMathUtil;
import com.hbm.util.Clock;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderFusionTorus extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      TileEntityFusionTorus torus = (TileEntityFusionTorus)tile;
      if (torus.tilted) {
         GL11.glTranslated(0.0, -1.0, 0.0);
         GL11.glRotated(10.0, 0.0, 0.0, 1.0);
         GL11.glRotated(5.0, 0.0, 1.0, 0.0);
      }

      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.fusion_torus_tex);
      ResourceManager.fusion_torus.renderPart("Torus");
      GL11.glPushMatrix();
      float rot = torus.prevMagnet + (torus.magnet - torus.prevMagnet) * interp;
      GL11.glRotatef(rot, 0.0F, 1.0F, 0.0F);
      ResourceManager.fusion_torus.renderPart("Magnet");
      GL11.glPopMatrix();
      if (torus.connections[0]) {
         ResourceManager.fusion_torus.renderPart("Bolts2");
      }

      if (torus.connections[1]) {
         ResourceManager.fusion_torus.renderPart("Bolts4");
      }

      if (torus.connections[2]) {
         ResourceManager.fusion_torus.renderPart("Bolts3");
      }

      if (torus.connections[3]) {
         ResourceManager.fusion_torus.renderPart("Bolts1");
      }

      FusionRecipe recipe = (FusionRecipe)torus.fusionModule.getRecipe();
      if (torus.plasmaEnergy > 0L && recipe != null) {
         long time = Clock.get_ms() + torus.timeOffset;
         float alpha = 0.35F + (float)(Math.sin(time / 1000.0) * 0.25);
         float r = recipe.r;
         float g = recipe.g;
         float b = recipe.b;
         double mainOsc = BobMathUtil.sps(time / 1000.0) % 1.0;
         double glowOsc = Math.sin(time / 2000.0) % 1.0;
         double glowExtra = time / 10000.0 % 1.0;
         double sparkleSpin = time / 500.0 * -1.0 % 1.0;
         double sparkleOsc = Math.sin(time / 1000.0) * 0.5 % 1.0;
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
         GL11.glDisable(2884);
         GL11.glDisable(2896);
         GL11.glPushAttrib(64);
         GL11.glDisable(3008);
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 1);
         GL11.glDepthMask(false);
         GL11.glColor4f(r, g, b, alpha);
         GL11.glMatrixMode(5890);
         GL11.glLoadIdentity();
         this.bindTexture(ResourceManager.fusion_plasma_tex);
         GL11.glTranslated(0.0, mainOsc, 0.0);
         ResourceManager.fusion_torus.renderPart("Plasma");
         GL11.glMatrixMode(5890);
         GL11.glLoadIdentity();
         GL11.glMatrixMode(5888);
         if (MainRegistry.proxy.me().getDistanceSq(torus.xCoord + 0.5, torus.yCoord + 2.5, torus.zCoord + 0.5) < 10000.0) {
            GL11.glColor4f(r * 2.0F, g * 2.0F, b * 2.0F, alpha * 2.0F);
            GL11.glMatrixMode(5890);
            GL11.glLoadIdentity();
            this.bindTexture(ResourceManager.fusion_plasma_glow_tex);
            GL11.glTranslated(0.0, glowOsc + glowExtra, 0.0);
            ResourceManager.fusion_torus.renderPart("Plasma");
            GL11.glMatrixMode(5890);
            GL11.glLoadIdentity();
            GL11.glMatrixMode(5888);
            GL11.glColor4f(r * 2.0F, g * 2.0F, b * 2.0F, 0.75F);
            GL11.glMatrixMode(5890);
            GL11.glLoadIdentity();
            this.bindTexture(ResourceManager.fusion_plasma_sparkle_tex);
            GL11.glTranslated(sparkleSpin, sparkleOsc, 0.0);
            ResourceManager.fusion_torus.renderPart("Plasma");
            GL11.glMatrixMode(5890);
            GL11.glLoadIdentity();
            GL11.glMatrixMode(5888);
         }

         GL11.glEnable(2896);
         GL11.glEnable(3008);
         GL11.glDisable(3042);
         GL11.glDepthMask(true);
         GL11.glPopAttrib();
         GL11.glEnable(2884);
      }

      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.fusion_torus);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glScaled(2.0, 2.0, 2.0);
         }

         @Override
         public void renderCommon() {
            GL11.glScaled(0.5, 0.5, 0.5);
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glShadeModel(7425);
            RenderFusionTorus.this.bindTexture(ResourceManager.fusion_torus_tex);
            ResourceManager.fusion_torus.renderPart("Torus");
            GL11.glPushMatrix();
            double rot = System.currentTimeMillis() / 5L % 360L;
            GL11.glRotated(rot, 0.0, 1.0, 0.0);
            ResourceManager.fusion_torus.renderPart("Magnet");
            GL11.glPopMatrix();
            GL11.glShadeModel(7424);
         }
      };
   }
}
