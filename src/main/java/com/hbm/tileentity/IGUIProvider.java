package com.hbm.tileentity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.world.World;

public interface IGUIProvider {
   Container provideContainer(int var1, EntityPlayer var2, World var3, int var4, int var5, int var6);

   Object provideGUI(int var1, EntityPlayer var2, World var3, int var4, int var5, int var6);
}
