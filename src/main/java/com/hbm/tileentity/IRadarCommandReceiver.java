package com.hbm.tileentity;

import net.minecraft.entity.Entity;

public interface IRadarCommandReceiver {
   boolean sendCommandPosition(int var1, int var2, int var3);

   boolean sendCommandEntity(Entity var1);
}
