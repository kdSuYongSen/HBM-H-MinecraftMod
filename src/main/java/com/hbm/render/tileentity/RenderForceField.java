package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.Vec3;
import org.lwjgl.opengl.GL11;

public class RenderForceField extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float f) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2896);
      GL11.glDisable(2884);
      GL11.glRotatef(180.0F, 0.0F, 1.0F, 0.0F);
      this.bindTexture(ResourceManager.radar_body_tex);
      ResourceManager.radar_body.renderAll();
      GL11.glTranslated(0.0, 0.5, 0.0);
      System.currentTimeMillis();
      this.generateSphere(8, 16, 10.0F, 35071);
      GL11.glPopMatrix();
   }

   private void generateSphere(int l, int s, float rad, int hex) {
      GL11.glPushMatrix();
      GL11.glDisable(3553);
      GL11.glDisable(2896);
      float sRot = 360.0F / s;
      float lRot = (float) Math.PI / l;

      for (int k = 0; k < s; k++) {
         GL11.glRotatef(sRot, 0.0F, 1.0F, 0.0F);
         Vec3 vec = Vec3.createVectorHelper(0.0, rad, 0.0);

         for (int i = 0; i < l; i++) {
            Tessellator tessellator = Tessellator.instance;
            tessellator.startDrawing(3);
            tessellator.setColorOpaque_I(hex);
            tessellator.addVertex(vec.xCoord, vec.yCoord, vec.zCoord);
            vec.rotateAroundX(lRot);
            tessellator.addVertex(vec.xCoord, vec.yCoord, vec.zCoord);
            tessellator.draw();
         }
      }

      GL11.glEnable(2896);
      GL11.glEnable(3553);
      GL11.glPopMatrix();
      this.generateSphere2(l, s, rad, hex);
   }

   private void generateSphere2(int l, int s, float rad, int hex) {
      GL11.glPushMatrix();
      GL11.glDisable(3553);
      GL11.glDisable(2896);
      float sRot = (float) (Math.PI * 2) / s;
      float lRot = (float) Math.PI / l;
      Vec3 vec2 = Vec3.createVectorHelper(0.0, rad, 0.0);

      for (int k = 0; k < l; k++) {
         vec2.rotateAroundZ(lRot);

         for (int i = 0; i < s; i++) {
            Tessellator tessellator = Tessellator.instance;
            tessellator.startDrawing(3);
            tessellator.setColorOpaque_I(hex);
            tessellator.addVertex(vec2.xCoord, vec2.yCoord, vec2.zCoord);
            vec2.rotateAroundY(sRot);
            tessellator.addVertex(vec2.xCoord, vec2.yCoord, vec2.zCoord);
            tessellator.draw();
         }
      }

      GL11.glEnable(2896);
      GL11.glEnable(3553);
      GL11.glPopMatrix();
   }
}
