package com.hbm.hashup.invtweaks;

import cpw.mods.fml.common.Loader;
import com.hbm.hashup.invtweaks.api.IItemTree;
import com.hbm.hashup.invtweaks.api.IItemTreeItem;
import com.hbm.hashup.invtweaks.api.SortingMethod;
import com.hbm.hashup.invtweaks.api.container.ContainerSection;
import com.hbm.hashup.invtweaks.InvTweaksBridge;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Map.Entry;
import java.util.logging.Level;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Items;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.StatCollector;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.logging.log4j.Logger;
import org.lwjgl.LWJGLException;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.Display;

public class InvTweaks extends InvTweaksObfuscation {
   public static Logger log;
   private static InvTweaks instance;
   private InvTweaksConfigManager cfgManager = null;
   private SortingMethod chestAlgorithm = SortingMethod.DEFAULT;
   private long chestAlgorithmClickTimestamp = 0L;
   private boolean chestAlgorithmButtonDown = false;
   private String storedStackId = null;
   private int storedStackDamage = 32767;
   private int storedFocusedSlot = -1;
   private ItemStack[] hotbarClone = new ItemStack[9];
   private boolean hadFocus = true;
   private boolean mouseWasDown = false;
   private boolean wasInGUI = false;
   private int tickNumber = 0;
   private int lastPollingTickNumber = -3;
   private long sortingKeyPressedDate = 0L;
   private boolean sortKeyDown = false;
   private boolean sortKeyEnabled = true;
   private boolean textboxMode = false;
   private boolean itemPickupPending = false;
   private int itemPickupTimeout = 0;
   private boolean isNEILoaded;
   private PriorityQueue<TickScheduledTask> scheduledTasks = new PriorityQueue<>(16, new TickScheduledTask.TaskComparator());
   private List<String> queuedMessages = new ArrayList<>();
   private boolean wasNEIEnabled = false;
   private Class neiClientConfig;
   private Method neiHidden;

   public InvTweaks(Minecraft mc) {
      super(mc);
      instance = this;
      this.isNEILoaded = Loader.isModLoaded("NotEnoughItems");
      this.cfgManager = new InvTweaksConfigManager(mc);
      if (this.cfgManager.makeSureConfigurationIsLoaded()) {
         log.info("Mod initialized");
      } else {
         log.error("Mod failed to initialize!");
      }
   }

   public void addScheduledTask(TickScheduledTask task) {
      this.scheduledTasks.add(task);
   }

   public void addScheduledTask(long time, final Runnable task) {
      this.scheduledTasks.add(new TickScheduledTask(time) {
         @Override
         void run() {
            task.run();
         }
      });
   }

   public void onTickInGame() {
      synchronized (this) {
         if (this.onTick()) {
            this.handleAutoRefill();
            if (this.wasInGUI) {
               this.wasInGUI = false;
               this.textboxMode = false;
            }
         }
      }
   }

   public void onTickInGUI(GuiScreen guiScreen) {
      synchronized (this) {
         this.handleMiddleClick(guiScreen);
         if (this.onTick()) {
            if (this.isTimeForPolling()) {
               this.unlockKeysIfNecessary();
            }

            if (guiScreen instanceof GuiContainer) {
               this.handleGUILayout((GuiContainer)guiScreen);
            }

            if (!this.wasInGUI) {
               this.mouseWasDown = true;
               log.info(guiScreen.getClass().getName());
               if (guiScreen instanceof GuiContainer) {
                  log.info(((GuiContainer)guiScreen).inventorySlots.getClass().getName());
               }
            }

            if (guiScreen instanceof GuiContainer) {
               this.handleShortcuts((GuiContainer)guiScreen);
            }

            ItemStack currentStack = this.getFocusedStack();
            this.storedStackId = currentStack == null ? null : Item.itemRegistry.getNameForObject(currentStack.getItem());
            this.storedStackDamage = currentStack == null ? 0 : currentStack.getItemDamage();
            if (!this.wasInGUI) {
               this.wasInGUI = true;
            }
         }
      }
   }

   public final void onSortingKeyPressed() {
      synchronized (this) {
         if (this.cfgManager.makeSureConfigurationIsLoaded()) {
            GuiScreen guiScreen = this.getCurrentScreen();
            if (guiScreen == null
               || guiScreen instanceof GuiContainer
                  && (isValidChest(((GuiContainer)guiScreen).inventorySlots) || isValidInventory(((GuiContainer)guiScreen).inventorySlots))) {
               this.handleSorting(guiScreen);
            }
         }
      }
   }

   public void onItemPickup() {
      if (this.cfgManager.makeSureConfigurationIsLoaded()) {
         InvTweaksConfig config = this.cfgManager.getConfig();
         if (this.cfgManager.getConfig().getProperty("enableSortingOnPickup").equals("false")) {
            this.itemPickupPending = false;
         } else {
            try {
               InvTweaksContainerSectionManager containerMgr = new InvTweaksContainerSectionManager(this.mc, ContainerSection.INVENTORY);
               int currentSlot = -1;

               for (int i = 0; i < 9; i++) {
                  ItemStack currentHotbarStack = containerMgr.getItemStack(i + 27);
                  if (currentHotbarStack != null && currentHotbarStack.animationsToGo > 0 && this.hotbarClone[i] == null) {
                     currentSlot = i + 27;
                  }
               }

               if (currentSlot != -1) {
                  this.itemPickupPending = false;
                  List<Integer> prefferedPositions = new LinkedList<>();
                  IItemTree tree = config.getTree();
                  ItemStack stack = containerMgr.getItemStack(currentSlot);
                  List<IItemTreeItem> items = tree.getItems(Item.itemRegistry.getNameForObject(stack.getItem()), stack.getItemDamage());

                  for (InvTweaksConfigSortingRule rule : config.getRules()) {
                     if (tree.matches(items, rule.getKeyword())) {
                        for (int slot : rule.getPreferredSlots()) {
                           prefferedPositions.add(slot);
                        }
                     }
                  }

                  boolean hasToBeMoved = true;

                  for (int newSlot : prefferedPositions) {
                     if (newSlot == currentSlot) {
                        hasToBeMoved = false;
                        break;
                     }

                     if (containerMgr.getItemStack(newSlot) == null && containerMgr.move(currentSlot, newSlot)) {
                        break;
                     }
                  }

                  if (hasToBeMoved) {
                     int ix = 0;

                     while (ix < containerMgr.getSize() && (containerMgr.getItemStack(ix) != null || !containerMgr.move(currentSlot, ix))) {
                        ix++;
                     }
                  }

                  InvTweaksBridge.INSTANCE.sortComplete();
               } else if (--this.itemPickupTimeout == 0) {
                  this.itemPickupPending = false;
               }
            } catch (Exception var14) {
               this.logInGameError("Failed to move picked up stack", var14);
               this.itemPickupPending = false;
            }
         }
      }
   }

   public int compareItems(ItemStack i, ItemStack j) {
      return this.compareItems(i, j, this.getItemOrder(i), this.getItemOrder(j));
   }

   int compareItems(ItemStack i, ItemStack j, int orderI, int orderJ) {
      if (j == null) {
         return -1;
      } else if (i == null || orderI == -1) {
         return 1;
      } else if (orderI == orderJ) {
         if (i.getItem() != j.getItem()) {
            return ObjectUtils.compare(Item.itemRegistry.getNameForObject(i.getItem()), Item.itemRegistry.getNameForObject(j.getItem()));
         } else {
            boolean iHasName = i.hasDisplayName();
            boolean jHasName = j.hasDisplayName();
            if (iHasName || jHasName) {
               if (!iHasName) {
                  return -1;
               }

               if (!jHasName) {
                  return 1;
               }

               String iDisplayName = i.getDisplayName();
               String jDisplayName = j.getDisplayName();
               if (!iDisplayName.equals(jDisplayName)) {
                  return iDisplayName.compareTo(jDisplayName);
               }
            }

            Map<Integer, Integer> iEnchs = EnchantmentHelper.getEnchantments(i);
            Map<Integer, Integer> jEnchs = EnchantmentHelper.getEnchantments(j);
            if (iEnchs.size() == jEnchs.size()) {
               int iEnchMaxId = 0;
               int iEnchMaxLvl = 0;
               int jEnchMaxId = 0;
               int jEnchMaxLvl = 0;

               for (Entry<Integer, Integer> ench : iEnchs.entrySet()) {
                  if (ench.getValue() > iEnchMaxLvl) {
                     iEnchMaxId = ench.getKey();
                     iEnchMaxLvl = ench.getValue();
                  } else if (ench.getValue() == iEnchMaxLvl && ench.getKey() > iEnchMaxId) {
                     iEnchMaxId = ench.getKey();
                  }
               }

               for (Entry<Integer, Integer> enchx : jEnchs.entrySet()) {
                  if (enchx.getValue() > jEnchMaxLvl) {
                     jEnchMaxId = enchx.getKey();
                     jEnchMaxLvl = enchx.getValue();
                  } else if (enchx.getValue() == jEnchMaxLvl && enchx.getKey() > jEnchMaxId) {
                     jEnchMaxId = enchx.getKey();
                  }
               }

               if (iEnchMaxId != jEnchMaxId) {
                  return jEnchMaxId - iEnchMaxId;
               } else if (iEnchMaxLvl != jEnchMaxLvl) {
                  return jEnchMaxLvl - iEnchMaxLvl;
               } else if (i.getItemDamage() == j.getItemDamage()) {
                  return j.stackSize - i.stackSize;
               } else {
                  return i.isItemStackDamageable() ? j.getItemDamage() - i.getItemDamage() : i.getItemDamage() - j.getItemDamage();
               }
            } else {
               return jEnchs.size() - iEnchs.size();
            }
         }
      } else {
         return orderI - orderJ;
      }
   }

   public void setItemPickupPending(boolean itemPickupPending) {
      this.itemPickupPending = itemPickupPending;
      this.itemPickupTimeout = 5;
   }

   public void setSortKeyEnabled(boolean enabled) {
      this.sortKeyEnabled = enabled;
   }

   public void setTextboxMode(boolean enabled) {
      this.textboxMode = enabled;
   }

   public void logInGame(String message) {
      this.logInGame(message, false);
   }

   public void printQueuedMessages() {
      if (this.mc.ingameGUI != null && !this.queuedMessages.isEmpty()) {
         for (String s : this.queuedMessages) {
            this.addChatMessage(s);
         }

         this.queuedMessages.clear();
      }
   }

   public void logInGame(String message, boolean alreadyTranslated) {
      String formattedMsg = this.buildlogString(Level.INFO, alreadyTranslated ? message : StatCollector.translateToLocal(message));
      if (this.mc.ingameGUI == null) {
         this.queuedMessages.add(formattedMsg);
      } else {
         this.addChatMessage(formattedMsg);
      }

      log.info(formattedMsg);
   }

   public void logInGameError(String message, Exception e) {
      e.printStackTrace();
      String formattedMsg = this.buildlogString(Level.SEVERE, StatCollector.translateToLocal(message), e);
      if (this.mc.ingameGUI == null) {
         this.queuedMessages.add(formattedMsg);
      } else {
         this.addChatMessage(formattedMsg);
      }
   }

   public static void logInGameStatic(String message) {
      getInstance().logInGame(message);
   }

   public static void logInGameErrorStatic(String message, Exception e) {
      getInstance().logInGameError(message, e);
   }

   public static InvTweaks getInstance() {
      return instance;
   }

   public static Minecraft getMinecraftInstance() {
      return instance.mc;
   }

   public static InvTweaksConfigManager getConfigManager() {
      return instance.cfgManager;
   }

   public static boolean classExists(String className) {
      try {
         return Class.forName(className) != null;
      } catch (ClassNotFoundException var2) {
         return false;
      }
   }

   private boolean onTick() {
      this.printQueuedMessages();
      this.tickNumber++;
      InvTweaksConfig config = this.cfgManager.getConfig();
      if (config == null) {
         return false;
      } else {
         while (!this.scheduledTasks.isEmpty() && this.scheduledTasks.peek().getScheduledTickTime() <= this.mc.theWorld.getTotalWorldTime()) {
            this.scheduledTasks.poll().run();
         }

         if (this.itemPickupPending) {
            this.onItemPickup();
         }

         GuiScreen currentScreen = this.getCurrentScreen();
         if (currentScreen == null || isGuiInventory(currentScreen)) {
            this.cloneHotbar();
         }

         if (this.isSortingShortcutDown()) {
            if (!this.sortKeyDown) {
               this.sortKeyDown = true;
               this.onSortingKeyPressed();
            }
         } else {
            this.sortKeyDown = false;
         }

         this.handleConfigSwitch();
         return true;
      }
   }

   private void handleConfigSwitch() {
      InvTweaksConfig config = this.cfgManager.getConfig();
      GuiScreen currentScreen = this.getCurrentScreen();
      this.cfgManager.getShortcutsHandler().updatePressedKeys();
      InvTweaksShortcutMapping switchMapping = this.cfgManager.getShortcutsHandler().isShortcutDown(InvTweaksShortcutType.MOVE_TO_SPECIFIC_HOTBAR_SLOT);
      if (this.isSortingShortcutDown() && switchMapping != null) {
         String newRuleset = null;
         int pressedKey = switchMapping.getKeyCodes().get(0);
         if (pressedKey >= 2 && pressedKey <= 10) {
            newRuleset = config.switchConfig(pressedKey - 2);
         } else {
            switch (pressedKey) {
               case 71:
                  newRuleset = config.switchConfig(6);
                  break;
               case 72:
                  newRuleset = config.switchConfig(7);
                  break;
               case 73:
                  newRuleset = config.switchConfig(8);
               case 74:
               case 78:
               default:
                  break;
               case 75:
                  newRuleset = config.switchConfig(3);
                  break;
               case 76:
                  newRuleset = config.switchConfig(4);
                  break;
               case 77:
                  newRuleset = config.switchConfig(5);
                  break;
               case 79:
                  newRuleset = config.switchConfig(0);
                  break;
               case 80:
                  newRuleset = config.switchConfig(1);
                  break;
               case 81:
                  newRuleset = config.switchConfig(2);
            }
         }

         if (newRuleset != null) {
            this.logInGame(String.format(StatCollector.translateToLocal("invtweaks.loadconfig.enabled"), newRuleset), true);
            this.sortingKeyPressedDate = 2147483647L;
         }
      }

      if (this.isSortingShortcutDown()) {
         long currentTime = System.currentTimeMillis();
         if (this.sortingKeyPressedDate == 0L) {
            this.sortingKeyPressedDate = currentTime;
         } else if (currentTime - this.sortingKeyPressedDate > 1000L && this.sortingKeyPressedDate != 2147483647L) {
            String previousRuleset = config.getCurrentRulesetName();
            String newRulesetx = config.switchConfig();
            if (previousRuleset != null && newRulesetx != null && !previousRuleset.equals(newRulesetx)) {
               this.logInGame(String.format(StatCollector.translateToLocal("invtweaks.loadconfig.enabled"), newRulesetx), true);
               this.handleSorting(currentScreen);
            }

            this.sortingKeyPressedDate = currentTime;
         }
      } else {
         this.sortingKeyPressedDate = 0L;
      }
   }

   private void handleSorting(GuiScreen guiScreen) {
      ItemStack selectedItem = null;
      int focusedSlot = this.getFocusedSlot();
      ItemStack[] mainInventory = this.getMainInventory();
      if (focusedSlot < mainInventory.length && focusedSlot >= 0) {
         selectedItem = mainInventory[focusedSlot];
      }

      try {
         new InvTweaksHandlerSorting(this.mc, this.cfgManager.getConfig(), ContainerSection.INVENTORY, SortingMethod.INVENTORY, 9).sort();
      } catch (Exception var6) {
         this.logInGameError("invtweaks.sort.inventory.error", var6);
         var6.printStackTrace();
      }

      this.playClick();
      if (selectedItem != null && mainInventory[focusedSlot] == null) {
         this.storedStackId = null;
      }
   }

   private void handleAutoRefill() {
      ItemStack currentStack = this.getFocusedStack();
      String currentStackId = currentStack == null ? null : Item.itemRegistry.getNameForObject(currentStack.getItem());
      int currentStackDamage = currentStack == null ? 0 : currentStack.getItemDamage();
      int focusedSlot = this.getFocusedSlot() + 27;
      InvTweaksConfig config = this.cfgManager.getConfig();
      if (!ObjectUtils.equals(currentStackId, this.storedStackId) || currentStackDamage != this.storedStackDamage) {
         if (this.storedFocusedSlot != focusedSlot) {
            this.storedFocusedSlot = focusedSlot;
         } else if ((currentStack == null || currentStack.getItem() == Items.bowl && ObjectUtils.equals(this.storedStackId, "mushroom_stew"))
            && (this.getCurrentScreen() == null || isGuiEditSign(this.getCurrentScreen()))) {
            if (config.isAutoRefillEnabled(this.storedStackId, this.storedStackDamage)) {
               try {
                  this.cfgManager.getAutoRefillHandler().autoRefillSlot(focusedSlot, this.storedStackId, this.storedStackDamage);
               } catch (Exception var10) {
                  this.logInGameError("invtweaks.sort.autorefill.error", var10);
               }
            }
         } else {
            int itemMaxDamage = currentStack.getMaxDamage();
            int autoRefillThreshhold = config.getIntProperty("autoRefillDamageThreshhold");
            if (this.canToolBeReplaced(currentStackDamage, itemMaxDamage, autoRefillThreshhold)
               && config.getProperty("autoRefillBeforeBreak").equals("true")
               && config.isAutoRefillEnabled(this.storedStackId, this.storedStackDamage)) {
               try {
                  this.cfgManager.getAutoRefillHandler().autoRefillSlot(focusedSlot, this.storedStackId, this.storedStackDamage);
               } catch (Exception var9) {
                  this.logInGameError("invtweaks.sort.autorefill.error", var9);
               }
            }
         }
      }

      this.storedStackId = currentStackId;
      this.storedStackDamage = currentStackDamage;
   }

   private boolean canToolBeReplaced(int currentStackDamage, int itemMaxDamage, int autoRefillThreshhold) {
      return itemMaxDamage != 0 && itemMaxDamage - currentStackDamage < autoRefillThreshhold && itemMaxDamage - this.storedStackDamage >= autoRefillThreshhold;
   }

   private void handleMiddleClick(GuiScreen guiScreen) {
      // forceMiddleDownForTest 只由自检脚本打开，正常游玩恒为 false
      if (Mouse.isButtonDown(2) || InvTweaksBridge.forceMiddleDownForTest) {
         // 本项目章程：中键「复制物品」优先于「整理」。让位的情形见 InvTweaksBridge#shouldYieldMiddleClick；
         // 让位期间把 chestAlgorithmButtonDown 置真，避免按住中键时每 tick 重复判定。
         if (!InvTweaksOptions.middleClickSort || InvTweaksBridge.shouldYieldMiddleClick(guiScreen)) {
            this.chestAlgorithmButtonDown = true;
            return;
         }

         if (!this.cfgManager.makeSureConfigurationIsLoaded()) {
            return;
         }

         InvTweaksConfig config = this.cfgManager.getConfig();
         if (config.getProperty("enableMiddleClick").equals("true") && guiScreen instanceof GuiContainer) {
            GuiContainer guiContainer = (GuiContainer)guiScreen;
            Container container = guiContainer.inventorySlots;
            if (!this.chestAlgorithmButtonDown) {
               this.chestAlgorithmButtonDown = true;
               InvTweaksBridge.middleClickSortCount++;
               InvTweaksContainerManager containerMgr = new InvTweaksContainerManager(this.mc);
               Slot slotAtMousePosition = InvTweaksObfuscation.getSlotAtMousePosition((GuiContainer)this.getCurrentScreen());
               ContainerSection target = null;
               if (slotAtMousePosition != null) {
                  target = containerMgr.getSlotSection(getSlotNumber(slotAtMousePosition));
               }

               if (isValidChest(container)) {
                  if (ContainerSection.CHEST.equals(target)) {
                     this.playClick();
                     long timestamp = System.currentTimeMillis();
                     if (timestamp - this.chestAlgorithmClickTimestamp > 2000L) {
                        this.chestAlgorithm = SortingMethod.DEFAULT;
                     }

                     try {
                        new InvTweaksHandlerSorting(
                              this.mc, this.cfgManager.getConfig(), ContainerSection.CHEST, this.chestAlgorithm, this.getContainerRowSize(guiContainer)
                           )
                           .sort();
                     } catch (Exception var13) {
                        this.logInGameError("invtweaks.sort.chest.error", var13);
                        var13.printStackTrace();
                     }

                     this.chestAlgorithm = SortingMethod.values()[(this.chestAlgorithm.ordinal() + 1) % 3];
                     this.chestAlgorithmClickTimestamp = timestamp;
                  } else if (ContainerSection.CRAFTING_IN.equals(target) || ContainerSection.CRAFTING_IN_PERSISTENT.equals(target)) {
                     try {
                        new InvTweaksHandlerSorting(
                              this.mc, this.cfgManager.getConfig(), target, SortingMethod.EVEN_STACKS, containerMgr.getSize(target) == 9 ? 3 : 2
                           )
                           .sort();
                     } catch (Exception var12) {
                        this.logInGameError("invtweaks.sort.crafting.error", var12);
                        var12.printStackTrace();
                     }
                  } else if (ContainerSection.INVENTORY_HOTBAR.equals(target) || ContainerSection.INVENTORY_NOT_HOTBAR.equals(target)) {
                     this.handleSorting(guiScreen);
                  }
               } else if (isValidInventory(container)) {
                  if (!ContainerSection.CRAFTING_IN.equals(target) && !ContainerSection.CRAFTING_IN_PERSISTENT.equals(target)) {
                     this.handleSorting(guiScreen);
                  } else {
                     try {
                        new InvTweaksHandlerSorting(
                              this.mc, this.cfgManager.getConfig(), target, SortingMethod.EVEN_STACKS, containerMgr.getSize(target) == 9 ? 3 : 2
                           )
                           .sort();
                     } catch (Exception var11) {
                        this.logInGameError("invtweaks.sort.crafting.error", var11);
                        var11.printStackTrace();
                     }
                  }
               }
            }
         }
      } else {
         this.chestAlgorithmButtonDown = false;
      }
   }

   private void handleGUILayout(GuiContainer guiContainer) {
      InvTweaksConfig config = this.cfgManager.getConfig();
      Container container = guiContainer.inventorySlots;
      boolean isValidChest = isValidChest(container);
      if (showButtons(container) && !isGuiEnchantmentTable(guiContainer)) {
         int w = 10;
         int h = 10;
         boolean isNEIEnabled = this.isNotEnoughItemsEnabled();
         boolean relayout = this.wasNEIEnabled != isNEIEnabled;
         this.wasNEIEnabled = isNEIEnabled;
         boolean customButtonsAdded = false;
         List<GuiButton> controlList = GuiAccess.buttonList(guiContainer);
         List<GuiButton> toRemove = new ArrayList<>();

         for (GuiButton o : controlList) {
            if (isGuiButton(o)) {
               GuiButton button = (GuiButton)o;
               if (button.id >= 54696386 && button.id < 54696390) {
                  if (!relayout) {
                     customButtonsAdded = true;
                     break;
                  }

                  toRemove.add(button);
               }
            }
         }

         controlList.removeAll(toRemove);
         GuiAccess.setButtonList(guiContainer, controlList);
         if (!customButtonsAdded) {
            boolean customTextureAvailable = this.hasTexture(new ResourceLocation(InvTweaksConst.RESOURCE_DOMAIN, "textures/gui/button10px.png"));
            if (!isValidChest) {
               controlList.add(
                  new InvTweaksGuiSettingsButton(
                     this.cfgManager,
                     54696386,
                     GuiAccess.guiLeft(guiContainer) + GuiAccess.xSize(guiContainer) - 15,
                     GuiAccess.guiTop(guiContainer) + 5,
                     w,
                     h,
                     "...",
                     StatCollector.translateToLocal("invtweaks.button.settings.tooltip"),
                     customTextureAvailable
                  )
               );
            } else {
               this.chestAlgorithmClickTimestamp = 0L;
               int id = 54696386;
               int x = GuiAccess.guiLeft(guiContainer) + GuiAccess.xSize(guiContainer) - 16;
               int y = GuiAccess.guiTop(guiContainer) + 5;
               boolean isChestWayTooBig = isLargeChest(guiContainer.inventorySlots);
               if (isChestWayTooBig && isNEIEnabled) {
                  x = GuiAccess.guiLeft(guiContainer) + GuiAccess.xSize(guiContainer) - 35;
                  y += 50;
               }

               controlList.add(
                  new InvTweaksGuiSettingsButton(
                     this.cfgManager,
                     id++,
                     isChestWayTooBig ? x + 22 : x - 1,
                     isChestWayTooBig ? y - 3 : y,
                     w,
                     h,
                     "...",
                     StatCollector.translateToLocal("invtweaks.button.settings.tooltip"),
                     customTextureAvailable
                  )
               );
               if (!config.getProperty("showChestButtons").equals("false")) {
                  int rowSize = this.getContainerRowSize(guiContainer);
                  GuiButton button = new InvTweaksGuiSortingButton(
                     this.cfgManager,
                     id++,
                     isChestWayTooBig ? x + 22 : x - 13,
                     isChestWayTooBig ? y + 12 : y,
                     w,
                     h,
                     "h",
                     StatCollector.translateToLocal("invtweaks.button.chest3.tooltip"),
                     SortingMethod.HORIZONTAL,
                     rowSize,
                     customTextureAvailable
                  );
                  controlList.add(button);
                  button = new InvTweaksGuiSortingButton(
                     this.cfgManager,
                     id++,
                     isChestWayTooBig ? x + 22 : x - 25,
                     isChestWayTooBig ? y + 25 : y,
                     w,
                     h,
                     "v",
                     StatCollector.translateToLocal("invtweaks.button.chest2.tooltip"),
                     SortingMethod.VERTICAL,
                     rowSize,
                     customTextureAvailable
                  );
                  controlList.add(button);
                  button = new InvTweaksGuiSortingButton(
                     this.cfgManager,
                     id++,
                     isChestWayTooBig ? x + 22 : x - 37,
                     isChestWayTooBig ? y + 38 : y,
                     w,
                     h,
                     "s",
                     StatCollector.translateToLocal("invtweaks.button.chest1.tooltip"),
                     SortingMethod.DEFAULT,
                     rowSize,
                     customTextureAvailable
                  );
                  controlList.add(button);
               }
            }
         }
      } else if (isGuiInventoryCreative(guiContainer)) {
         List<GuiButton> controlList = GuiAccess.buttonList(guiContainer);
         GuiButton buttonToRemove = null;

         for (GuiButton ox : controlList) {
            if (isGuiButton(ox) && ((GuiButton)ox).id == 54696386) {
               buttonToRemove = (GuiButton)ox;
               break;
            }
         }

         if (buttonToRemove != null) {
            controlList.remove(buttonToRemove);
         }
      }
   }

   private boolean isNotEnoughItemsEnabled() {
      if (this.isNEILoaded) {
         if (this.neiHidden == null) {
            try {
               this.neiClientConfig = Class.forName("codechicken.nei.NEIClientConfig");
               this.neiHidden = this.neiClientConfig.getMethod("isHidden");
            } catch (ClassNotFoundException var4) {
               return false;
            } catch (NoSuchMethodException var5) {
               return false;
            }
         }

         try {
            return !(Boolean)this.neiHidden.invoke(null);
         } catch (IllegalAccessException var2) {
            return false;
         } catch (InvocationTargetException var3) {
            return false;
         }
      } else {
         return false;
      }
   }

   private void handleShortcuts(GuiContainer guiScreen) {
      if (isValidChest(guiScreen.inventorySlots) || isValidInventory(guiScreen.inventorySlots)) {
         if (!Mouse.isButtonDown(0) && !Mouse.isButtonDown(1)) {
            this.mouseWasDown = false;
         } else if (!this.mouseWasDown) {
            this.mouseWasDown = true;
            if (this.cfgManager.getConfig().getProperty("enableShortcuts").equals("true")) {
               this.cfgManager.getShortcutsHandler().handleShortcut();
            }
         }
      }
   }

   private int getItemOrder(ItemStack itemStack) {
      List<IItemTreeItem> items = this.cfgManager
         .getConfig()
         .getTree()
         .getItems(Item.itemRegistry.getNameForObject(itemStack.getItem()), itemStack.getItemDamage());
      return items != null && items.size() > 0 ? items.get(0).getOrder() : Integer.MAX_VALUE;
   }

   private int getContainerRowSize(GuiContainer guiContainer) {
      return getSpecialChestRowSize(guiContainer.inventorySlots);
   }

   private boolean isSortingShortcutDown() {
      if (this.sortKeyEnabled && !this.textboxMode) {
         int keyCode = this.cfgManager.getConfig().getSortKeyCode();
         return keyCode > 0 ? Keyboard.isKeyDown(keyCode) : Mouse.isButtonDown(100 + keyCode);
      } else {
         return false;
      }
   }

   private boolean isTimeForPolling() {
      if (this.tickNumber - this.lastPollingTickNumber >= 3) {
         this.lastPollingTickNumber = this.tickNumber;
      }

      return this.tickNumber - this.lastPollingTickNumber == 0;
   }

   private void unlockKeysIfNecessary() {
      boolean hasFocus = Display.isActive();
      if (!this.hadFocus && hasFocus) {
         Keyboard.destroy();
         boolean firstTry = true;

         while (!Keyboard.isCreated()) {
            try {
               Keyboard.create();
            } catch (LWJGLException var4) {
               if (firstTry) {
                  this.logInGameError("invtweaks.keyboardfix.error", var4);
                  firstTry = false;
               }
            }
         }

         if (!firstTry) {
            this.logInGame("invtweaks.keyboardfix.recover");
         }
      }

      this.hadFocus = hasFocus;
   }

   private void cloneHotbar() {
      ItemStack[] mainInventory = this.getMainInventory();

      for (int i = 0; i < 9; i++) {
         if (mainInventory[i] != null) {
            this.hotbarClone[i] = mainInventory[i].copy();
         } else {
            this.hotbarClone[i] = null;
         }
      }
   }

   private void playClick() {
      if (!this.cfgManager.getConfig().getProperty("enableSounds").equals("false")) {
         this.mc.getSoundHandler().playSound(PositionedSoundRecord.func_147674_a(new ResourceLocation("gui.button.press"), 1.0F));
      }
   }

   private String buildlogString(Level level, String message, Exception e) {
      if (e != null) {
         StackTraceElement exceptionLine = e.getStackTrace()[0];
         return exceptionLine != null && exceptionLine.getFileName() != null
            ? this.buildlogString(level, message)
               + ": "
               + e.getMessage()
               + " (l"
               + exceptionLine.getLineNumber()
               + " in "
               + exceptionLine.getFileName().replace("InvTweaks", "")
               + ")"
            : this.buildlogString(level, message) + ": " + e.getMessage();
      } else {
         return this.buildlogString(level, message);
      }
   }

   private String buildlogString(Level level, String message) {
      return "InvTweaks: " + (level.equals(Level.SEVERE) ? "[ERROR] " : "") + message;
   }
}
