// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityMachinePlasmaHeater.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.hashup.space.api.fluid.IFluidStandardReceiver;
import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.blocks.machine.MachineHTRF4;
import com.hbm.hashup.space.blocks.machine.MachineITER;
import com.hbm.hashup.space.inventory.container.ContainerPlasmaHeater;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.hashup.space.inventory.gui.GUIPlasmaHeater;
import com.hbm.lib.Library;
import com.hbm.tileentity.IFluidCopiable;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TileEntityMachineBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.content.SpaceMachineBlocks;
import com.hbm.hashup.space.api.SpaceEnergyCompat;
import com.hbm.hashup.space.api.SpaceFluidCompat;

public class TileEntityMachinePlasmaHeater extends TileEntityMachineBase implements IEnergyReceiverMK2, IFluidStandardReceiver, IGUIProvider, IFluidCopiable {
   public long power;
   public static final long maxPower = 100000000L;
   public FluidTank[] tanks = new FluidTank[2];
   public FluidTank plasma;

   public TileEntityMachinePlasmaHeater() {
      super(5);
      this.tanks[0] = new FluidTank(Fluids.DEUTERIUM, 16000);
      this.tanks[1] = new FluidTank(Fluids.TRITIUM, 16000);
      this.plasma = new FluidTank(Fluids.PLASMA_DT, 64000);
   }

   @Override
   public String getName() {
      return "container.plasmaHeater";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.worldObj.getTotalWorldTime() % 20L == 0L) {
            this.updateConnections();
         }

         this.power = Library.chargeTEFromItems(this.slots, 0, this.power, 100000000L);
         this.tanks[0].setType(1, 2, this.slots);
         this.tanks[1].setType(3, 4, this.slots);
         this.updateType();
         int maxConv = 50;
         int powerReq = 10000;
         int convert = Math.min(this.tanks[0].getFill(), this.tanks[1].getFill());
         convert = Math.min(convert, (this.plasma.getMaxFill() - this.plasma.getFill()) / 2);
         convert = Math.min(convert, maxConv);
         convert = (int)Math.min((long)convert, this.power / powerReq);
         convert = Math.max(0, convert);
         if (convert > 0 && this.plasma.getTankType() != Fluids.NONE) {
            this.tanks[0].setFill(this.tanks[0].getFill() - convert);
            this.tanks[1].setFill(this.tanks[1].getFill() - convert);
            this.plasma.setFill(this.plasma.getFill() + convert * 2);
            this.power -= convert * powerReq;
            this.markDirty();
         }

         ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10).getOpposite();
         int dist = 11;
         if (this.worldObj.getBlock(this.xCoord + dir.offsetX * dist, this.yCoord + 1, this.zCoord + dir.offsetZ * dist) == SpaceMachineBlocks.machine_htrf4) {
            int[] pos = ((MachineHTRF4)SpaceMachineBlocks.machine_htrf4)
               .findCore(this.worldObj, this.xCoord + dir.offsetX * dist, this.yCoord + 1, this.zCoord + dir.offsetZ * dist);
            if (pos != null) {
               TileEntity te = this.worldObj.getTileEntity(pos[0], pos[1], pos[2]);
               if (te instanceof TileEntityMachineHTRF4) {
                  TileEntityMachineHTRF4 htrf = (TileEntityMachineHTRF4)te;
                  if (this.plasma.getTankType() != Fluids.NONE) {
                     htrf.tanks[0].setTankType(this.plasma.getTankType());
                  }

                  if (htrf.tanks[0].getTankType() == this.plasma.getTankType()) {
                     int toLoad = Math.min(htrf.tanks[0].getMaxFill() - htrf.tanks[0].getFill(), this.plasma.getFill());
                     toLoad = Math.min(toLoad, 200);
                     this.plasma.setFill(this.plasma.getFill() - toLoad);
                     htrf.tanks[0].setFill(htrf.tanks[0].getFill() + toLoad);
                     this.markDirty();
                     htrf.markDirty();
                  }
               }
            }
         }

         if (this.worldObj.getBlock(this.xCoord + dir.offsetX * dist, this.yCoord + 2, this.zCoord + dir.offsetZ * dist) == SpaceMachineBlocks.iter) {
            int[] pos = ((MachineITER)SpaceMachineBlocks.iter)
               .findCore(this.worldObj, this.xCoord + dir.offsetX * dist, this.yCoord + 2, this.zCoord + dir.offsetZ * dist);
            if (pos != null) {
               TileEntity te = this.worldObj.getTileEntity(pos[0], pos[1], pos[2]);
               if (te instanceof TileEntityITER) {
                  TileEntityITER iter = (TileEntityITER)te;
                  if (iter.plasma.getFill() == 0 && this.plasma.getTankType() != Fluids.NONE) {
                     iter.plasma.setTankType(this.plasma.getTankType());
                  }

                  if (iter.isOn && iter.plasma.getTankType() == this.plasma.getTankType()) {
                     int toLoad = Math.min(iter.plasma.getMaxFill() - iter.plasma.getFill(), this.plasma.getFill());
                     toLoad = Math.min(toLoad, 40);
                     this.plasma.setFill(this.plasma.getFill() - toLoad);
                     iter.plasma.setFill(iter.plasma.getFill() + toLoad);
                     this.markDirty();
                     iter.markDirty();
                  }
               }
            }
         }

         this.networkPackNT(50);
      }
   }

   private void updateConnections() {
      this.getBlockMetadata();
      ForgeDirection dir = ForgeDirection.getOrientation(this.blockMetadata - 10);
      ForgeDirection side = dir.getRotation(ForgeDirection.UP);

      for (int i = 1; i < 4; i++) {
         for (int j = -1; j < 2; j++) {
            com.hbm.hashup.space.api.SpaceEnergyCompat.trySubscribe(this, this.worldObj, this.xCoord + side.offsetX * j + dir.offsetX * 2, this.yCoord + i, this.zCoord + side.offsetZ * j + dir.offsetZ * 2, j < 0 ? ForgeDirection.DOWN : ForgeDirection.UP);
            com.hbm.hashup.space.api.SpaceFluidCompat.subscribe(this, this.tanks[0].getTankType(), this.worldObj, this.xCoord + side.offsetX * j + dir.offsetX * 2, this.yCoord + i, this.zCoord + side.offsetZ * j + dir.offsetZ * 2, j < 0 ? ForgeDirection.DOWN : ForgeDirection.UP);
            com.hbm.hashup.space.api.SpaceFluidCompat.subscribe(this, this.tanks[1].getTankType(), this.worldObj, this.xCoord + side.offsetX * j + dir.offsetX * 2, this.yCoord + i, this.zCoord + side.offsetZ * j + dir.offsetZ * 2, j < 0 ? ForgeDirection.DOWN : ForgeDirection.UP);
         }
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      this.tanks[0].serialize(buf);
      this.tanks[1].serialize(buf);
      this.plasma.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.tanks[0].deserialize(buf);
      this.tanks[1].deserialize(buf);
      this.plasma.deserialize(buf);
   }

   private void updateType() {
      List<FluidType> types = new ArrayList() {
         {
            this.add(TileEntityMachinePlasmaHeater.this.tanks[0].getTankType());
            this.add(TileEntityMachinePlasmaHeater.this.tanks[1].getTankType());
         }
      };
      if (types.contains(Fluids.DEUTERIUM) && types.contains(Fluids.TRITIUM)) {
         this.plasma.setTankType(Fluids.PLASMA_DT);
      } else if (types.contains(Fluids.DEUTERIUM) && types.contains(Fluids.HELIUM3)) {
         this.plasma.setTankType(Fluids.PLASMA_DH3);
      } else if (types.contains(Fluids.DEUTERIUM) && types.contains(Fluids.HYDROGEN)) {
         this.plasma.setTankType(Fluids.PLASMA_HD);
      } else if (types.contains(Fluids.HYDROGEN) && types.contains(Fluids.TRITIUM)) {
         this.plasma.setTankType(Fluids.PLASMA_HT);
      } else if (types.contains(Fluids.HELIUM4) && types.contains(Fluids.OXYGEN)) {
         this.plasma.setTankType(Fluids.PLASMA_XM);
      } else if (types.contains(Fluids.BALEFIRE) && types.contains(Fluids.AMAT)) {
         this.plasma.setTankType(Fluids.PLASMA_BF);
      } else {
         this.plasma.setTankType(Fluids.NONE);
      }
   }

   public long getPowerScaled(int i) {
      return this.power * i / 100000000L;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.tanks[0].readFromNBT(nbt, "fuel_1");
      this.tanks[1].readFromNBT(nbt, "fuel_2");
      this.plasma.readFromNBT(nbt, "plasma");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      this.tanks[0].writeToNBT(nbt, "fuel_1");
      this.tanks[1].writeToNBT(nbt, "fuel_2");
      this.plasma.writeToNBT(nbt, "plasma");
   }

   @Override
   public void setPower(long i) {
      this.power = i;
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public long getMaxPower() {
      return 100000000L;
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
      return new FluidTank[]{this.tanks[0], this.tanks[1], this.plasma};
   }

   @Override
   public FluidTank[] getReceivingTanks() {
      return this.tanks;
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerPlasmaHeater(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUIPlasmaHeater(player.inventory, this);
   }
}
