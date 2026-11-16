package com.hbm.render.util;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.client.model.IModelCustom;
import org.lwjgl.opengl.GL11;

public class RenderMiscEffects {
   public static ResourceLocation glint = new ResourceLocation("hbm:textures/misc/glint.png");
   public static ResourceLocation glintBF = new ResourceLocation("hbm:textures/misc/glintBF.png");

   public static void renderClassicGlint(
      World world, float interpol, IModelCustom model, String part, float colorMod, float r, float g, float b, float speed, float scale
   ) {
      GL11.glPushMatrix();
      float offset = Minecraft.getMinecraft().thePlayer.ticksExisted + interpol;
      GL11.glEnable(3042);
      GL11.glColor4f(colorMod, colorMod, colorMod, 1.0F);
      GL11.glDepthFunc(514);
      GL11.glDepthMask(false);

      for (int k = 0; k < 2; k++) {
         GL11.glDisable(2896);
         float glintColor = 0.76F;
         GL11.glColor4f(r * glintColor, g * glintColor, b * glintColor, 1.0F);
         GL11.glBlendFunc(768, 1);
         GL11.glMatrixMode(5890);
         GL11.glLoadIdentity();
         float movement = offset * (0.001F + k * 0.003F) * speed;
         GL11.glScalef(scale, scale, scale);
         GL11.glRotatef(30.0F - k * 60.0F, 0.0F, 0.0F, 1.0F);
         GL11.glTranslatef(0.0F, movement, 0.0F);
         GL11.glMatrixMode(5888);
         if ("all".equals(part)) {
            model.renderAll();
         } else {
            model.renderPart(part);
         }
      }

      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glMatrixMode(5890);
      GL11.glDepthMask(true);
      GL11.glLoadIdentity();
      GL11.glMatrixMode(5888);
      GL11.glEnable(2896);
      GL11.glDisable(3042);
      GL11.glDepthFunc(515);
      GL11.glPopMatrix();
   }

   public static void renderClassicGlint(World world, float interpol, IModelCustom model, String part, float r, float g, float b, float speed, float scale) {
      renderClassicGlint(world, interpol, model, part, 0.5F, r, g, b, speed, scale);
   }

   public static void renderClassicGlint(World world, float interpol, IModelCustom model, String part) {
      renderClassicGlint(world, interpol, model, part, 0.5F, 0.25F, 0.8F, 20.0F, 0.33333334F);
   }
}
