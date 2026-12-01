package com.hbm.hashup.invtweaks;

import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Keyboard;

public class InvTweaksShortcutMapping {
   private static final Logger log = InvTweaks.log;
   private List<Integer> keysToHold = new LinkedList<>();

   public InvTweaksShortcutMapping(int keyCode) {
      super();
      this.keysToHold.add(keyCode);
   }

   public InvTweaksShortcutMapping(int... keyCodes) {
      super();

      for (int keyCode : keyCodes) {
         this.keysToHold.add(keyCode);
      }
   }

   public InvTweaksShortcutMapping(String keyName) {
      this(new String[] { keyName });
   }

   public InvTweaksShortcutMapping(String... keyNames) {
      super();

      for (String keyName : keyNames) {
         keyName = keyName.trim().replace("KEY_", "").replace("ALT", "MENU");
         this.keysToHold.add(Keyboard.getKeyIndex(keyName));
      }
   }

   public boolean isTriggered(Map<Integer, Boolean> pressedKeys) {
      for (Integer keyToHold : this.keysToHold) {
         if (keyToHold == 29) {
            if (!pressedKeys.get(keyToHold) || Keyboard.isKeyDown(184)) {
               return false;
            }
         } else if (!pressedKeys.get(keyToHold)) {
            return false;
         }
      }

      return true;
   }

   public List<Integer> getKeyCodes() {
      return this.keysToHold;
   }
}
