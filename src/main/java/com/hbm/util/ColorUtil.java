package com.hbm.util;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

public class ColorUtil {
   public static HashMap<String, Integer> nameToColor = new HashMap() {
      {
         this.put("black", 1973019);
         this.put("red", 11743532);
         this.put("green", 3887386);
         this.put("brown", 5320730);
         this.put("blue", 2437522);
         this.put("purple", 8073150);
         this.put("cyan", 2651799);
         this.put("silver", 11250603);
         this.put("lightgray", 11250603);
         this.put("gray", 4408131);
         this.put("pink", 14188952);
         this.put("lime", 4312372);
         this.put("yellow", 14602026);
         this.put("lightblue", 6719955);
         this.put("magenta", 12801229);
         this.put("orange", 15435844);
         this.put("white", 15790320);
      }
   };

   @SideOnly(Side.CLIENT)
   public static BufferedImage getImageFromStack(ItemStack stack) throws IOException {
      String iconName = stack.getItem().getIconFromDamage(stack.getItemDamage()).getIconName();
      String domain = "minecraft";
      if (iconName.contains(":")) {
         String[] parts = iconName.split(":");
         domain = parts[0];
         iconName = parts[1];
      }

      ResourceLocation loc = new ResourceLocation(domain, "textures/items/" + iconName + ".png");
      return ImageIO.read(Minecraft.getMinecraft().getResourceManager().getResource(loc).getInputStream());
   }

   @SideOnly(Side.CLIENT)
   public static int getAverageColorFromStack(ItemStack stack) {
      try {
         BufferedImage tex = getImageFromStack(stack);
         int r = 0;
         int g = 0;
         int b = 0;
         int pixels = 0;

         for (int i = 0; i < tex.getWidth(); i++) {
            for (int j = 0; j < tex.getHeight(); j++) {
               Color pixel = new Color(tex.getRGB(i, j));
               if (pixel.getAlpha() == 255) {
                  r += pixel.getRed();
                  g += pixel.getGreen();
                  b += pixel.getBlue();
                  pixels++;
               }
            }
         }

         int avgR = r / pixels;
         int avgG = g / pixels;
         int avgB = b / pixels;
         return avgR << 16 | avgG << 8 | avgB;
      } catch (Exception var9) {
         return 16777215;
      }
   }

   public static int color(int r, int g, int b) {
      return (r & 0xFF) << 16 | (g & 0xFF) << 8 | b & 0xFF;
   }

   public static int ir(int color) {
      return (color & 0xFF0000) >> 16;
   }

   public static int ig(int color) {
      return (color & 0xFF00) >> 8;
   }

   public static int ib(int color) {
      return (color & 0xFF) >> 0;
   }

   public static float fr(int color) {
      return ir(color) / 255.0F;
   }

   public static float fg(int color) {
      return ig(color) / 255.0F;
   }

   public static float fb(int color) {
      return ib(color) / 255.0F;
   }

   @SideOnly(Side.CLIENT)
   public static int getMedianBrightnessColorFromStack(ItemStack stack) {
      try {
         BufferedImage tex = getImageFromStack(stack);
         HashMap<Integer, Color> brightMap = new HashMap<>();
         List<Integer> brightnesses = new ArrayList<>();

         for (int i = 0; i < tex.getWidth(); i++) {
            for (int j = 0; j < tex.getHeight(); j++) {
               Color pixel = new Color(tex.getRGB(i, j));
               int brightness = pixel.getRed() * pixel.getRed() + pixel.getGreen() * pixel.getGreen() + pixel.getBlue() * pixel.getBlue();
               brightnesses.add(brightness);
               brightMap.put(brightness, pixel);
            }
         }

         Collections.sort(brightnesses);
         int median = brightnesses.get(brightnesses.size() / 2);
         Color medianColor = brightMap.get(median);
         return medianColor.getRGB();
      } catch (Exception var8) {
         return 16777215;
      }
   }

   public static boolean isColorColorful(int hex) {
      Color color = new Color(hex);
      float[] hsb = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), new float[3]);
      return hsb[1] > 0.25 && hsb[2] > 0.25;
   }

   public static int amplifyColor(int hex, int limit) {
      Color color = new Color(hex);
      int r = color.getRed();
      int g = color.getGreen();
      int b = color.getBlue();
      int max = Math.max(Math.max(1, r), Math.max(g, b));
      r = r * limit / max;
      g = g * limit / max;
      b = b * limit / max;
      return new Color(r, g, b).getRGB();
   }

   public static int amplifyColor(int hex) {
      return amplifyColor(hex, 255);
   }

   public static int lightenColor(int hex, double percent) {
      Color color = new Color(hex);
      int r = color.getRed();
      int g = color.getGreen();
      int b = color.getBlue();
      r = (int)(r + (255 - r) * percent);
      g = (int)(g + (255 - g) * percent);
      b = (int)(b + (255 - b) * percent);
      return new Color(r, g, b).getRGB();
   }

   public static double getColorBrightness(int hex) {
      Color color = new Color(hex);
      float[] hsb = Color.RGBtoHSB(color.getRed(), color.getGreen(), color.getBlue(), new float[3]);
      return hsb[2];
   }

   public static int getColorFromDye(ItemStack stack) {
      for (String dict : ItemStackUtil.getOreDictNames(stack)) {
         if (dict.length() > 3 && dict.startsWith("dye")) {
            String color = dict.substring(3).toLowerCase(Locale.US);
            if (nameToColor.containsKey(color)) {
               return nameToColor.get(color);
            }
         }
      }

      return 0;
   }
}
