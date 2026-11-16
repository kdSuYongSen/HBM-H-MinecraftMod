package com.hbm.tileentity.machine.albion;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.BobMathUtil;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;

public abstract class TileEntityCooledBase extends TileEntityMachineBase implements IEnergyReceiverMK2, IFluidStandardTransceiverMK2 {
   public FluidTank[] coolantTanks;
   public long power;
   public static final float KELVIN = 273.0F;
   public float temperature = 293.0F;
   public static final float temperature_target = 123.0F;
   public static final float temp_change_per_mb = 0.5F;
   public static final float temp_passive_heating = 2.5F;
   public static final float temp_change_max = 7.5F;

   public TileEntityCooledBase(int slotCount) {
      super(slotCount);
      this.coolantTanks = new FluidTank[2];
      this.coolantTanks[0] = new FluidTank(Fluids.PERFLUOROMETHYL_COLD, 4000);
      this.coolantTanks[1] = new FluidTank(Fluids.PERFLUOROMETHYL, 4000);
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.temperature += 2.5F;
         if (this.temperature > 293.0F) {
            this.temperature = 293.0F;
         }

         if (this.temperature > 123.0F) {
            int cyclesTemp = (int)Math.ceil(Math.min(this.temperature - 123.0F, 7.5F) / 0.5F);
            int cyclesCool = this.coolantTanks[0].getFill();
            int cyclesHot = this.coolantTanks[1].getMaxFill() - this.coolantTanks[1].getFill();
            int cycles = BobMathUtil.min(cyclesTemp, cyclesCool, cyclesHot);
            this.coolantTanks[0].setFill(this.coolantTanks[0].getFill() - cycles);
            this.coolantTanks[1].setFill(this.coolantTanks[1].getFill() + cycles);
            this.temperature -= 0.5F * cycles;
         }

         this.networkPackNT(50);
      }
   }

   public boolean isCool() {
      return this.temperature <= 123.0F;
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      this.coolantTanks[0].serialize(buf);
      this.coolantTanks[1].serialize(buf);
      buf.writeFloat(this.temperature);
      buf.writeLong(this.power);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.coolantTanks[0].deserialize(buf);
      this.coolantTanks[1].deserialize(buf);
      this.temperature = buf.readFloat();
      this.power = buf.readLong();
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.coolantTanks[0].readFromNBT(nbt, "t0");
      this.coolantTanks[1].readFromNBT(nbt, "t1");
      this.temperature = nbt.getFloat("temperature");
      this.power = nbt.getLong("power");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.coolantTanks[0].writeToNBT(nbt, "t0");
      this.coolantTanks[1].writeToNBT(nbt, "t1");
      nbt.setFloat("temperature", this.temperature);
      nbt.setLong("power", this.power);
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public void setPower(long power) {
      this.power = power;
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.coolantTanks[1]};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.coolantTanks[0]};
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.coolantTanks;
   }
}
