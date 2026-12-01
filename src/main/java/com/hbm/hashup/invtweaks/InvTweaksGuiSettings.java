package com.hbm.hashup.invtweaks;

import java.awt.Desktop;
import java.net.URL;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.StatCollector;
import org.apache.logging.log4j.Logger;
import org.lwjgl.util.Point;

public class InvTweaksGuiSettings extends InvTweaksGuiSettingsAbstract {
   private static final Logger log = InvTweaks.log;
   private static final int ID_MIDDLE_CLICK = 1;
   private static final int ID_BEFORE_BREAK = 2;
   private static final int ID_SHORTCUTS = 3;
   private static final int ID_SHORTCUTS_HELP = 4;
   private static final int ID_AUTO_REFILL = 5;
   private static final int ID_MORE_OPTIONS = 6;
   private static final int ID_BUG_SORTING = 7;
   private static final int ID_EDITRULES = 100;
   private static final int ID_EDITTREE = 101;
   private static final int ID_HELP = 102;
   private static String labelMiddleClick;
   private static String labelShortcuts;
   private static String labelAutoRefill;
   private static String labelAutoRefillBeforeBreak;
   private static String labelMoreOptions;
   private static String labelBugSorting;
   private InvTweaksGuiTooltipButton sortMappingButton;
   private boolean sortMappingEdition = false;

   public InvTweaksGuiSettings(GuiScreen parentScreen) {
      this(InvTweaks.getMinecraftInstance(), parentScreen, InvTweaks.getConfigManager().getConfig());
   }

   public InvTweaksGuiSettings(Minecraft mc, GuiScreen parentScreen, InvTweaksConfig config) {
      super(mc, parentScreen, config);
      labelMiddleClick = StatCollector.translateToLocal("invtweaks.settings.middleclick");
      labelShortcuts = StatCollector.translateToLocal("invtweaks.settings.shortcuts");
      labelAutoRefill = StatCollector.translateToLocal("invtweaks.settings.autorefill");
      labelAutoRefillBeforeBreak = StatCollector.translateToLocal("invtweaks.settings.beforebreak");
      labelMoreOptions = StatCollector.translateToLocal("invtweaks.settings.moreoptions");
      labelBugSorting = StatCollector.translateToLocal("invtweaks.help.bugsorting");
   }

   @Override
   public void initGui() {
      super.initGui();
      List<GuiButton> controlList = this.buttonList;
      Point p = new Point();
      int i = 0;
      this.moveToButtonCoords(1, p);
      controlList.add(new GuiButton(100, p.getX() + 55, this.height / 6 + 96, StatCollector.translateToLocal("invtweaks.settings.rulesfile")));
      controlList.add(new GuiButton(101, p.getX() + 55, this.height / 6 + 120, StatCollector.translateToLocal("invtweaks.settings.treefile")));
      controlList.add(new GuiButton(102, p.getX() + 55, this.height / 6 + 144, StatCollector.translateToLocal("invtweaks.settings.onlinehelp")));
      this.moveToButtonCoords(i++, p);
      controlList.add(new InvTweaksGuiTooltipButton(4, p.getX() + 130, p.getY(), 20, 20, "?", "Shortcuts help"));
      String shortcuts = this.config.getProperty("enableShortcuts");
      InvTweaksGuiTooltipButton shortcutsBtn = new InvTweaksGuiTooltipButton(
         3,
         p.getX(),
         p.getY(),
         130,
         20,
         this.computeBooleanButtonLabel("enableShortcuts", labelShortcuts),
         StatCollector.translateToLocal("invtweaks.settings.shortcuts.tooltip")
      );
      controlList.add(shortcutsBtn);
      if (shortcuts.equals("convenientInventoryCompatibility")) {
         shortcutsBtn.enabled = false;
         shortcutsBtn.setTooltip(shortcutsBtn.getTooltip() + "\n(" + StatCollector.translateToLocal("invtweaks.settings.disableci.tooltip") + ")");
      }

      this.moveToButtonCoords(i++, p);
      InvTweaksGuiTooltipButton beforeBreakBtn = new InvTweaksGuiTooltipButton(
         2,
         p.getX(),
         p.getY(),
         this.computeBooleanButtonLabel("autoRefillBeforeBreak", labelAutoRefillBeforeBreak),
         StatCollector.translateToLocal("invtweaks.settings.beforebreak.tooltip")
      );
      controlList.add(beforeBreakBtn);
      this.moveToButtonCoords(i++, p);
      InvTweaksGuiTooltipButton autoRefillBtn = new InvTweaksGuiTooltipButton(
         5,
         p.getX(),
         p.getY(),
         this.computeBooleanButtonLabel("enableAutoRefill", labelAutoRefill),
         StatCollector.translateToLocal("invtweaks.settings.autorefill.tooltip")
      );
      controlList.add(autoRefillBtn);
      this.moveToButtonCoords(i++, p);
      controlList.add(
         new InvTweaksGuiTooltipButton(6, p.getX(), p.getY(), labelMoreOptions, StatCollector.translateToLocal("invtweaks.settings.moreoptions.tooltip"))
      );
      controlList.add(new InvTweaksGuiTooltipButton(7, 5, this.height - 20, 100, 20, labelBugSorting, null, false));
      String middleClick = this.config.getProperty("enableMiddleClick");
      this.moveToButtonCoords(i++, p);
      InvTweaksGuiTooltipButton middleClickBtn = new InvTweaksGuiTooltipButton(
         1,
         p.getX(),
         p.getY(),
         this.computeBooleanButtonLabel("enableMiddleClick", labelMiddleClick),
         StatCollector.translateToLocal("invtweaks.settings.middleclick.tooltip")
      );
      controlList.add(middleClickBtn);
      if (middleClick.equals("convenientInventoryCompatibility")) {
         middleClickBtn.enabled = false;
         middleClickBtn.setTooltip(middleClickBtn.getTooltip() + "\n(" + StatCollector.translateToLocal("invtweaks.settings.disableci.tooltip"));
      }

      if (!Desktop.isDesktopSupported()) {
         for (Object o : controlList) {
            if (InvTweaksObfuscation.isGuiButton(o)) {
               GuiButton guiButton = (GuiButton)o;
               if (guiButton.id >= 100 && guiButton.id <= 102) {
                  guiButton.enabled = false;
               }
            }
         }
      }

      this.buttonList = controlList;
   }

   @Override
   protected void actionPerformed(GuiButton guibutton) {
      super.actionPerformed(guibutton);
      switch (guibutton.id) {
         case 1:
            this.toggleBooleanButton(guibutton, "enableMiddleClick", labelMiddleClick);
            break;
         case 2:
            this.toggleBooleanButton(guibutton, "autoRefillBeforeBreak", labelAutoRefillBeforeBreak);
            break;
         case 3:
            this.toggleBooleanButton(guibutton, "enableShortcuts", labelShortcuts);
            break;
         case 4:
            this.obf.displayGuiScreen(new InvTweaksGuiShortcutsHelp(this.mc, this, this.config));
            break;
         case 5:
            this.toggleBooleanButton(guibutton, "enableAutoRefill", labelAutoRefill);
            break;
         case 6:
            this.obf.displayGuiScreen(new InvTweaksGuiSettingsAdvanced(this.mc, this.parentScreen, this.config));
            break;
         case 7:
            this.obf.displayGuiScreen(new InvTweaksGuiModNotWorking(this.mc, this.parentScreen, this.config));
            break;
         case 100:
            try {
               Desktop.getDesktop().open(InvTweaksConst.CONFIG_RULES_FILE);
            } catch (Exception var5) {
               InvTweaks.logInGameErrorStatic("invtweaks.settings.rulesfile.error", var5);
            }
            break;
         case 101:
            try {
               Desktop.getDesktop().open(InvTweaksConst.CONFIG_TREE_FILE);
            } catch (Exception var4) {
               InvTweaks.logInGameErrorStatic("invtweaks.settings.treefile.error", var4);
            }
            break;
         case 102:
            try {
               Desktop.getDesktop().browse(new URL("http://inventory-tweaks.readthedocs.org").toURI());
            } catch (Exception var3) {
               InvTweaks.logInGameErrorStatic("invtweaks.settings.onlinehelp.error", var3);
            }
      }
   }
}
