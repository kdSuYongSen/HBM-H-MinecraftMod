package com.hbm.hashup.invtweaks;

import cpw.mods.fml.client.FMLClientHandler;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.hbm.hashup.invtweaks.api.container.ContainerSection;
import com.hbm.hashup.invtweaks.containers.ContainerSupport;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiEnchantment;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.gui.inventory.GuiEditSign;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.ContainerPlayer;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ResourceLocation;
import org.apache.logging.log4j.Logger;
import org.lwjgl.input.Mouse;

public class InvTweaksObfuscation {
   private static final Logger log = InvTweaks.log;
   public Minecraft mc;
   private static Map<String, Field> fieldsMap = new HashMap<>();

   public InvTweaksObfuscation(Minecraft mc) {
      super();
      this.mc = mc;
   }

   public void addChatMessage(String message) {
      if (this.mc.ingameGUI != null) {
         this.mc.ingameGUI.getChatGUI().printChatMessage(new ChatComponentText(message));
      }
   }

   public static String getNamespacedID(String id) {
      if (id == null) {
         return null;
      } else {
         return id.indexOf(58) == -1 ? "minecraft:" + id : id;
      }
   }

   public EntityPlayer getThePlayer() {
      return this.mc.thePlayer;
   }

   public PlayerControllerMP getPlayerController() {
      return this.mc.playerController;
   }

   public GuiScreen getCurrentScreen() {
      return this.mc.currentScreen;
   }

   public FontRenderer getFontRenderer() {
      return this.mc.fontRenderer;
   }

   public void displayGuiScreen(GuiScreen parentScreen) {
      this.mc.displayGuiScreen(parentScreen);
   }

   public static int getDisplayWidth() {
      return FMLClientHandler.instance().getClient().displayWidth;
   }

   public static int getDisplayHeight() {
      return FMLClientHandler.instance().getClient().displayHeight;
   }

   public GameSettings getGameSettings() {
      return this.mc.gameSettings;
   }

   public int getKeyBindingForwardKeyCode() {
      return this.getGameSettings().keyBindForward.getKeyCode();
   }

   public int getKeyBindingBackKeyCode() {
      return this.getGameSettings().keyBindBack.getKeyCode();
   }

   public InventoryPlayer getInventoryPlayer() {
      return this.getThePlayer().inventory;
   }

   public ItemStack getCurrentEquippedItem() {
      return this.getThePlayer().getCurrentEquippedItem();
   }

   public ContainerPlayer getPlayerContainer() {
      return (ContainerPlayer)this.getThePlayer().inventoryContainer;
   }

   public ItemStack[] getMainInventory() {
      return this.getInventoryPlayer().mainInventory;
   }

   public void setMainInventory(ItemStack[] value) {
      this.getInventoryPlayer().mainInventory = value;
   }

   public void setHasInventoryChanged(boolean value) {
      this.getInventoryPlayer().inventoryChanged = value;
   }

   public void setHeldStack(ItemStack stack) {
      this.getInventoryPlayer().setItemStack(stack);
   }

   public boolean hasInventoryChanged() {
      return this.getInventoryPlayer().inventoryChanged;
   }

   public ItemStack getHeldStack() {
      return this.getInventoryPlayer().getItemStack();
   }

   public ItemStack getFocusedStack() {
      return this.getInventoryPlayer().getCurrentItem();
   }

   public int getFocusedSlot() {
      return this.getInventoryPlayer().currentItem;
   }

   public static boolean areItemStacksEqual(ItemStack itemStack1, ItemStack itemStack2) {
      return itemStack1.isItemEqual(itemStack2) && itemStack1.stackSize == itemStack2.stackSize;
   }

   public boolean areSameItemType(ItemStack itemStack1, ItemStack itemStack2) {
      return itemStack1.isItemEqual(itemStack2) || itemStack1.isItemStackDamageable() && itemStack1.getItem() == itemStack2.getItem();
   }

   public boolean areItemsStackable(ItemStack itemStack1, ItemStack itemStack2) {
      return itemStack1 != null
         && itemStack2 != null
         && itemStack1.isItemEqual(itemStack2)
         && itemStack1.isStackable()
         && (!itemStack1.getItem().getHasSubtypes() || itemStack1.getItemDamage() == itemStack2.getItemDamage())
         && ItemStack.areItemStackTagsEqual(itemStack1, itemStack2);
   }

   public static ItemStack getSlotStack(Container container, int i) {
      Slot slot = (Slot) container.inventorySlots.get(i);
      return slot == null ? null : slot.getStack();
   }

   public static int getSlotNumber(Slot slot) {
      return slot.slotNumber;
   }

   @SideOnly(Side.CLIENT)
   public static Slot getSlotAtMousePosition(GuiContainer guiContainer) {
      if (guiContainer != null) {
         Container container = guiContainer.inventorySlots;
         int x = getMouseX(guiContainer);
         int y = getMouseY(guiContainer);

         for (int k = 0; k < container.inventorySlots.size(); k++) {
            Slot slot = (Slot)container.inventorySlots.get(k);
            if (getIsMouseOverSlot(guiContainer, slot, x, y)) {
               return slot;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   @SideOnly(Side.CLIENT)
   public static boolean getIsMouseOverSlot(GuiContainer guiContainer, Slot slot) {
      return getIsMouseOverSlot(guiContainer, slot, getMouseX(guiContainer), getMouseY(guiContainer));
   }

   @SideOnly(Side.CLIENT)
   private static boolean getIsMouseOverSlot(GuiContainer guiContainer, Slot slot, int x, int y) {
      if (guiContainer == null) {
         return false;
      } else {
         x -= GuiAccess.guiLeft(guiContainer);
         y -= GuiAccess.guiTop(guiContainer);
         return x >= slot.xDisplayPosition - 1 && x < slot.xDisplayPosition + 16 + 1 && y >= slot.yDisplayPosition - 1 && y < slot.yDisplayPosition + 16 + 1;
      }
   }

   @SideOnly(Side.CLIENT)
   /**
    * 测试专用：直接把鼠标位置钉在 GUI 坐标上（{x, y}，GUI 缩放后坐标系）。
    *
    * <p>无人值守跑自动化时窗口没有焦点，程序移动光标不生效，命中测试就永远是同一个槽。
    * 自检脚本用这个注入点给出确定位置，走的仍是真实的 {@link #getSlotAtMousePosition} 与
    * 中键判定路径；正常游玩恒为 null。
    */
   public static int[] mouseOverrideForTest = null;

   private static int getMouseX(GuiContainer guiContainer) {
      // 用当前光标位置而不是「最近一次鼠标事件」的坐标：中键判定发生在一帧里，
      // getEventX/Y 只在有输入事件时更新，光标被程序移动（或本帧无事件）时会读到上一帧的旧位置。
      if (mouseOverrideForTest != null) return mouseOverrideForTest[0];
      return Mouse.getX() * guiContainer.width / getDisplayWidth();
   }

   @SideOnly(Side.CLIENT)
   private static int getMouseY(GuiContainer guiContainer) {
      if (mouseOverrideForTest != null) return mouseOverrideForTest[1];
      return guiContainer.height - Mouse.getY() * guiContainer.height / getDisplayHeight() - 1;
   }

   public static int getSpecialChestRowSize(Container container) {
      return ContainerSupport.getRowSize(container);
   }

   public boolean hasTexture(ResourceLocation texture) {
      try {
         this.mc.getResourceManager().getResource(texture);
         return true;
      } catch (Exception var3) {
         return false;
      }
   }

   public static String getCurrentLanguage() {
      return Minecraft.getMinecraft().getLanguageManager().getCurrentLanguage().getLanguageCode();
   }

   public static boolean isValidChest(Container container) {
      return ContainerSupport.isValidChest(container);
   }

   public static boolean isLargeChest(Container container) {
      return ContainerSupport.isLargeChest(container);
   }

   public static boolean isValidInventory(Container container) {
      return ContainerSupport.isValidInventory(container);
   }

   public static boolean showButtons(Container container) {
      return ContainerSupport.showButtons(container);
   }

   public static Map<ContainerSection, List<Slot>> getContainerSlotMap(Container container) {
      return ContainerSupport.getSlotMap(container);
   }

   public static boolean isGuiContainer(Object o) {
      return o != null && o instanceof GuiContainer;
   }

   public static boolean isGuiInventoryCreative(Object o) {
      return o != null && o.getClass().equals(GuiContainerCreative.class);
   }

   public static boolean isGuiEnchantmentTable(Object o) {
      return o != null && o.getClass().equals(GuiEnchantment.class);
   }

   public static boolean isGuiInventory(Object o) {
      return o != null && o.getClass().equals(GuiInventory.class);
   }

   public static boolean isGuiButton(Object o) {
      return o != null && o instanceof GuiButton;
   }

   public static boolean isGuiEditSign(Object o) {
      return o != null && o.getClass().equals(GuiEditSign.class);
   }

   public static boolean isItemArmor(Object o) {
      return o != null && o instanceof ItemArmor;
   }

   public static boolean isBasicSlot(Object o) {
      return o != null && o.getClass().equals(Slot.class);
   }
}
