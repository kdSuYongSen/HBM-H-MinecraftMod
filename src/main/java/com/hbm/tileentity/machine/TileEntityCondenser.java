package com.hbm.tileentity.machine;

import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import api.hbm.tile.IInfoProviderEC;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.IBufPacketReceiver;
import com.hbm.tileentity.IConfigurableMachine;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import net.minecraft.nbt.NBTTagCompound;

public class TileEntityCondenser
   extends TileEntityLoadedBase
   implements IFluidStandardTransceiverMK2,
   IInfoProviderEC,
   IConfigurableMachine,
   IBufPacketReceiver,
   IFluidCopiable {
   public int age = 0;
   public FluidTank[] tanks;
   public int waterTimer = 0;
   protected int throughput;
   public static int inputTankSize = 100;
   public static int outputTankSize = 100;
   protected TilePort.PortDef[] cachedPorts;

   public TileEntityCondenser() {
      this.tanks = new FluidTank[2];
      this.tanks[0] = new FluidTank(Fluids.SPENTSTEAM, inputTankSize);
      this.tanks[1] = new FluidTank(Fluids.WATER, outputTankSize);
   }

   @Override
   public String getConfigName() {
      return "condenser";
   }

   @Override
   public void readIfPresent(JsonObject obj) {
      inputTankSize = IConfigurableMachine.grab(obj, "I:inputTankSize", inputTankSize);
      outputTankSize = IConfigurableMachine.grab(obj, "I:outputTankSize", outputTankSize);
   }

   @Override
   public void writeConfig(JsonWriter writer) throws IOException {
      writer.name("I:inputTankSize").value(inputTankSize);
      writer.name("I:outputTankSize").value(outputTankSize);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.around(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.age++;
         if (this.age >= 2) {
            this.age = 0;
         }

         if (this.waterTimer > 0) {
            this.waterTimer--;
         }

         int convert = Math.min(this.tanks[0].getFill(), this.tanks[1].getMaxFill() - this.tanks[1].getFill());
         this.throughput = convert;
         if (this.extraCondition(convert)) {
            this.tanks[0].setFill(this.tanks[0].getFill() - convert);
            if (convert > 0) {
               this.waterTimer = 20;
            }

            this.tanks[1].setFill(this.tanks[1].getFill() + convert);
            this.postConvert(convert);
         }

         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         this.networkPackNT(150);
      }
   }

   public void packExtra(NBTTagCompound data) {
   }

   public boolean extraCondition(int convert) {
      return true;
   }

   public void postConvert(int convert) {
   }

   @Override
   public void serialize(ByteBuf buf) {
      this.tanks[0].serialize(buf);
      this.tanks[1].serialize(buf);
      buf.writeByte(this.waterTimer);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.tanks[0].deserialize(buf);
      this.tanks[1].deserialize(buf);
      this.waterTimer = buf.readByte();
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.tanks[0].readFromNBT(nbt, "water");
      this.tanks[1].readFromNBT(nbt, "steam");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.tanks[0].writeToNBT(nbt, "water");
      this.tanks[1].writeToNBT(nbt, "steam");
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
      data.setDouble("consumption", this.throughput);
      data.setDouble("outputmb", this.throughput);
   }

   @Override
   public FluidTank getTankToPaste() {
      return null;
   }
}
