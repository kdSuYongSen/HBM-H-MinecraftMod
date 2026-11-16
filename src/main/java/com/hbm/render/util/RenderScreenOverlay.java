package com.hbm.render.util;

import com.hbm.config.ClientConfig;
import com.hbm.config.GeneralConfig;
import com.hbm.config.MobConfig;
import com.hbm.extprop.HbmPlayerProps;
import com.hbm.interfaces.Spaghetti;
import com.hbm.interfaces.Untested;
import com.hbm.items.weapon.sedna.Crosshair;
import com.hbm.items.weapon.sedna.impl.ItemGunStinger;
import com.hbm.util.Clock;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.GuiIngameForge;
import org.lwjgl.opengl.GL11;

public class RenderScreenOverlay {
   public static final ResourceLocation misc = new ResourceLocation("hbm:textures/misc/overlay_misc.png");
   public static final RenderItem itemRenderer = RenderItem.getInstance();
   private static long lastSurvey;
   private static float prevResult;
   private static float lastResult;
   private static float fadeOut = 0.0F;

   public static void renderRadCounter(ScaledResolution resolution, float in, Gui gui) {
      GL11.glPushMatrix();
      GL11.glEnable(3042);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDisable(3008);
      float radiation = 0.0F;
      radiation = lastResult - prevResult;
      if (Clock.get_ms() >= lastSurvey + 1000L) {
         lastSurvey = Clock.get_ms();
         prevResult = lastResult;
         lastResult = in;
      }

      int length = 74;
      int maxRad = 1000;
      int bar = getScaled(in, maxRad, 74.0);
      int posX = 16 + ClientConfig.GEIGER_OFFSET_HORIZONTAL.get();
      int posY = resolution.getScaledHeight() - 20 - ClientConfig.GEIGER_OFFSET_VERTICAL.get();
      Minecraft.getMinecraft().renderEngine.bindTexture(misc);
      gui.drawTexturedModalRect(posX, posY, 0, 0, 94, 18);
      gui.drawTexturedModalRect(posX + 1, posY + 1, 1, 19, bar, 16);
      if (radiation >= 25.0F) {
         gui.drawTexturedModalRect(posX + length + 2, posY - 18, 36, 36, 18, 18);
      } else if (radiation >= 10.0F) {
         gui.drawTexturedModalRect(posX + length + 2, posY - 18, 18, 36, 18, 18);
      } else if (radiation >= 2.5) {
         gui.drawTexturedModalRect(posX + length + 2, posY - 18, 0, 36, 18, 18);
      }

      if (radiation > 1000.0F) {
         Minecraft.getMinecraft().fontRenderer.drawString(">1000 RAD/s", posX, posY - 8, 16711680);
      } else if (radiation >= 1.0F) {
         Minecraft.getMinecraft().fontRenderer.drawString(Math.round(radiation) + " RAD/s", posX, posY - 8, 16711680);
      } else if (radiation > 0.0F) {
         Minecraft.getMinecraft().fontRenderer.drawString("<1 RAD/s", posX, posY - 8, 16711680);
      }

      GL11.glEnable(2929);
      GL11.glDepthMask(true);
      GL11.glPopMatrix();
      Minecraft.getMinecraft().renderEngine.bindTexture(Gui.icons);
   }

   private static int getScaled(double cur, double max, double scale) {
      return (int)Math.min(cur / max * scale, scale);
   }

   public static void renderCustomCrosshairs(ScaledResolution resolution, Gui gui, Crosshair cross) {
      if (cross == Crosshair.NONE) {
         Minecraft.getMinecraft().renderEngine.bindTexture(Gui.icons);
      } else {
         int size = cross.size;
         GL11.glPushMatrix();
         Minecraft.getMinecraft().renderEngine.bindTexture(misc);
         GL11.glEnable(3042);
         OpenGlHelper.glBlendFunc(775, 769, 1, 0);
         gui.drawTexturedModalRect(resolution.getScaledWidth() / 2 - size / 2, resolution.getScaledHeight() / 2 - size / 2, cross.x, cross.y, size, size);
         OpenGlHelper.glBlendFunc(770, 771, 1, 0);
         GL11.glDisable(3042);
         GL11.glPopMatrix();
         Minecraft.getMinecraft().renderEngine.bindTexture(Gui.icons);
      }
   }

   public static void renderStingerLockon(ScaledResolution resolution, Gui gui) {
      int progress = (int)(ItemGunStinger.lockon * 28.0F);
      GL11.glPushMatrix();
      Minecraft.getMinecraft().renderEngine.bindTexture(misc);
      GL11.glDisable(3042);
      gui.drawTexturedModalRect(resolution.getScaledWidth() / 2 - 15, resolution.getScaledHeight() / 2 + 18, 146, 18, 30, 10);
      gui.drawTexturedModalRect(resolution.getScaledWidth() / 2 - 14, resolution.getScaledHeight() / 2 + 19, 147, 29, progress, 8);
      GL11.glPopMatrix();
      Minecraft.getMinecraft().renderEngine.bindTexture(Gui.icons);
   }

   public static void renderAmmo(ScaledResolution resolution, Gui gui, ItemStack ammo, int count, int max, int dura, boolean renderCount) {
      GL11.glPushMatrix();
      Minecraft mc = Minecraft.getMinecraft();
      int pX = resolution.getScaledWidth() / 2 + 62 + 36;
      int pZ = resolution.getScaledHeight() - 21;
      Minecraft.getMinecraft().renderEngine.bindTexture(misc);
      gui.drawTexturedModalRect(pX, pZ + 16, 94, 0, 52, 3);
      gui.drawTexturedModalRect(pX + 1, pZ + 16, 95, 3, 50 - dura, 3);
      String cap = max == -1 ? "\u221e" : "" + max;
      if (renderCount) {
         Minecraft.getMinecraft().fontRenderer.drawString(count + " / " + cap, pX + 16, pZ + 6, 16777215);
      }

      GL11.glDisable(3042);
      GL11.glEnable(32826);
      RenderHelper.enableGUIStandardItemLighting();
      itemRenderer.renderItemAndEffectIntoGUI(mc.fontRenderer, mc.getTextureManager(), ammo, pX, pZ);
      RenderHelper.disableStandardItemLighting();
      GL11.glDisable(32826);
      GL11.glPopMatrix();
      Minecraft.getMinecraft().renderEngine.bindTexture(Gui.icons);
   }

   public static void renderAmmoAlt(ScaledResolution resolution, Gui gui, ItemStack ammo, int count) {
      GL11.glPushMatrix();
      Minecraft mc = Minecraft.getMinecraft();
      int pX = resolution.getScaledWidth() / 2 + 62 + 36 + 18;
      int pZ = resolution.getScaledHeight() - 21 - 16;
      Minecraft.getMinecraft().renderEngine.bindTexture(misc);
      Minecraft.getMinecraft().fontRenderer.drawString(count + "x", pX + 16, pZ + 6, 16777215);
      GL11.glDisable(3042);
      GL11.glEnable(32826);
      RenderHelper.enableGUIStandardItemLighting();
      itemRenderer.renderItemAndEffectIntoGUI(mc.fontRenderer, mc.getTextureManager(), ammo, pX, pZ);
      RenderHelper.disableStandardItemLighting();
      GL11.glDisable(32826);
      GL11.glPopMatrix();
      Minecraft.getMinecraft().renderEngine.bindTexture(Gui.icons);
   }

   @Spaghetti("like a fella once said, aint that a kick in the head")
   public static void renderDashBar(ScaledResolution resolution, Gui gui, HbmPlayerProps props) {
      GL11.glPushMatrix();
      GL11.glEnable(3042);
      GL11.glDisable(2929);
      GL11.glDepthMask(false);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDisable(3008);
      Minecraft mc = Minecraft.getMinecraft();
      int width = 30;
      int posX = 16;
      int posY = resolution.getScaledHeight() - 40 - 2;
      mc.renderEngine.bindTexture(misc);
      gui.drawTexturedModalRect(posX - 10, posY, 107, 18, 7, 10);
      int stamina = props.getStamina();
      int dashes = props.getDashCount();
      int rows = dashes / 3;
      int finalColumns = dashes % 3;

      for (int y = 0; y < rows; y++) {
         for (int x = 0; x < 3 && (y != rows || x <= finalColumns); x++) {
            gui.drawTexturedModalRect(posX + (width + 2) * x, posY - 12 * y, 76, 48, width, 10);
            int staminaDiv = stamina / 30;
            int staminaMod = stamina % 30;
            int barID = 3 * y + x;
            int barStatus = 1;
            int barSize = width;
            if (staminaDiv < barID) {
               barStatus = 3;
            } else if (staminaDiv == barID) {
               barStatus = 2;
               barSize = (int)(stamina % 30 * (width / 30.0F));
               if (barID == 0) {
                  barStatus = 0;
               }
            }

            gui.drawTexturedModalRect(posX + (width + 2) * x, posY - 12 * y, 76, 18 + 10 * barStatus, barSize, 10);
            if (staminaDiv == barID && staminaMod >= 27) {
               fadeOut = 1.0F;
            }

            if (fadeOut > 0.0F && staminaDiv - 1 == barID) {
               GL11.glColor4f(1.0F, 1.0F, 1.0F, fadeOut);
               int bar = barID;
               if (stamina % 30 >= 25) {
                  bar = barID + 1;
               }

               if (bar / 3 != y) {
                  y++;
               }

               bar %= 3;
               gui.drawTexturedModalRect(posX + (width + 2) * bar, posY - 12 * y, 76, 58, width, 10);
               fadeOut -= 0.04F;
               GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            }
         }
      }

      GL11.glEnable(2929);
      GL11.glDepthMask(true);
      GL11.glPopMatrix();
      mc.renderEngine.bindTexture(Gui.icons);
   }

   public static void renderShieldBar(ScaledResolution resolution, Gui gui) {
      EntityPlayer player = Minecraft.getMinecraft().thePlayer;
      HbmPlayerProps props = HbmPlayerProps.getData(player);
      FontRenderer font = Minecraft.getMinecraft().fontRenderer;
      int width = resolution.getScaledWidth();
      int height = resolution.getScaledHeight();
      int left = width / 2 - 91;
      int top = height - GuiIngameForge.left_height;
      Minecraft.getMinecraft().renderEngine.bindTexture(misc);
      gui.drawTexturedModalRect(left, top, 146, 0, 81, 9);
      int i = (int)Math.ceil(props.shield * 79.0F / props.getEffectiveMaxShield());
      gui.drawTexturedModalRect(left + 1, top, 147, 9, i, 9);
      String label = "" + (int)(props.shield * 10.0F) / 10.0;
      font.drawString(label, left + 41 - font.getStringWidth(label) / 2, top + 1, 0);
      font.drawString(label, left + 39 - font.getStringWidth(label) / 2, top + 1, 0);
      font.drawString(label, left + 40 - font.getStringWidth(label) / 2, top, 0);
      font.drawString(label, left + 40 - font.getStringWidth(label) / 2, top + 2, 0);
      font.drawString(label, left + 40 - font.getStringWidth(label) / 2, top + 1, 16777088);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GuiIngameForge.left_height += 10;
      Minecraft.getMinecraft().renderEngine.bindTexture(Gui.icons);
   }

   @Untested
   public static void renderScope(ScaledResolution res, ResourceLocation tex) {
      GL11.glEnable(3042);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDisable(3008);
      Minecraft.getMinecraft().renderEngine.bindTexture(tex);
      Tessellator tess = Tessellator.instance;
      double w = res.getScaledWidth();
      double h = res.getScaledHeight();
      double smallest = Math.min(w, h);
      double divisor = smallest / 0.5625;
      smallest = 0.5625;
      double largest = Math.max(w, h) / divisor;
      double hMin = h < w ? 0.5 - smallest / 2.0 : 0.5 - largest / 2.0;
      double hMax = h < w ? 0.5 + smallest / 2.0 : 0.5 + largest / 2.0;
      double wMin = w < h ? 0.5 - smallest / 2.0 : 0.5 - largest / 2.0;
      double wMax = w < h ? 0.5 + smallest / 2.0 : 0.5 + largest / 2.0;
      double depth = -300.0;
      tess.startDrawingQuads();
      tess.addVertexWithUV(0.0, h, depth, wMin, hMax);
      tess.addVertexWithUV(w, h, depth, wMax, hMax);
      tess.addVertexWithUV(w, 0.0, depth, wMax, hMin);
      tess.addVertexWithUV(0.0, 0.0, depth, wMin, hMin);
      tess.draw();
      GL11.glDepthMask(true);
      GL11.glEnable(2929);
      GL11.glEnable(3008);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public static void renderBadges(ScaledResolution res, Gui gui) {
      GL11.glPushMatrix();
      Minecraft.getMinecraft().entityRenderer.setupOverlayRendering();
      GL11.glEnable(3042);
      GL11.glDisable(2929);
      GL11.glDepthMask(false);
      OpenGlHelper.glBlendFunc(770, 771, 1, 0);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glDisable(3008);
      Minecraft.getMinecraft().renderEngine.bindTexture(misc);
      int offsetX = 2;
      int offsetY = 2;
      int width = 26;
      boolean true528 = GeneralConfig.true528();
      boolean trueExp = GeneralConfig.trueExp();
      boolean trueRam = MobConfig.trueRam();
      boolean true328 = true528 && trueExp && trueRam;
      if (true528) {
         gui.drawTexturedModalRect(offsetX, offsetY, 0, 218, 24, 8);
         offsetX += width;
      }

      if (trueExp) {
         gui.drawTexturedModalRect(offsetX, offsetY, 0, 226, 24, 8);
         offsetX += width;
      }

      if (trueRam) {
         gui.drawTexturedModalRect(offsetX, offsetY, 0, 234, 24, 8);
         offsetX += width;
      }

      if (true328) {
         gui.drawTexturedModalRect(offsetX, offsetY, 0, 242, 24, 8);
         offsetX += width;
      }

      Minecraft.getMinecraft().renderEngine.bindTexture(Gui.icons);
      GL11.glDepthMask(true);
      GL11.glEnable(2929);
      GL11.glEnable(3008);
      GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
      GL11.glPopMatrix();
   }
}
