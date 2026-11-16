package com.hbm.tileentity.network;

import api.hbm.energymk2.IEnergyProviderMK2;
import cofh.api.energy.EnergyStorage;
import cofh.api.energy.IEnergyHandler;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.tileentity.IConfigurableMachine;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityConverterRfHe extends TileEntityLoadedBase implements IEnergyProviderMK2, IEnergyHandler, IConfigurableMachine {
   public long power;
   public final long maxPower = 5000000L;
   public static long rfInput = 2L;
   public static long heOutput = 5L;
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
         this.providePower();
         long rfCreated = Math.min((long)this.storage.getEnergyStored(), (5000000L - this.power) * rfInput / heOutput);
         this.storage.setEnergyStored((int)(this.storage.getEnergyStored() - rfCreated));
         this.power = this.power + rfCreated * heOutput / rfInput;
         if (this.storage.getEnergyStored() > 0) {
            this.storage.extractEnergy((int)Math.ceil(this.storage.getEnergyStored() * inputDecay), false);
         }

         if (rfCreated > 0L) {
            this.worldObj.markTileEntityChunkModified(this.xCoord, this.yCoord, this.zCoord, this);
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
      return this.storage.receiveEnergy(maxReceive, simulate);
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
   public int extractEnergy(ForgeDirection from, int maxExtract, boolean simulate) {
      return 0;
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
   public long getMaxPower() {
      return 5000000L;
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
      return "RFToHEConverter";
   }

   @Override
   public void readIfPresent(JsonObject obj) {
      rfInput = IConfigurableMachine.grab(obj, "L:RF_Used2", rfInput);
      heOutput = IConfigurableMachine.grab(obj, "L:HE_Created2", heOutput);
      inputDecay = IConfigurableMachine.grab(obj, "D:inputDecay2", inputDecay);
   }

   @Override
   public void writeConfig(JsonWriter writer) throws IOException {
      writer.name("L:RF_Used2").value(rfInput);
      writer.name("L:HE_Created2").value(heOutput);
      writer.name("D:inputDecay2").value(inputDecay);
   }
}
