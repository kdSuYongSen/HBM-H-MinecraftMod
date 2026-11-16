package com.hbm.tileentity.network;

import api.hbm.energymk2.IEnergyReceiverMK2;
import cofh.api.energy.EnergyStorage;
import cofh.api.energy.IEnergyHandler;
import cofh.api.energy.IEnergyReceiver;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.tileentity.IConfigurableMachine;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.util.Compat;
import com.hbm.util.fauxpointtwelve.BlockPos;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityConverterHeRf extends TileEntityLoadedBase implements IEnergyReceiverMK2, IEnergyHandler, IConfigurableMachine {
   public long power;
   public final long maxPower = 5000000L;
   public static long heInput = 5L;
   public static long rfOutput = 1L;
   public static double inputDecay = 0.0;
   public EnergyStorage storage = new EnergyStorage(1000000, 1000000, 1000000);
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
         long rfCreated = Math.min((long)(this.storage.getMaxEnergyStored() - this.storage.getEnergyStored()), this.power / heInput * rfOutput);
         this.power = this.power - rfCreated * heInput / rfOutput;
         this.storage.setEnergyStored((int)(this.storage.getEnergyStored() + rfCreated));
         if (this.power > 0L) {
            this.power = (long)(this.power * (1.0 - inputDecay));
         }

         if (rfCreated > 0L) {
            this.worldObj.markTileEntityChunkModified(this.xCoord, this.yCoord, this.zCoord, this);
         }

         for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            BlockPos loc = new BlockPos(this.xCoord, this.yCoord, this.zCoord).offset(dir);
            TileEntity entity = Compat.getTileStandard(this.worldObj, loc.getX(), loc.getY(), loc.getZ());
            if (entity != null && entity instanceof IEnergyReceiver) {
               IEnergyReceiver receiver = (IEnergyReceiver)entity;
               int maxExtract = this.storage.getMaxExtract();
               int maxAvailable = this.storage.extractEnergy(maxExtract, true);
               int energyTransferred = receiver.receiveEnergy(dir.getOpposite(), maxAvailable, false);
               this.storage.extractEnergy(energyTransferred, false);
            }
         }

         this.networkPackNT(15);
      }
   }

   @Override
   public boolean canConnectEnergy(ForgeDirection from) {
      return true;
   }

   @Override
   public int receiveEnergy(ForgeDirection from, int maxReceive, boolean simulate) {
      return 0;
   }

   @Override
   public int extractEnergy(ForgeDirection from, int maxExtract, boolean simulate) {
      return this.storage.extractEnergy(maxExtract, simulate);
   }

   @Override
   public int getEnergyStored(ForgeDirection from) {
      return this.storage.getEnergyStored();
   }

   @Override
   public int getMaxEnergyStored(ForgeDirection from) {
      return this.storage.getMaxEnergyStored();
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
      return 5000000L;
   }

   @Override
   public IEnergyReceiverMK2.ConnectionPriority getPriority() {
      return IEnergyReceiverMK2.ConnectionPriority.LOW;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.storage.readFromNBT(nbt);
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      this.storage.writeToNBT(nbt);
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeInt(this.storage.getEnergyStored());
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.storage.setEnergyStored(buf.readInt());
   }

   @Override
   public String getConfigName() {
      return "HEToRFConverter";
   }

   @Override
   public void readIfPresent(JsonObject obj) {
      heInput = IConfigurableMachine.grab(obj, "L:HE_Used", heInput);
      rfOutput = IConfigurableMachine.grab(obj, "L:RF_Created", rfOutput);
      inputDecay = IConfigurableMachine.grab(obj, "D:inputDecay2", inputDecay);
   }

   @Override
   public void writeConfig(JsonWriter writer) throws IOException {
      writer.name("L:HE_Used").value(heInput);
      writer.name("L:RF_Created").value(rfOutput);
      writer.name("D:inputDecay2").value(inputDecay);
   }
}
