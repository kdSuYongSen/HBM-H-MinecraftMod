package com.hbm.tileentity.machine;

import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.handler.CompatHandler;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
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
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityChungus extends TileEntityTurbineBase implements SimpleComponent, CompatHandler.OCComponent, IConfigurableMachine {
   private int turnTimer;
   public float rotor;
   public float lastRotor;
   public float fanAcceleration = 0.0F;
   private AudioWrapper audio;
   private float audioDesync;
   public static int inputTankSize = 1000000000;
   public static int outputTankSize = 1000000000;
   public static double efficiency = 0.85;

   public TileEntityChungus() {
      this.tanks = new FluidTank[2];
      this.tanks[0] = new FluidTank(Fluids.STEAM, inputTankSize);
      this.tanks[1] = new FluidTank(Fluids.SPENTSTEAM, outputTankSize);
      Random rand = new Random();
      this.audioDesync = rand.nextFloat() * 0.05F;
   }

   @Override
   public String getConfigName() {
      return "steamturbineLeviathan";
   }

   @Override
   public void readIfPresent(JsonObject obj) {
      inputTankSize = IConfigurableMachine.grab(obj, "I:inputTankSize", inputTankSize);
      outputTankSize = IConfigurableMachine.grab(obj, "I:outputTankSize", outputTankSize);
      efficiency = IConfigurableMachine.grab(obj, "D:efficiency", efficiency);
   }

   @Override
   public void writeConfig(JsonWriter writer) throws IOException {
      writer.name("INFO").value("leviathan steam turbine consumes all availible steam per tick");
      writer.name("I:inputTankSize").value(inputTankSize);
      writer.name("I:outputTankSize").value(outputTankSize);
      writer.name("D:efficiency").value(efficiency);
   }

   @Override
   public double consumptionPercent() {
      return 1.0;
   }

   @Override
   public double getEfficiency() {
      return efficiency;
   }

   @Override
   public TilePort.PortDef[] getFluidPorts() {
      if (this.fluidPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.fluidPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 4, this.yCoord + 2, this.zCoord + dir.offsetZ * 4, dir),
            TilePort.PortDef.make(this.xCoord + rot.offsetX * 2, this.yCoord, this.zCoord + rot.offsetZ * 2, rot),
            TilePort.PortDef.make(this.xCoord - rot.offsetX * 2, this.yCoord, this.zCoord - rot.offsetZ * 2, rot.getOpposite())
         };
      }

      return this.fluidPorts;
   }

   @Override
   public TilePort.PortDef[] getPowerPorts() {
      if (this.powerPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         this.powerPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord - dir.offsetX * 10, this.yCoord, this.zCoord - dir.offsetZ * 10, dir.getOpposite())
         };
      }

      return this.powerPorts;
   }

   @Override
   public void onServerTick() {
      this.turnTimer--;
      if (this.operational) {
         this.turnTimer = 25;
      }
   }

   @Override
   public void onClientTick() {
      this.lastRotor = this.rotor;
      this.rotor = this.rotor + this.fanAcceleration;
      if (this.rotor >= 360.0F) {
         this.rotor -= 360.0F;
         this.lastRotor -= 360.0F;
      }

      if (this.turnTimer > 0) {
         this.fanAcceleration = Math.max(0.0F, Math.min(25.0F, this.fanAcceleration = this.fanAcceleration + (0.075F + this.audioDesync)));
         Random rand = this.worldObj.rand;
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection side = dir.getRotation(ForgeDirection.UP);

         for (int i = 0; i < 10; i++) {
            this.worldObj
               .spawnParticle(
                  "cloud",
                  this.xCoord + 0.5 + dir.offsetX * (rand.nextDouble() + 1.25) + rand.nextGaussian() * side.offsetX * 0.65,
                  this.yCoord + 2.5 + rand.nextGaussian() * 0.65,
                  this.zCoord + 0.5 + dir.offsetZ * (rand.nextDouble() + 1.25) + rand.nextGaussian() * side.offsetZ * 0.65,
                  -dir.offsetX * 0.2,
                  0.0,
                  -dir.offsetZ * 0.2
               );
         }

         if (this.audio == null) {
            this.audio = MainRegistry.proxy.getLoopedSound("hbm:block.chungusTurbineRunning", this.xCoord, this.yCoord, this.zCoord, 1.0F, 20.0F, 1.0F, 20);
            this.audio.startSound();
         }

         float turbineSpeed = this.fanAcceleration / 25.0F;
         this.audio.updateVolume(this.getVolume(0.5F * turbineSpeed));
         this.audio.updatePitch(0.25F + 0.75F * turbineSpeed);
         this.audio.keepAlive();
      } else {
         this.fanAcceleration = Math.max(0.0F, Math.min(25.0F, this.fanAcceleration -= 0.1F));
         if (this.audio != null) {
            if (this.fanAcceleration > 0.0F) {
               float turbineSpeed = this.fanAcceleration / 25.0F;
               this.audio.updateVolume(this.getVolume(0.5F * turbineSpeed));
               this.audio.updatePitch(0.25F + 0.75F * turbineSpeed);
            } else {
               this.audio.stopSound();
               this.audio = null;
            }
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeInt(this.turnTimer);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.turnTimer = buf.readInt();
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @Override
   public boolean canConnect(ForgeDirection dir) {
      return dir != ForgeDirection.UP && dir != ForgeDirection.DOWN && dir != ForgeDirection.UNKNOWN;
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_turbine";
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

   @Callback(
      direct = true,
      doc = "function():table -- Gets current tanks state. The format is the following: <input tank amount>, <input tank capacity>, <output tank amount>, <output tank capacity>"
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getFluid(Context context, Arguments args) {
      return new Object[]{this.tanks[0].getFill(), this.tanks[0].getMaxFill(), this.tanks[1].getFill(), this.tanks[1].getMaxFill()};
   }

   @Callback(
      direct = true,
      doc = "function():number -- Gets the current input tank fluid type. 0 stands for steam, 1 for dense steam, 2 for super dense steam and 3 for ultra dense steam."
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getType(Context context, Arguments args) {
      return CompatHandler.steamTypeToInt(this.tanks[0].getTankType());
   }

   @Callback(
      direct = true,
      limit = 4,
      doc = "function(type:number) -- Sets the input tank fluid type. Refer getType() for the accepted values information."
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setType(Context context, Arguments args) {
      this.tanks[0].setTankType(CompatHandler.intToSteamType(args.checkInteger(0)));
      return new Object[0];
   }

   @Callback(
      direct = true,
      doc = "function():number -- Gets the power buffer of the turbine."
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getPower(Context context, Arguments args) {
      return new Object[]{this.powerBuffer};
   }

   @Callback(
      direct = true,
      doc = "function():table -- Gets information about this turbine. The format is the following: <input tank amount>, <input tank capacity>, <output tank amount>, <output tank capacity>, <input tank fluid type>, <power>"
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
         this.powerBuffer
      };
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String[] methods() {
      return new String[]{"getFluid", "getType", "setType", "getPower", "getInfo"};
   }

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
         case "setType":
            return this.setType(context, args);
         case "getPower":
            return this.getPower(context, args);
         case "getInfo":
            return this.getInfo(context, args);
         default:
            throw new NoSuchMethodException();
      }
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:output"};
   }

   @Override
   public String provideRORValue(String name) {
      return "VAL:output".equals(name) ? "" + (int)this.powerBuffer : null;
   }
}
