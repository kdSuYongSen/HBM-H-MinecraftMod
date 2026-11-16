package com.hbm.tileentity;

import api.hbm.energymk2.IEnergyReceiverMK2;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityProxyEnergy extends TileEntityProxyBase implements IEnergyReceiverMK2 {
   @Override
   public boolean canUpdate() {
      return false;
   }

   @Override
   public void setPower(long i) {
      TileEntity te = this.getTE();
      if (te instanceof IEnergyReceiverMK2) {
         ((IEnergyReceiverMK2)te).setPower(i);
      }
   }

   @Override
   public long getPower() {
      TileEntity te = this.getTE();
      return te instanceof IEnergyReceiverMK2 ? ((IEnergyReceiverMK2)te).getPower() : 0L;
   }

   @Override
   public long getMaxPower() {
      TileEntity te = this.getTE();
      return te instanceof IEnergyReceiverMK2 ? ((IEnergyReceiverMK2)te).getMaxPower() : 0L;
   }

   @Override
   public long transferPower(long power) {
      return this.getTE() instanceof IEnergyReceiverMK2 ? ((IEnergyReceiverMK2)this.getTE()).transferPower(power) : 0L;
   }

   @Override
   public boolean canConnect(ForgeDirection dir) {
      TileEntity te = this.getTE();
      return te instanceof IEnergyReceiverMK2 ? ((IEnergyReceiverMK2)te).canConnect(dir) : false;
   }
}
