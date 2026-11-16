package com.hbm.tileentity.machine.fusion;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardReceiverMK2;
import api.hbm.redstoneoverradio.IRORInteractive;
import api.hbm.redstoneoverradio.IRORValueProvider;
import com.hbm.handler.CompatHandler;
import com.hbm.interfaces.IControlReceiver;
import com.hbm.inventory.container.ContainerFusionKlystron;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIFusionKlystron;
import com.hbm.lib.Library;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.uninos.GenNode;
import com.hbm.uninos.UniNodespace;
import com.hbm.uninos.networkproviders.KlystronNetwork;
import com.hbm.uninos.networkproviders.KlystronNetworkProvider;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityFusionKlystron
   extends TileEntityMachineBase
   implements IEnergyReceiverMK2,
   IFluidStandardReceiverMK2,
   IControlReceiver,
   IGUIProvider,
   SimpleComponent,
   CompatHandler.OCComponent,
   IRORValueProvider,
   IRORInteractive {
   protected GenNode klystronNode;
   public static final long MAX_OUTPUT = 1000000L;
   public static final int AIR_CONSUMPTION = 2500;
   public long outputTarget;
   public long output;
   public long power;
   public long maxPower;
   public float fan;
   public float prevFan;
   public float fanSpeed;
   public static final float FAN_ACCELERATION = 0.125F;
   public FluidTank compair;
   private AudioWrapper audio;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityFusionKlystron() {
      super(1);
      this.compair = new FluidTank(Fluids.AIR, 150000);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 3, this.yCoord + 2, this.zCoord + dir.offsetZ * 3, dir),
            TilePort.PortDef.make(this.xCoord + rot.offsetX * 2, this.yCoord, this.zCoord + rot.offsetZ * 2, rot),
            TilePort.PortDef.make(this.xCoord - rot.offsetX * 2, this.yCoord, this.zCoord - rot.offsetZ * 2, rot.getOpposite())
         };
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.fusionKlystron";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         this.maxPower = Math.max(1000000L, this.outputTarget * 100L);
         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, this.maxPower);
         this.output = 0L;
         double powerFactor = TileEntityFusionTorus.getSpeedScaled(this.maxPower, this.power);
         double airFactor = TileEntityFusionTorus.getSpeedScaled(this.compair.getMaxFill(), this.compair.getFill());
         double factor = Math.min(powerFactor, airFactor);
         long powerReq = (long)Math.ceil(this.outputTarget * factor);
         int airReq = (int)Math.ceil(2500.0 * factor);
         if (this.outputTarget > 0L && this.power >= powerReq && this.compair.getFill() >= airReq) {
            this.output = powerReq;
            this.power -= powerReq;
            this.compair.setFill(this.compair.getFill() - airReq);
         }

         if (this.output < this.outputTarget / 50L) {
            this.output = 0L;
         }

         this.klystronNode = handleKNode(this.klystronNode, this);
         provideKyU(this.klystronNode, this.output);
         this.networkPackNT(100);
      } else {
         double mult = TileEntityFusionTorus.getSpeedScaled(this.outputTarget, this.output);
         if (this.output > 0L) {
            this.fanSpeed = (float)(this.fanSpeed + 0.125 * mult);
         } else {
            this.fanSpeed -= 0.125F;
         }

         this.fanSpeed = MathHelper.clamp_float(this.fanSpeed, 0.0F, 5.0F * (float)mult);
         this.prevFan = this.fan;
         this.fan = this.fan + this.fanSpeed;
         if (this.fan >= 360.0F) {
            this.fan -= 360.0F;
            this.prevFan -= 360.0F;
         }

         if (this.fanSpeed > 0.0F && MainRegistry.proxy.me().getDistanceSq(this.xCoord + 0.5, this.yCoord + 2.5, this.zCoord + 0.5) < 900.0) {
            float speed = this.fanSpeed / 5.0F;
            if (this.audio == null) {
               this.audio = MainRegistry.proxy
                  .getLoopedSound("hbm:block.fel", this.xCoord + 0.5F, this.yCoord + 2.5F, this.zCoord + 0.5F, this.getVolume(speed), 15.0F, speed, 20);
               this.audio.startSound();
            } else {
               this.audio.updateVolume(this.getVolume(speed));
               this.audio.updatePitch(speed);
               this.audio.keepAlive();
            }
         } else if (this.audio != null) {
            if (this.audio.isPlaying()) {
               this.audio.stopSound();
            }

            this.audio = null;
         }
      }
   }

   public static GenNode handleKNode(GenNode klystronNode, TileEntity that) {
      World worldObj = that.getWorldObj();
      int xCoord = that.xCoord;
      int yCoord = that.yCoord;
      int zCoord = that.zCoord;
      if (klystronNode == null || klystronNode.expired) {
         ForgeDirection dir = ForgeDirection.getOrientation(that.getBlockMetadata() - 10).getOpposite();
         klystronNode = UniNodespace.getNode(worldObj, xCoord + dir.offsetX * 4, yCoord + 2, zCoord + dir.offsetZ * 4, KlystronNetworkProvider.THE_PROVIDER);
         if (klystronNode == null) {
            klystronNode = new GenNode<>(KlystronNetworkProvider.THE_PROVIDER, new BlockPos(xCoord + dir.offsetX * 4, yCoord + 2, zCoord + dir.offsetZ * 4))
               .setConnections(new DirPos(xCoord + dir.offsetX * 5, yCoord + 2, zCoord + dir.offsetZ * 5, dir));
            UniNodespace.createNode(worldObj, klystronNode);
         }
      }

      if (klystronNode.net != null) {
         klystronNode.net.addProvider(that);
      }

      return klystronNode;
   }

   public static boolean provideKyU(GenNode klystronNode, long output) {
      boolean connected = false;
      if (klystronNode != null && klystronNode.net != null) {
         KlystronNetwork net = (KlystronNetwork)klystronNode.net;

         for (Object o : net.receiverEntries) {
            if (o instanceof TileEntityFusionTorus) {
               TileEntityFusionTorus torus = (TileEntityFusionTorus)o;
               if (torus.isLoaded() && !torus.isInvalid()) {
                  torus.klystronEnergy += output;
                  connected = true;
                  break;
               }
            }
         }
      }

      return connected;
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

      if (!this.worldObj.isRemote && this.klystronNode != null) {
         UniNodespace.destroyNode(this.worldObj, this.klystronNode);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      buf.writeLong(this.maxPower);
      buf.writeLong(this.outputTarget);
      buf.writeLong(this.output);
      this.compair.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.maxPower = buf.readLong();
      this.outputTarget = buf.readLong();
      this.output = buf.readLong();
      this.compair.deserialize(buf);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.maxPower = nbt.getLong("maxPower");
      this.outputTarget = nbt.getLong("outputTarget");
      this.compair.readFromNBT(nbt, "t");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      nbt.setLong("maxPower", this.maxPower);
      nbt.setLong("outputTarget", this.outputTarget);
      this.compair.writeToNBT(nbt, "t");
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      return slot == 0;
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
      return this.maxPower;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.compair};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.compair};
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerFusionKlystron(player.inventory, this);
   }

   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIFusionKlystron(player.inventory, this);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 4, this.yCoord, this.zCoord - 4, this.xCoord + 5, this.yCoord + 5, this.zCoord + 5);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Override
   public boolean hasPermission(EntityPlayer player) {
      return player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 2.5, this.zCoord + 0.5) < 400.0;
   }

   @Override
   public void receiveControl(EntityPlayer player, NBTTagCompound data) {
      if (data.hasKey("amount")) {
         this.outputTarget = data.getLong("amount");
         if (this.outputTarget < 0L) {
            this.outputTarget = 0L;
         }

         if (this.outputTarget > 1000000L) {
            this.outputTarget = 1000000L;
         }
      }
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_fusion_klystron";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getEnergyInfo(Context context, Arguments args) {
      return new Object[]{this.getPower(), this.getMaxPower()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getAir(Context context, Arguments args) {
      return new Object[]{this.compair.getFill(), this.compair.getMaxFill()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getOutput(Context context, Arguments args) {
      return new Object[]{this.output, this.outputTarget};
   }

   @Callback(
      direct = true,
      limit = 4
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] setOutput(Context context, Arguments args) {
      this.outputTarget = (long)MathHelper.clamp_double(args.checkDouble(0), 0.0, 1000000.0);
      return new Object[0];
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getInfo(Context context, Arguments args) {
      return new Object[]{this.getPower(), this.getMaxPower(), this.compair.getFill(), this.compair.getMaxFill(), this.output, this.outputTarget};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String[] methods() {
      return new String[]{"getEnergyInfo", "getAir", "getOutput", "setOutput", "getInfo"};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public Object[] invoke(String method, Context context, Arguments args) throws Exception {
      switch (method) {
         case "getEnergyInfo":
            return this.getEnergyInfo(context, args);
         case "getAir":
            return this.getAir(context, args);
         case "getOutput":
            return this.getOutput(context, args);
         case "setOutput":
            return this.setOutput(context, args);
         case "getInfo":
            return this.getInfo(context, args);
         default:
            throw new NoSuchMethodException();
      }
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:output", "VAL:target", "FUN:settarget!target"};
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:output".equals(name)) {
         return "" + this.output;
      } else {
         return "VAL:target".equals(name) ? "" + this.outputTarget : null;
      }
   }

   @Override
   public String runRORFunction(String name, String[] params) {
      if ("FUN:settarget".equals(name) && params.length == 1) {
         this.outputTarget = IRORInteractive.parseInt(params[0], 0, 1000000);
         return null;
      } else {
         return null;
      }
   }
}
