package com.hbm.tileentity.machine;

import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.handler.CompatHandler;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FT_Coolable;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IConfigurableMachine;
import com.hbm.tileentity.TilePort;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import java.util.Random;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityMachineIndustrialTurbine extends TileEntityTurbineBase implements IConfigurableMachine, SimpleComponent, CompatHandler.OCComponent {
   public static int inputTankSize = 750000;
   public static int outputTankSize = 3000000;
   public static double efficiency = 1.0;
   public float rotor;
   public float lastRotor;
   public double spin = 0.0;
   public static double FLYWHEEL_MAX_ENERGY = 5.0E7;
   public long maxPower = 0L;
   public long lastPowerTarget = 0L;
   public long flywheel_energy = 0L;
   private AudioWrapper audio;
   private float audioDesync;
   AxisAlignedBB bb = null;

   @Override
   public String getConfigName() {
      return "steamturbineIndustrialMk2";
   }

   @Override
   public void readIfPresent(JsonObject obj) {
      inputTankSize = IConfigurableMachine.grab(obj, "I:inputTankSize", inputTankSize);
      outputTankSize = IConfigurableMachine.grab(obj, "I:outputTankSize", outputTankSize);
      efficiency = IConfigurableMachine.grab(obj, "D:efficiency", efficiency);
   }

   @Override
   public void writeConfig(JsonWriter writer) throws IOException {
      writer.name("INFO").value("industrial steam turbine consumes 20% of available steam per tick");
      writer.name("I:inputTankSize").value(inputTankSize);
      writer.name("I:outputTankSize").value(outputTankSize);
      writer.name("D:efficiency").value(efficiency);
   }

   public TileEntityMachineIndustrialTurbine() {
      this.tanks = new FluidTank[2];
      this.tanks[0] = new FluidTank(Fluids.STEAM, inputTankSize);
      this.tanks[1] = new FluidTank(Fluids.SPENTSTEAM, outputTankSize);
      Random rand = new Random();
      this.audioDesync = rand.nextFloat() * 0.05F;
   }

   @Override
   public void generatePower(long power, int steamConsumed) {
      FT_Coolable trait = this.tanks[0].getTankType().getTrait(FT_Coolable.class);
      double eff = trait.getEfficiency(FT_Coolable.CoolingType.TURBINE) * this.getEfficiency();
      int maxOps = (int)Math.ceil(this.tanks[0].getMaxFill() * this.consumptionPercent() / trait.amountReq);
      this.maxPower = (long)(maxOps * trait.heatEnergy * eff);
      this.flywheel_energy += power;
   }

   @Override
   public void onServerTick() {
      this.spin = this.flywheel_energy / FLYWHEEL_MAX_ENERGY;
      this.lastPowerTarget = Math.min((long)(Math.max(this.spin, 0.05) * this.maxPower), this.flywheel_energy);
      this.flywheel_energy = this.flywheel_energy - this.lastPowerTarget;
      this.powerBuffer = this.lastPowerTarget;
   }

   @Override
   public void onClientTick() {
      this.lastRotor = this.rotor;
      float speed = this.spin >= 0.5 ? 30.0F : (float)(Math.pow(this.spin * 2.0, 0.5) * 30.0);
      this.rotor += speed;
      if (this.rotor >= 360.0F) {
         this.lastRotor -= 360.0F;
         this.rotor -= 360.0F;
      }

      if (this.spin > 0.0 && MainRegistry.proxy.me().getDistance(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) <= 35.0) {
         float spinNum = (float)Math.min(1.0, this.spin * 2.0);
         float volume = this.getVolume(0.25F + spinNum * 0.75F);
         float pitch = 0.5F + spinNum * 0.5F + this.audioDesync;
         if (this.audio == null) {
            this.audio = MainRegistry.proxy
               .getLoopedSound("hbm:block.largeTurbineRunning", this.xCoord + 0.5F, this.yCoord + 0.5F, this.zCoord + 0.5F, volume, 20.0F, pitch, 20);
            this.audio.startSound();
         }

         this.audio.keepAlive();
         this.audio.updatePitch(pitch);
         this.audio.updateVolume(volume);
      } else if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   @Override
   public boolean canConnect(ForgeDirection dir) {
      ForgeDirection myDir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      return dir == myDir.getOpposite();
   }

   @Override
   public boolean canConnect(FluidType type, ForgeDirection dir) {
      if (!type.hasTrait(FT_Coolable.class) && type != Fluids.SPENTSTEAM) {
         return false;
      } else {
         ForgeDirection myDir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         return dir != myDir && dir != myDir.getOpposite();
      }
   }

   @Override
   public double consumptionPercent() {
      return 0.2;
   }

   @Override
   public double getEfficiency() {
      return efficiency;
   }

   @Override
   public boolean doesResizeCompressor() {
      return true;
   }

   @Override
   public void onChunkUnload() {
      super.onChunkUnload();
      if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   @Override
   public void invalidate() {
      super.invalidate();
      if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeDouble(this.spin);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.spin = buf.readDouble();
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.lastPowerTarget = nbt.getLong("lastPowerTarget");
      this.flywheel_energy = nbt.getLong("flywheel_energy");
      this.maxPower = nbt.getLong("maxPower");
      this.spin = nbt.getDouble("spin");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("lastPowerTarget", this.lastPowerTarget);
      nbt.setLong("flywheel_energy", this.flywheel_energy);
      nbt.setLong("maxPower", this.maxPower);
      nbt.setDouble("spin", this.spin);
   }

   @Override
   public TilePort.PortDef[] getFluidPorts() {
      if (this.fluidPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.fluidPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 3 + rot.offsetX * 1, this.yCoord, this.zCoord + dir.offsetZ * 3 + rot.offsetZ * 1, rot),
            TilePort.PortDef.make(
               this.xCoord + dir.offsetX * 3 - rot.offsetX * 1, this.yCoord, this.zCoord + dir.offsetZ * 3 - rot.offsetZ * 1, rot.getOpposite()
            ),
            TilePort.PortDef.make(this.xCoord - dir.offsetX * 1 + rot.offsetX * 1, this.yCoord, this.zCoord - dir.offsetZ * 1 + rot.offsetZ * 1, rot),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 1 - rot.offsetX * 1, this.yCoord, this.zCoord - dir.offsetZ * 1 - rot.offsetZ * 1, rot.getOpposite()
            ),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 3, this.yCoord + 2, this.zCoord + dir.offsetZ * 3, ForgeDirection.UP),
            TilePort.PortDef.make(this.xCoord - dir.offsetX * 1, this.yCoord + 2, this.zCoord - dir.offsetZ * 1, ForgeDirection.UP)
         };
      }

      return this.fluidPorts;
   }

   @Override
   public TilePort.PortDef[] getPowerPorts() {
      if (this.powerPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         this.powerPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord - dir.offsetX * 3, this.yCoord + 1, this.zCoord - dir.offsetZ * 3, dir.getOpposite())
         };
      }

      return this.powerPorts;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 3, this.yCoord, this.zCoord - 3, this.xCoord + 4, this.yCoord + 3, this.zCoord + 4);
      }

      return this.bb;
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:output", "VAL:flywheel"};
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:output".equals(name)) {
         return "" + (int)this.powerBuffer;
      } else {
         return "VAL:flywheel".equals(name) ? "" + (int)(this.spin * 100.0) : null;
      }
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_turbine";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getFluid(Context context, Arguments args) {
      return new Object[]{this.tanks[0].getFill(), this.tanks[0].getMaxFill(), this.tanks[1].getFill(), this.tanks[1].getMaxFill()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getType(Context context, Arguments args) {
      return CompatHandler.steamTypeToInt(this.tanks[0].getTankType());
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getPower(Context context, Arguments args) {
      return new Object[]{this.powerBuffer};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getFlywheel(Context context, Arguments args) {
      return new Object[]{(int)(this.spin * 100.0)};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getInfo(Context context, Arguments args) {
      return new Object[]{
         this.tanks[0].getFill(),
         this.tanks[0].getMaxFill(),
         this.tanks[1].getFill(),
         this.tanks[1].getMaxFill(),
         CompatHandler.steamTypeToInt(this.tanks[0].getTankType())[0],
         this.powerBuffer,
         (int)(this.spin * 100.0)
      };
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String[] methods() {
      return new String[]{"getFluid", "getType", "getPower", "getFlywheel", "getInfo"};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   @Override
   public Object[] invoke(String method, Context context, Arguments args) throws Exception {
      switch (method) {
         case "getFluid":
            return this.getFluid(context, args);
         case "getType":
            return this.getType(context, args);
         case "getPower":
            return this.getPower(context, args);
         case "getFlywheel":
            return this.getFlywheel(context, args);
         case "getInfo":
            return this.getInfo(context, args);
         default:
            throw new NoSuchMethodException();
      }
   }
}
