package com.hbm.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.render.util.BeamPronter;
import com.hbm.tileentity.machine.TileEntityMachineExposureChamber;
import java.util.Random;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;

public class RenderExposureChamber extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      switch (tileEntity.getBlockMetadata() - 10) {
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

      TileEntityMachineExposureChamber chamber = (TileEntityMachineExposureChamber)tileEntity;
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.exposure_chamber_tex);
      ResourceManager.exposure_chamber.renderPart("Chamber");
      double rotation = chamber.prevRotation + (chamber.rotation - chamber.prevRotation) * interp;
      GL11.glPushMatrix();
      GL11.glRotated(rotation, 0.0, 1.0, 0.0);
      ResourceManager.exposure_chamber.renderPart("Magnets");
      GL11.glPopMatrix();
      GL11.glPushAttrib(64);
      GL11.glDisable(2896);
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
      if (chamber.isOn) {
         GL11.glPushMatrix();
         GL11.glRotated(rotation / 2.0, 0.0, 1.0, 0.0);
         GL11.glTranslated(0.0, Math.sin((tileEntity.getWorldObj().getTotalWorldTime() % (Math.PI * 16) + interp) * 0.125) * 0.0625, 0.0);
         ResourceManager.exposure_chamber.renderPart("Core");
         GL11.glPopMatrix();
      }

      GL11.glShadeModel(7424);
      GL11.glEnable(2884);
      if (chamber.isOn) {
         int duration = 8;
         Random rand = new Random(chamber.getWorldObj().getTotalWorldTime() / duration);
         int chance = 2;
         int color = chamber.getWorldObj().getTotalWorldTime() % duration >= duration / 2 ? 8442111 : 16777215;
         rand.nextInt(chance);
         if (rand.nextInt(chance) == 0) {
            GL11.glPushMatrix();
            GL11.glTranslated(0.0, 3.675, -7.5);
            BeamPronter.prontBeam(
               Vec3.createVectorHelper(0.0, 0.0, 5.0),
               BeamPronter.EnumWaveType.RANDOM,
               BeamPronter.EnumBeamType.LINE,
               color,
               16777215,
               (int)(System.currentTimeMillis() % 1000L) / 50,
               15,
               0.125F,
               1,
               0.0F
            );
            GL11.glPopMatrix();
         }

         if (rand.nextInt(chance) == 0) {
            GL11.glPushMatrix();
            GL11.glTranslated(1.1875, 2.5, -7.5);
            BeamPronter.prontBeam(
               Vec3.createVectorHelper(0.0, 0.0, 5.0),
               BeamPronter.EnumWaveType.RANDOM,
               BeamPronter.EnumBeamType.LINE,
               color,
               16777215,
               (int)(System.currentTimeMillis() % 1000L) / 50,
               15,
               0.125F,
               1,
               0.0F
            );
            GL11.glPopMatrix();
         }

         if (rand.nextInt(chance) == 0) {
            GL11.glPushMatrix();
            GL11.glTranslated(-1.1875, 2.5, -7.5);
            BeamPronter.prontBeam(
               Vec3.createVectorHelper(0.0, 0.0, 5.0),
               BeamPronter.EnumWaveType.RANDOM,
               BeamPronter.EnumBeamType.LINE,
               color,
               16777215,
               (int)(System.currentTimeMillis() % 1000L) / 50,
               15,
               0.125F,
               1,
               0.0F
            );
            GL11.glPopMatrix();
         }

         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 1.75, 0.0);
         BeamPronter.prontBeam(
            Vec3.createVectorHelper(0.0, 1.5, 0.0),
            BeamPronter.EnumWaveType.RANDOM,
            BeamPronter.EnumBeamType.LINE,
            8442111,
            16777215,
            (int)(System.currentTimeMillis() % 1000L) / 50,
            10,
            0.125F,
            1,
            0.0F
         );
         BeamPronter.prontBeam(
            Vec3.createVectorHelper(0.0, 1.5, 0.0),
            BeamPronter.EnumWaveType.RANDOM,
            BeamPronter.EnumBeamType.LINE,
            8421631,
            16777215,
            (int)(System.currentTimeMillis() + 5L) / 50,
            10,
            0.125F,
            1,
            0.0F
         );
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glTranslated(0.0, 2.5, 0.0);
         BeamPronter.prontBeam(
            Vec3.createVectorHelper(0.0, 0.0, -1.0),
            BeamPronter.EnumWaveType.SPIRAL,
            BeamPronter.EnumBeamType.LINE,
            16777088,
            16777215,
            (int)(System.currentTimeMillis() % 360L),
            15,
            0.125F,
            1,
            0.0F
         );
         BeamPronter.prontBeam(
            Vec3.createVectorHelper(0.0, 0.0, -1.0),
            BeamPronter.EnumWaveType.SPIRAL,
            BeamPronter.EnumBeamType.LINE,
            16744576,
            16777215,
            (int)(System.currentTimeMillis() % 360L) + 180,
            15,
            0.125F,
            1,
            0.0F
         );
         GL11.glPopMatrix();
      }

      GL11.glEnable(2896);
      GL11.glPopAttrib();
      GL11.glPopMatrix();
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(ModBlocks.machine_exposure_chamber);
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -1.5, 0.0);
            GL11.glScaled(3.0, 3.0, 3.0);
         }

         @Override
         public void renderCommon() {
            GL11.glTranslated(1.5, 0.0, 0.0);
            GL11.glRotated(90.0, 0.0, 1.0, 0.0);
            GL11.glScaled(0.5, 0.5, 0.5);
            GL11.glDisable(2884);
            GL11.glShadeModel(7425);
            RenderExposureChamber.this.bindTexture(ResourceManager.exposure_chamber_tex);
            ResourceManager.exposure_chamber.renderAll();
            GL11.glShadeModel(7424);
            GL11.glEnable(2884);
         }
      };
   }
}
