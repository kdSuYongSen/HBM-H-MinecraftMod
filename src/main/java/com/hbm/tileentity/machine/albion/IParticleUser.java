package com.hbm.tileentity.machine.albion;

import com.hbm.util.fauxpointtwelve.BlockPos;
import net.minecraftforge.common.util.ForgeDirection;

public interface IParticleUser {
   boolean canParticleEnter(TileEntityPASource.Particle var1, ForgeDirection var2, int var3, int var4, int var5);

   void onEnter(TileEntityPASource.Particle var1, ForgeDirection var2);

   BlockPos getExitPos(TileEntityPASource.Particle var1);
}
