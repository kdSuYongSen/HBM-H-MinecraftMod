package com.hbm.hashup.invtweaks;

import com.hbm.hashup.invtweaks.api.SortingMethod;
import com.hbm.hashup.invtweaks.api.container.ContainerSection;
import net.minecraft.client.Minecraft;

public class InvTweaksGuiSortingButton extends InvTweaksGuiIconButton {
   private final ContainerSection section = ContainerSection.CHEST;
   private SortingMethod algorithm;
   private int rowSize;

   public InvTweaksGuiSortingButton(
      InvTweaksConfigManager cfgManager,
      int id,
      int x,
      int y,
      int w,
      int h,
      String displayString,
      String tooltip,
      SortingMethod algorithm,
      int rowSize,
      boolean useCustomTexture
   ) {
      super(cfgManager, id, x, y, w, h, displayString, tooltip, useCustomTexture);
      this.algorithm = algorithm;
      this.rowSize = rowSize;
   }

   @Override
   public void drawButton(Minecraft minecraft, int i, int j) {
      super.drawButton(minecraft, i, j);
      int textColor = this.getTextColor(i, j);
      if (this.displayString.equals("h")) {
         drawRect(this.xPosition + 3, this.yPosition + 3, this.xPosition + this.width - 3, this.yPosition + 4, textColor);
         drawRect(this.xPosition + 3, this.yPosition + 6, this.xPosition + this.width - 3, this.yPosition + 7, textColor);
      } else if (this.displayString.equals("v")) {
         drawRect(this.xPosition + 3, this.yPosition + 3, this.xPosition + 4, this.yPosition + this.height - 3, textColor);
         drawRect(this.xPosition + 6, this.yPosition + 3, this.xPosition + 7, this.yPosition + this.height - 3, textColor);
      } else {
         drawRect(this.xPosition + 3, this.yPosition + 3, this.xPosition + this.width - 3, this.yPosition + 4, textColor);
         drawRect(this.xPosition + 5, this.yPosition + 4, this.xPosition + 6, this.yPosition + 5, textColor);
         drawRect(this.xPosition + 4, this.yPosition + 5, this.xPosition + 5, this.yPosition + 6, textColor);
         drawRect(this.xPosition + 3, this.yPosition + 6, this.xPosition + this.width - 3, this.yPosition + 7, textColor);
      }
   }

   public boolean mousePressed(Minecraft minecraft, int i, int j) {
      if (super.mousePressed(minecraft, i, j)) {
         try {
            new InvTweaksHandlerSorting(minecraft, this.cfgManager.getConfig(), this.section, this.algorithm, this.rowSize).sort();
         } catch (Exception var5) {
            InvTweaks.logInGameErrorStatic("invtweaks.sort.chest.error", var5);
            var5.printStackTrace();
         }

         return true;
      } else {
         return false;
      }
   }
}
