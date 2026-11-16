package com.hbm.tileentity.machine.rbmk;

import net.minecraft.entity.player.EntityPlayer;

public abstract class TileEntityRBMKActiveBase extends TileEntityRBMKBase {
   public abstract String getName();

   public boolean isUseableByPlayer(EntityPlayer player) {
      return this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord) != this
         ? false
         : player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) <= 128.0;
   }
}
