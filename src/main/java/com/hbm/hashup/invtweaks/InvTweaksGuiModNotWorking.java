package com.hbm.hashup.invtweaks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.StatCollector;
import org.apache.logging.log4j.Logger;

public class InvTweaksGuiModNotWorking extends InvTweaksGuiSettingsAbstract {
   private static final Logger log = InvTweaks.log;

   public InvTweaksGuiModNotWorking(Minecraft mc, GuiScreen parentScreen, InvTweaksConfig config) {
      super(mc, parentScreen, config);
   }

   @Override
   public void drawScreen(int i, int j, float f) {
      super.drawScreen(i, j, f);
      int x = this.width / 2;
      this.drawCenteredString(this.obf.getFontRenderer(), StatCollector.translateToLocal("invtweaks.help.bugsorting.pt1"), x, 80, 12303291);
      this.drawCenteredString(this.obf.getFontRenderer(), StatCollector.translateToLocal("invtweaks.help.bugsorting.pt2"), x, 95, 12303291);
      this.drawCenteredString(this.obf.getFontRenderer(), StatCollector.translateToLocal("invtweaks.help.bugsorting.pt3"), x, 110, 12303291);
      this.drawCenteredString(this.obf.getFontRenderer(), StatCollector.translateToLocal("invtweaks.help.bugsorting.pt4"), x, 150, 16777113);
   }

   @Override
   protected void actionPerformed(GuiButton guibutton) {
      switch (guibutton.id) {
         case 200:
            this.obf.displayGuiScreen(new InvTweaksGuiSettings(this.mc, this.parentScreen, this.config));
      }
   }
}
