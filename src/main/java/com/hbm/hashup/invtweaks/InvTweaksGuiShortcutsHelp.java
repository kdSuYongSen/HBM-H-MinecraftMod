package com.hbm.hashup.invtweaks;

import java.util.LinkedList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.StatCollector;
import org.lwjgl.input.Keyboard;

public class InvTweaksGuiShortcutsHelp extends GuiScreen {
   private static final int ID_DONE = 0;
   private InvTweaksObfuscation obf;
   private GuiScreen parentScreen;
   private InvTweaksConfig config;

   public InvTweaksGuiShortcutsHelp(Minecraft mc, GuiScreen parentScreen, InvTweaksConfig config) {
      super();
      this.obf = new InvTweaksObfuscation(mc);
      this.parentScreen = parentScreen;
      this.config = config;
   }

   public void initGui() {
      List<GuiButton> controlList = new LinkedList<>();
      controlList.add(new GuiButton(0, this.width / 2 - 100, this.height / 6 + 168, StatCollector.translateToLocal("invtweaks.settings.exit")));
      this.buttonList = controlList;
   }

   public void drawScreen(int i, int j, float f) {
      this.drawDefaultBackground();
      this.drawCenteredString(
         this.obf.getFontRenderer(),
         StatCollector.translateToLocal("invtweaks.help.shortcuts.warning"),
         this.width / 2,
         5,
         16711680
      );
      this.drawCenteredString(this.obf.getFontRenderer(), StatCollector.translateToLocal("invtweaks.help.shortcuts.title"), this.width / 2, 20, 16777215);
      String clickLabel = StatCollector.translateToLocal("invtweaks.help.shortcuts.click");
      int y = this.height / 6 - 2;
      this.drawShortcutLine(
         StatCollector.translateToLocal("invtweaks.help.shortcuts.onestack"),
         "LSHIFT " + StatCollector.translateToLocal("invtweaks.help.shortcuts.or") + " RSHIFT + " + clickLabel,
         16776960,
         y
      );
      y += 12;
      this.drawShortcutLine(
         "",
         this.buildUpOrDownLabel(
               "shortcutKeyToUpperSection", this.obf.getKeyBindingForwardKeyCode(), StatCollector.translateToLocal("invtweaks.help.shortcuts.forward")
            )
            + " + "
            + clickLabel,
         16776960,
         y
      );
      y += 12;
      this.drawShortcutLine(
         "",
         this.buildUpOrDownLabel(
               "shortcutKeyToLowerSection", this.obf.getKeyBindingBackKeyCode(), StatCollector.translateToLocal("invtweaks.help.shortcuts.backwards")
            )
            + " + "
            + clickLabel,
         16776960,
         y
      );
      y += 12;
      this.drawShortcutLine(
         StatCollector.translateToLocal("invtweaks.help.shortcuts.oneitem"), this.config.getProperty("shortcutKeyOneItem") + " + " + clickLabel, 16776960, y
      );
      y += 12;
      this.drawShortcutLine(
         StatCollector.translateToLocal("invtweaks.help.shortcuts.allitems"), this.config.getProperty("shortcutKeyAllItems") + " + " + clickLabel, 16776960, y
      );
      y += 12;
      this.drawShortcutLine(
         StatCollector.translateToLocal("invtweaks.help.shortcuts.everything"), this.config.getProperty("shortcutKeyEverything") + " + " + clickLabel, 16776960, y
      );
      y += 19;
      this.drawShortcutLine(StatCollector.translateToLocal("invtweaks.help.shortcuts.hotbar"), "0-9 + " + clickLabel, 65331, y);
      y += 12;
      this.drawShortcutLine(
         StatCollector.translateToLocal("invtweaks.help.shortcuts.emptyslot"), StatCollector.translateToLocal("invtweaks.help.shortcuts.rightclick"), 65331, y
      );
      y += 12;
      this.drawShortcutLine(
         StatCollector.translateToLocal("invtweaks.help.shortcuts.drop"), this.config.getProperty("shortcutKeyDrop") + " + " + clickLabel, 65331, y
      );
      y += 19;
      this.drawShortcutLine(StatCollector.translateToLocal("invtweaks.help.shortcuts.craftall"), "LSHIFT, RSHIFT + " + clickLabel, 16746496, y);
      y += 12;
      this.drawShortcutLine(
         StatCollector.translateToLocal("invtweaks.help.shortcuts.craftone"), this.config.getProperty("shortcutKeyOneItem") + " + " + clickLabel, 16746496, y
      );
      y += 19;
      String sortKeyName = this.getKeyName(this.config.getSortKeyCode(), "(Sort Key)");
      this.drawShortcutLine(StatCollector.translateToLocal("invtweaks.help.shortcuts.selectconfig"), "0-9 + " + sortKeyName, 8978431, y);
      super.drawScreen(i, j, f);
   }

   protected void actionPerformed(GuiButton guibutton) {
      switch (guibutton.id) {
         case 0:
            this.obf.displayGuiScreen(this.parentScreen);
      }
   }

   protected void keyTyped(char c, int keyCode) {
      if (keyCode == 1) {
         this.obf.displayGuiScreen(this.parentScreen);
      }
   }

   private String buildUpOrDownLabel(String shortcutProp, int keyCode, String defaultKeyName) {
      String shortcutLabel = this.config.getProperty(shortcutProp);
      String keyLabel = this.getKeyName(keyCode, defaultKeyName);
      return keyLabel.equals(shortcutLabel) ? keyLabel : keyLabel + "/" + shortcutLabel;
   }

   protected String getKeyName(int keyCode, String defaultValue) {
      try {
         return Keyboard.getKeyName(keyCode);
      } catch (Exception var4) {
         return defaultValue;
      }
   }

   private void drawShortcutLine(String label, String value, int color, int y) {
      this.drawString(this.obf.getFontRenderer(), label, 30, y, -1);
      if (value != null) {
         this.drawString(
            this.obf.getFontRenderer(),
            value.contains("DEFAULT") ? "-" : value.replaceAll(", ", " " + StatCollector.translateToLocal("invtweaks.help.shortcuts.or") + " "),
            this.width / 2 - 30,
            y,
            color
         );
      }
   }
}
