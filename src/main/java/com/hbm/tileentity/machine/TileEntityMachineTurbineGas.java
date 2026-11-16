package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyProviderMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import api.hbm.tile.IInfoProviderEC;
import com.hbm.handler.CompatHandler;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerMachineTurbineGas;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FT_Combustible;
import com.hbm.inventory.fluid.trait.FluidTrait;
import com.hbm.inventory.gui.GUIMachineTurbineGas;
import com.hbm.items.machine.IItemFluidIdentifier;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachinePolluting;
import com.hbm.tileentity.TilePort;
import com.hbm.util.BobMathUtil;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.HashMap;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityMachineTurbineGas
   extends TileEntityMachinePolluting
   implements IFluidStandardTransceiverMK2,
   IEnergyProviderMK2,
   IControlReceiver,
   IGUIProvider,
   SimpleComponent,
   IInfoProviderEC,
   CompatHandler.OCComponent,
   IFluidCopiable,
   IRORValueProvider,
   IRORInteractive {
   public long power;
   public static final long maxPower = 1000000L;
   public int rpm;
   public int temp;
   public int rpmIdle = 10;
   public int tempIdle = 300;
   public int powerSliderPos;
   public int throttle;
   public boolean autoMode;
   public int state = 0;
   public int counter = 0;
   public int instantPowerOutput;
   public double waterToBoil;
   public FluidTank[] tanks;
   private AudioWrapper audio;
   public static HashMap<FluidType, Double> fuelMaxCons = new HashMap<>();
   private long powerBeforeNet;
   protected TilePort.PortDef[] cachedPowerPorts;
   protected TilePort.PortDef[] cachedPorts;
   int rpmLast;
   int tempLast;
   double fuelToConsume;
   AxisAlignedBB bb = null;

   public TileEntityMachineTurbineGas() {
      super(2, 150);
      this.tanks = new FluidTank[4];
      this.tanks[0] = new FluidTank(Fluids.GAS, 100000);
      this.tanks[1] = new FluidTank(Fluids.LUBRICANT, 16000);
      this.tanks[2] = new FluidTank(Fluids.WATER, 16000);
      this.tanks[3] = new FluidTank(Fluids.HOTSTEAM, 160000);
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupPowerPorts(this.getPowerPorts());
         this.setupFluidPorts(this.getPorts());
         this.updatePortPOFIFO();
         this.waterToBoil = 0.0;
         this.throttle = this.powerSliderPos * 100 / 60;
         if (this.slots[1] != null && this.slots[1].getItem() instanceof IItemFluidIdentifier) {
            FluidType fluid = ((IItemFluidIdentifier)this.slots[1].getItem()).getType(this.worldObj, this.xCoord, this.yCoord, this.zCoord, this.slots[1]);
            if (fluid.hasTrait(FT_Combustible.class) && fluid.getTrait(FT_Combustible.class).getGrade() == FT_Combustible.FuelGrade.GAS) {
               this.tanks[0].setTankType(fluid);
            }
         }

         if (this.autoMode) {
            int powerSliderTarget;
            if (this.tanks[0].getFill() * 10 > this.tanks[0].getMaxFill()) {
               powerSliderTarget = 60 - (int)(60L * this.power / 1000000L);
            } else {
               powerSliderTarget = (int)(this.tanks[0].getFill() * 1.0E-4 * (60 - (int)(60L * this.power / 1000000L)));
            }

            if (powerSliderTarget > this.powerSliderPos) {
               this.powerSliderPos++;
            } else if (powerSliderTarget < this.powerSliderPos) {
               this.powerSliderPos--;
            }
         }

         switch (this.state) {
            case -1:
               this.stopIfNotReady();
               this.startup();
               break;
            case 0:
               this.shutdown();
               break;
            case 1:
               this.stopIfNotReady();
               this.run();
         }

         this.powerBeforeNet = Math.min(this.power, 1000000L);
         this.power = Library.chargeItemsFromTE(this.slots, 0, this.power, 1000000L);
         if (this.power > 1000000L) {
            this.power = 1000000L;
         }

         this.networkPackNT(150);
      } else if (this.rpm >= 10 && this.state != -1) {
         if (this.audio == null) {
            this.audio = MainRegistry.proxy
               .getLoopedSound("hbm:block.turbinegasRunning", this.xCoord, this.yCoord, this.zCoord, this.getVolume(1.0F), 20.0F, 2.0F, 20);
            this.audio.startSound();
         } else if (!this.audio.isPlaying()) {
            this.audio.stopSound();
            this.audio = MainRegistry.proxy
               .getLoopedSound("hbm:block.turbinegasRunning", this.xCoord, this.yCoord, this.zCoord, this.getVolume(1.0F), 20.0F, 2.0F, 20);
            this.audio.startSound();
         }

         this.audio.updatePitch((float)(0.55 + 0.1 * this.rpm / 10.0));
         this.audio.updateVolume(this.getVolume(2.0F));
         this.audio.keepAlive();
      } else if (this.audio != null) {
         this.audio.stopSound();
         this.audio = null;
      }
   }

   public TilePort.PortDef[] getPowerPorts() {
      if (this.cachedPowerPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.cachedPowerPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + rot.offsetX * 4, this.yCoord + 1, this.zCoord + rot.offsetZ * 4, rot)
         };
      }

      return this.cachedPowerPorts;
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord - dir.offsetX * 1 + rot.offsetX, this.yCoord, this.zCoord - dir.offsetZ * 1 + rot.offsetZ, dir.getOpposite()),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 1 + rot.offsetX, this.yCoord, this.zCoord + dir.offsetZ * 1 + rot.offsetZ, dir),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 1 + rot.offsetX * -4, this.yCoord, this.zCoord - dir.offsetZ * 1 + rot.offsetZ * -4, dir.getOpposite()
            ),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 1 + rot.offsetX * -4, this.yCoord, this.zCoord + dir.offsetZ * 1 + rot.offsetZ * -4, dir),
            TilePort.PortDef.make(this.xCoord - rot.offsetX * 5, this.yCoord + 1, this.zCoord - rot.offsetZ * 5, rot.getOpposite())
         };
      }

      return this.cachedPorts;
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.powerBeforeNet);
      buf.writeInt(this.rpm);
      buf.writeInt(this.temp);
      buf.writeInt(this.state);
      buf.writeBoolean(this.autoMode);
      buf.writeInt(this.throttle);
      buf.writeInt(this.powerSliderPos);
      if (this.state != 1) {
         buf.writeInt(this.counter);
      } else {
         buf.writeInt(this.instantPowerOutput);
      }

      this.tanks[0].serialize(buf);
      this.tanks[1].serialize(buf);
      this.tanks[2].serialize(buf);
      this.tanks[3].serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.rpm = buf.readInt();
      this.temp = buf.readInt();
      this.state = buf.readInt();
      this.autoMode = buf.readBoolean();
      this.throttle = buf.readInt();
      this.powerSliderPos = buf.readInt();
      if (this.state != 1) {
         this.counter = buf.readInt();
      } else {
         this.instantPowerOutput = buf.readInt();
      }

      this.tanks[0].deserialize(buf);
      this.tanks[1].deserialize(buf);
      this.tanks[2].deserialize(buf);
      this.tanks[3].deserialize(buf);
   }

   private void stopIfNotReady() {
      if (this.tanks[0].getFill() == 0 || this.tanks[1].getFill() == 0) {
         this.state = 0;
      }

      if (!this.hasAcceptableFuel()) {
         this.state = 0;
      }
   }

   public boolean hasAcceptableFuel() {
      return this.tanks[0].getTankType().hasTrait(FT_Combustible.class)
         ? this.tanks[0].getTankType().getTrait(FT_Combustible.class).getGrade() == FT_Combustible.FuelGrade.GAS
         : false;
   }

   private void startup() {
      this.counter++;
      if (this.counter <= 20) {
         this.rpm = 5 * this.counter;
      } else if (this.counter > 20 && this.counter <= 40) {
         this.rpm = 100 - 5 * (this.counter - 20);
      } else if (this.counter > 50) {
         this.rpm = this.rpmIdle * (this.counter - 50) / 530;
         this.temp = this.tempIdle * (this.counter - 50) / 530;
      }

      if (this.counter == 50) {
         this.worldObj.playSoundEffect(this.xCoord, this.yCoord + 2, this.zCoord, "hbm:block.turbinegasStartup", this.getVolume(1.0F), 1.0F);
      }

      if (this.counter == 580) {
         this.counter = 225;
         this.state = 1;
      }
   }

   private void shutdown() {
      this.autoMode = false;
      this.instantPowerOutput = 0;
      if (this.powerSliderPos > 0) {
         this.powerSliderPos--;
      }

      if (this.rpm <= 10 && this.counter > 0) {
         if (this.counter == 225) {
            this.worldObj.playSoundEffect(this.xCoord, this.yCoord + 2, this.zCoord, "hbm:block.turbinegasShutdown", this.getVolume(1.0F), 1.0F);
            this.rpmLast = this.rpm;
            this.tempLast = this.temp;
         }

         this.counter--;
         this.rpm = this.rpmLast * this.counter / 225;
         this.temp = this.tempLast * this.counter / 225;
      } else if (this.rpm > 11) {
         this.counter = 42069;
         this.rpm--;
      } else if (this.rpm == 11) {
         this.counter = 225;
         this.rpm--;
      }
   }

   protected int getFluidBurnTemp(FluidType type) {
      double dFuel = type.hasTrait(FT_Combustible.class) ? type.getTrait(FT_Combustible.class).getCombustionEnergy() : 0.0;
      return (int)Math.floor(800.0 - Math.pow(Math.E, -dFuel / 100000.0) * 300.0);
   }

   private void run() {
      if ((int)(this.throttle * 0.9) > this.rpm - this.rpmIdle) {
         if (this.worldObj.getTotalWorldTime() % 5L == 0L) {
            this.rpm++;
         }
      } else if ((int)(this.throttle * 0.9) < this.rpm - this.rpmIdle && this.worldObj.getTotalWorldTime() % 2L == 0L) {
         this.rpm--;
      }

      int maxTemp = this.getFluidBurnTemp(this.tanks[0].getTankType());
      if (this.throttle * 5 * (maxTemp - this.tempIdle) / 500 > this.temp - this.tempIdle) {
         if (this.worldObj.getTotalWorldTime() % 2L == 0L) {
            this.temp++;
         }
      } else if (this.throttle * 5 * (maxTemp - this.tempIdle) / 500 < this.temp - this.tempIdle && this.worldObj.getTotalWorldTime() % 2L == 0L) {
         this.temp--;
      }

      double consumption = fuelMaxCons.getOrDefault(this.tanks[0].getTankType(), 5.0);
      this.makePower(consumption, this.throttle);
   }

   private void makePower(double consMax, int throttle) {
      double idleConsumption = consMax * 0.05;
      double consumption = idleConsumption + consMax * throttle / 100.0;
      if (this.worldObj.getTotalWorldTime() % 5L == 0L) {
         super.pollute(this.tanks[0].getTankType(), FluidTrait.FluidReleaseType.BURN, (float)consumption * 0.5F);
      }

      this.fuelToConsume += consumption;
      this.tanks[0].setFill(this.tanks[0].getFill() - (int)Math.floor(this.fuelToConsume));
      this.fuelToConsume = this.fuelToConsume - (int)Math.floor(this.fuelToConsume);
      if (this.worldObj.getTotalWorldTime() % 10L == 0L) {
         this.tanks[1].setFill(this.tanks[1].getFill() - 1);
      }

      if (this.tanks[0].getFill() < 0) {
         this.tanks[0].setFill(0);
         this.state = 0;
      }

      if (this.tanks[1].getFill() < 0) {
         this.tanks[1].setFill(0);
         this.state = 0;
      }

      long energy = 0L;
      if (this.tanks[0].getTankType().hasTrait(FT_Combustible.class)) {
         energy = this.tanks[0].getTankType().getTrait(FT_Combustible.class).getCombustionEnergy() / 1000L;
      }

      int rpmEff = this.rpm - this.rpmIdle;
      if (this.instantPowerOutput < consMax * energy * rpmEff / 90.0) {
         this.instantPowerOutput = (int)(this.instantPowerOutput + Math.random() * 0.005 * consMax * energy);
         if (this.instantPowerOutput > consMax * energy * rpmEff / 90.0) {
            this.instantPowerOutput = (int)(consMax * energy * rpmEff / 90.0);
         }
      } else if (this.instantPowerOutput > consMax * energy * rpmEff / 90.0) {
         this.instantPowerOutput = (int)(this.instantPowerOutput - Math.random() * 0.011 * consMax * energy);
         if (this.instantPowerOutput < consMax * energy * rpmEff / 90.0) {
            this.instantPowerOutput = (int)(consMax * energy * rpmEff / 90.0);
         }
      }

      this.power = this.power + this.instantPowerOutput;
      double waterPerTick = consMax * energy * (this.temp - this.tempIdle) / 220000.0;
      this.waterToBoil = waterPerTick;
      int heatCycles = (int)Math.floor(this.waterToBoil);
      int waterCycles = this.tanks[2].getFill();
      int steamCycles = (this.tanks[3].getMaxFill() - this.tanks[3].getFill()) / 10;
      int cycles = BobMathUtil.min(heatCycles, waterCycles, steamCycles);
      this.tanks[2].setFill(this.tanks[2].getFill() - cycles);
      this.tanks[3].setFill(this.tanks[3].getFill() + cycles * 10);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.tanks[0].readFromNBT(nbt, "gas");
      this.tanks[1].readFromNBT(nbt, "lube");
      this.tanks[2].readFromNBT(nbt, "water");
      this.tanks[3].readFromNBT(nbt, "densesteam");
      this.autoMode = nbt.getBoolean("automode");
      this.power = nbt.getLong("power");
      this.state = nbt.getInteger("state");
      this.rpm = nbt.getInteger("rpm");
      this.temp = nbt.getInteger("temperature");
      this.powerSliderPos = nbt.getInteger("slidPos");
      this.instantPowerOutput = nbt.getInteger("instPwr");
      this.counter = nbt.getInteger("counter");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.tanks[0].writeToNBT(nbt, "gas");
      this.tanks[1].writeToNBT(nbt, "lube");
      this.tanks[2].writeToNBT(nbt, "water");
      this.tanks[3].writeToNBT(nbt, "densesteam");
      nbt.setBoolean("automode", this.autoMode);
      nbt.setLong("power", this.power);
      if (this.state == 1) {
         nbt.setInteger("state", this.state);
         nbt.setInteger("rpm", this.rpm);
         nbt.setInteger("temperature", this.temp);
         nbt.setInteger("slidPos", this.powerSliderPos);
         nbt.setInteger("instPwr", this.instantPowerOutput);
         nbt.setInteger("counter", 225);
      } else {
         nbt.setInteger("state", 0);
         nbt.setInteger("rpm", 0);
         nbt.setInteger("temperature", 20);
         nbt.setInteger("slidPos", 0);
         nbt.setInteger("instpwr", 0);
         nbt.setInteger("counter", 0);
      }
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("slidPos")) {
         this.powerSliderPos = data.getInteger("slidPos");
      }

      if (data.hasKey("autoMode")) {
         this.autoMode = data.getBoolean("autoMode");
      }

      if (data.hasKey("state")) {
         this.state = data.getInteger("state");
      }

      this.markDirty();
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return Vec3.createVectorHelper(this.xCoord - player.posX, this.yCoord - player.posY, this.zCoord - player.posZ).lengthVector() < 25.0;
   }

   @Override
   public void onChunkUnload() {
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
   public void setPower(long power) {
      this.power = power;
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public long getMaxPower() {
      return 1000000L;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 5, this.yCoord, this.zCoord - 5, this.xCoord + 6, this.yCoord + 3, this.zCoord + 6);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public String getName() {
      return "container.turbinegas";
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[0], this.tanks[1], this.tanks[2]};
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tanks[3], this.smoke, this.smoke_leaded, this.smoke_poison};
   }

   @Override
   public boolean canConnect(ForgeDirection dir) {
      return dir != ForgeDirection.DOWN;
   }

   @Override
   public boolean canConnect(FluidType type, ForgeDirection dir) {
      return dir != ForgeDirection.DOWN;
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_gas_turbine";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getFluid(Context context, Arguments args) {
      return new Object[]{
         this.tanks[0].getFill(),
         this.tanks[0].getMaxFill(),
         this.tanks[1].getFill(),
         this.tanks[1].getMaxFill(),
         this.tanks[2].getFill(),
         this.tanks[2].getMaxFill(),
         this.tanks[3].getFill(),
         this.tanks[3].getMaxFill()
      };
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getType(Context context, Arguments args) {
      return new Object[]{this.tanks[0].getTankType().getName()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getPower(Context context, Arguments args) {
      return new Object[]{this.power};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getThrottle(Context context, Arguments args) {
      return new Object[]{this.throttle};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getState(Context context, Arguments args) {
      return new Object[]{this.state};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getAuto(Context context, Arguments args) {
      return new Object[]{this.autoMode};
   }

   @Callback(
      direct = true,
      limit = 4
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setThrottle(Context context, Arguments args) {
      double input = args.checkInteger(0) * 60.0 / 100.0;
      if (!(input < 0.0) && !(input > 100.0)) {
         this.powerSliderPos = (int)input;
         return new Object[]{true};
      } else {
         return new Object[]{null, "Input out of range."};
      }
   }

   @Callback(
      direct = true,
      limit = 4
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setAuto(Context context, Arguments args) {
      this.autoMode = args.checkBoolean(0);
      return new Object[0];
   }

   @Callback(
      direct = true,
      limit = 4
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] start(Context context, Arguments args) {
      if (this.state == 0) {
         this.state = -1;
      }

      return new Object[0];
   }

   @Callback(
      direct = true,
      limit = 4
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] stop(Context context, Arguments args) {
      if (this.state == 1) {
         this.state = 0;
      }

      return new Object[0];
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getInfo(Context context, Arguments args) {
      return new Object[]{
         this.throttle,
         this.state,
         this.tanks[0].getFill(),
         this.tanks[0].getMaxFill(),
         this.tanks[1].getFill(),
         this.tanks[1].getMaxFill(),
         this.tanks[2].getFill(),
         this.tanks[2].getMaxFill(),
         this.tanks[3].getFill(),
         this.tanks[3].getMaxFill()
      };
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String[] methods() {
      return new String[]{"getFluid", "getType", "getPower", "getThrottle", "getState", "getAuto", "setThrottle", "setAuto", "start", "stop", "getInfo"};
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
         case "getPower":
            return this.getPower(context, args);
         case "getThrottle":
            return this.getThrottle(context, args);
         case "getState":
            return this.getState(context, args);
         case "getAuto":
            return this.getAuto(context, args);
         case "setThrottle":
            return this.setThrottle(context, args);
         case "setAuto":
            return this.setAuto(context, args);
         case "start":
            return this.start(context, args);
         case "stop":
            return this.stop(context, args);
         case "getInfo":
            return this.getInfo(context, args);
         default:
            throw new NoSuchMethodException();
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineTurbineGas(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineTurbineGas(player.inventory, this);
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      data.setBoolean("active", this.state == 1);
      data.setDouble("heat", Math.max(20.0, (double)this.temp));
      data.setDouble("turbine", this.powerSliderPos * 100.0 / 60.0);
      data.setInteger("speed", this.rpm);
      data.setDouble("output", this.instantPowerOutput);
      data.setDouble("consumption", this.waterToBoil);
      data.setDouble("outputmb", this.waterToBoil * 10.0);
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{
         "VAL:turbinepercent",
         "VAL:turbinespeed",
         "VAL:output",
         "VAL:state",
         "VAL:automode",
         "VAL:temp",
         "VAL:power",
         "VAL:fuel",
         "VAL:lubricant",
         "VAL:water",
         "VAL:steam",
         "FUN:setauto!auto",
         "FUN:setthrottle!percent",
         "FUN:setstate!state"
      };
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:turbinepercent".equals(name)) {
         return "" + (int)(this.powerSliderPos * 100.0 / 60.0);
      } else if ("VAL:turbinespeed".equals(name)) {
         return "" + this.rpm;
      } else if ("VAL:output".equals(name)) {
         return "" + this.instantPowerOutput * 20;
      } else if ("VAL:state".equals(name)) {
         return "" + this.state;
      } else if ("VAL:automode".equals(name)) {
         return "" + (this.autoMode ? 1 : 0);
      } else if ("VAL:temp".equals(name)) {
         return "" + this.temp;
      } else if ("VAL:power".equals(name)) {
         return "" + this.power;
      } else if ("VAL:fuel".equals(name)) {
         return "" + this.tanks[0].getFill();
      } else if ("VAL:lubricant".equals(name)) {
         return "" + this.tanks[1].getFill();
      } else if ("VAL:water".equals(name)) {
         return "" + this.tanks[2].getFill();
      } else {
         return "VAL:steam".equals(name) ? "" + this.tanks[3].getFill() : null;
      }
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if ("FUN:setauto".equals(name) && params.length > 0) {
         try {
            int val = Integer.parseInt(params[0]);
            this.autoMode = val == 1;
            this.markDirty();
         } catch (NumberFormatException var4) {
         }

         return null;
      } else if ("FUN:setthrottle".equals(name) && params.length > 0) {
         try {
            int percent = Integer.parseInt(params[0]);
            if (percent < 0) {
               percent = 0;
            }

            if (percent > 100) {
               percent = 100;
            }

            this.powerSliderPos = percent * 60 / 100;
            this.markDirty();
         } catch (NumberFormatException var5) {
         }

         return null;
      } else if ("FUN:setstate".equals(name) && params.length > 0) {
         try {
            int newState = Integer.parseInt(params[0]);
            if (newState == 1) {
               if (this.state == 0) {
                  this.state = -1;
               }
            } else if (newState == 0 && this.state == 1) {
               this.state = 0;
            }

            this.markDirty();
         } catch (NumberFormatException var6) {
         }

         return null;
      } else {
         return null;
      }
   }

   static {
      fuelMaxCons.put(Fluids.GAS, 50.0);
      fuelMaxCons.put(Fluids.SYNGAS, 10.0);
      fuelMaxCons.put(Fluids.OXYHYDROGEN, 100.0);
      fuelMaxCons.put(Fluids.REFORMGAS, 5.0);
   }
}
