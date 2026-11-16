package com.hbm.tileentity.machine.oil;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.container.ContainerMachineHydrotreater;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIMachineHydrotreater;
import com.hbm.inventory.recipes.HydrotreatingRecipes;
import com.hbm.items.ModItems;
import com.hbm.lib.Library;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IPersistentNBT;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
import com.hbm.tileentity.TilePortShapes;
import com.hbm.util.Tuple;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityMachineHydrotreater
   extends TileEntityMachineBase
   implements IEnergyReceiverMK2,
   IFluidStandardTransceiverMK2,
   IPersistentNBT,
   IGUIProvider,
   IFluidCopiable {
   public long power;
   public static final long maxPower = 1000000L;
   public FluidTank[] tanks;
   protected TilePort.PortDef[] cachedPorts;
   AxisAlignedBB bb = null;

   public TileEntityMachineHydrotreater() {
      super(11);
      this.tanks = new FluidTank[4];
      this.tanks[0] = new FluidTank(Fluids.OIL, 64000);
      this.tanks[1] = new FluidTank(Fluids.HYDROGEN, 64000).withPressure(1);
      this.tanks[2] = new FluidTank(Fluids.OIL_DS, 24000);
      this.tanks[3] = new FluidTank(Fluids.SOURGAS, 24000);
   }

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = TilePortShapes.refinery(this.xCoord, this.yCoord, this.zCoord);
      }

      return this.cachedPorts;
   }

   @Override
   public String getName() {
      return "container.hydrotreater";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, 1000000L);
         this.tanks[0].setType(9, this.slots);
         this.tanks[0].loadTank(1, 2, this.slots);
         this.tanks[1].loadTank(3, 4, this.slots);
         if (this.worldObj.getTotalWorldTime() % 2L == 0L) {
            this.reform();
         }

         this.tanks[2].unloadTank(5, 6, this.slots);
         this.tanks[3].unloadTank(7, 8, this.slots);
         this.networkPackNT(25);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);

      for (int i = 0; i < 4; i++) {
         this.tanks[i].serialize(buf);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();

      for (int i = 0; i < 4; i++) {
         this.tanks[i].deserialize(buf);
      }
   }

   private void reform() {
      Tuple.Triplet<FluidStack, FluidStack, FluidStack> out = HydrotreatingRecipes.getOutput(this.tanks[0].getTankType());
      if (out == null) {
         this.tanks[2].setTankType(Fluids.NONE);
         this.tanks[3].setTankType(Fluids.NONE);
      } else {
         this.tanks[1].withPressure(out.getX().pressure).setTankType(out.getX().type);
         this.tanks[2].setTankType(out.getY().type);
         this.tanks[3].setTankType(out.getZ().type);
         if (this.power >= 20000L) {
            if (this.tanks[0].getFill() >= 100) {
               if (this.tanks[1].getFill() >= out.getX().fill) {
                  if (this.slots[10] != null && this.slots[10].getItem() == ModItems.catalytic_converter) {
                     if (this.tanks[2].getFill() + out.getY().fill <= this.tanks[2].getMaxFill()) {
                        if (this.tanks[3].getFill() + out.getZ().fill <= this.tanks[3].getMaxFill()) {
                           this.tanks[0].setFill(this.tanks[0].getFill() - 100);
                           this.tanks[1].setFill(this.tanks[1].getFill() - out.getX().fill);
                           this.tanks[2].setFill(this.tanks[2].getFill() + out.getY().fill);
                           this.tanks[3].setFill(this.tanks[3].getFill() + out.getZ().fill);
                           this.power -= 20000L;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.tanks[0].readFromNBT(nbt, "t0");
      this.tanks[1].readFromNBT(nbt, "t1");
      this.tanks[2].readFromNBT(nbt, "t2");
      this.tanks[3].readFromNBT(nbt, "t3");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      this.tanks[0].writeToNBT(nbt, "t0");
      this.tanks[1].writeToNBT(nbt, "t1");
      this.tanks[2].writeToNBT(nbt, "t2");
      this.tanks[3].writeToNBT(nbt, "t3");
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 7, this.zCoord + 2);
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
      return 1000000L;
   }

   @Override
   public FluidTank[] getAllTanks() {
      return this.tanks;
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tanks[2], this.tanks[3]};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[0], this.tanks[1]};
   }

   @Override
   public boolean canConnect(ForgeDirection dir) {
      return dir != ForgeDirection.UNKNOWN && dir != ForgeDirection.DOWN;
   }

   @Override
   public boolean canConnect(FluidType type, ForgeDirection dir) {
      return dir != ForgeDirection.UNKNOWN && dir != ForgeDirection.DOWN;
   }

   @Override
   public void writeNBT(NBTTagCompound nbt) {
      if (this.tanks[0].getFill() != 0 || this.tanks[1].getFill() != 0 || this.tanks[2].getFill() != 0 || this.tanks[3].getFill() != 0) {
         NBTTagCompound data = new NBTTagCompound();

         for (int i = 0; i < 4; i++) {
            this.tanks[i].writeToNBT(data, "" + i);
         }

         nbt.setTag("persistent", data);
      }
   }

   @Override
   public void readNBT(NBTTagCompound nbt) {
      NBTTagCompound data = nbt.getCompoundTag("persistent");

      for (int i = 0; i < 4; i++) {
         this.tanks[i].readFromNBT(data, "" + i);
      }
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerMachineHydrotreater(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineHydrotreater(player.inventory, this);
   }

   @Override
   public FluidTank getTankToPaste() {
      return this.tanks[0];
   }
}
