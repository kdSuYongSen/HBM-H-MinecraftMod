// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/render/tileentity/RenderDysonReceiver.java（1:1，仅重写包名）
package com.hbm.hashup.space.render.tileentity;

import com.hbm.blocks.ModBlocks;
import com.hbm.main.ResourceManager;
import com.hbm.render.item.ItemRenderBase;
import com.hbm.hashup.space.render.util.SpaceBeamPronter;
import com.hbm.hashup.space.tileentity.machine.TileEntityDysonReceiver;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import com.hbm.render.tileentity.IItemRendererProvider;
import com.hbm.hashup.space.content.SpaceResources;
import com.hbm.hashup.space.content.SpaceMachineBlocks;

public class RenderDysonReceiver extends TileEntitySpecialRenderer implements IItemRendererProvider {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      TileEntityDysonReceiver receiver = (TileEntityDysonReceiver)tileEntity;
      switch (tileEntity.getBlockMetadata() - 10) {
         case 2:
            GL11.glRotatef(0.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 3:
            GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 4:
            GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
            break;
         case 5:
            GL11.glRotatef(270.0F, 0.0F, 1.0F, 0.0F);
      }

      GL11.glShadeModel(7425);
      this.bindTexture(SpaceResources.dyson_receiver_tex);
      SpaceResources.dyson_receiver.renderPart("DysonReceiver");
      float t = receiver.isReceiving ? (float)tileEntity.getWorldObj().getTotalWorldTime() + f : 0.0F;
      GL11.glTranslatef(0.0F, 1.5F, 0.0F);
      GL11.glPushMatrix();
      GL11.glRotatef(t, 0.0F, 0.0F, 1.0F);
      GL11.glTranslated(0.0, -1.5, 0.0);
      SpaceResources.dyson_receiver.renderPart("Coil1");
      SpaceResources.dyson_receiver.renderPart("Coil3");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotatef(t, 0.0F, 0.0F, -1.0F);
      GL11.glTranslated(0.0, -1.5, 0.0);
      SpaceResources.dyson_receiver.renderPart("Coil2");
      GL11.glPopMatrix();
      int length = receiver.beamLength;
      int color = 16746496;
      if (receiver.isReceiving) {
         GL11.glPushAttrib(64);
         GL11.glDisable(2896);
         OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
         SpaceBeamPronter.prontBeamwithDepth(
            Vec3.createVectorHelper(0.0, 0.0, length), SpaceBeamPronter.EnumWaveType.SPIRAL, SpaceBeamPronter.EnumBeamType.SOLID, color, color, 0, 1, 0.0F, 2, 0.4F, 0.5F
         );
         SpaceBeamPronter.prontBeamwithDepth(
            Vec3.createVectorHelper(0.0, 0.0, length),
            SpaceBeamPronter.EnumWaveType.RANDOM,
            SpaceBeamPronter.EnumBeamType.SOLID,
            color,
            color,
            (int)(tileEntity.getWorldObj().getTotalWorldTime() % 1000L),
            length / 2,
            0.0625F,
            2,
            0.4F,
            0.5F
         );
         GL11.glEnable(2896);
         GL11.glPopAttrib();
      }

      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   @Override
   public IItemRenderer getRenderer() {
      return new ItemRenderBase() {
         @Override
         public void renderInventory() {
            GL11.glTranslated(0.0, -4.0, 0.0);
            GL11.glScaled(1.5, 1.5, 1.5);
         }

         @Override
         public void renderCommon() {
            GL11.glScaled(0.55, 0.55, 0.55);
            GL11.glShadeModel(7425);
            RenderDysonReceiver.this.bindTexture(SpaceResources.dyson_receiver_tex);
            SpaceResources.dyson_receiver.renderAll();
            GL11.glShadeModel(7424);
         }
      };
   }

   @Override
   public Item getItemForRenderer() {
      return Item.getItemFromBlock(SpaceMachineBlocks.dyson_receiver);
   }
}
