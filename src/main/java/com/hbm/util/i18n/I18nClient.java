package com.hbm.util.i18n;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.resources.I18n;

@SideOnly(Side.CLIENT)
public class I18nClient implements ITranslate {
   @SideOnly(Side.CLIENT)
   @Override
   public String resolveKey(String s, Object... args) {
      return I18n.format(s, args);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public String[] resolveKeyArray(String s, Object... args) {
      return this.resolveKey(s, args).split("\\$");
   }

   @SideOnly(Side.CLIENT)
   @Override
   public List<String> autoBreakWithParagraphs(Object fontRenderer, String text, int width) {
      String[] paragraphs = text.split("\\$");
      List<String> lines = new ArrayList<>();

      for (String paragraph : paragraphs) {
         lines.addAll(this.autoBreak(fontRenderer, paragraph, width));
      }

      return lines;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public List<String> autoBreak(Object o, String text, int width) {
      FontRenderer fontRenderer = (FontRenderer)o;
      List<String> lines = new ArrayList<>();
      String[] words = text.split(" ");
      lines.add(words[0]);
      int indent = fontRenderer.getStringWidth(words[0]);

      for (int w = 1; w < words.length; w++) {
         indent += fontRenderer.getStringWidth(" " + words[w]);
         if (indent <= width) {
            String last = lines.get(lines.size() - 1);
            lines.set(lines.size() - 1, last + " " + words[w]);
         } else {
            lines.add(words[w]);
            indent = fontRenderer.getStringWidth(words[w]);
         }
      }

      return lines;
   }
}
