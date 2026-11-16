package com.hbm.blocks;

import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public interface IPersistentInfoProvider {
   void addInformation(ItemStack var1, NBTTagCompound var2, EntityPlayer var3, List var4, boolean var5);
}
