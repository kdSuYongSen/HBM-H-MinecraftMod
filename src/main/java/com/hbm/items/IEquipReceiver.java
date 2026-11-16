package com.hbm.items;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public interface IEquipReceiver {
   void onEquip(EntityPlayer var1, ItemStack var2);
}
