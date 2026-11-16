package com.hbm.handler;

import com.hbm.config.GeneralConfig;
import com.hbm.extprop.HbmPlayerProps;
import com.hbm.inventory.gui.GUIScreenCalculator;
import com.hbm.items.IKeybindReceiver;
import com.hbm.items.weapon.sedna.ItemGunBaseNT;
import com.hbm.main.MainRegistry;
import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toserver.KeybindPacket;
import cpw.mods.fml.client.registry.ClientRegistry;
import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.InputEvent.KeyInputEvent;
import cpw.mods.fml.common.gameevent.InputEvent.MouseInputEvent;
import cpw.mods.fml.common.gameevent.TickEvent.ClientTickEvent;
import cpw.mods.fml.common.gameevent.TickEvent.Phase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

public class HbmKeybinds {
   public static final String category = "hbm.key";
   public static KeyBinding calculatorKey = new KeyBinding("hbm.key.calculator", 49, "hbm.key");
   public static KeyBinding jetpackKey = new KeyBinding("hbm.key.toggleBack", 46, "hbm.key");
   public static KeyBinding magnetKey = new KeyBinding("hbm.key.toggleMagnet", 44, "hbm.key");
   public static KeyBinding hudKey = new KeyBinding("hbm.key.toggleHUD", 47, "hbm.key");
   public static KeyBinding dashKey = new KeyBinding("hbm.key.dash", 42, "hbm.key");
   public static KeyBinding trainKey = new KeyBinding("hbm.key.trainInv", 19, "hbm.key");
   public static KeyBinding qmaw = new KeyBinding("hbm.key.qmaw", 59, "hbm.key");
   public static KeyBinding abilityCycle = new KeyBinding("hbm.key.ability", -99, "hbm.key");
   public static KeyBinding abilityAlt = new KeyBinding("hbm.key.abilityAlt", 56, "hbm.key");
   public static KeyBinding copyToolAlt = new KeyBinding("hbm.key.copyToolAlt", 56, "hbm.key");
   public static KeyBinding copyToolCtrl = new KeyBinding("hbm.key.copyToolCtrl", 29, "hbm.key");
   public static KeyBinding reloadKey = new KeyBinding("hbm.key.reload", 19, "hbm.key");
   public static KeyBinding gunPrimaryKey = new KeyBinding("hbm.key.gunPrimary", -100, "hbm.key");
   public static KeyBinding gunSecondaryKey = new KeyBinding("hbm.key.gunSecondary", -99, "hbm.key");
   public static KeyBinding gunTertiaryKey = new KeyBinding("hbm.key.gunTertitary", -98, "hbm.key");
   public static KeyBinding craneUpKey = new KeyBinding("hbm.key.craneMoveUp", 200, "hbm.key");
   public static KeyBinding craneDownKey = new KeyBinding("hbm.key.craneMoveDown", 208, "hbm.key");
   public static KeyBinding craneLeftKey = new KeyBinding("hbm.key.craneMoveLeft", 203, "hbm.key");
   public static KeyBinding craneRightKey = new KeyBinding("hbm.key.craneMoveRight", 205, "hbm.key");
   public static KeyBinding craneLoadKey = new KeyBinding("hbm.key.craneLoad", 28, "hbm.key");

   public static void register() {
      ClientRegistry.registerKeyBinding(calculatorKey);
      ClientRegistry.registerKeyBinding(jetpackKey);
      ClientRegistry.registerKeyBinding(magnetKey);
      ClientRegistry.registerKeyBinding(hudKey);
      ClientRegistry.registerKeyBinding(dashKey);
      ClientRegistry.registerKeyBinding(trainKey);
      ClientRegistry.registerKeyBinding(qmaw);
      ClientRegistry.registerKeyBinding(reloadKey);
      ClientRegistry.registerKeyBinding(gunPrimaryKey);
      ClientRegistry.registerKeyBinding(gunSecondaryKey);
      ClientRegistry.registerKeyBinding(gunTertiaryKey);
      ClientRegistry.registerKeyBinding(craneUpKey);
      ClientRegistry.registerKeyBinding(craneDownKey);
      ClientRegistry.registerKeyBinding(craneLeftKey);
      ClientRegistry.registerKeyBinding(craneRightKey);
      ClientRegistry.registerKeyBinding(craneLoadKey);
      ClientRegistry.registerKeyBinding(abilityCycle);
      ClientRegistry.registerKeyBinding(abilityAlt);
      ClientRegistry.registerKeyBinding(copyToolAlt);
      ClientRegistry.registerKeyBinding(copyToolCtrl);
   }

   @SideOnly(Side.CLIENT)
   @SubscribeEvent(
      priority = EventPriority.LOW
   )
   public void mouseEvent(MouseInputEvent event) {
      handleOverlap(Mouse.getEventButtonState(), Mouse.getEventButton() - 100);
      handleProps(Mouse.getEventButtonState(), Mouse.getEventButton() - 100);
   }

   @SideOnly(Side.CLIENT)
   @SubscribeEvent(
      priority = EventPriority.LOW
   )
   public void keyEvent(KeyInputEvent event) {
      handleOverlap(Keyboard.getEventKeyState(), Keyboard.getEventKey());
      handleProps(Keyboard.getEventKeyState(), Keyboard.getEventKey());
      if (calculatorKey.getIsKeyPressed()) {
         MainRegistry.proxy.me().closeScreen();
         FMLCommonHandler.instance().showGuiScreen(new GUIScreenCalculator());
      }
   }

   @SideOnly(Side.CLIENT)
   @SubscribeEvent
   public void postClientTick(ClientTickEvent event) {
      if (event.phase == Phase.END) {
         EntityPlayer player = MainRegistry.proxy.me();
         if (player != null) {
            if (player.worldObj != null) {
               HbmPlayerProps props = HbmPlayerProps.getData(player);
               if (Minecraft.getMinecraft().gameSettings.keyBindUseItem.getKeyCode() == abilityCycle.getKeyCode()) {
                  boolean last = props.getKeyPressed(HbmKeybinds.EnumKeybind.ABILITY_CYCLE);
                  boolean current = abilityCycle.pressed;
                  if (last != current) {
                     PacketDispatcher.wrapper.sendToServer(new KeybindPacket(HbmKeybinds.EnumKeybind.ABILITY_CYCLE, current));
                     props.setKeyPressed(HbmKeybinds.EnumKeybind.ABILITY_CYCLE, current);
                     onPressedClient(player, HbmKeybinds.EnumKeybind.ABILITY_CYCLE, current);
                  }
               }
            }
         }
      }
   }

   public static void handleOverlap(boolean state, int keyCode) {
      Minecraft mc = Minecraft.getMinecraft();
      if (GeneralConfig.enableKeybindOverlap && (mc.currentScreen == null || mc.currentScreen.allowUserInput)) {
         for (Object o : KeyBinding.keybindArray) {
            KeyBinding key = (KeyBinding)o;
            if (keyCode != 0 && key.getKeyCode() == keyCode && KeyBinding.hash.lookup(key.getKeyCode()) != key) {
               key.pressed = state;
               if (state && key.pressTime == 0) {
                  key.pressTime = 1;
               }
            }
         }

         boolean gunKey = keyCode == gunPrimaryKey.getKeyCode()
            || keyCode == gunSecondaryKey.getKeyCode()
            || keyCode == gunTertiaryKey.getKeyCode()
            || keyCode == reloadKey.getKeyCode();
         EntityPlayer player = mc.thePlayer;
         if (player.getHeldItem() != null && player.getHeldItem().getItem() instanceof ItemGunBaseNT) {
            if (gunKey && keyCode == mc.gameSettings.keyBindAttack.getKeyCode()) {
               mc.gameSettings.keyBindAttack.pressed = false;
               mc.gameSettings.keyBindAttack.pressTime = 0;
            }

            if (gunKey && keyCode == mc.gameSettings.keyBindPickBlock.getKeyCode()) {
               mc.gameSettings.keyBindPickBlock.pressed = false;
               mc.gameSettings.keyBindPickBlock.pressTime = 0;
            }
         }
      }
   }

   public static void handleProps(boolean state, int keyCode) {
      EntityPlayer player = MainRegistry.proxy.me();
      HbmPlayerProps props = HbmPlayerProps.getData(player);

      for (HbmKeybinds.EnumKeybind key : HbmKeybinds.EnumKeybind.values()) {
         boolean last = props.getKeyPressed(key);
         boolean current = MainRegistry.proxy.getIsKeyPressed(key);
         if (last != current
            && (key != HbmKeybinds.EnumKeybind.ABILITY_CYCLE || Minecraft.getMinecraft().gameSettings.keyBindUseItem.getKeyCode() != abilityCycle.getKeyCode())
            )
          {
            props.setKeyPressed(key, current);
            PacketDispatcher.wrapper.sendToServer(new KeybindPacket(key, current));
            onPressedClient(player, key, current);
         }
      }
   }

   public static void onPressedClient(EntityPlayer player, HbmKeybinds.EnumKeybind key, boolean state) {
      ItemStack held = player.getHeldItem();
      if (held != null && held.getItem() instanceof IKeybindReceiver) {
         IKeybindReceiver rec = (IKeybindReceiver)held.getItem();
         if (rec.canHandleKeybind(player, held, key)) {
            rec.handleKeybindClient(player, held, key, state);
         }
      }
   }

   public static enum EnumKeybind {
      JETPACK,
      TOGGLE_JETPACK,
      TOGGLE_MAGNET,
      TOGGLE_HEAD,
      DASH,
      TRAIN,
      CRANE_UP,
      CRANE_DOWN,
      CRANE_LEFT,
      CRANE_RIGHT,
      CRANE_LOAD,
      ABILITY_CYCLE,
      ABILITY_ALT,
      TOOL_ALT,
      TOOL_CTRL,
      GUN_PRIMARY,
      GUN_SECONDARY,
      GUN_TERTIARY,
      RELOAD;
   }
}
