package com.hbm.tileentity.machine;

import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import api.hbm.redstoneoverradio.IRORValueProvider;
import api.hbm.tile.IInfoProviderEC;
import com.hbm.handler.CompatHandler;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.inventory.container.ContainerICF;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.fluid.trait.FT_Heatable;
import com.hbm.inventory.gui.GUIICF;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemICFPellet;
import com.hbm.lib.Library;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.saveddata.satellites.SatelliteRayScan;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.InterfaceList;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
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
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

@InterfaceList({@Interface(
      iface = "li.cil.oc.api.network.SimpleComponent",
      modid = "OpenComputers"
   )})
public class TileEntityICF
   extends TileEntityMachineBase
   implements IGUIProvider,
   IFluidStandardTransceiverMK2,
   IInfoProviderEC,
   SimpleComponent,
   CompatHandler.OCComponent,
   IFluidCopiable,
   IRORValueProvider {
   public long laser;
   public long maxLaser;
   public long heat;
   public static final long maxHeat = 1000000000000L;
   public long heatup;
   public int consumption;
   public int output;
   public FluidTank[] tanks;
   protected TilePort.PortDef[] cachedPorts;
   public static final int[] io = new int[]{0, 1, 2, 3, 4, 6, 7, 8, 9, 10};
   AxisAlignedBB bb = null;

   public TileEntityICF() {
      super(12);
      this.tanks = new FluidTank[3];
      this.tanks[0] = new FluidTank(Fluids.SODIUM, 512000);
      this.tanks[1] = new FluidTank(Fluids.SODIUM_HOT, 512000);
      this.tanks[2] = new FluidTank(Fluids.STELLAR_FLUX, 24000);
   }

   @Override
   public String getName() {
      return "container.machineICF";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupFluidPorts(this.getPorts());
         this.updatePortFIFO();
         this.tanks[0].setType(11, this.slots);
         boolean markDirty = false;
         if (this.slots[5] != null && this.slots[5].getItem() == ModItems.icf_pellet_depleted) {
            for (int i = 6; i < 11; i++) {
               if (this.slots[i] == null) {
                  this.slots[i] = this.slots[5].copy();
                  this.slots[5] = null;
                  markDirty = true;
                  break;
               }
            }
         }

         if (this.slots[5] == null) {
            for (int ix = 0; ix < 5; ix++) {
               if (this.slots[ix] != null && this.slots[ix].getItem() == ModItems.icf_pellet) {
                  this.slots[5] = this.slots[ix].copy();
                  this.slots[ix] = null;
                  markDirty = true;
                  break;
               }
            }
         }

         this.heatup = 0L;
         if (this.slots[5] != null && this.slots[5].getItem() == ModItems.icf_pellet && ItemICFPellet.getFusingDifficulty(this.slots[5]) <= this.laser) {
            this.heatup = ItemICFPellet.react(this.slots[5], this.laser);
            this.heat = this.heat + this.heatup;
            if (ItemICFPellet.getDepletion(this.slots[5]) >= ItemICFPellet.getMaxDepletion(this.slots[5])) {
               this.slots[5] = new ItemStack(ModItems.icf_pellet_depleted);
               markDirty = true;
            }

            if (this.worldObj.getTotalWorldTime() % 20L == 15L) {
               SatelliteRayScan.reportEvent(this.worldObj, this.xCoord, this.yCoord, this.zCoord, "HIGH_ENERGY_PARTICLES", 200);
            }

            this.tanks[2].setFill(this.tanks[2].getFill() + (int)Math.ceil(this.heat * 10.0 / 1.0E12));
            if (this.tanks[2].getFill() > this.tanks[2].getMaxFill()) {
               this.tanks[2].setFill(this.tanks[2].getMaxFill());
            }

            NBTTagCompound dPart = new NBTTagCompound();
            dPart.setString("type", "hadron");
            PacketThreading.createAllAroundThreadedPacket(
               new AuxParticlePacketNT(dPart, this.xCoord + 0.5, this.yCoord + 3.5, this.zCoord + 0.5),
               new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord, this.yCoord, this.zCoord, 25.0)
            );
         }

         if (this.heatup == 0L) {
            this.heat = (long)(this.heat + this.laser * 0.25);
         }

         this.consumption = 0;
         this.output = 0;
         if (this.tanks[0].getTankType().hasTrait(FT_Heatable.class)) {
            FT_Heatable trait = this.tanks[0].getTankType().getTrait(FT_Heatable.class);
            FT_Heatable.HeatingStep step = trait.getFirstStep();
            this.tanks[1].setTankType(step.typeProduced);
            int coolingCycles = this.tanks[0].getFill() / step.amountReq;
            int heatingCycles = (this.tanks[1].getMaxFill() - this.tanks[1].getFill()) / step.amountProduced;
            int heatCycles = (int)Math.min(
               this.heat / 4.0 / step.heatReq * trait.getEfficiency(FT_Heatable.HeatingType.ICF), (double)(this.heat / step.heatReq)
            );
            int cycles = Math.min(coolingCycles, Math.min(heatingCycles, heatCycles));
            this.tanks[0].setFill(this.tanks[0].getFill() - step.amountReq * cycles);
            this.tanks[1].setFill(this.tanks[1].getFill() + step.amountProduced * cycles);
            this.heat = this.heat - step.heatReq * cycles;
            this.consumption = step.amountReq * cycles;
            this.output = step.amountProduced * cycles;
         }

         this.heat = (long)(this.heat * 0.999);
         if (this.heat > 1000000000000L) {
            this.heat = 1000000000000L;
         }

         if (markDirty) {
            this.markDirty();
         }

         this.networkPackNT(150);
         this.laser = 0L;
         this.maxLaser = 0L;
      }
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord, this.yCoord + 5, this.zCoord, Library.POS_Y),
            TilePort.PortDef.make(this.xCoord, this.yCoord, this.zCoord, Library.NEG_Y),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 2 + rot.offsetX * 6, this.yCoord + 3, this.zCoord + dir.offsetZ * 2 + rot.offsetZ * 6, dir),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 2 - rot.offsetX * 6, this.yCoord + 3, this.zCoord + dir.offsetZ * 2 - rot.offsetZ * 6, dir),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 2 + rot.offsetX * 6, this.yCoord + 3, this.zCoord - dir.offsetZ * 2 + rot.offsetZ * 6, dir.getOpposite()
            ),
            TilePort.PortDef.make(
               this.xCoord - dir.offsetX * 2 - rot.offsetX * 6, this.yCoord + 3, this.zCoord - dir.offsetZ * 2 - rot.offsetZ * 6, dir.getOpposite()
            )
         };
      }

      return this.cachedPorts;
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.laser);
      buf.writeLong(this.maxLaser);
      buf.writeLong(this.heat);

      for (int i = 0; i < 3; i++) {
         this.tanks[i].serialize(buf);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.laser = buf.readLong();
      this.maxLaser = buf.readLong();
      this.heat = buf.readLong();

      for (int i = 0; i < 3; i++) {
         this.tanks[i].deserialize(buf);
      }
   }

   @Override
   public boolean isItemValidForSlot(int slot, ItemStack stack) {
      return slot < 5 && stack.getItem() == ModItems.icf_pellet;
   }

   @Override
   public boolean canExtractItem(int slot, ItemStack stack, int side) {
      return slot > 5;
   }

   @Override
   public int[] getAccessibleSlotsFromSide(int side) {
      return io;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);

      for (int i = 0; i < 3; i++) {
         this.tanks[i].readFromNBT(nbt, "t" + i);
      }

      this.heat = nbt.getLong("heat");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);

      for (int i = 0; i < 3; i++) {
         this.tanks[i].writeToNBT(nbt, "t" + i);
      }

      nbt.setLong("heat", this.heat);
   }

   @Override
   public boolean isUseableByPlayer(EntityPlayer player) {
      return this.worldObj.getTileEntity(this.xCoord, this.yCoord, this.zCoord) != this
         ? false
         : player.getDistanceSq(this.xCoord + 0.5, this.yCoord + 0.5, this.zCoord + 0.5) <= 256.0;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(
            this.xCoord + 0.5 - 8.0, this.yCoord, this.zCoord + 0.5 - 8.0, this.xCoord + 0.5 + 9.0, this.yCoord + 0.5 + 5.0, this.zCoord + 0.5 + 9.0
         );
      }

      return this.bb;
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
      return new FluidTank[]{this.tanks[1], this.tanks[2]};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[0]};
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerICF(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIICF(player.inventory, this);
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      data.setBoolean("active", this.heatup > 0L);
      data.setLong("capacityTU", 1000000000000L);
      data.setLong("energyTU", this.heat);
      data.setDouble("consumption", this.consumption);
      data.setDouble("outputmb", this.output);
   }

   @Override
   public String[] getFunctionInfo() {
      return new String[]{"VAL:laser", "VAL:heat", "VAL:coldfluid", "VAL:hotfluid", "VAL:stellarflux"};
   }

   @Override
   public String provideRORValue(String name) {
      if ("VAL:laser".equals(name)) {
         return "" + this.laser;
      } else if ("VAL:heat".equals(name)) {
         return "" + this.heat;
      } else if ("VAL:coldfluid".equals(name)) {
         return "" + this.tanks[0].getFill();
      } else if ("VAL:hotfluid".equals(name)) {
         return "" + this.tanks[1].getFill();
      } else {
         return "VAL:stellarflux".equals(name) ? "" + this.tanks[2].getFill() : null;
      }
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String getComponentName() {
      return "ntm_icf_reactor";
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getHeat(Context context, Arguments args) {
      return new Object[]{this.heat};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getHeatingRate(Context context, Arguments args) {
      return new Object[]{this.heatup};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getMaxHeat(Context context, Arguments args) {
      return new Object[]{1000000000000L};
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getPower(Context context, Arguments args) {
      return new Object[]{this.laser};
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
         this.tanks[0].getTankType().getUnlocalizedName(),
         this.tanks[1].getFill(),
         this.tanks[1].getMaxFill(),
         this.tanks[1].getTankType().getUnlocalizedName(),
         this.tanks[2].getFill(),
         this.tanks[2].getMaxFill()
      };
   }

   @Callback(
      direct = true
   )
   @Method(
      modid = "OpenComputers"
   )
   public Object[] getPelletStats(Context context, Arguments args) {
      return new Object[]{
         ItemICFPellet.getDepletion(this.slots[5]),
         ItemICFPellet.getMaxDepletion(this.slots[5]),
         ItemICFPellet.getFusingDifficulty(this.slots[5]),
         ItemICFPellet.getType(this.slots[5], true).name(),
         ItemICFPellet.getType(this.slots[5], false).name()
      };
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public String[] methods() {
      return new String[]{"getHeat", "getHeatingRate", "getMaxHeat", "getPower", "getFluid", "getPelletStats"};
   }

   @Method(
      modid = "OpenComputers"
   )
   @Override
   public Object[] invoke(String method, Context context, Arguments args) throws Exception {
      switch (method) {
         case "getHeat":
            return this.getHeat(context, args);
         case "getHeatingRate":
            return this.getHeatingRate(context, args);
         case "getMaxHeat":
            return this.getMaxHeat(context, args);
         case "getPower":
            return this.getPower(context, args);
         case "getFluid":
            return this.getFluid(context, args);
         case "getPelletStats":
            return this.getPelletStats(context, args);
         default:
            throw new NoSuchMethodException();
      }
   }
}
