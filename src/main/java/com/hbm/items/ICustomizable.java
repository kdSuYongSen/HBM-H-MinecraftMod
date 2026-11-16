package com.hbm.items;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public interface ICustomizable {
   void customize(EntityPlayer var1, ItemStack var2, String... var3);
}
