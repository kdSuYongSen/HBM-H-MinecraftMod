package com.hbm.interfaces;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

public interface IControlReceiver {
   boolean hasPermission(EntityPlayer var1);

   void receiveControl(EntityPlayer var1, NBTTagCompound var2);
}
