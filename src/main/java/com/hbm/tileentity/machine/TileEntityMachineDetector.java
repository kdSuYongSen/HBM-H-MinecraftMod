package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;

public class TileEntityMachineDetector extends TileEntityLoadedBase implements IEnergyReceiverMK2 {
   long power;
   protected TilePort.PortDef[] cachedPorts;

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.around(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupPowerPorts(this.getPorts());
         this.updateAllPorts();
         this.receivePower();
         int meta = this.getBlockMetadata();
         int state = 0;
         if (this.power > 0L) {
            state = 1;
            this.power--;
         }

         if (meta != state) {
            this.worldObj.setBlockMetadataWithNotify(this.xCoord, this.yCoord, this.zCoord, state, 3);
            this.markDirty();
         }
      }
   }

   @Override
   public void setPower(long i) {
      this.power = i;
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public long getMaxPower() {
      return 5L;
   }

   @Override
   public IEnergyReceiverMK2.ConnectionPriority getPriority() {
      return IEnergyReceiverMK2.ConnectionPriority.HIGH;
   }
}
