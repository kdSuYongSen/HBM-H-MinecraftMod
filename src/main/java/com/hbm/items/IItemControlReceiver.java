package com.hbm.items;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public interface IItemControlReceiver {
   void receiveControl(EntityPlayer var1, ItemStack var2, NBTTagCompound var3);
}
