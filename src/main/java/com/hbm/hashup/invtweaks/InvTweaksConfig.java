package com.hbm.hashup.invtweaks;

import com.hbm.hashup.invtweaks.api.IItemTreeItem;
import com.hbm.hashup.invtweaks.SortKeys;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.security.InvalidParameterException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import java.util.Map.Entry;
import net.minecraftforge.common.MinecraftForge;
import org.apache.logging.log4j.Logger;

public class InvTweaksConfig {
   private static final Logger log = InvTweaks.log;
   public static final String PROP_VERSION = "version";
   public static final String PROP_ENABLE_MIDDLE_CLICK = "enableMiddleClick";
   public static final String PROP_SHOW_CHEST_BUTTONS = "showChestButtons";
   public static final String PROP_ENABLE_SORTING_ON_PICKUP = "enableSortingOnPickup";
   public static final String PROP_ENABLE_AUTO_EQUIP_ARMOR = "enableAutoEquipArmor";
   public static final String PROP_ENABLE_AUTO_REFILL = "enableAutoRefill";
   public static final String PROP_AUTO_REFILL_BEFORE_BREAK = "autoRefillBeforeBreak";
   public static final String PROP_AUTO_REFILL_DAMAGE_THRESHHOLD = "autoRefillDamageThreshhold";
   @Deprecated
   public static final String PROP_KEY_SORT_INVENTORY = "keySortInventory";
   public static final String PROP_ENABLE_SHORTCUTS = "enableShortcuts";
   public static final String PROP_SHORTCUT_PREFIX = "shortcutKey";
   public static final String PROP_SHORTCUT_ONE_ITEM = "shortcutKeyOneItem";
   public static final String PROP_OBSOLETE_SHORTCUT_ONE_STACK = "shortcutKeyOneStack";
   public static final String PROP_SHORTCUT_ALL_ITEMS = "shortcutKeyAllItems";
   public static final String PROP_SHORTCUT_EVERYTHING = "shortcutKeyEverything";
   public static final String PROP_SHORTCUT_DROP = "shortcutKeyDrop";
   public static final String PROP_SHORTCUT_UP = "shortcutKeyToUpperSection";
   public static final String PROP_SHORTCUT_DOWN = "shortcutKeyToLowerSection";
   public static final String PROP_ENABLE_SOUNDS = "enableSounds";
   public static final String PROP_OBSOLETE_ENABLE_SORTING_SOUND = "enableSortingSound";
   public static final String PROP_OBSOLETE_ENABLE_AUTO_REFILL_SOUND = "enableAutoRefillSound";
   public static final String PROP_ENABLE_SERVER_ITEMSWAP = "enableServerItemSwap";
   public static final String VALUE_TRUE = "true";
   public static final String VALUE_FALSE = "false";
   public static final String VALUE_CI_COMPATIBILITY = "convenientInventoryCompatibility";
   public static final String LOCKED = "locked";
   public static final String FROZEN = "frozen";
   public static final String AUTOREFILL = "autorefill";
   public static final String AUTOREFILL_NOTHING = "nothing";
   public static final String DEBUG = "debug";
   public static final boolean DEFAULT_AUTO_REFILL_BEHAVIOUR = true;
   private File rulesFile;
   private File treeFile;
   private InvTweaksConfigProperties properties;
   private InvTweaksItemTree tree;
   private Vector<InvTweaksConfigInventoryRuleset> rulesets;
   private int currentRuleset = 0;
   private String currentRulesetName = null;
   private Vector<String> invalidKeywords;
   private long storedConfigLastModified;

   public InvTweaksConfig(File rulesFile, File treeFile) {
      super();
      this.rulesFile = rulesFile;
      this.treeFile = treeFile;
      this.reset();
   }

   public void load() throws Exception {
      synchronized (this) {
         this.reset();
         this.loadProperties();
         this.saveProperties();
         if (this.tree != null) {
            MinecraftForge.EVENT_BUS.unregister(this.tree);
         }

         this.tree = InvTweaksItemTreeLoader.load(this.treeFile);
         char[] bytes = new char[(int)this.rulesFile.length()];
         FileReader reader = null;

         try {
            reader = new FileReader(this.rulesFile);
            reader.read(bytes);
         } finally {
            if (reader != null) {
               reader.close();
            }
         }

         String[] configLines = String.valueOf(bytes).replace("\r\n", "\n").replace('\r', '\n').split("\n");
         InvTweaksConfigInventoryRuleset activeRuleset = new InvTweaksConfigInventoryRuleset(this.tree, "Default");
         boolean defaultRuleset = true;
         boolean defaultRulesetEmpty = true;

         for (String line : configLines) {
            String trimmedLine = line.trim();
            if (!trimmedLine.isEmpty()) {
               if (trimmedLine.matches("^[\\w]*[\\s]*\\:$")) {
                  if (!defaultRuleset || !defaultRulesetEmpty) {
                     activeRuleset.finalizeRules();
                     this.rulesets.add(activeRuleset);
                  }

                  activeRuleset = new InvTweaksConfigInventoryRuleset(this.tree, trimmedLine.substring(0, trimmedLine.length() - 1));
               } else {
                  try {
                     String invalidKeyword = activeRuleset.registerLine(trimmedLine);
                     if (defaultRuleset) {
                        defaultRulesetEmpty = false;
                     }

                     if (invalidKeyword != null) {
                        this.invalidKeywords.add(invalidKeyword);
                     }
                  } catch (InvalidParameterException var19) {
                  }
               }
            }
         }

         activeRuleset.finalizeRules();
         this.rulesets.add(activeRuleset);
         this.currentRuleset = 0;
         if (this.currentRulesetName != null) {
            int rulesetIndex = 0;

            for (InvTweaksConfigInventoryRuleset ruleset : this.rulesets) {
               if (ruleset.getName().equals(this.currentRulesetName)) {
                  this.currentRuleset = rulesetIndex;
                  break;
               }

               rulesetIndex++;
            }
         }

         if (this.currentRuleset == 0) {
            if (!this.rulesets.isEmpty()) {
               this.currentRulesetName = this.rulesets.get(this.currentRuleset).getName();
            } else {
               this.currentRulesetName = null;
            }
         }
      }
   }

   public boolean refreshProperties() throws IOException {
      long configLastModified = InvTweaksConst.CONFIG_PROPS_FILE.lastModified();
      if (this.storedConfigLastModified != configLastModified) {
         this.storedConfigLastModified = configLastModified;
         this.loadProperties();
         return true;
      } else {
         return false;
      }
   }

   public void saveProperties() {
      File configPropsFile = this.getPropertyFile();
      if (configPropsFile.exists()) {
         try {
            FileOutputStream fos = new FileOutputStream(configPropsFile);
            this.properties
               .store(
                  fos,
                  "Inventory Tweaks Configuration\n(Regarding shortcuts, all key names can be found at: http://www.lwjgl.org/javadoc/org/lwjgl/input/Keyboard.html)"
               );
            fos.flush();
            fos.close();
            this.storedConfigLastModified = InvTweaksConst.CONFIG_PROPS_FILE.lastModified();
         } catch (IOException var3) {
            InvTweaks.logInGameStatic("Failed to save config file " + InvTweaksConst.CONFIG_PROPS_FILE);
         }
      }
   }

   public Map<String, String> getProperties(String prefix) {
      Map<String, String> result = new HashMap<>();

      for (Object o : this.properties.keySet()) {
         String key = (String)o;
         if (key.startsWith(prefix)) {
            result.put(key, this.properties.getProperty(key));
         }
      }

      return result;
   }

   public String getProperty(String key) {
      String value = this.properties.getProperty(key);
      return value != null ? value : "";
   }

   public int getIntProperty(String key) {
      return Integer.parseInt(this.getProperty(key));
   }

   public void setProperty(String key, String value) {
      this.properties.put(key, value);
      this.saveProperties();
      if (key.equals("enableMiddleClick")) {
         this.resolveConvenientInventoryConflicts();
      }
   }

   public InvTweaksItemTree getTree() {
      return this.tree;
   }

   public String getCurrentRulesetName() {
      return this.currentRulesetName;
   }

   public String switchConfig(int i) {
      if (!this.rulesets.isEmpty() && i < this.rulesets.size() && i != this.currentRuleset) {
         this.currentRuleset = i;
         this.currentRulesetName = this.rulesets.get(this.currentRuleset).getName();
         return this.currentRulesetName;
      } else {
         return null;
      }
   }

   public String switchConfig() {
      return this.currentRuleset == -1 ? this.switchConfig(0) : this.switchConfig((this.currentRuleset + 1) % this.rulesets.size());
   }

   public Vector<InvTweaksConfigSortingRule> getRules() {
      return this.rulesets.get(this.currentRuleset).getRules();
   }

   public Vector<String> getInvalidKeywords() {
      return this.invalidKeywords;
   }

   public int[] getLockPriorities() {
      return this.rulesets.get(this.currentRuleset).getLockPriorities();
   }

   public boolean[] getFrozenSlots() {
      return this.rulesets.get(this.currentRuleset).getFrozenSlots();
   }

   public Vector<Integer> getLockedSlots() {
      return this.rulesets.get(this.currentRuleset).getLockedSlots();
   }

   public boolean isAutoRefillEnabled(String itemID, int itemDamage) {
      if (!this.getProperty("enableAutoRefill").equals("false")) {
         List<IItemTreeItem> items = this.tree.getItems(itemID, itemDamage);
         Vector<String> autoReplaceRules = this.rulesets.get(this.currentRuleset).getAutoReplaceRules();
         boolean found = false;

         for (String keyword : autoReplaceRules) {
            if (keyword.equals("nothing")) {
               return false;
            }

            if (this.tree.matches(items, keyword)) {
               found = true;
            }
         }

         return found ? true : autoReplaceRules.isEmpty();
      } else {
         return false;
      }
   }

   public void resolveConvenientInventoryConflicts() {
      boolean convenientInventoryInstalled = false;
      boolean defaultCISortingShortcutEnabled = false;

      try {
         Class convenientInventory = Class.forName("ConvenientInventory");
         convenientInventoryInstalled = true;
         Field middleClickField = null;

         try {
            middleClickField = convenientInventory.getDeclaredField("middleClickEnabled");
         } catch (NoSuchFieldException var13) {
         }

         if (middleClickField != null) {
            boolean middleClickSorting = this.getProperty("enableMiddleClick").equals("true");
            middleClickField.setAccessible(true);
            middleClickField.setBoolean(null, !middleClickSorting);
         } else {
            Field initializedField = convenientInventory.getDeclaredField("initialized");
            initializedField.setAccessible(true);
            Boolean initialized = (Boolean)initializedField.get(null);
            if (!initialized) {
               Method initializeMethod = convenientInventory.getDeclaredMethod("initialize");
               initializeMethod.setAccessible(true);
               initializeMethod.invoke(null);
            }

            Field actionMapField = convenientInventory.getDeclaredField("actionMap");
            actionMapField.setAccessible(true);
            List<Integer>[][] actionMap = (List<Integer>[][])actionMapField.get(null);
            if (actionMap != null && actionMap[7] != null) {
               for (List<Integer> combo : actionMap[7]) {
                  if (combo != null && combo.size() == 1 && combo.get(0) == 2) {
                     defaultCISortingShortcutEnabled = true;
                     break;
                  }
               }
            }
         }
      } catch (ClassNotFoundException var14) {
      } catch (LinkageError var15) {
      } catch (Exception var16) {
         InvTweaks.logInGameErrorStatic("invtweaks.modcompat.ci.error", var16);
      }

      String shortcutsProp = this.getProperty("enableShortcuts");
      if (convenientInventoryInstalled && !shortcutsProp.equals("convenientInventoryCompatibility")) {
         this.setProperty("enableShortcuts", "convenientInventoryCompatibility");
      } else if (!convenientInventoryInstalled && shortcutsProp.equals("convenientInventoryCompatibility")) {
         this.setProperty("enableShortcuts", "true");
      }

      String middleClickProp = this.getProperty("enableMiddleClick");
      if (defaultCISortingShortcutEnabled && !middleClickProp.equals("convenientInventoryCompatibility")) {
         this.setProperty("enableMiddleClick", "convenientInventoryCompatibility");
      } else if (!defaultCISortingShortcutEnabled && middleClickProp.equals("convenientInventoryCompatibility")) {
         this.setProperty("enableMiddleClick", "true");
      }
   }

   private void reset() {
      this.rulesets = new Vector<>();
      this.currentRuleset = -1;
      this.properties = new InvTweaksConfigProperties();
      this.properties.put("enableMiddleClick", "true");
      this.properties.put("showChestButtons", "true");
      this.properties.put("enableSortingOnPickup", "false");
      this.properties.put("enableAutoRefill", "true");
      this.properties.put("autoRefillBeforeBreak", "false");
      this.properties.put("autoRefillDamageThreshhold", "5");
      this.properties.put("enableSounds", "true");
      this.properties.put("enableShortcuts", "true");
      this.properties.put("enableAutoEquipArmor", "false");
      this.properties.put("enableServerItemSwap", "true");
      this.properties.put("shortcutKeyAllItems", "LCONTROL+LSHIFT, RCONTROL+RSHIFT");
      this.properties.put("shortcutKeyEverything", "SPACE");
      this.properties.put("shortcutKeyOneItem", "LCONTROL, RCONTROL");
      this.properties.put("shortcutKeyToUpperSection", "UP");
      this.properties.put("shortcutKeyToLowerSection", "DOWN");
      this.properties.put("shortcutKeyDrop", "LALT, RALT");
      this.properties.put("version", "1.59-dev-152-cf6e263".split(" ")[0]);
      this.invalidKeywords = new Vector<>();
   }

   private void loadProperties() throws IOException {
      File configPropsFile = this.getPropertyFile();
      InvTweaksConfigProperties newProperties = new InvTweaksConfigProperties();
      if (configPropsFile != null) {
         FileInputStream fis = new FileInputStream(configPropsFile);
         newProperties.load(fis);
         fis.close();
         this.resolveConvenientInventoryConflicts();
      }

      newProperties.sortKeys();
      newProperties.remove("enableSortingSound");
      newProperties.remove("enableAutoRefillSound");
      newProperties.remove("shortcutKeyOneStack");
      newProperties.remove("keySortInventory");
      if (newProperties.get("version") != null) {
         for (Entry<Object, Object> entry : newProperties.entrySet()) {
            this.properties.put(entry.getKey(), entry.getValue());
         }

         if (this.properties.contains("enableAutoreplaceSound")) {
            this.properties.put("enableAutoRefillSound", this.properties.get("enableAutoreplaceSound"));
            this.properties.remove("enableAutoreplaceSound");
         }
      }
   }

   private File getPropertyFile() {
      File configPropsFile = InvTweaksConst.CONFIG_PROPS_FILE;
      if (!configPropsFile.exists()) {
         try {
            configPropsFile.createNewFile();
         } catch (IOException var3) {
            InvTweaks.logInGameStatic("invtweaks.propsfile.errors");
            return null;
         }
      }

      return configPropsFile;
   }

   public int getSortKeyCode() {
      return SortKeys.SORT_KEY.getKeyCode();
   }
}
