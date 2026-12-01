package com.hbm.hashup.invtweaks;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.StatCollector;
import org.apache.logging.log4j.Logger;
import org.lwjgl.util.Point;

public abstract class InvTweaksGuiSettingsAbstract extends GuiScreen {
   protected static final Logger log = InvTweaks.log;
   protected static String ON;
   protected static String OFF;
   protected static String DISABLE_CI;
   protected Minecraft mc;
   protected InvTweaksObfuscation obf;
   protected InvTweaksConfig config;
   protected GuiScreen parentScreen;
   protected static String LABEL_DONE;
   protected static final int ID_DONE = 200;

   public InvTweaksGuiSettingsAbstract(Minecraft mc, GuiScreen parentScreen, InvTweaksConfig config) {
      super();
      LABEL_DONE = StatCollector.translateToLocal("invtweaks.settings.exit");
      ON = ": " + StatCollector.translateToLocal("invtweaks.settings.on");
      OFF = ": " + StatCollector.translateToLocal("invtweaks.settings.off");
      DISABLE_CI = ": " + StatCollector.translateToLocal("invtweaks.settings.disableci");
      this.mc = mc;
      this.obf = new InvTweaksObfuscation(mc);
      this.parentScreen = parentScreen;
      this.config = config;
   }

   public void initGui() {
      List<GuiButton> controlList = this.buttonList;
      Point p = new Point();
      this.moveToButtonCoords(1, p);
      controlList.add(new GuiButton(200, p.getX() + 55, this.height / 6 + 168, LABEL_DONE));
      this.buttonList = controlList;
   }

   public void drawScreen(int i, int j, float f) {
      this.drawDefaultBackground();
      this.drawCenteredString(this.obf.getFontRenderer(), StatCollector.translateToLocal("invtweaks.settings.title"), this.width / 2, 20, 16777215);
      super.drawScreen(i, j, f);
   }

   protected void actionPerformed(GuiButton guibutton) {
      if (guibutton.id == 200) {
         this.obf.displayGuiScreen(this.parentScreen);
      }
   }

   protected void keyTyped(char c, int keyCode) {
      if (keyCode == 1) {
         this.obf.displayGuiScreen(this.parentScreen);
      }
   }

   protected void moveToButtonCoords(int buttonOrder, Point p) {
      p.setX(this.width / 2 - 155 + (buttonOrder + 1) % 2 * 160);
      p.setY(this.height / 6 + buttonOrder / 2 * 24);
   }

   protected void toggleBooleanButton(GuiButton guibutton, String property, String label) {
      Boolean enabled = !Boolean.valueOf(this.config.getProperty(property));
      this.config.setProperty(property, enabled.toString());
      guibutton.displayString = this.computeBooleanButtonLabel(property, label);
   }

   protected String computeBooleanButtonLabel(String property, String label) {
      String propertyValue = this.config.getProperty(property);
      if (propertyValue.equals("convenientInventoryCompatibility")) {
         return label + DISABLE_CI;
      } else {
         Boolean enabled = Boolean.valueOf(propertyValue);
         return label + (enabled ? ON : OFF);
      }
   }
}
