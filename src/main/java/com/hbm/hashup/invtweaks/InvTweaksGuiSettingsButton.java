package com.hbm.hashup.invtweaks;

import com.hbm.hashup.invtweaks.api.container.ContainerSection;
import java.util.concurrent.TimeoutException;
import net.minecraft.client.Minecraft;
import org.apache.logging.log4j.Logger;

public class InvTweaksGuiSettingsButton extends InvTweaksGuiIconButton {
   private static final Logger log = InvTweaks.log;

   public InvTweaksGuiSettingsButton(
      InvTweaksConfigManager cfgManager, int id, int x, int y, int w, int h, String displayString, String tooltip, boolean useCustomTexture
   ) {
      super(cfgManager, id, x, y, w, h, displayString, tooltip, useCustomTexture);
   }

   @Override
   public void drawButton(Minecraft minecraft, int i, int j) {
      super.drawButton(minecraft, i, j);
      InvTweaksObfuscation obf = new InvTweaksObfuscation(minecraft);
      this.drawCenteredString(obf.getFontRenderer(), this.displayString, this.xPosition + 5, this.yPosition - 1, this.getTextColor(i, j));
   }

   public boolean mousePressed(Minecraft minecraft, int i, int j) {
      InvTweaksObfuscation obf = new InvTweaksObfuscation(minecraft);
      InvTweaksConfig config = this.cfgManager.getConfig();
      if (!super.mousePressed(minecraft, i, j)) {
         return false;
      } else {
         try {
            InvTweaksContainerSectionManager containerMgr = new InvTweaksContainerSectionManager(minecraft, ContainerSection.INVENTORY);
            if (obf.getHeldStack() != null) {
               try {
                  for (int k = containerMgr.getSize() - 1; k >= 0; k--) {
                     if (containerMgr.getItemStack(k) == null) {
                        containerMgr.leftClick(k);
                        break;
                     }
                  }
               } catch (TimeoutException var8) {
                  InvTweaks.logInGameErrorStatic("invtweaks.sort.releaseitem.error", var8);
               }
            }
         } catch (Exception var9) {
            log.error("mousePressed", var9);
         }

         this.cfgManager.makeSureConfigurationIsLoaded();
         obf.displayGuiScreen(new InvTweaksGuiSettings(minecraft, obf.getCurrentScreen(), config));
         return true;
      }
   }
}
