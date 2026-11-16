package com.hbm.render.tileentity;

import com.hbm.render.loader.HFRWavefrontObject;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

public class RenderDemonLamp extends TileEntitySpecialRenderer {
   public static final IModelCustom demon_lamp = new HFRWavefrontObject(new ResourceLocation("hbm", "models/blocks/demon_lamp.obj"));
   public static final ResourceLocation tex = new ResourceLocation("hbm", "textures/models/machines/demon_lamp.png");

   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y + 0.5, z + 0.5);
      switch (tileEntity.getBlockMetadata()) {
         case 0:
            GL11.glRotated(180.0, 1.0, 0.0, 0.0);
         case 1:
         default:
            break;
         case 2:
            GL11.glRotated(90.0, 1.0, 0.0, 0.0);
            GL11.glRotated(180.0, 0.0, 0.0, 1.0);
            break;
         case 3:
            GL11.glRotated(90.0, 1.0, 0.0, 0.0);
            break;
         case 4:
            GL11.glRotated(90.0, 1.0, 0.0, 0.0);
            GL11.glRotated(90.0, 0.0, 0.0, 1.0);
            break;
         case 5:
            GL11.glRotated(90.0, 1.0, 0.0, 0.0);
            GL11.glRotated(270.0, 0.0, 0.0, 1.0);
      }

      GL11.glTranslated(0.0, -0.5, 0.0);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      GL11.glShadeModel(7425);
      this.bindTexture(tex);
      demon_lamp.renderAll();
      Tessellator tess = Tessellator.instance;
      tess.startDrawingQuads();
      Vec3 vec = Vec3.createVectorHelper(1.0, 0.0, 0.0);
      GL11.glDepthMask(false);
      GL11.glDisable(3553);
      GL11.glDisable(2896);
      GL11.glDisable(2884);
      GL11.glEnable(3042);
      GL11.glBlendFunc(770, 1);
      GL11.glAlphaFunc(516, 0.0F);
      double near = 0.375;
      double far = 15.0;

      for (int j = 0; j < 2; j++) {
         double h = 0.5;
         double height = j == 0 ? -h : h;

         for (int i = 0; i < 16; i++) {
            tess.setColorRGBA_F(0.0F, 0.75F, 1.0F, 0.25F);
            tess.addVertex(vec.xCoord * near, 0.5 + j * 0.125, vec.zCoord * near);
            tess.setColorRGBA_F(0.0F, 0.75F, 1.0F, 0.0F);
            tess.addVertex(vec.xCoord * far, 0.5 + j * 0.125 + height, vec.zCoord * far);
            vec.rotateAroundY((float) (Math.PI / 8));
            tess.addVertex(vec.xCoord * far, 0.5 + j * 0.125 + height, vec.zCoord * far);
            tess.setColorRGBA_F(0.0F, 0.75F, 1.0F, 0.25F);
            tess.addVertex(vec.xCoord * near, 0.5 + j * 0.125, vec.zCoord * near);
         }
      }

      tess.draw();
      GL11.glAlphaFunc(516, 0.1F);
      GL11.glDisable(3042);
      GL11.glEnable(2884);
      GL11.glEnable(2896);
      GL11.glEnable(3553);
      GL11.glShadeModel(7424);
      GL11.glDepthMask(true);
      GL11.glPopMatrix();
   }
}
