package com.hbm.tileentity.network;

import com.hbm.util.fauxpointtwelve.BlockPos;

public interface IDroneLinkable {
   BlockPos getPoint();

   void setNextTarget(int var1, int var2, int var3);
}
