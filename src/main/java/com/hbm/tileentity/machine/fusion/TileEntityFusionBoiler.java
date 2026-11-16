package com.hbm.tileentity.machine.fusion;

import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import com.hbm.handler.CompatHandler;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FT_Heatable;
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
public class TileEntityFusionBoiler
   extends TileEntityLoadedBase
   implements IFluidStandardTransceiverMK2,
   IFusionPowerReceiver,
   SimpleComponent,
   CompatHandler.OCComponent {
   protected GenNode plasmaNode;
   public long plasmaEnergy;
   public long plasmaEnergySync;
   public FluidTank[] tanks;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityFusionBoiler() {
      this.tanks = new FluidTank[2];
      this.tanks[0] = new FluidTank(Fluids.WATER, 32000);
      this.tanks[1] = new FluidTank(Fluids.SUPERHOTSTEAM, 32000);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord - dir.offsetX * 1 + rot.offsetX * 1, this.yCoord, this.zCoord - dir.offsetZ * 1 + rot.offsetZ * 1, rot),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 1 - rot.offsetX * 1, this.yCoord, this.zCoord - dir.offsetZ * 1 - rot.offsetZ * 1, rot.getOpposite()
            ),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 2 + rot.offsetX * 1, this.yCoord, this.zCoord + dir.offsetZ * 2 + rot.offsetZ * 1, rot),
            TilePort.PortDef.make(
               this.xCoord + dir.offsetX * 2 - rot.offsetX * 1, this.yCoord, this.zCoord + dir.offsetZ * 2 - rot.offsetZ * 1, rot.getOpposite()
            )
         };
      }

      return this.cachedPorts;
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupFluidPorts(this.getPorts());
         this.updatePortFIFO();
         this.plasmaEnergySync = this.plasmaEnergy;
         this.plasmaEnergy = 0L;
         if (this.plasmaNode == null || this.plasmaNode.expired) {
            ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getOpposite();
            this.plasmaNode = UniNodespace.getNode(
               this.worldObj, this.xCoord + dir.offsetX * 4, this.yCoord + 2, this.zCoord + dir.offsetZ * 4, PlasmaNetworkProvider.THE_PROVIDER
            );
            if (this.plasmaNode == null) {
               this.plasmaNode = new GenNode<>(
                     PlasmaNetworkProvider.THE_PROVIDER, new BlockPos(this.xCoord + dir.offsetX * 4, this.yCoord + 2, this.zCoord + dir.offsetZ * 4)
                  )
                  .setConnections(new DirPos(this.xCoord + dir.offsetX * 5, this.yCoord + 2, this.zCoord + dir.offsetZ * 5, dir));
               UniNodespace.createNode(this.worldObj, this.plasmaNode);
            }
         }

         if (this.plasmaNode != null && this.plasmaNode.hasValidNet()) {
            this.plasmaNode.net.addReceiver(this);
         }

         this.networkPackNT(50);
      }
   }

   @Override
   public boolean receivesFusionPower() {
      return true;
   }

   @Override
   public void receiveFusionPower(long fusionPower, double neutronPower, float r, float g, float b) {
      this.plasmaEnergy = fusionPower;
      int waterCycles = Math.min(this.tanks[0].getFill(), this.tanks[1].getMaxFill() - this.tanks[1].getFill());
      int steamCycles = (int)Math.min(fusionPower / this.tanks[0].getTankType().getTrait(FT_Heatable.class).getFirstStep().heatReq, (long)waterCycles);
      if (steamCycles > 0) {
         this.tanks[0].setFill(this.tanks[0].getFill() - steamCycles);
         this.tanks[1].setFill(this.tanks[1].getFill() + steamCycles);
         if (this.worldObj.rand.nextInt(200) == 0) {
            this.worldObj.playSoundEffect(this.xCoord + 0.5, this.yCoord + 2, this.zCoord + 0.5, "hbm:block.boilerGroan", 2.5F, 1.0F);
         }
      }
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
   public void invalidate() {
      super.invalidate();
      if (!this.worldObj.isRemote && this.plasmaNode != null) {
         UniNodespace.destroyNode(this.worldObj, this.plasmaNode);
      }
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
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 4, this.yCoord, this.zCoord - 4, this.xCoord + 5, this.yCoord + 4, this.zCoord + 5);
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
      return "ntm_fusion_boiler";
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
   public Object[] getFluid(Context context, Arguments args) {
      return new Object[]{this.tanks[0].getFill(), this.tanks[0].getMaxFill(), this.tanks[1].getFill(), this.tanks[1].getMaxFill()};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getInfo(Context context, Arguments args) {
      return new Object[]{this.plasmaEnergySync, this.tanks[0].getFill(), this.tanks[0].getMaxFill(), this.tanks[1].getFill(), this.tanks[1].getMaxFill()};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String[] methods() {
      return new String[]{"getPlasmaEnergy", "getFluid", "getInfo"};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public Object[] invoke(String method, Context context, Arguments args) throws Exception {
      switch (method) {
         case "getPlasmaEnergy":
            return this.getPlasmaEnergy(context, args);
         case "getFluid":
            return this.getFluid(context, args);
         case "getInfo":
            return this.getInfo(context, args);
         default:
            throw new NoSuchMethodException();
      }
   }
}
