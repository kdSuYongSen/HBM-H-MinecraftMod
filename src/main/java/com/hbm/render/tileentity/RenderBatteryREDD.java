package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.MainRegistry;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.util.BeamPronter;
import com.hbm.tileentity.machine.storage.TileEntityBatteryREDD;
import com.hbm.util.BobMathUtil;
import com.hbm.util.Clock;
import com.hbm.util.Vec3NT;
import java.util.Random;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderBatteryREDD extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tile, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      switch (tile.getBlockMetadata() - 10) {
         case 2:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 5:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
      }

      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.battery_redd_tex);
      ResourceManager.battery_redd.renderPart("Base");
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 5.5, 0.0);
      TileEntityBatteryREDD redd = (TileEntityBatteryREDD)tile;
      float speed = redd.getSpeed();
      double rot = redd.prevRotation + (redd.rotation - redd.prevRotation) * interp;
      GL11.glRotated(rot, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -5.5, 0.0);
      ResourceManager.battery_redd.renderPart("Wheel");
      RenderArcFurnace.fullbright(true);
      ResourceManager.battery_redd.renderPart("Lights");
      RenderArcFurnace.fullbright(false);
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 5.5, 0.0);
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
      GL11.glDisable(2884);
      GL11.glDisable(3553);
      GL11.glDisable(2896);
      GL11.glPushAttrib(64);
      GL11.glDisable(3008);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 1);
      GL11.glDepthMask(false);
      Vec3NT vec = new Vec3NT(0.0, 0.0, 4.0);
      Tessellator tess = Tessellator.instance;
      tess.startDrawingQuads();
      double len = 4.25;
      double width = 0.125;
      double span = speed * 0.75;
      if (span > 0.0) {
         for (int j = -1; j <= 1; j += 2) {
            for (int i = 0; i < 8; i++) {
               double xOffset = 0.8125 * j;
               vec.setComponents(0.0, 1.0, 0.0);
               vec.rotateAroundXDeg(i * 45.0);
               tess.setColorRGBA_F(1.0F, 1.0F, 0.0F, 0.75F);
               tess.addVertex(xOffset, vec.yCoord * len - vec.yCoord * width, vec.zCoord * len - vec.zCoord * width);
               tess.addVertex(xOffset, vec.yCoord * len + vec.yCoord * width, vec.zCoord * len + vec.zCoord * width);
               vec.rotateAroundXDeg(span);
               tess.setColorRGBA_F(1.0F, 1.0F, 0.0F, 0.5F);
               tess.addVertex(xOffset, vec.yCoord * len + vec.yCoord * width, vec.zCoord * len + vec.zCoord * width);
               tess.addVertex(xOffset, vec.yCoord * len - vec.yCoord * width, vec.zCoord * len - vec.zCoord * width);
               tess.setColorRGBA_F(1.0F, 1.0F, 0.0F, 0.5F);
               tess.addVertex(xOffset, vec.yCoord * len - vec.yCoord * width, vec.zCoord * len - vec.zCoord * width);
               tess.addVertex(xOffset, vec.yCoord * len + vec.yCoord * width, vec.zCoord * len + vec.zCoord * width);
               vec.rotateAroundXDeg(span);
               tess.setColorRGBA_F(1.0F, 1.0F, 0.0F, 0.25F);
               tess.addVertex(xOffset, vec.yCoord * len + vec.yCoord * width, vec.zCoord * len + vec.zCoord * width);
               tess.addVertex(xOffset, vec.yCoord * len - vec.yCoord * width, vec.zCoord * len - vec.zCoord * width);
               tess.setColorRGBA_F(1.0F, 1.0F, 0.0F, 0.25F);
               tess.addVertex(xOffset, vec.yCoord * len - vec.yCoord * width, vec.zCoord * len - vec.zCoord * width);
               tess.addVertex(xOffset, vec.yCoord * len + vec.yCoord * width, vec.zCoord * len + vec.zCoord * width);
               vec.rotateAroundXDeg(span);
               tess.setColorRGBA_F(1.0F, 1.0F, 0.0F, 0.0F);
               tess.addVertex(xOffset, vec.yCoord * len + vec.yCoord * width, vec.zCoord * len + vec.zCoord * width);
               tess.addVertex(xOffset, vec.yCoord * len - vec.yCoord * width, vec.zCoord * len - vec.zCoord * width);
            }
         }
      }

      tess.draw();
      GL11.glEnable(2896);
      GL11.glEnable(3008);
      GL11.glDisable(3042);
      GL11.glDepthMask(true);
      GL11.glPopAttrib();
      GL11.glEnable(2884);
      GL11.glEnable(3553);
      GL11.glPopMatrix();
      this.renderSparkle(tile);
      GL11.glPopMatrix();
      if (speed > 0.0F) {
         this.renderZaps(tile);
      }

      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   protected void renderSparkle(TileEntity tile) {
      TileEntityBatteryREDD redd = (TileEntityBatteryREDD)tile;
      long time = Clock.get_ms();
      float alpha = 0.45F + (float)(Math.sin(time / 1000.0) * 0.15F);
      float alphaMult = redd.getSpeed() / 15.0F;
      float r = 1.0F;
      float g = 0.25F;
      float b = 0.75F;
      double mainOsc = BobMathUtil.sps(time / 1000.0) % 1.0;
      double sparkleSpin = time / 250.0 * -1.0 % 1.0;
      double sparkleOsc = Math.sin(time / 1000.0) * 0.5 % 1.0;
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
      GL11.glDisable(2884);
      GL11.glDisable(2896);
      GL11.glPushAttrib(64);
      GL11.glDisable(3008);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 1);
      GL11.glDepthMask(false);
      GL11.glColor4f(r, g, b, alpha * alphaMult);
      GL11.glMatrixMode(5890);
      GL11.glLoadIdentity();
      this.bindTexture(ResourceManager.fusion_plasma_tex);
      GL11.glTranslated(0.0, mainOsc, 0.0);
      ResourceManager.battery_redd.renderPart("Plasma");
      GL11.glMatrixMode(5890);
      GL11.glLoadIdentity();
      GL11.glMatrixMode(5888);
      if (MainRegistry.proxy.me().getDistanceSq(tile.xCoord + 0.5, tile.yCoord + 2.5, tile.zCoord + 0.5) < 10000.0) {
         GL11.glColor4f(r * 2.0F, g * 2.0F, b * 2.0F, 0.75F * alphaMult);
         GL11.glMatrixMode(5890);
         GL11.glLoadIdentity();
         this.bindTexture(ResourceManager.fusion_plasma_sparkle_tex);
         GL11.glTranslated(sparkleSpin, sparkleOsc, 0.0);
         ResourceManager.battery_redd.renderPart("Plasma");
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

   protected void renderZaps(TileEntity tile) {
      Random rand = new Random(tile.getWorldObj().getTotalWorldTime() / 5L);
      rand.nextBoolean();
      if (rand.nextBoolean()) {
         GL11.glPushMatrix();
         GL11.glTranslated(3.125, 5.5, 0.0);
         BeamPronter.prontBeam(
            Vec3.createVectorHelper(-1.375, -2.625, 3.75),
            BeamPronter.EnumWaveType.RANDOM,
            BeamPronter.EnumBeamType.SOLID,
            4210752,
            8256,
            (int)(System.currentTimeMillis() % 1000L) / 50,
            15,
            0.25F,
            3,
            0.0625F
         );
         BeamPronter.prontBeam(
            Vec3.createVectorHelper(-1.375, -2.625, 3.75),
            BeamPronter.EnumWaveType.RANDOM,
            BeamPronter.EnumBeamType.SOLID,
            4210752,
            8256,
            (int)(System.currentTimeMillis() % 1000L) / 50,
            1,
            0.0F,
            3,
            0.0625F
         );
         GL11.glPopMatrix();
      }

      if (rand.nextBoolean()) {
         GL11.glPushMatrix();
         GL11.glTranslated(-3.125, 5.5, 0.0);
         BeamPronter.prontBeam(
            Vec3.createVectorHelper(1.375, -2.625, 3.75),
            BeamPronter.EnumWaveType.RANDOM,
            BeamPronter.EnumBeamType.SOLID,
            4210752,
            8256,
            (int)(System.currentTimeMillis() % 1000L) / 50,
            15,
            0.25F,
            3,
            0.0625F
         );
         BeamPronter.prontBeam(
            Vec3.createVectorHelper(1.375, -2.625, 3.75),
            BeamPronter.EnumWaveType.RANDOM,
            BeamPronter.EnumBeamType.SOLID,
            4210752,
            8256,
            (int)(System.currentTimeMillis() % 1000L) / 50,
            1,
            0.0F,
            3,
            0.0625F
         );
         GL11.glPopMatrix();
      }

      if (rand.nextBoolean()) {
         GL11.glPushMatrix();
         GL11.glTranslated(3.125, 5.5, 0.0);
         BeamPronter.prontBeam(
            Vec3.createVectorHelper(-1.375, -2.625, -3.75),
            BeamPronter.EnumWaveType.RANDOM,
            BeamPronter.EnumBeamType.SOLID,
            4210752,
            8256,
            (int)(System.currentTimeMillis() % 1000L) / 50,
            15,
            0.25F,
            3,
            0.0625F
         );
         BeamPronter.prontBeam(
            Vec3.createVectorHelper(-1.375, -2.625, -3.75),
            BeamPronter.EnumWaveType.RANDOM,
            BeamPronter.EnumBeamType.SOLID,
            4210752,
            8256,
            (int)(System.currentTimeMillis() % 1000L) / 50,
            1,
            0.0F,
            3,
            0.0625F
         );
         GL11.glPopMatrix();
      }

      if (rand.nextBoolean()) {
         GL11.glPushMatrix();
         GL11.glTranslated(-3.125, 5.5, 0.0);
         BeamPronter.prontBeam(
            Vec3.createVectorHelper(1.375, -2.625, -3.75),
            BeamPronter.EnumWaveType.RANDOM,
            BeamPronter.EnumBeamType.SOLID,
            4210752,
            8256,
            (int)(System.currentTimeMillis() % 1000L) / 50,
            15,
            0.25F,
            3,
            0.0625F
         );
         BeamPronter.prontBeam(
            Vec3.createVectorHelper(1.375, -2.625, -3.75),
            BeamPronter.EnumWaveType.RANDOM,
            BeamPronter.EnumBeamType.SOLID,
            4210752,
            8256,
            (int)(System.currentTimeMillis() % 1000L) / 50,
            1,
            0.0F,
            3,
            0.0625F
         );
         GL11.glPopMatrix();
      }
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_battery_redd);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -3.0, 0.0);
            GL11.glScaled(2.5, 2.5, 2.5);
         }

         @Override
         public void renderCommon() {
            GL11.glRotated(-90.0, 0.0, 1.0, 0.0);
            GL11.glScaled(0.5, 0.5, 0.5);
            GL11.glShadeModel(7425);
            RenderBatteryREDD.this.bindTexture(ResourceManager.battery_redd_tex);
            ResourceManager.battery_redd.renderPart("Base");
            ResourceManager.battery_redd.renderPart("Wheel");
            GL11.glDisable(2896);
            ResourceManager.battery_redd.renderPart("Lights");
            GL11.glEnable(2896);
            GL11.glShadeModel(7424);
         }
      };
   }
}
