package com.hbm.render.tileentity;

import com.hbm.main.ResourceManager;
import com.hbm.util.BobMathUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.lwjgl.opengl.GL11;

public class RenderLPW2 extends TileEntitySpecialRenderer {
   public void renderTileEntityAt(TileEntity te, double x, double y, double z, float interp) {
      GL11.glPushMatrix();
      GL11.glTranslated(x + 0.5, y, z + 0.5);
      GL11.glEnable(2884);
      GL11.glEnable(2896);
      GL11.glShadeModel(7425);
      switch (te.getBlockMetadata() - 10) {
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

      long time = te.getWorldObj().getTotalWorldTime() % 1000000L;
      double swayTimer = ((float)time + interp) / 3.0 % (Math.PI * 4);
      double sway = (Math.sin(swayTimer) + Math.sin(swayTimer * 2.0) + Math.sin(swayTimer * 4.0) + 2.23255) * 0.5;
      double bellTimer = ((float)time + interp) / 5.0 % (Math.PI * 4);
      double h = (Math.sin(bellTimer + Math.PI) + Math.sin(bellTimer * 1.5)) / 1.90596;
      double v = (Math.sin(bellTimer) + Math.sin(bellTimer * 1.5)) / 1.90596;
      double pistonTimer = ((float)time + interp) / 5.0 % (Math.PI * 2);
      double piston = BobMathUtil.sps(pistonTimer);
      double rotorTimer = ((float)time + interp) / 5.0 % (Math.PI * 16);
      double rotor = (BobMathUtil.sps(rotorTimer) + rotorTimer / 2.0 - 1.0) / 25.1327412287;
      double turbine = ((float)time + interp) % 100.0F / 100.0;
      this.bindTexture(ResourceManager.lpw2_tex);
      ResourceManager.lpw2.renderPart("Frame");
      renderMainAssembly(sway, h, v, piston, rotor, turbine);
      GL11.glPushMatrix();
      GL11.glTranslated(-2.9375, 0.0, 2.375);
      GL11.glRotated(sway * 10.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(2.9375, 0.0, -2.375);
      ResourceManager.lpw2.renderPart("WireLeft");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(2.9375, 0.0, 2.375);
      GL11.glRotated(sway * -10.0, 0.0, 1.0, 0.0);
      GL11.glTranslated(-2.9375, 0.0, -2.375);
      ResourceManager.lpw2.renderPart("WireRight");
      GL11.glPopMatrix();
      double coverTimer = ((float)time + interp) / 5.0 % (Math.PI * 4);
      double cover = (Math.sin(coverTimer) + Math.sin(coverTimer * 2.0) + Math.sin(coverTimer * 4.0)) * 0.5;
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, -cover * 0.125);
      ResourceManager.lpw2.renderPart("Cover");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, 3.5);
      GL11.glScaled(1.0, 1.0, (3.0 + cover * 0.125) / 3.0);
      GL11.glTranslated(0.0, 0.0, -3.5);
      ResourceManager.lpw2.renderPart("SuspensionCoverFront");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, -5.5);
      GL11.glScaled(1.0, 1.0, (1.5 - cover * 0.125) / 1.5);
      GL11.glTranslated(0.0, 0.0, 5.5);
      ResourceManager.lpw2.renderPart("SuspensionCoverBack");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, -9.0);
      GL11.glScaled(1.0, 1.0, (1.25 - sway * 0.125) / 1.25);
      GL11.glTranslated(0.0, 0.0, 9.0);
      ResourceManager.lpw2.renderPart("SuspensionBackOuter");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, -9.5);
      GL11.glScaled(1.0, 1.0, (1.75 - sway * 0.125) / 1.75);
      GL11.glTranslated(0.0, 0.0, 9.5);
      ResourceManager.lpw2.renderPart("SuspensionBackCenter");
      GL11.glPopMatrix();
      double serverTimer = ((float)time + interp) / 2.0 % (Math.PI * 4);
      double sx = (Math.sin(serverTimer + Math.PI) + Math.sin(serverTimer * 1.5)) / 1.90596;
      double sy = (Math.sin(serverTimer) + Math.sin(serverTimer * 1.5)) / 1.90596;
      double serverSway = 0.015625;
      GL11.glPushMatrix();
      GL11.glTranslated(sx * serverSway, 0.0, sy * serverSway);
      ResourceManager.lpw2.renderPart("Server1");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(-sy * serverSway, 0.0, sx * serverSway);
      ResourceManager.lpw2.renderPart("Server2");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(sy * serverSway, 0.0, -sx * serverSway);
      ResourceManager.lpw2.renderPart("Server3");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(-sx * serverSway, 0.0, -sy * serverSway);
      ResourceManager.lpw2.renderPart("Server4");
      GL11.glPopMatrix();
      double errorTimer = ((float)time + interp) / 3.0;
      GL11.glPushMatrix();
      GL11.glTranslated(sy * serverSway, 0.0, sx * serverSway);
      ResourceManager.lpw2.renderPart("Monitor");
      Minecraft.getMinecraft().getTextureManager().bindTexture(ResourceManager.lpw2_error_tex);
      GL11.glMatrixMode(5890);
      GL11.glLoadIdentity();
      GL11.glTranslated(0.0, (BobMathUtil.sps(errorTimer) + errorTimer / 2.0) % 1.0, 0.0);
      ResourceManager.lpw2.renderPart("Screen");
      GL11.glMatrixMode(5890);
      GL11.glLoadIdentity();
      GL11.glMatrixMode(5888);
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }

   public static void renderMainAssembly(double sway, double h, double v, double piston, double rotor, double turbine) {
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, -sway * 0.125);
      ResourceManager.lpw2.renderPart("Center");
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 3.5, 0.0);
      GL11.glPushMatrix();
      GL11.glRotated(rotor * 360.0, 0.0, 0.0, -1.0);
      GL11.glTranslated(0.0, -3.5, 0.0);
      ResourceManager.lpw2.renderPart("Rotor");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(turbine * 360.0, 0.0, 0.0, 1.0);
      GL11.glTranslated(0.0, -3.5, 0.0);
      ResourceManager.lpw2.renderPart("TurbineFront");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glRotated(turbine * 360.0, 0.0, 0.0, -1.0);
      GL11.glTranslated(0.0, -3.5, 0.0);
      ResourceManager.lpw2.renderPart("TurbineBack");
      GL11.glPopMatrix();
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.0, piston * 0.375 + 0.375);
      ResourceManager.lpw2.renderPart("Piston");
      GL11.glPopMatrix();
      renderBell(h, v);
      GL11.glPopMatrix();
      renderShroud(h, v);
   }

   public static void renderBell(double h, double v) {
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 3.5, 2.75);
      double magnitude = 2.0;
      GL11.glRotated(v * magnitude, 0.0, 1.0, 0.0);
      GL11.glRotated(h * magnitude, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -3.5, -2.75);
      ResourceManager.lpw2.renderPart("Engine");
      GL11.glPopMatrix();
   }

   public static void renderShroud(double h, double v) {
      double magnitude = 0.125;
      double rotation = 5.0;
      double offset = 10.0;
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, -h * magnitude, 0.0);
      ResourceManager.lpw2.renderPart("ShroudH");
      renderFlap(112.5, rotation * v + offset);
      renderFlap(67.5, rotation * v + offset);
      renderFlap(292.5, rotation * -v + offset);
      renderFlap(247.5, rotation * -v + offset);
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(v * magnitude, 0.0, 0.0);
      ResourceManager.lpw2.renderPart("ShroudV");
      renderFlap(22.5, rotation * h + offset);
      renderFlap(-22.5, rotation * h + offset);
      renderFlap(202.5, rotation * -h + offset);
      renderFlap(157.5, rotation * -h + offset);
      GL11.glPopMatrix();
      double length = 0.6875;
      GL11.glPushMatrix();
      GL11.glTranslated(-2.625, 0.0, 0.0);
      GL11.glScaled((length + v * magnitude) / length, 1.0, 1.0);
      GL11.glTranslated(2.625, 0.0, 0.0);
      ResourceManager.lpw2.renderPart("SuspensionLeft");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(2.625, 0.0, 0.0);
      GL11.glScaled((length - v * magnitude) / length, 1.0, 1.0);
      GL11.glTranslated(-2.625, 0.0, 0.0);
      ResourceManager.lpw2.renderPart("SuspensionRight");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 6.125, 0.0);
      GL11.glScaled(1.0, (length + h * magnitude) / length, 1.0);
      GL11.glTranslated(0.0, -6.125, 0.0);
      ResourceManager.lpw2.renderPart("SuspensionTop");
      GL11.glPopMatrix();
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 0.875, 0.0);
      GL11.glScaled(1.0, (length - h * magnitude) / length, 1.0);
      GL11.glTranslated(0.0, -0.875, 0.0);
      ResourceManager.lpw2.renderPart("SuspensionBottom");
      GL11.glPopMatrix();
   }

   public static void renderFlap(double position, double rotation) {
      GL11.glPushMatrix();
      GL11.glTranslated(0.0, 3.5, 0.0);
      GL11.glRotated(position, 0.0, 0.0, 1.0);
      GL11.glTranslated(0.0, -3.5, 0.0);
      GL11.glTranslated(0.0, 6.96875, 8.5);
      GL11.glRotated(rotation, 1.0, 0.0, 0.0);
      GL11.glTranslated(0.0, -6.96875, -8.5);
      ResourceManager.lpw2.renderPart("Flap");
      GL11.glPopMatrix();
   }
}
