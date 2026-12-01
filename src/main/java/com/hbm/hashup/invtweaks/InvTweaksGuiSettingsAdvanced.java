package com.hbm.hashup.invtweaks;

import com.hbm.hashup.invtweaks.InvTweaksBridge;
import java.awt.Desktop;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.util.StatCollector;
import org.apache.logging.log4j.Logger;
import org.lwjgl.util.Point;

public class InvTweaksGuiSettingsAdvanced extends InvTweaksGuiSettingsAbstract {
   private static final Logger log = InvTweaks.log;
   private static final int ID_SORT_ON_PICKUP = 1;
   private static final int ID_AUTO_EQUIP_ARMOR = 2;
   private static final int ID_ENABLE_SOUNDS = 3;
   private static final int ID_CHESTS_BUTTONS = 4;
   private static final int ID_SERVER_ASSIST = 5;
   private static final int ID_EDITSHORTCUTS = 100;
   private static String labelChestButtons;
   private static String labelSortOnPickup;
   private static String labelEquipArmor;
   private static String labelEnableSounds;
   private static String labelServerAssist;

   public InvTweaksGuiSettingsAdvanced(Minecraft mc, GuiScreen parentScreen, InvTweaksConfig config) {
      super(mc, parentScreen, config);
      labelSortOnPickup = StatCollector.translateToLocal("invtweaks.settings.advanced.sortonpickup");
      labelEquipArmor = StatCollector.translateToLocal("invtweaks.settings.advanced.autoequip");
      labelEnableSounds = StatCollector.translateToLocal("invtweaks.settings.advanced.sounds");
      labelChestButtons = StatCollector.translateToLocal("invtweaks.settings.chestbuttons");
      labelServerAssist = StatCollector.translateToLocal("invtweaks.settings.advanced.serverassist");
   }

   @Override
   public void initGui() {
      super.initGui();
      List<GuiButton> controlList = this.buttonList;
      Point p = new Point();
      int i = 0;
      this.moveToButtonCoords(1, p);
      controlList.add(new GuiButton(100, p.getX() + 55, this.height / 6 + 144, StatCollector.translateToLocal("invtweaks.settings.advanced.mappingsfile")));
      i += 2;
      this.moveToButtonCoords(i++, p);
      InvTweaksGuiTooltipButton sortOnPickupBtn = new InvTweaksGuiTooltipButton(
         1,
         p.getX(),
         p.getY(),
         this.computeBooleanButtonLabel("enableSortingOnPickup", labelSortOnPickup),
         StatCollector.translateToLocal("invtweaks.settings.advanced.sortonpickup.tooltip")
      );
      controlList.add(sortOnPickupBtn);
      this.moveToButtonCoords(i++, p);
      InvTweaksGuiTooltipButton enableSoundsBtn = new InvTweaksGuiTooltipButton(
         3,
         p.getX(),
         p.getY(),
         this.computeBooleanButtonLabel("enableSounds", labelEnableSounds),
         StatCollector.translateToLocal("invtweaks.settings.advanced.sounds.tooltip")
      );
      controlList.add(enableSoundsBtn);
      this.moveToButtonCoords(i++, p);
      controlList.add(
         new InvTweaksGuiTooltipButton(
            4,
            p.getX(),
            p.getY(),
            this.computeBooleanButtonLabel("showChestButtons", labelChestButtons),
            StatCollector.translateToLocal("invtweaks.settings.chestbuttons.tooltip")
         )
      );
      this.moveToButtonCoords(i++, p);
      InvTweaksGuiTooltipButton autoEquipArmorBtn = new InvTweaksGuiTooltipButton(
         2,
         p.getX(),
         p.getY(),
         this.computeBooleanButtonLabel("enableAutoEquipArmor", labelEquipArmor),
         StatCollector.translateToLocal("invtweaks.settings.advanced.autoequip.tooltip")
      );
      controlList.add(autoEquipArmorBtn);
      // 上游的「服务器端物品移动」开关不在这里出现：本移植没有移植 InventoryTweaks 网络频道
      // （排序一律走原版 windowClick），留着这个开关只会误导玩家。属性仍保留在配置文件里，
      // 由 InvTweaksBridge 忽略。
      if (!Desktop.isDesktopSupported()) {
         for (Object o : controlList) {
            if (InvTweaksObfuscation.isGuiButton(o)) {
               GuiButton button = (GuiButton)o;
               if (button.id == 100) {
                  button.enabled = false;
               }
            }
         }
      }

      this.buttonList = controlList;
   }

   @Override
   public void drawScreen(int i, int j, float f) {
      super.drawScreen(i, j, f);
      int x = this.width / 2;
      this.drawCenteredString(this.obf.getFontRenderer(), StatCollector.translateToLocal("invtweaks.settings.pvpwarning.pt1"), x, 40, 10066329);
      this.drawCenteredString(this.obf.getFontRenderer(), StatCollector.translateToLocal("invtweaks.settings.pvpwarning.pt2"), x, 50, 10066329);
   }

   @Override
   protected void actionPerformed(GuiButton guibutton) {
      switch (guibutton.id) {
         case 1:
            this.toggleBooleanButton(guibutton, "enableSortingOnPickup", labelSortOnPickup);
            break;
         case 2:
            this.toggleBooleanButton(guibutton, "enableAutoEquipArmor", labelEquipArmor);
            break;
         case 3:
            this.toggleBooleanButton(guibutton, "enableSounds", labelEnableSounds);
            break;
         case 4:
            this.toggleBooleanButton(guibutton, "showChestButtons", labelChestButtons);
            break;
         case 5:
            this.toggleBooleanButton(guibutton, "enableServerItemSwap", labelServerAssist);
            InvTweaksBridge.INSTANCE.setServerAssistEnabled(!InvTweaks.getConfigManager().getConfig().getProperty("enableServerItemSwap").equals("false"));
            break;
         case 100:
            try {
               Desktop.getDesktop().open(InvTweaksConst.CONFIG_PROPS_FILE);
            } catch (Exception var3) {
               InvTweaks.logInGameErrorStatic("invtweaks.settings.advanced.mappingsfile.error", var3);
            }
            break;
         case 200:
            this.obf.displayGuiScreen(new InvTweaksGuiSettings(this.mc, this.parentScreen, this.config));
      }
   }
}
