package com.hbm.tileentity.machine.oil;

import api.hbm.energymk2.IEnergyReceiverMK2;
import api.hbm.fluidmk2.IFluidStandardTransceiverMK2;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.container.ContainerMachineCatalyticReformer;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.inventory.gui.GUIMachineCatalyticReformer;
import com.hbm.inventory.recipes.ReformingRecipes;
import com.hbm.items.ModItems;
import com.hbm.lib.Library;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.IPersistentNBT;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.tileentity.TilePort;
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

public class TileEntityMachineCatalyticReformer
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

   public TileEntityMachineCatalyticReformer() {
      super(11);
      this.tanks = new FluidTank[4];
      this.tanks[0] = new FluidTank(Fluids.NAPHTHA, 64000);
      this.tanks[1] = new FluidTank(Fluids.REFORMATE, 24000);
      this.tanks[2] = new FluidTank(Fluids.PETROLEUM, 24000);
      this.tanks[3] = new FluidTank(Fluids.HYDROGEN, 24000);
   }

   @Override
   public String getName() {
      return "container.catalyticReformer";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.setupAllPorts(this.getPorts());
         this.updatePortPIFIFO();
         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, 1000000L);
         this.tanks[0].setType(9, this.slots);
         this.tanks[0].loadTank(1, 2, this.slots);
         this.reform();
         this.tanks[1].unloadTank(3, 4, this.slots);
         this.tanks[2].unloadTank(5, 6, this.slots);
         this.tanks[3].unloadTank(7, 8, this.slots);
         this.networkPackNT(150);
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
      Tuple.Triplet<FluidStack, FluidStack, FluidStack> out = ReformingRecipes.getOutput(this.tanks[0].getTankType());
      if (out == null) {
         this.tanks[1].setTankType(Fluids.NONE);
         this.tanks[2].setTankType(Fluids.NONE);
         this.tanks[3].setTankType(Fluids.NONE);
      } else {
         this.tanks[1].setTankType(out.getX().type);
         this.tanks[2].setTankType(out.getY().type);
         this.tanks[3].setTankType(out.getZ().type);
         if (this.power >= 20000L) {
            if (this.tanks[0].getFill() >= 100) {
               if (this.slots[10] != null && this.slots[10].getItem() == ModItems.catalytic_converter) {
                  if (this.tanks[1].getFill() + out.getX().fill <= this.tanks[1].getMaxFill()) {
                     if (this.tanks[2].getFill() + out.getY().fill <= this.tanks[2].getMaxFill()) {
                        if (this.tanks[3].getFill() + out.getZ().fill <= this.tanks[3].getMaxFill()) {
                           this.tanks[0].setFill(this.tanks[0].getFill() - 100);
                           this.tanks[1].setFill(this.tanks[1].getFill() + out.getX().fill);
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

   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
         ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
         this.cachedPorts = new TilePort.PortDef[]{
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 1 + rot.offsetX, this.yCoord, this.zCoord + dir.offsetZ * 1 + rot.offsetZ, dir),
            TilePort.PortDef.make(this.xCoord + dir.offsetX * 1 - rot.offsetX, this.yCoord, this.zCoord + dir.offsetZ * 1 - rot.offsetZ, dir),
            TilePort.PortDef.make(this.xCoord - dir.offsetX * 1 + rot.offsetX, this.yCoord, this.zCoord - dir.offsetZ * 1 + rot.offsetZ, dir.getOpposite()),
            TilePort.PortDef.make(this.xCoord - dir.offsetX * 1 - rot.offsetX, this.yCoord, this.zCoord - dir.offsetZ * 1 - rot.offsetZ, dir.getOpposite()),
            TilePort.PortDef.make(this.xCoord + rot.offsetX * 2, this.yCoord, this.zCoord + rot.offsetZ * 2, rot),
            TilePort.PortDef.make(this.xCoord - rot.offsetX * 2, this.yCoord, this.zCoord - rot.offsetZ * 2, rot.getOpposite())
         };
      }

      return this.cachedPorts;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.tanks[0].readFromNBT(nbt, "input");
      this.tanks[1].readFromNBT(nbt, "o1");
      this.tanks[2].readFromNBT(nbt, "o2");
      this.tanks[3].readFromNBT(nbt, "o3");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      this.tanks[0].writeToNBT(nbt, "input");
      this.tanks[1].writeToNBT(nbt, "o1");
      this.tanks[2].writeToNBT(nbt, "o2");
      this.tanks[3].writeToNBT(nbt, "o3");
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 2, this.yCoord, this.zCoord - 2, this.xCoord + 3, this.yCoord + 7, this.zCoord + 3);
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
      return new FluidTank[]{this.tanks[1], this.tanks[2], this.tanks[3]};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return new FluidTank[]{this.tanks[0]};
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
      return new ContainerMachineCatalyticReformer(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIMachineCatalyticReformer(player.inventory, this);
   }
}
