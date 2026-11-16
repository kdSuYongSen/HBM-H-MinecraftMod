package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.main.MainRegistry;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.tileentity.machine.fusion.TileEntityFusionPlasmaForge;
import com.hbm.util.BobMathUtil;
import com.hbm.util.Clock;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderFusionPlasmaForge extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public static EntityItem dummy;

   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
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

      TileEntityFusionPlasmaForge forge = (TileEntityFusionPlasmaForge)tile;
      GL11.glShadeModel(7425);
      if (forge.connected) {
         GL11.glPushMatrix();
         GL11.glTranslated(-2.0, 0.0, 0.0);
         this.bindTexture(ResourceManager.fusion_torus_tex);
         ResourceManager.fusion_torus.renderPart("Bolts1");
         GL11.glPopMatrix();
      }

      this.bindTexture(ResourceManager.fusion_plasma_forge_tex);
      ResourceManager.fusion_plasma_forge.renderPart("Body");
      GenericRecipe recipe = forge.plasmaModule.getRecipe();
      this.renderPlasma(forge);
      this.renderItem(forge, recipe, interp);
      this.renderBeam(forge, recipe, interp);
      this.bindTexture(ResourceManager.fusion_plasma_forge_tex);
      double[] striker = forge.armStriker.getPositions(interp);
      double[] jet = forge.armJet.getPositions(interp);
      double rotor = forge.prevRing + (forge.ring - forge.prevRing) * interp;
      GL11.glPushMatrix();
      GL11.glRotated(rotor, 0.0, 1.0, 0.0);
      GL11.glPushMatrix();
      ResourceManager.fusion_plasma_forge.renderPart("SliderStriker");
      GL11.glTranslated(-2.75, 2.5, 0.0);
      GL11.glRotated(-striker[0], 0.0, 0.0, 1.0);
      GL11.glTranslated(2.75, -2.5, 0.0);
      ResourceManager.fusion_plasma_forge.renderPart("ArmLowerStriker");
      GL11.glTranslated(-2.75, 3.75, 0.0);
      GL11.glRotated(-striker[1], 0.0, 0.0, 1.0);
      GL11.glTranslated(2.75, -3.75, 0.0);
      ResourceManager.fusion_plasma_forge.renderPart("ArmUpperStriker");
      GL11.glTranslated(-1.5, 3.75, 0.0);
      GL11.glRotated(-striker[2], 0.0, 0.0, 1.0);
      GL11.glTranslated(1.5, -3.75, 0.0);
      ResourceManager.fusion_plasma_forge.renderPart("StrikerMount");
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 3.375, 0.5);
      GL11.glRotated(striker[3], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -3.375, -0.5);
      ResourceManager.fusion_plasma_forge.renderPart("StrikerRight");
      GL11.glTranslated(0.0, -striker[4], 0.0);
      ResourceManager.fusion_plasma_forge.renderPart("PistonRight");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 3.375, -0.5);
      GL11.glRotated(-striker[3], 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -3.375, 0.5);
      ResourceManager.fusion_plasma_forge.renderPart("StrikerLeft");
      GL11.glTranslated(0.0, -striker[5], 0.0);
      ResourceManager.fusion_plasma_forge.renderPart("PistonLeft");
      GL11.glPopMatrix();
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      ResourceManager.fusion_plasma_forge.renderPart("SliderJet");
      GL11.glTranslated(2.75, 2.5, 0.0);
      GL11.glRotated(jet[0], 0.0, 0.0, 1.0);
      GL11.glTranslated(-2.75, -2.5, 0.0);
      ResourceManager.fusion_plasma_forge.renderPart("ArmLowerJet");
      GL11.glTranslated(2.75, 3.75, 0.0);
      GL11.glRotated(jet[1], 0.0, 0.0, 1.0);
      GL11.glTranslated(-2.75, -3.75, 0.0);
      ResourceManager.fusion_plasma_forge.renderPart("ArmUpperJet");
      GL11.glTranslated(1.5, 3.75, 0.0);
      GL11.glRotated(jet[2], 0.0, 0.0, 1.0);
      GL11.glTranslated(-1.5, -3.75, 0.0);
      ResourceManager.fusion_plasma_forge.renderPart("Jet");
      if (forge.didProcess && forge.armJet.angles[2] == forge.armJet.prevAngles[2] && forge.armJet.angles[2] != 0.0) {
         this.renderJet(forge);
      }

      GL11.glPopMatrix();
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   protected void renderJet(TileEntityFusionPlasmaForge forge) {
      GL11.glShadeModel(7425);
      GL11.glDisable(2896);
      GL11.glEnable(3042);
      GL11.glAlphaFunc(516, 0.0F);
      GL11.glDepthMask(false);
      GL11.glBlendFunc(770, 1);
      GL11.glDisable(2896);
      GL11.glDisable(2884);
      GL11.glDisable(3553);
      GL11.glColor3f(1.0F, 1.0F, 1.0F);
      double outerLen = 1.0 + MainRegistry.proxy.me().getRNG().nextDouble() * 0.125;
      double narrow = 0.01;
      double side = 0.125;
      double near = 1.375;
      double far = 1.625;
      Tessellator tess = Tessellator.instance;
      tess.startDrawingQuads();
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 1.0F);
      tess.addVertex(near, 3.0, side);
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 1.0F);
      tess.addVertex(far, 3.0, side);
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 0.0F);
      tess.addVertex(far - narrow, 3.0 - outerLen, side - narrow);
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 0.0F);
      tess.addVertex(near + narrow, 3.0 - outerLen, side - narrow);
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 1.0F);
      tess.addVertex(near, 3.0, -side);
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 1.0F);
      tess.addVertex(far, 3.0, -side);
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 0.0F);
      tess.addVertex(far - narrow, 3.0 - outerLen, -side + narrow);
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 0.0F);
      tess.addVertex(near + narrow, 3.0 - outerLen, -side + narrow);
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 1.0F);
      tess.addVertex(near, 3.0, side);
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 1.0F);
      tess.addVertex(near, 3.0, -side);
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 0.0F);
      tess.addVertex(near + narrow, 3.0 - outerLen, -side + narrow);
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 0.0F);
      tess.addVertex(near + narrow, 3.0 - outerLen, side - narrow);
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 1.0F);
      tess.addVertex(far, 3.0, side);
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 1.0F);
      tess.addVertex(far, 3.0, -side);
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 0.0F);
      tess.addVertex(far - narrow, 3.0 - outerLen, -side + narrow);
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 0.0F);
      tess.addVertex(far - narrow, 3.0 - outerLen, side - narrow);
      narrow = 0.09375;
      outerLen *= 1.5;
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 1.0F);
      tess.addVertex(near, 3.0, side);
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 1.0F);
      tess.addVertex(far, 3.0, side);
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 0.0F);
      tess.addVertex(far - narrow, 3.0 - outerLen, side - narrow);
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 0.0F);
      tess.addVertex(near + narrow, 3.0 - outerLen, side - narrow);
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 1.0F);
      tess.addVertex(near, 3.0, -side);
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 1.0F);
      tess.addVertex(far, 3.0, -side);
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 0.0F);
      tess.addVertex(far - narrow, 3.0 - outerLen, -side + narrow);
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 0.0F);
      tess.addVertex(near + narrow, 3.0 - outerLen, -side + narrow);
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 1.0F);
      tess.addVertex(near, 3.0, side);
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 1.0F);
      tess.addVertex(near, 3.0, -side);
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 0.0F);
      tess.addVertex(near + narrow, 3.0 - outerLen, -side + narrow);
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 0.0F);
      tess.addVertex(near + narrow, 3.0 - outerLen, side - narrow);
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 1.0F);
      tess.addVertex(far, 3.0, side);
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 1.0F);
      tess.addVertex(far, 3.0, -side);
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 0.0F);
      tess.addVertex(far - narrow, 3.0 - outerLen, -side + narrow);
      tess.setColorRGBA_F(forge.plasmaRed, forge.plasmaGreen, forge.plasmaBlue, 0.0F);
      tess.addVertex(far - narrow, 3.0 - outerLen, side - narrow);
      tess.draw();
      GL11.glDepthMask(true);
      GL11.glEnable(3553);
      GL11.glEnable(2884);
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glEnable(2896);
      GL11.glDisable(3042);
   }

   protected void renderPlasma(TileEntityFusionPlasmaForge forge) {
      if (forge.plasmaEnergySync <= 0L) {
         GL11.glColor3f(0.0F, 0.0F, 0.0F);
         GL11.glDisable(3553);
         ResourceManager.fusion_plasma_forge.renderPart("Plasma");
         GL11.glEnable(3553);
         GL11.glColor3f(1.0F, 1.0F, 1.0F);
      } else {
         RenderArcFurnace.fullbright(true);
         long time = Clock.get_ms() + forge.timeOffset;
         float alpha = 0.5F + (float)(Math.sin(time / 500.0) * 0.25);
         double mainOsc = BobMathUtil.sps(time / 750.0) % 1.0;
         double glowOsc = Math.sin(time / 1000.0) % 1.0;
         double glowExtra = time / 10000.0 % 1.0;
         GL11.glColor3f(forge.plasmaRed * alpha, forge.plasmaGreen * alpha, forge.plasmaBlue * alpha);
         GL11.glMatrixMode(5890);
         GL11.glLoadIdentity();
         this.bindTexture(ResourceManager.fusion_plasma_tex);
         GL11.glTranslated(0.0, mainOsc, 0.0);
         ResourceManager.fusion_plasma_forge.renderPart("Plasma");
         GL11.glMatrixMode(5890);
         GL11.glLoadIdentity();
         GL11.glMatrixMode(5888);
         GL11.glDisable(3008);
         GL11.glEnable(3042);
         GL11.glBlendFunc(770, 1);
         GL11.glDepthMask(false);
         GL11.glColor3f(forge.plasmaRed * 2.0F, forge.plasmaGreen * 2.0F, forge.plasmaBlue * 2.0F);
         GL11.glMatrixMode(5890);
         GL11.glLoadIdentity();
         this.bindTexture(ResourceManager.fusion_plasma_glow_tex);
         GL11.glTranslated(0.0, glowOsc + glowExtra, 0.0);
         ResourceManager.fusion_plasma_forge.renderPart("Plasma");
         GL11.glMatrixMode(5890);
         GL11.glLoadIdentity();
         GL11.glMatrixMode(5888);
         glowOsc = Math.sin(time / 600.0 + 2.0) % 1.0;
         glowExtra = time / 5000.0 % 1.0;
         GL11.glMatrixMode(5890);
         GL11.glLoadIdentity();
         this.bindTexture(ResourceManager.fusion_plasma_glow_tex);
         GL11.glTranslated(0.0, glowOsc + glowExtra, 0.0);
         ResourceManager.fusion_plasma_forge.renderPart("Plasma");
         GL11.glMatrixMode(5890);
         GL11.glLoadIdentity();
         GL11.glMatrixMode(5888);
         GL11.glEnable(3008);
         GL11.glDisable(3042);
         GL11.glDepthMask(true);
         RenderArcFurnace.fullbright(false);
      }

      GL11.glColor3f(1.0F, 1.0F, 1.0F);
   }

   protected void renderItem(TileEntityFusionPlasmaForge forge, GenericRecipe recipe, float interp) {
      if (recipe != null) {
         if (!(MainRegistry.proxy.me().getDistanceSq(forge.xCoord + 0.5, forge.yCoord + 1, forge.zCoord + 0.5) > 1225.0)) {
            GL11.glPushMatrix();
            GL11.glRotated(90.0, 0.0, 1.0, 0.0);
            GL11.glTranslated(0.0, 1.75, 0.0);
            ItemStack stack = recipe.getIcon();
            stack.stackSize = 1;
            if (stack.getItemSpriteNumber() != 0 || !(stack.getItem() instanceof ItemBlock)) {
               GL11.glRotated(90.0, 0.0, 1.0, 0.0);
            } else if (RenderBlocks.renderItemIn3d(Block.getBlockFromItem(stack.getItem()).getRenderType())) {
               GL11.glTranslated(0.0, -0.0625, 0.0);
            } else {
               GL11.glScaled(0.5, 0.5, 0.5);
            }

            GL11.glTranslated(0.0, Math.sin((MainRegistry.proxy.me().ticksExisted + interp) * 0.1) * 0.0625, 0.0);
            GL11.glScaled(1.5, 1.5, 1.5);
            if (dummy == null || dummy.worldObj != forge.getWorldObj()) {
               dummy = new EntityItem(forge.getWorldObj(), 0.0, 0.0, 0.0, stack);
            }

            dummy.setEntityItemStack(stack);
            dummy.hoverStart = 0.0F;
            RenderItem.renderInFrame = true;
            RenderManager.instance.renderEntityWithPosYaw(dummy, 0.0, 0.0, 0.0, 0.0F, 0.0F);
            RenderItem.renderInFrame = false;
            GL11.glPopMatrix();
         }
      }
   }

   public void renderBeam(TileEntityFusionPlasmaForge forge, GenericRecipe recipe, float interp) {
      if (recipe != null) {
         if (!(MainRegistry.proxy.me().getDistanceSq(forge.xCoord + 0.5, forge.yCoord + 1, forge.zCoord + 0.5) > 2500.0)) {
            GL11.glDisable(2896);
            GL11.glEnable(3042);
            GL11.glAlphaFunc(516, 0.0F);
            GL11.glDepthMask(false);
            GL11.glBlendFunc(770, 1);
            GL11.glDisable(2896);
            GL11.glDisable(2884);
            GL11.glShadeModel(7425);
            this.bindTexture(Fluids.STELLAR_FLUX.getTexture());
            double offset = (MainRegistry.proxy.me().ticksExisted + interp) / 15.0 % 1.0;
            double in = 0.4375;
            double b = 1.0;
            double t = 1.5;
            double h = b + t;
            Tessellator tess = Tessellator.instance;
            tess.startDrawingQuads();
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 1.0F);
            tess.addVertexWithUV(-in, b, in, offset + t, 0.0);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 0.0F);
            tess.addVertexWithUV(-in, h, in, offset + 0.0, 0.0);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 0.0F);
            tess.addVertexWithUV(-in, h, -in, offset + 0.0, 1.0);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 1.0F);
            tess.addVertexWithUV(-in, b, -in, offset + t, 1.0);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 0.0F);
            tess.addVertexWithUV(in, h, in, offset + 0.0, 0.0);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 1.0F);
            tess.addVertexWithUV(in, b, in, offset + t, 0.0);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 1.0F);
            tess.addVertexWithUV(in, b, -in, offset + t, 1.0);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 0.0F);
            tess.addVertexWithUV(in, h, -in, offset + 0.0, 1.0);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 1.0F);
            tess.addVertexWithUV(in, b, in, offset + t, 0.0);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 0.0F);
            tess.addVertexWithUV(in, h, in, offset + 0.0, 0.0);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 0.0F);
            tess.addVertexWithUV(-in, h, in, offset + 0.0, 1.0);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 1.0F);
            tess.addVertexWithUV(-in, b, in, offset + t, 1.0);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 0.0F);
            tess.addVertexWithUV(in, h, -in, offset + 0.0, 0.0);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 1.0F);
            tess.addVertexWithUV(in, b, -in, offset + t, 0.0);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 1.0F);
            tess.addVertexWithUV(-in, b, -in, offset + t, 1.0);
            tess.setColorRGBA_F(1.0F, 1.0F, 1.0F, 0.0F);
            tess.addVertexWithUV(-in, h, -in, offset + 0.0, 1.0);
            tess.draw();
            GL11.glDepthMask(true);
            GL11.glEnable(2884);
            GL11.glAlphaFunc(516, 0.1F);
            GL11.glEnable(2896);
            GL11.glDisable(3042);
         }
      }
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.fusion_plasma_forge);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -1.0, 0.0);
            GL11.glScaled(2.75, 2.75, 2.75);
            GL11.glRotated(90.0, 0.0, 1.0, 0.0);
         }

         @Override
         public void renderCommon() {
            GL11.glScaled(0.5, 0.5, 0.5);
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glShadeModel(7425);
            RenderFusionPlasmaForge.this.bindTexture(ResourceManager.fusion_plasma_forge_tex);
            ResourceManager.fusion_plasma_forge.renderAllExcept(new String[]{"Plasma"});
            GL11.glDisable(3553);
            GL11.glColor3f(0.0F, 0.0F, 0.0F);
            ResourceManager.fusion_plasma_forge.renderPart("Plasma");
            GL11.glColor3f(1.0F, 1.0F, 1.0F);
            GL11.glEnable(3553);
            GL11.glShadeModel(7424);
         }
      };
   }
}
