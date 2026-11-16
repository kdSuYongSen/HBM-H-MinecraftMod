package com.hbm.tileentity.machine.fusion;

import api.hbm.energymk2.IEnergyProviderMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import api.hbm.redstoneoverradio.IRORValueProvider;
import com.google.gson.JsonObject;
import com.google.gson.stream.JsonWriter;
import com.hbm.handler.CompatHandler;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.tileentity.IConfigurableMachine;
import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.tileentity.TilePort;
import com.hbm.uninos.GenNode;
import com.hbm.uninos.UniNodespace;
import com.hbm.uninos.networkproviders.PlasmaNetworkProvider;
import com.hbm.util.fauxpointtwelve.BlockPos;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.io.IOException;
import li.cil.oc.api.machine.Arguments;
import li.cil.oc.api.machine.Callback;
import li.cil.oc.api.machine.Context;
import li.cil.oc.api.network.SimpleComponent;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityFusionMHDT
   extends TileEntityLoadedBase
   implements IEnergyProviderMK2,
   IFluidStandardTransceiverMK2,
   IFusionPowerReceiver,
   IConfigurableMachine,
   SimpleComponent,
   CompatHandler.OCComponent,
   IRORValueProvider {
   protected GenNode plasmaNode;
   public long plasmaEnergy;
   public long plasmaEnergySync;
   public long power;
   public float rotor;
   public float prevRotor;
   public float rotorSpeed;
   public static final float ROTOR_ACCELERATION = 0.125F;
   public static final double PLASMA_EFFICIENCY = 1.35;
   public static final int COOLANT_USE = 50;
   public static long MINIMUM_PLASMA = 5000000L;
   public FluidTank[] tanks;
   private AudioWrapper audio;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   @Override
   public String getConfigName() {
      return "mhd-turbine";
   }

   @Override
   public void readIfPresent(JsonObject obj) {
      MINIMUM_PLASMA = IConfigurableMachine.grab(obj, "L:minimumPlasma", MINIMUM_PLASMA);
   }

   @Override
   public void writeConfig(JsonWriter writer) throws IOException {
      writer.name("L:minimumPlasma").value(MINIMUM_PLASMA);
   }

   public TileEntityFusionMHDT() {
      this.tanks = new FluidTank[2];
      this.tanks[0] = new FluidTank(Fluids.PERFLUOROMETHYL_COLD, 4000);
      this.tanks[1] = new FluidTank(Fluids.PERFLUOROMETHYL, 4000);
   }

   public boolean hasMinimumPlasma() {
      return this.plasmaEnergy >= MINIMUM_PLASMA;
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPOFIFO();
         this.plasmaEnergySync = this.plasmaEnergy;
         if (this.isCool()) {
            this.power = (long)Math.floor(this.plasmaEnergy * 1.35);
            if (!this.hasMinimumPlasma()) {
               this.power /= 2L;
            }

            this.tanks[0].setFill(this.tanks[0].getFill() - 50);
            this.tanks[1].setFill(this.tanks[1].getFill() + 50);
         }

         if (this.plasmaNode == null || this.plasmaNode.expired) {
            ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getOpposite();
            this.plasmaNode = UniNodespace.getNode(
               this.worldObj, this.xCoord + dir.offsetX * 6, this.yCoord + 2, this.zCoord + dir.offsetZ * 6, PlasmaNetworkProvider.THE_PROVIDER
            );
            if (this.plasmaNode == null) {
               this.plasmaNode = new GenNode<>(
                     PlasmaNetworkProvider.THE_PROVIDER, new BlockPos(this.xCoord + dir.offsetX * 6, this.yCoord + 2, this.zCoord + dir.offsetZ * 6)
                  )
                  .setConnections(new DirPos(this.xCoord + dir.offsetX * 7, this.yCoord + 2, this.zCoord + dir.offsetZ * 7, dir));
               UniNodespace.createNode(this.worldObj, this.plasmaNode);
            }
         }

         if (this.plasmaNode != null && this.plasmaNode.hasValidNet()) {
            this.plasmaNode.net.addReceiver(this);
         }

         this.networkPackNT(150);
         this.plasmaEnergy = 0L;
      } else {
         if (this.plasmaEnergy > 0L && this.isCool()) {
            this.rotorSpeed += 0.125F;
         } else {
            this.rotorSpeed -= 0.125F;
         }

         this.rotorSpeed = MathHelper.clamp_float(this.rotorSpeed, 0.0F, this.hasMinimumPlasma() ? 15.0F : 10.0F);
         this.prevRotor = this.rotor;
         this.rotor = this.rotor + this.rotorSpeed;
         if (this.rotor >= 360.0F) {
            this.rotor -= 360.0F;
            this.prevRotor -= 360.0F;
         }

         if (this.rotorSpeed > 0.0F && MainRegistry.proxy.me().getDistanceSq(this.xCoord + 0.5, this.yCoord + 2.5, this.zCoord + 0.5) < 900.0) {
            float speed = this.rotorSpeed / 15.0F;
            if (this.audio == null) {
               this.audio = MainRegistry.proxy
                  .getLoopedSound(
                     "hbm:block.largeTurbineRunning", this.xCoord + 0.5F, this.yCoord + 1.5F, this.zCoord + 0.5F, this.getVolume(speed), 20.0F, speed, 20
                  );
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

   public boolean isCool() {
      return this.tanks[0].getFill() >= 50 && this.tanks[1].getFill() + 50 <= this.tanks[1].getMaxFill();
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 4 + rot.offsetX * 3, this.yCoord, this.zCoord + dir.offsetZ * 4 + rot.offsetZ * 3, rot),
            TilePort.PortDef.make(
               this.xCoord + dir.offsetX * 4 - rot.offsetX * 3, this.yCoord, this.zCoord + dir.offsetZ * 4 - rot.offsetZ * 3, rot.getOpposite()
            ),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 7, this.yCoord + 1, this.zCoord + dir.offsetZ * 7, dir)
         };
      }

      return this.cachedPorts;
   }

   @Override
   public boolean receivesFusionPower() {
      return true;
   }

   @Override
   public void receiveFusionPower(long fusionPower, double neutronPower, float r, float g, float b) {
      this.plasmaEnergy = fusionPower;
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.plasmaEnergySync);
      this.tanks[0].serialize(buf);
      this.tanks[1].serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.plasmaEnergy = buf.readLong();
      this.tanks[0].deserialize(buf);
      this.tanks[1].deserialize(buf);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.tanks[0].readFromNBT(nbt, "t0");
      this.tanks[1].readFromNBT(nbt, "t1");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      this.tanks[0].writeToNBT(nbt, "t0");
      this.tanks[1].writeToNBT(nbt, "t1");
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

      if (!this.worldObj.isRemote && this.plasmaNode != null) {
         UniNodespace.destroyNode(this.worldObj, this.plasmaNode);
      }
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
      return this.power;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[0]};
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tanks[1]};
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 7, this.yCoord, this.zCoord - 7, this.xCoord + 8, this.yCoord + 4, this.zCoord + 8);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_fusion_mhdt";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getEnergyInfo(Context context, Arguments args) {
      return new Object[]{this.power};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getPlasmaEnergy(Context context, Arguments args) {
      return new Object[]{this.plasmaEnergySync};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getCoolant(Context context, Arguments args) {
      return new Object[]{this.tanks[0].getFill(), this.tanks[0].getMaxFill(), this.tanks[1].getFill(), this.tanks[1].getMaxFill()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getInfo(Context context, Arguments args) {
      return new Object[]{
         this.power, this.plasmaEnergySync, this.tanks[0].getFill(), this.tanks[0].getMaxFill(), this.tanks[1].getFill(), this.tanks[1].getMaxFill()
      };
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String[] methods() {
      return new String[]{"getEnergyInfo", "getPlasmaEnergy", "getCoolant", "getInfo"};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public Object[] invoke(String method, Context context, Arguments args) throws Exception {
      switch (method) {
         case "getEnergyInfo":
            return this.getEnergyInfo(context, args);
         case "getPlasmaEnergy":
            return this.getPlasmaEnergy(context, args);
         case "getCoolant":
            return this.getCoolant(context, args);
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
      return "VAL:output".equals(name) ? "" + this.power : null;
   }
}
