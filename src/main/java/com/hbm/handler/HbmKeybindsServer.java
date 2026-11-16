package com.hbm.handler;

import com.hbm.extprop.HbmPlayerProps;
import com.hbm.items.IKeybindReceiver;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public class HbmKeybindsServer {
   public static void onPressedServer(EntityPlayer player, HbmKeybinds.EnumKeybind key, boolean state) {
      HbmPlayerProps props = HbmPlayerProps.getData(player);
      props.setKeyPressed(key, state);
      ItemStack held = player.getHeldItem();
      if (held != null && held.getItem() instanceof IKeybindReceiver) {
         IKeybindReceiver rec = (IKeybindReceiver)held.getItem();
         if (rec.canHandleKeybind(player, held, key)) {
            rec.handleKeybind(player, held, key, state);
         }
      }
   }
}
