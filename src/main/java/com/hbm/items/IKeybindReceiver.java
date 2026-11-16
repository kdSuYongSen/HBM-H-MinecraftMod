package com.hbm.items;

import com.hbm.handler.HbmKeybinds;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public interface IKeybindReceiver {
   boolean canHandleKeybind(EntityPlayer var1, ItemStack var2, HbmKeybinds.EnumKeybind var3);

   void handleKeybind(EntityPlayer var1, ItemStack var2, HbmKeybinds.EnumKeybind var3, boolean var4);

   default void handleKeybindClient(EntityPlayer player, ItemStack stack, HbmKeybinds.EnumKeybind keybind, boolean state) {
   }
}
