// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/laythe/SkyProviderLaytheSunset.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.laythe;

import com.hbm.hashup.space.dim.SkyProviderCelestial;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

public class SkyProviderLaytheSunset extends SkyProviderCelestial {
   @Override
   protected void renderSunset(float partialTicks, WorldClient world, Minecraft mc, float solarAngle, float pressure, ResourceLocation surfaceTexture) {
      Tessellator tessellator = Tessellator.instance;
      float[] sunsetColor = world.provider.calcSunriseSunsetColors(world.getCelestialAngle(partialTicks), partialTicks);
      if (sunsetColor != null) {
         OpenGlHelper.glBlendFunc(770, 32772, 1, 0);
         float[] anaglyphColor = mc.gameSettings.anaglyph ? this.applyAnaglyph(sunsetColor) : sunsetColor;
         byte segments = 16;
         GL11.glDisable(3553);
         GL11.glShadeModel(7425);
         GL11.glPushMatrix();
         GL11.glRotatef(90.0F, 1.0F, 0.0F, 0.0F);
         GL11.glRotatef(MathHelper.sin(world.getCelestialAngleRadians(partialTicks)) < 0.0F ? 180.0F : 0.0F, 0.0F, 0.0F, 1.0F);
         GL11.glRotatef(90.0F, 0.0F, 0.0F, 1.0F);
         tessellator.startDrawing(6);
         tessellator.setColorRGBA_F(anaglyphColor[0], anaglyphColor[1], anaglyphColor[2], sunsetColor[3]);
         tessellator.addVertex(0.0, 150.0, 0.0);
         tessellator.setColorRGBA_F(sunsetColor[0], sunsetColor[1], sunsetColor[2], 0.0F);

         for (int j = 0; j <= segments; j++) {
            float angle = j * (float) Math.PI * 2.0F / segments;
            float sinAngle = MathHelper.sin(angle);
            float cosAngle = MathHelper.cos(angle);
            tessellator.addVertex(sinAngle * 160.0F, cosAngle * 160.0F, -cosAngle * 90.0F * sunsetColor[3]);
         }

         tessellator.draw();
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glRotatef(135.0F, 1.0F, 0.0F, 0.0F);
         GL11.glTranslatef(0.0F, -60.0F, 0.0F);
         tessellator.startDrawing(6);
         tessellator.setColorRGBA_F(anaglyphColor[0], anaglyphColor[1], anaglyphColor[2], sunsetColor[3]);
         tessellator.addVertex(0.0, 100.0, 0.0);
         tessellator.setColorRGBA_F(sunsetColor[0], sunsetColor[1], sunsetColor[2], 0.0F);

         for (int j = 0; j <= segments; j++) {
            float angle = j * (float) Math.PI * 2.0F / segments;
            float sinAngle = MathHelper.sin(angle);
            float cosAngle = MathHelper.cos(angle);
            tessellator.addVertex(sinAngle * 100.0F, cosAngle * 100.0F, -cosAngle * 90.0F);
         }

         tessellator.draw();
         GL11.glPopMatrix();
         GL11.glPushMatrix();
         GL11.glRotatef(135.0F, 1.0F, 0.0F, 0.0F);
         GL11.glTranslatef(0.0F, -30.0F, 0.0F);
         tessellator.startDrawing(6);
         tessellator.setColorRGBA_F(anaglyphColor[0], anaglyphColor[1], anaglyphColor[2], sunsetColor[3]);
         tessellator.addVertex(0.0, 80.0, 0.0);
         tessellator.setColorRGBA_F(sunsetColor[0], sunsetColor[1] * 0.2F, sunsetColor[2], 0.0F);

         for (int j = 0; j <= segments; j++) {
            float angle = j * (float) Math.PI * 2.0F / segments;
            float sinAngle = MathHelper.sin(angle);
            float cosAngle = MathHelper.cos(angle);
            tessellator.addVertex(sinAngle * 100.0F, cosAngle * 100.0F, -cosAngle * 90.0F);
         }

         tessellator.draw();
         GL11.glPopMatrix();
         GL11.glShadeModel(7424);
         GL11.glEnable(3553);
      }
   }
}
