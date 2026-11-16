package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.tileentity.machine.oil.TileEntityMachinePumpjack;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class RenderPumpjack extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity tileEntity, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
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

      TileEntityMachinePumpjack pj = (TileEntityMachinePumpjack)tileEntity;
      float rotation = pj.prevRot + (pj.rot - pj.prevRot) * f;
      GL11.glShadeModel(7425);
      this.bindTexture(ResourceManager.pumpjack_tex);
      ResourceManager.pumpjack.renderPart("Base");
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 1.5, -5.5);
      GL11.glRotatef(rotation - 90.0F, 1.0F, 0.0F, 0.0F);
      GL11.glTranslated(0.0, -1.5, 5.5);
      ResourceManager.pumpjack.renderPart("Rotor");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 3.5, -3.5);
      GL11.glRotated(Math.toDegrees(Math.sin(Math.toRadians(rotation))) * 0.25, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -3.5, 3.5);
      ResourceManager.pumpjack.renderPart("Head");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, -Math.sin(Math.toRadians(rotation)), 0.0);
      ResourceManager.pumpjack.renderPart("Carriage");
      GL11.glPopMatrix();
      Vec3 backPos = Vec3.createVectorHelper(0.0, 0.0, -2.0);
      backPos.rotateAroundX(-((float)Math.sin(Math.toRadians(rotation))) * 0.25F);
      Vec3 rot = Vec3.createVectorHelper(0.0, 0.5, 0.0);
      rot.rotateAroundX(-((float)Math.toRadians(rotation - 90.0F)));
      GL11.glDisable(2896);
      GL11.glDisable(2884);
      GL11.glDisable(3553);
      Tessellator tess = Tessellator.instance;
      tess.startDrawingQuads();
      tess.setColorRGBA_F(0.5F, 0.5F, 0.5F, 1.0F);

      for (int i = -1; i <= 1; i += 2) {
         tess.addVertex(0.53125 * i, 1.5 + rot.yCoord, -5.5 + rot.zCoord - 0.0625);
         tess.addVertex(0.53125 * i, 1.5 + rot.yCoord, -5.5 + rot.zCoord + 0.0625);
         tess.addVertex(0.53125 * i, 3.5 + backPos.yCoord, -3.5 + backPos.zCoord + 0.0625);
         tess.addVertex(0.53125 * i, 3.5 + backPos.yCoord, -3.5 + backPos.zCoord - 0.0625);
      }

      tess.setColorRGBA_F(0.2F, 0.2F, 0.2F, 1.0F);
      double pd = 0.03125;
      double width = 0.25;
      double height = -Math.sin(Math.toRadians(rotation));

      for (int i = -1; i <= 1; i += 2) {
         float pRot = -((float)(Math.sin(Math.toRadians(rotation)) * 0.25));
         Vec3 frontPos = Vec3.createVectorHelper(0.0, 0.0, 1.0);
         frontPos.rotateAroundX(pRot);
         double dist = 0.03125;
         Vec3 frontRad = Vec3.createVectorHelper(0.0, 0.0, 2.5 + dist);
         double cutlet = 11.25;
         frontRad.rotateAroundX(pRot);
         frontRad.rotateAroundX(-((float)Math.toRadians(cutlet * -3.0)));

         for (int j = 0; j < 4; j++) {
            double sumY = frontPos.yCoord + frontRad.yCoord;
            double sumZ = frontPos.zCoord + frontRad.zCoord;
            if (frontRad.yCoord < 0.0) {
               sumZ = 3.5 + dist * 0.5;
            }

            tess.addVertex((width - pd) * i, 3.5 + sumY, -3.5 + sumZ);
            tess.addVertex((width + pd) * i, 3.5 + sumY, -3.5 + sumZ);
            frontRad.rotateAroundX(-((float)Math.toRadians(cutlet)));
            sumY = frontPos.yCoord + frontRad.yCoord;
            sumZ = frontPos.zCoord + frontRad.zCoord;
            if (frontRad.yCoord < 0.0) {
               sumZ = 3.5 + dist * 0.5;
            }

            tess.addVertex((width + pd) * i, 3.5 + sumY, -3.5 + sumZ);
            tess.addVertex((width - pd) * i, 3.5 + sumY, -3.5 + sumZ);
         }

         double sumYx = frontPos.yCoord + frontRad.yCoord;
         double sumZx = frontPos.zCoord + frontRad.zCoord;
         if (frontRad.yCoord < 0.0) {
            sumZx = 3.5 + dist * 0.5;
         }

         tess.addVertex((width + pd) * i, 3.5 + sumYx, -3.5 + sumZx);
         tess.addVertex((width - pd) * i, 3.5 + sumYx, -3.5 + sumZx);
         tess.addVertex((width - pd) * i, 2.0 + height, 0.0);
         tess.addVertex((width + pd) * i, 2.0 + height, 0.0);
      }

      double p = 0.03125;
      tess.addVertex(p, height + 1.5, p);
      tess.addVertex(-p, height + 1.5, -p);
      tess.addVertex(-p, 0.75, -p);
      tess.addVertex(p, 0.75, p);
      tess.addVertex(-p, height + 1.5, p);
      tess.addVertex(p, height + 1.5, -p);
      tess.addVertex(p, 0.75, -p);
      tess.addVertex(-p, 0.75, p);
      tess.draw();
      GL11.glEnable(3553);
      GL11.glEnable(2896);
      GL11.glEnable(2884);
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }
}
