package com.hbm.render.util;

import com.hbm.config.ClientConfig;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent.ClientTickEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraftforge.client.event.RenderGameOverlayEvent.ElementType;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;
import org.lwjgl.opengl.GL11;

public class RenderInfoSystem {
   private static int nextID = 1000;
   private static HashMap<Integer, RenderInfoSystem.InfoEntry> inbox = new HashMap<>();
   private static HashMap<Integer, RenderInfoSystem.InfoEntry> messages = new HashMap<>();

   @SubscribeEvent
   public void clentTick(ClientTickEvent event) {
      messages.putAll(inbox);
      inbox.clear();
      List<Integer> keys = new ArrayList<>(messages.keySet());

      for (int i = 0; i < keys.size(); i++) {
         Integer key = keys.get(i);
         RenderInfoSystem.InfoEntry entry = messages.get(key);
         if (entry.start + entry.millis < System.currentTimeMillis()) {
            messages.remove(key);
            keys = new ArrayList<>(messages.keySet());
            i--;
         }
      }
   }

   @SubscribeEvent(
      receiveCanceled = true
   )
   public void onOverlayRender(Pre event) {
      if (event.type == ElementType.CROSSHAIRS) {
         if (!messages.isEmpty()) {
            Minecraft mc = Minecraft.getMinecraft();
            ScaledResolution resolution = event.resolution;
            List<RenderInfoSystem.InfoEntry> entries = new ArrayList<>(messages.values());
            Collections.sort(entries);
            GL11.glPushMatrix();
            GL11.glEnable(3042);
            OpenGlHelper.glBlendFunc(770, 771, 1, 0);
            int longest = 0;

            for (RenderInfoSystem.InfoEntry entry : entries) {
               int length = mc.fontRenderer.getStringWidth(entry.text);
               if (length > longest) {
                  longest = length;
               }
            }

            int mode = ClientConfig.INFO_POSITION.get();
            int pX = mode == 0
               ? 15
               : (
                  mode == 1
                     ? resolution.getScaledWidth() - longest - 15
                     : (mode == 2 ? resolution.getScaledWidth() / 2 + 7 : resolution.getScaledWidth() / 2 - longest - 6)
               );
            int pZ = mode == 0 ? 15 : (mode == 1 ? 15 : resolution.getScaledHeight() / 2 + 7);
            pX += ClientConfig.INFO_OFFSET_HORIZONTAL.get();
            pZ += ClientConfig.INFO_OFFSET_VERTICAL.get();
            int side = pX + 5 + longest;
            int height = messages.size() * 10 + pZ + 2;
            int z = 0;
            GL11.glDisable(3553);
            Tessellator tess = Tessellator.instance;
            tess.startDrawingQuads();
            tess.setColorRGBA_F(0.25F, 0.25F, 0.25F, 0.5F);
            tess.addVertex(pX - 5, pZ - 5, z);
            tess.addVertex(pX - 5, height, z);
            tess.addVertex(side, height, z);
            tess.addVertex(side, pZ - 5, z);
            tess.draw();
            GL11.glEnable(3553);
            int off = 0;
            long now = System.currentTimeMillis();

            for (RenderInfoSystem.InfoEntry entryx : entries) {
               int elapsed = (int)(now - entryx.start);
               int alpha = Math.max(Math.min(510 * (entryx.millis - elapsed) / entryx.millis, 255), 5);
               int color = entryx.color + (alpha << 24 & -16777215);
               mc.fontRenderer.drawString(entryx.text, pX, pZ + off, color);
               off += 10;
            }

            GL11.glColor3f(1.0F, 1.0F, 1.0F);
            GL11.glPopMatrix();
            Minecraft.getMinecraft().renderEngine.bindTexture(Gui.icons);
         }
      }
   }

   public static void push(RenderInfoSystem.InfoEntry entry) {
      push(entry, nextID++);
   }

   public static void push(RenderInfoSystem.InfoEntry entry, int id) {
      inbox.put(id, entry);
   }

   public static class InfoEntry implements Comparable {
      String text;
      int color = 16777215;
      long start;
      int millis;

      public InfoEntry(String text) {
         this(text, 3000);
      }

      public InfoEntry(String text, int millis) {
         this.text = text;
         this.millis = millis;
         this.start = System.currentTimeMillis();
      }

      public RenderInfoSystem.InfoEntry withColor(int color) {
         this.color = color;
         return this;
      }

      @Override
      public int compareTo(Object o) {
         if (!(o instanceof RenderInfoSystem.InfoEntry)) {
            return 0;
         } else {
            RenderInfoSystem.InfoEntry other = (RenderInfoSystem.InfoEntry)o;
            return this.millis < other.millis ? -1 : (this.millis > other.millis ? 1 : 0);
         }
      }
   }
}
