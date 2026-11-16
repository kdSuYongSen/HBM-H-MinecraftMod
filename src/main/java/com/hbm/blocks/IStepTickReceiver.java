package com.hbm.blocks;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

public interface IStepTickReceiver {
   void onPlayerStep(World var1, int var2, int var3, int var4, EntityPlayer var5);
}
