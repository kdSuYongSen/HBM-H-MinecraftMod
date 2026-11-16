package com.hbm.render.item;

import com.hbm.main.ResourceManager;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.IItemRenderer;
import net.minecraftforge.client.IItemRenderer.ItemRenderType;
import net.minecraftforge.client.IItemRenderer.ItemRendererHelper;
import org.lwjgl.opengl.GL11;

public class ItemRenderDetonatorLaser implements IItemRenderer {
   public boolean handleRenderType(ItemStack item, ItemRenderType type) {
      switch (type) {
         case EQUIPPED:
         case EQUIPPED_FIRST_PERSON:
         case ENTITY:
         case INVENTORY:
            return true;
         default:
            return false;
      }
   }

   public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
      return type == ItemRenderType.ENTITY && (helper == ItemRendererHelper.ENTITY_ROTATION || helper == ItemRendererHelper.ENTITY_BOBBING);
   }

   public void renderItem(ItemRenderType type, ItemStack item, Object... data) {
      GL11.glPushMatrix();
      GL11.glEnable(2884);
      GL11.glShadeModel(7425);
      Minecraft.getMinecraft().renderEngine.bindTexture(ResourceManager.detonator_laser_tex);
      switch (type) {
         case EQUIPPED:
            double scale = 0.125;
            GL11.glScaled(-scale, -scale, -scale);
            GL11.glRotatef(85.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(145.0F, 1.0F, 0.0F, 0.0F);
            GL11.glTranslatef(-0.5F, -1.0F, 6.5F);
            break;
         case EQUIPPED_FIRST_PERSON:
            double s0 = 0.25;
            GL11.glScaled(s0, s0, s0);
            GL11.glRotatef(80.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-20.0F, 1.0F, 0.0F, 0.0F);
            GL11.glTranslatef(1.0F, 0.5F, 3.0F);
            break;
         case ENTITY:
            double s1 = 0.25;
            GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glScaled(s1, s1, s1);
            break;
         case INVENTORY:
            GL11.glEnable(2896);
            double s = 3.5;
            GL11.glScaled(s, s, -s);
            GL11.glTranslatef(1.5F, 2.75F, 0.0F);
            GL11.glRotatef(180.0F, 1.0F, 0.0F, 0.0F);
            GL11.glRotatef(-90.0F, 0.0F, 1.0F, 0.0F);
            GL11.glRotatef(-45.0F, 1.0F, 0.0F, 0.0F);
      }

      ResourceManager.detonator_laser.renderPart("Main");
      GL11.glPushMatrix();
      GL11.glPushAttrib(64);
      GL11.glDisable(2896);
      GL11.glDisable(2884);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240.0F, 240.0F);
      GL11.glDisable(2896);
      GL11.glDisable(3553);
      GL11.glColor3f(1.0F, 0.0F, 0.0F);
      ResourceManager.detonator_laser.renderPart("Lights");
      GL11.glColor3f(1.0F, 1.0F, 1.0F);
      GL11.glPushMatrix();
      float px = 0.0625F;
      GL11.glTranslatef(0.5626F, px * 18.0F, -px * 14.0F);
      Tessellator tess = Tessellator.instance;
      tess.startDrawing(7);
      int sub = 32;
      double width = px * 8.0F;
      double len = width / sub;
      double time = System.currentTimeMillis() / -100.0;
      double amplitude = 0.075;
      tess.setColorOpaque_I(16776960);

      for (int i = 0; i < sub; i++) {
         double h0 = Math.sin(i * 0.5 + time) * amplitude;
         double h1 = Math.sin((i + 1) * 0.5 + time) * amplitude;
         tess.addVertex(0.0, -px * 0.25 + h1, len * (i + 1));
         tess.addVertex(0.0, px * 0.25 + h1, len * (i + 1));
         tess.addVertex(0.0, px * 0.25 + h0, len * i);
         tess.addVertex(0.0, -px * 0.25 + h0, len * i);
      }

      tess.setColorOpaque_F(1.0F, 1.0F, 1.0F);
      tess.draw();
      GL11.glPopMatrix();
      GL11.glEnable(3553);
      GL11.glPushMatrix();
      Random rand = new Random(System.currentTimeMillis() / 500L);
      FontRenderer font = Minecraft.getMinecraft().fontRenderer;
      float f3 = 0.01F;
      GL11.glTranslatef(0.5625F, 1.3125F, 0.875F);
      GL11.glScalef(f3, -f3, f3);
      GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
      GL11.glNormal3f(0.0F, 0.0F, -1.0F * f3);
      GL11.glTranslatef(3.0F, -2.0F, 0.2F);

      for (int i = 0; i < 3; i++) {
         String s = rand.nextInt(900000) + 100000 + "";
         font.drawString(s, 0, 0, 16711680);
         GL11.glTranslatef(0.0F, 12.5F, 0.0F);
      }

      GL11.glPopMatrix();
      GL11.glEnable(2896);
      GL11.glPopAttrib();
      GL11.glPopMatrix();
      GL11.glShadeModel(7424);
      GL11.glPopMatrix();
   }
}
