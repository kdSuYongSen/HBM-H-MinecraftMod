package com.hbm.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import org.lwjgl.opengl.GL11;

public interface ILookOverlay {
   @SideOnly(Side.CLIENT)
   void printHook(Pre var1, World var2, int var3, int var4, int var5);

   @SideOnly(Side.CLIENT)
   static void printGeneric(Pre event, String title, int titleCol, int bgCol, List<String> text) {
      Minecraft mc = Minecraft.getMinecraft();
      ScaledResolution resolution = event.resolution;
      GL11.glPushMatrix();
      int pX = resolution.getScaledWidth() / 2 + 8;
      int pZ = resolution.getScaledHeight() / 2;
      mc.fontRenderer.drawString(title, pX + 1, pZ - 9, bgCol);
      mc.fontRenderer.drawString(title, pX, pZ - 10, titleCol);

      try {
         for (String line : text) {
            int color = 16777215;
            if (line.startsWith("&[")) {
               int end = line.lastIndexOf("&]");
               color = Integer.parseInt(line.substring(2, end));
               line = line.substring(end + 2);
            }

            mc.fontRenderer.drawStringWithShadow(line, pX, pZ, color);
            pZ += 10;
         }
      } catch (Exception var13) {
         mc.fontRenderer.drawStringWithShadow(var13.getClass().getSimpleName(), pX, pZ + 10, 16711680);
      }

      GL11.glDisable(3042);
      GL11.glColor3f(1.0F, 1.0F, 1.0F);
      GL11.glPopMatrix();
      Minecraft.getMinecraft().renderEngine.bindTexture(Gui.icons);
   }
}
