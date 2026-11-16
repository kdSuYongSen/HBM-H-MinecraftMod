package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.IConfigurableMachine;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityCondenserPowered extends TileEntityCondenser implements IEnergyReceiverMK2 {
   public long power;
   public float spin;
   public float lastSpin;
   public static long maxPower = 10000000L;
   public static int inputTankSizeP = 1000000;
   public static int outputTankSizeP = 1000000;
   public static int powerConsumption = 10;
   AxisAlignedBB bb = null;

   public TileEntityCondenserPowered() {
      this.tanks = new FluidTank[2];
      this.tanks[0] = new FluidTank(Fluids.SPENTSTEAM, inputTankSizeP);
      this.tanks[1] = new FluidTank(Fluids.WATER, outputTankSizeP);
   }

   @Override
   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.condenser(this.xCoord, this.yCoord, this.zCoord, this.getBlockMetadata());
      }

      return this.cachedPorts;
   }

   @Override
   public String getConfigName() {
      return "condenserPowered";
   }

   @Override
   public void readIfPresent(JsonObject obj) {
      maxPower = IConfigurableMachine.grab(obj, "L:maxPower", maxPower);
      inputTankSizeP = IConfigurableMachine.grab(obj, "I:inputTankSize", inputTankSizeP);
      outputTankSizeP = IConfigurableMachine.grab(obj, "I:outputTankSize", outputTankSizeP);
      powerConsumption = IConfigurableMachine.grab(obj, "I:powerConsumption", powerConsumption);
   }

   @Override
   public void writeConfig(JsonWriter writer) throws IOException {
      writer.name("L:maxPower").value(maxPower);
      writer.name("I:inputTankSize").value(inputTankSizeP);
      writer.name("I:outputTankSize").value(outputTankSizeP);
      writer.name("I:powerConsumption").value(powerConsumption);
   }

   @Override
   public void updateEntity() {
      super.updateEntity();
      if (this.worldObj.isRemote) {
         this.lastSpin = this.spin;
         if (this.waterTimer > 0) {
            this.spin += 30.0F;
            if (this.spin >= 360.0F) {
               this.spin -= 360.0F;
               this.lastSpin -= 360.0F;
            }

            if (this.worldObj.getTotalWorldTime() % 4L == 0L) {
               ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
               this.worldObj
                  .spawnParticle(
                     "cloud",
                     this.xCoord + 0.5 + dir.offsetX * 1.5,
                     this.yCoord + 1.5,
                     this.zCoord + 0.5 + dir.offsetZ * 1.5,
                     dir.offsetX * 0.1,
                     0.0,
                     dir.offsetZ * 0.1
                  );
               this.worldObj
                  .spawnParticle(
                     "cloud",
                     this.xCoord + 0.5 - dir.offsetX * 1.5,
                     this.yCoord + 1.5,
                     this.zCoord + 0.5 - dir.offsetZ * 1.5,
                     dir.offsetX * -0.1,
                     0.0,
                     dir.offsetZ * -0.1
                  );
            }
         }
      }
   }

   @Override
   public void packExtra(NBTTagCompound data) {
      data.setLong("power", this.power);
   }

   @Override
   public boolean extraCondition(int convert) {
      return this.power >= convert * powerConsumption * 0.95;
   }

   @Override
   public void postConvert(int convert) {
      this.power = this.power - convert * powerConsumption;
      if (this.power < 0L) {
         this.power = 0L;
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      this.tanks[0].serialize(buf);
      this.tanks[1].serialize(buf);
      buf.writeByte(this.waterTimer);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.tanks[0].deserialize(buf);
      this.tanks[1].deserialize(buf);
      this.waterTimer = buf.readByte();
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.tanks[0].readFromNBT(nbt, "water");
      this.tanks[1].readFromNBT(nbt, "steam");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      this.tanks[0].writeToNBT(nbt, "water");
      this.tanks[1].writeToNBT(nbt, "steam");
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 3, this.yCoord, this.zCoord - 3, this.xCoord + 4, this.yCoord + 3, this.zCoord + 4);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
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
      return maxPower;
   }
}
