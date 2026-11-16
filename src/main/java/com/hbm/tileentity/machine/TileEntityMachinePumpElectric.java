package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import io.netty.buffer.ByteBuf;

public class TileEntityMachinePumpElectric extends TileEntityMachinePumpBase implements IEnergyReceiverMK2 {
   public long power;
   public static final long maxPower = 10000L;

   public TileEntityMachinePumpElectric() {
      this.water = new FluidTank(Fluids.WATER, electricSpeed * 100);
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
   }

   @Override
   protected boolean canOperate() {
      return this.power >= 1000L && this.water.getFill() < this.water.getMaxFill();
   }

   @Override
   protected void operate() {
      this.power -= 1000L;
      this.water.setFill(Math.min(this.water.getFill() + electricSpeed, this.water.getMaxFill()));
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public long getMaxPower() {
      return 10000L;
   }

   @Override
   public void setPower(long power) {
      this.power = power;
   }
}
