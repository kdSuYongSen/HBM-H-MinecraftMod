package com.hbm.tileentity.machine;

import api.hbm.energymk2.IEnergyProviderMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import api.hbm.tile.IInfoProviderEC;
import com.hbm.handler.CompatHandler;
import com.hbm.inventory.container.ContainerMachineLargeTurbine;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FT_Coolable;
import com.hbm.inventory.gui.GUIMachineLargeTurbine;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.Random;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityMachineLargeTurbine
   extends TileEntityMachineBase
   implements IEnergyProviderMK2,
   IFluidStandardTransceiverMK2,
   IGUIProvider,
   SimpleComponent,
   IInfoProviderEC,
   CompatHandler.OCComponent,
   IFluidCopiable {
   public long power;
   public FluidTank[] tanks;
   protected double[] info = new double[3];
   private boolean shouldTurn;
   public float rotor;
   public float lastRotor;
   public float fanAcceleration = 0.0F;
   private AudioWrapper audio;
   private float audioDesync;
   public static long maxPower = 100000000L;
   public static int inputTankSize = 512000;
   public static int outputTankSize = 10240000;
   public static double efficiency = 1.0;
   private boolean operational;
   protected TilePort.PortDef[] cachedPorts;

   public TileEntityMachineLargeTurbine() {
      super(7);
      this.tanks = new FluidTank[2];
      this.tanks[0] = new FluidTank(Fluids.STEAM, inputTankSize);
      this.tanks[1] = new FluidTank(Fluids.SPENTSTEAM, outputTankSize);
      Random rand = new Random();
      this.audioDesync = rand.nextFloat() * 0.05F;
   }

   @Override
   public String getName() {
      return "container.machineLargeTurbine";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPOFIFO();
         this.info = new double[3];
         this.tanks[0].setType(0, 1, this.slots);
         this.tanks[0].loadTank(2, 3, this.slots);
         this.power = Library.chargeItemsFromTE(this.slots, 4, this.power, maxPower);
         this.power = (long)(this.power * 0.95);
         FluidType in = this.tanks[0].getTankType();
         boolean valid = false;
         if (in.hasTrait(FT_Coolable.class)) {
            FT_Coolable trait = in.getTrait(FT_Coolable.class);
            double eff = trait.getEfficiency(FT_Coolable.CoolingType.TURBINE) * efficiency;
            if (eff > 0.0) {
               this.tanks[1].setTankType(trait.coolsTo);
               int inputOps = (int)Math.floor(this.tanks[0].getFill() / trait.amountReq);
               int outputOps = (this.tanks[1].getMaxFill() - this.tanks[1].getFill()) / trait.amountProduced;
               int cap = (int)Math.ceil(this.tanks[0].getFill() / trait.amountReq / 5.0F);
               int ops = Math.min(inputOps, Math.min(outputOps, cap));
               this.tanks[0].setFill(this.tanks[0].getFill() - ops * trait.amountReq);
               this.tanks[1].setFill(this.tanks[1].getFill() + ops * trait.amountProduced);
               this.power = (long)(this.power + ops * trait.heatEnergy * eff);
               this.info[0] = ops * trait.amountReq;
               this.info[1] = ops * trait.amountProduced;
               this.info[2] = ops * trait.heatEnergy * eff;
               valid = true;
               this.operational = ops > 0;
            }
         }

         if (!valid) {
            this.tanks[1].setTankType(Fluids.NONE);
         }

         if (this.power > maxPower) {
            this.power = maxPower;
         }

         this.tanks[1].unloadTank(5, 6, this.slots);
         this.networkPackNT(50);
      } else {
         this.lastRotor = this.rotor;
         this.rotor = this.rotor + this.fanAcceleration;
         if (this.rotor >= 360.0F) {
            this.rotor -= 360.0F;
            this.lastRotor -= 360.0F;
         }

         if (this.shouldTurn) {
            this.fanAcceleration = Math.max(0.0F, Math.min(15.0F, this.fanAcceleration = this.fanAcceleration + (0.075F + this.audioDesync)));
            if (this.audio == null) {
               this.audio = MainRegistry.proxy.getLoopedSound("hbm:block.largeTurbineRunning", this.xCoord, this.yCoord, this.zCoord, 1.0F, 10.0F, 1.0F, 20);
               this.audio.startSound();
            }

            float turbineSpeed = this.fanAcceleration / 15.0F;
            this.audio.updateVolume(this.getVolume(0.4F * turbineSpeed));
            this.audio.updatePitch(0.25F + 0.75F * turbineSpeed);
            this.audio.keepAlive();
         } else {
            this.fanAcceleration = Math.max(0.0F, Math.min(15.0F, this.fanAcceleration -= 0.1F));
            if (this.audio != null) {
               if (this.fanAcceleration > 0.0F) {
                  float turbineSpeed = this.fanAcceleration / 15.0F;
                  this.audio.updateVolume(this.getVolume(0.4F * turbineSpeed));
                  this.audio.updatePitch(0.25F + 0.75F * turbineSpeed);
               } else {
                  this.audio.stopSound();
                  this.audio = null;
               }
            }
         }
      }
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + rot.offsetX * 1, this.yCoord, this.zCoord + rot.offsetZ * 1, rot),
            TilePort.PortDef.make(this.xCoord - rot.offsetX * 1, this.yCoord, this.zCoord - rot.offsetZ * 1, rot.getOpposite()),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 1, this.yCoord, this.zCoord + dir.offsetZ * 1, dir)
         };
      }

      return this.cachedPorts;
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeBoolean(this.operational);
      this.tanks[0].serialize(buf);
      this.tanks[1].serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.shouldTurn = buf.readBoolean();
      this.tanks[0].deserialize(buf);
      this.tanks[1].deserialize(buf);
   }

   public long getPowerScaled(int i) {
      return this.power * i / maxPower;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.tanks[0].readFromNBT(nbt, "water");
      this.tanks[1].readFromNBT(nbt, "steam");
      this.power = nbt.getLong("power");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.tanks[0].writeToNBT(nbt, "water");
      this.tanks[1].writeToNBT(nbt, "steam");
      nbt.setLong("power", this.power);
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public void setPower(long i) {
      this.power = i;
   }

   @Override
   public long getMaxPower() {
      return maxPower;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tanks[1]};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[0]};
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
      return new Object[]{this.power};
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
         this.power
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
         case "getInfo":
            return this.getInfo(context, args);
         default:
            throw new NoSuchMethodException();
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineLargeTurbine(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineLargeTurbine(player.inventory, this);
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      data.setBoolean("active", this.info[1] > 0.0);
      data.setDouble("consumption", this.info[0]);
      data.setDouble("outputmb", this.info[1]);
      data.setDouble("output", this.info[2]);
   }
}
