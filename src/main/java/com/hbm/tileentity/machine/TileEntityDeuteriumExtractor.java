package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;

public class TileEntityDeuteriumExtractor extends TileEntityMachineBase implements IEnergyReceiverMK2, IFluidStandardTransceiverMK2, IFluidCopiable {
   public long power = 0L;
   public FluidTank[] tanks = new FluidTank[2];
   protected TilePort.PortDef[] cachedPorts;

   public TileEntityDeuteriumExtractor() {
      super(0);
      this.tanks[0] = new FluidTank(Fluids.WATER, 1000);
      this.tanks[1] = new FluidTank(Fluids.HEAVYWATER, 100);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.around(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.deuterium";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         if (this.hasPower() && this.hasEnoughWater() && this.tanks[1].getMaxFill() > this.tanks[1].getFill()) {
            int convert = Math.min(this.tanks[1].getMaxFill(), this.tanks[0].getFill()) / 50;
            convert = Math.min(convert, this.tanks[1].getMaxFill() - this.tanks[1].getFill());
            this.tanks[0].setFill(this.tanks[0].getFill() - convert * 50);
            this.tanks[1].setFill(this.tanks[1].getFill() + convert);
            this.power = this.power - this.getMaxPower() / 20L;
         }

         this.networkPackNT(50);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      this.tanks[0].serialize(buf);
      this.tanks[1].serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.tanks[0].deserialize(buf);
      this.tanks[1].deserialize(buf);
   }

   public boolean hasPower() {
      return this.power >= this.getMaxPower() / 20L;
   }

   public boolean hasEnoughWater() {
      return this.tanks[0].getFill() >= 100;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.tanks[0].readFromNBT(nbt, "water");
      this.tanks[1].readFromNBT(nbt, "heavyWater");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      this.tanks[0].writeToNBT(nbt, "water");
      this.tanks[1].writeToNBT(nbt, "heavyWater");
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
      return 10000L;
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tanks[1]};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[0]};
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public FluidTank getTankToPaste() {
      return null;
   }
}
