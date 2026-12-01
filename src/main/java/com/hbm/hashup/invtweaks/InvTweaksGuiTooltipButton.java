package com.hbm.hashup.invtweaks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;

public class InvTweaksGuiTooltipButton extends GuiButton {
   public static final int DEFAULT_BUTTON_WIDTH = 200;
   public static final int LINE_HEIGHT = 11;
   private int hoverTime = 0;
   private long prevSystemTime = 0L;
   private String tooltip = null;
   private String[] tooltipLines = null;
   private int tooltipWidth = -1;
   private boolean drawBackground = true;

   public InvTweaksGuiTooltipButton(int id, int x, int y, String displayString) {
      this(id, x, y, 150, 20, displayString, null);
   }

   public InvTweaksGuiTooltipButton(int id, int x, int y, String displayString, String tooltip) {
      this(id, x, y, 150, 20, displayString, tooltip);
   }

   public InvTweaksGuiTooltipButton(int id, int x, int y, int w, int h, String displayString) {
      this(id, x, y, w, h, displayString, null);
   }

   public InvTweaksGuiTooltipButton(int id, int x, int y, int w, int h, String displayString, String tooltip) {
      super(id, x, y, w, h, displayString);
      if (tooltip != null) {
         this.setTooltip(tooltip);
      }
   }

   public InvTweaksGuiTooltipButton(int id, int x, int y, int w, int h, String displayString, String tooltip, boolean drawBackground) {
      super(id, x, y, w, h, displayString);
      if (tooltip != null) {
         this.setTooltip(tooltip);
      }

      this.drawBackground = drawBackground;
   }

   public void drawButton(Minecraft minecraft, int i, int j) {
      if (this.drawBackground) {
         super.drawButton(minecraft, i, j);
      } else {
         this.drawString(minecraft.fontRenderer, this.displayString, this.xPosition, this.yPosition + (this.height - 8) / 2, 10066329);
      }

      InvTweaksObfuscation obf = new InvTweaksObfuscation(minecraft);
      if (this.tooltipLines != null) {
         if (this.isMouseOverButton(i, j)) {
            long systemTime = System.currentTimeMillis();
            if (this.prevSystemTime != 0L) {
               this.hoverTime = (int)(this.hoverTime + (systemTime - this.prevSystemTime));
            }

            this.prevSystemTime = systemTime;
         } else {
            this.hoverTime = 0;
            this.prevSystemTime = 0L;
         }

         if (this.hoverTime > 800 && this.tooltipLines != null) {
            FontRenderer fontRenderer = obf.getFontRenderer();
            int x = i + 12;
            int y = j - 11 * this.tooltipLines.length;
            if (this.tooltipWidth == -1) {
               for (String line : this.tooltipLines) {
                  this.tooltipWidth = Math.max(fontRenderer.getStringWidth(line), this.tooltipWidth);
               }
            }

            if (x + this.tooltipWidth > obf.getCurrentScreen().width) {
               x = obf.getCurrentScreen().width - this.tooltipWidth;
            }

            this.drawGradientRect(x - 3, y - 3, x + this.tooltipWidth + 3, y + 11 * this.tooltipLines.length, -1073741824, -1073741824);
            int lineCount = 0;

            for (String line : this.tooltipLines) {
               int j1 = y + lineCount++ * 11;
               int k = -1;
               fontRenderer.drawStringWithShadow(line, x, j1, k);
            }
         }
      }
   }

   protected boolean isMouseOverButton(int i, int j) {
      return i >= this.xPosition
         && j >= this.yPosition
         && i < this.xPosition + this.width
         && j < this.yPosition + this.height;
   }

   protected int getTextColor(int i, int j) {
      int textColor = -2039584;
      if (!this.enabled) {
         textColor = -6250336;
      } else if (this.isMouseOverButton(i, j)) {
         textColor = -96;
      }

      return textColor;
   }

   public void setTooltip(String tooltip) {
      tooltip = tooltip.replace("\\n", "\n");
      this.tooltip = tooltip;
      this.tooltipLines = tooltip.split("\n");
   }

   public String getTooltip() {
      return this.tooltip;
   }
}
