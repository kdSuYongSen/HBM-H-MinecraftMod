package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyProviderMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import api.hbm.redstoneoverradio.IRORValueProvider;
import api.hbm.tile.IInfoProviderEC;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FT_Coolable;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.nbt.NBTTagCompound;

public abstract class TileEntityTurbineBase
   extends TileEntityLoadedBase
   implements IEnergyProviderMK2,
   IFluidStandardTransceiverMK2,
   IInfoProviderEC,
   IBufPacketReceiver,
   IFluidCopiable,
   IRORValueProvider {
   protected ByteBuf buf;
   public long powerBuffer;
   public FluidTank[] tanks;
   protected double[] info = new double[3];
   public boolean operational = false;
   protected TilePort.PortDef[] fluidPorts;
   protected TilePort.PortDef[] powerPorts;

   public abstract double getEfficiency();

   public abstract double consumptionPercent();

   public abstract TilePort.PortDef[] getFluidPorts();

   public abstract TilePort.PortDef[] getPowerPorts();

   public void generatePower(long power, int steamConsumed) {
      this.powerBuffer += power;
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupPowerPorts(this.getPowerPorts());
         this.setupFluidPorts(this.getFluidPorts());
         this.updatePortPOFIFO();
         this.powerBuffer = 0L;
         this.info = new double[3];
         if (this.buf != null) {
            this.buf.release();
         }

         this.buf = Unpooled.buffer();
         this.tanks[0].serialize(this.buf);
         this.operational = false;
         FluidType in = this.tanks[0].getTankType();
         boolean valid = false;
         if (in.hasTrait(FT_Coolable.class)) {
            FT_Coolable trait = in.getTrait(FT_Coolable.class);
            double eff = trait.getEfficiency(FT_Coolable.CoolingType.TURBINE) * this.getEfficiency();
            if (eff > 0.0) {
               this.tanks[1].setTankType(trait.coolsTo);
               int inputOps = (int)(Math.min(Math.ceil(this.tanks[0].getFill() * this.consumptionPercent()), (double)this.tanks[0].getFill()) / trait.amountReq);
               int outputOps = (this.tanks[1].getMaxFill() - this.tanks[1].getFill()) / trait.amountProduced;
               int ops = Math.min(inputOps, outputOps);
               if (ops > 0) {
                  this.tanks[0].setFill(this.tanks[0].getFill() - ops * trait.amountReq);
                  this.tanks[1].setFill(this.tanks[1].getFill() + ops * trait.amountProduced);
                  this.generatePower((long)(ops * trait.heatEnergy * eff), ops * trait.amountReq);
               }

               this.info[0] = ops * trait.amountReq;
               this.info[1] = ops * trait.amountProduced;
               this.info[2] = ops * trait.heatEnergy * eff;
               valid = true;
               this.operational = ops > 0;
            }
         }

         this.onServerTick();
         this.tanks[1].serialize(this.buf);
         this.buf.writeLong(this.powerBuffer);
         if (!valid) {
            this.tanks[1].setTankType(Fluids.NONE);
         }

         this.networkPackNT(150);
      } else {
         this.onClientTick();
      }
   }

   public void onServerTick() {
   }

   public void onClientTick() {
   }

   public void onLeverPull() {
      FluidType type = this.tanks[0].getTankType();
      boolean resize = this.doesResizeCompressor();
      if (type == Fluids.STEAM) {
         this.tanks[0].setTankType(Fluids.HOTSTEAM);
         this.tanks[1].setTankType(Fluids.STEAM);
         if (resize) {
            this.tanks[0].changeTankSize(this.tanks[0].getMaxFill() / 10);
            this.tanks[1].changeTankSize(this.tanks[1].getMaxFill() / 10);
         }
      } else if (type == Fluids.HOTSTEAM) {
         this.tanks[0].setTankType(Fluids.SUPERHOTSTEAM);
         this.tanks[1].setTankType(Fluids.HOTSTEAM);
         if (resize) {
            this.tanks[0].changeTankSize(this.tanks[0].getMaxFill() / 10);
            this.tanks[1].changeTankSize(this.tanks[1].getMaxFill() / 10);
         }
      } else if (type == Fluids.SUPERHOTSTEAM) {
         this.tanks[0].setTankType(Fluids.ULTRAHOTSTEAM);
         this.tanks[1].setTankType(Fluids.SUPERHOTSTEAM);
         if (resize) {
            this.tanks[0].changeTankSize(this.tanks[0].getMaxFill() / 10);
            this.tanks[1].changeTankSize(this.tanks[1].getMaxFill() / 10);
         }
      } else if (type == Fluids.ULTRAHOTSTEAM) {
         this.tanks[0].setTankType(Fluids.STEAM);
         this.tanks[1].setTankType(Fluids.SPENTSTEAM);
         if (resize) {
            this.tanks[0].changeTankSize(this.tanks[0].getMaxFill() * 1000);
            this.tanks[1].changeTankSize(this.tanks[1].getMaxFill() * 1000);
         }
      } else {
         this.tanks[0].setTankType(Fluids.STEAM);
         this.tanks[1].setTankType(Fluids.SPENTSTEAM);
      }

      this.markDirty();
   }

   public boolean doesResizeCompressor() {
      return false;
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeBytes(this.buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.tanks[0].deserialize(buf);
      this.tanks[1].deserialize(buf);
      this.powerBuffer = buf.readLong();
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.tanks[0].readFromNBT(nbt, "water");
      this.tanks[1].readFromNBT(nbt, "steam");
      this.powerBuffer = nbt.getLong("power");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.tanks[0].writeToNBT(nbt, "water");
      this.tanks[1].writeToNBT(nbt, "steam");
      nbt.setLong("power", this.powerBuffer);
   }

   @Override
   public long getPower() {
      return this.powerBuffer;
   }

   @Override
   public long getMaxPower() {
      return this.powerBuffer;
   }

   @Override
   public void setPower(long power) {
      this.powerBuffer = power;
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
   public void provideExtraInfo(NBTTagCompound data) {
      data.setBoolean("active", this.info[1] > 0.0);
      data.setDouble("consumption", this.info[0]);
      data.setDouble("outputmb", this.info[1]);
      data.setDouble("output", this.info[2]);
   }

   @Override
   public FluidTank getTankToPaste() {
      return null;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
