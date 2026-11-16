package com.hbm.tileentity.network;

import api.hbm.energymk2.IEnergyConductorMK2;
import api.hbm.energymk2.Nodespace;
import com.hbm.tileentity.TileEntityLoadedBase;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityCableBaseNT extends TileEntityLoadedBase implements IEnergyConductorMK2 {
   protected Nodespace.PowerNode node;

   public void updateEntity() {
      if (!this.worldObj.isRemote && (this.node == null || this.node.expired) && this.shouldCreateNode()) {
         this.node = Nodespace.getNode(this.worldObj, this.xCoord, this.yCoord, this.zCoord);
         if (this.node == null || this.node.expired) {
            this.node = this.createNode();
            Nodespace.createNode(this.worldObj, this.node);
         }
      }
   }

   public boolean shouldCreateNode() {
      return true;
   }

   @Override
   public void invalidate() {
      super.invalidate();
      if (!this.worldObj.isRemote && this.node != null) {
         Nodespace.destroyNode(this.worldObj, this.xCoord, this.yCoord, this.zCoord);
      }
   }

   @Override
   public boolean canConnect(ForgeDirection dir) {
      return dir != ForgeDirection.UNKNOWN;
   }
}
