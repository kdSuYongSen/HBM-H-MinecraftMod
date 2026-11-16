package com.hbm.inventory.container;

import cpw.mods.fml.relauncher.Side;
import net.minecraft.nbt.NBTTagCompound;

public interface ICustomPayloadReceiver {
   void acceptData(Side var1, int var2, NBTTagCompound var3);
}
