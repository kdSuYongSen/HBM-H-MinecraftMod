package com.hbm.tileentity.network;

import api.hbm.energymk2.Nodespace;

public class TileEntityCableSwitch extends TileEntityCableBaseNT {
   public void updateState() {
      if (this.getBlockMetadata() == 0 && this.node != null) {
         Nodespace.destroyNode(this.worldObj, this.xCoord, this.yCoord, this.zCoord);
         this.node = null;
      }
   }

   @Override
   public boolean shouldCreateNode() {
      return this.getBlockMetadata() == 1;
   }
}
