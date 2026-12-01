// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/oil/TileEntityMachineAlkylation.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine.oil;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.hashup.space.api.fluid.IFluidStandardTransceiver;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.hashup.space.inventory.recipes.AlkylationRecipes;
import com.hbm.tileentity.IPersistentNBT;
import com.hbm.tileentity.TileEntityMachineBase;
import com.hbm.util.Tuple;
import com.hbm.util.fauxpointtwelve.DirPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.content.SpaceFluids;
import com.hbm.hashup.space.api.SpaceEnergyCompat;
import com.hbm.hashup.space.api.SpaceFluidCompat;

public class TileEntityMachineAlkylation extends TileEntityMachineBase implements IEnergyReceiverMK2, IFluidStandardTransceiver, IPersistentNBT {
   public long power;
   public static final long maxPower = 1000000L;
   public FluidTank[] tanks;
   AxisAlignedBB bb = null;

   public TileEntityMachineAlkylation() {
      super(11);
      this.tanks = new FluidTank[4];
      this.tanks[0] = new FluidTank(SpaceFluids.CHLOROMETHANE, 8000);
      this.tanks[1] = new FluidTank(Fluids.NONE, 4000);
      this.tanks[2] = new FluidTank(Fluids.UNSATURATEDS, 8000);
      this.tanks[3] = new FluidTank(Fluids.CHLORINE, 8000);
   }

   @Override
   public String getName() {
      return "container.alkylation";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.worldObj.getTotalWorldTime() % 10L == 0L) {
            this.updateConnections();
         }

         if (this.worldObj.getTotalWorldTime() % 2L == 0L) {
            this.alkylate();
         }

         this.networkPackNT(25);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].serialize(buf);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].deserialize(buf);
      }
   }

   private void alkylate() {
      Tuple.Triplet<FluidStack, FluidStack, FluidStack> out = AlkylationRecipes.getOutput(this.tanks[0].getTankType());
      if (out == null) {
         this.tanks[2].setTankType(Fluids.NONE);
         this.tanks[3].setTankType(Fluids.NONE);
      } else {
         this.tanks[1].setTankType(out.getX().type);
         this.tanks[2].setTankType(out.getY().type);
         this.tanks[3].setTankType(out.getZ().type);
         if (this.power >= 4000L) {
            if (this.tanks[0].getFill() >= 100) {
               if (this.tanks[1].getFill() >= out.getX().fill) {
                  if (this.tanks[2].getFill() + out.getY().fill <= this.tanks[2].getMaxFill()) {
                     if (this.tanks[3].getFill() + out.getZ().fill <= this.tanks[3].getMaxFill()) {
                        this.tanks[0].setFill(this.tanks[0].getFill() - 100);
                        this.tanks[1].setFill(this.tanks[1].getFill() - out.getX().fill);
                        this.tanks[2].setFill(this.tanks[2].getFill() + out.getY().fill);
                        this.tanks[3].setFill(this.tanks[3].getFill() + out.getZ().fill);
                        this.power -= 4000L;
                     }
                  }
               }
            }
         }
      }
   }

   private void updateConnections() {
      for (DirPos pos : this.getConPos()) {
         com.hbm.hashup.space.api.SpaceEnergyCompat.trySubscribe(this, this.worldObj, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
         com.hbm.hashup.space.api.SpaceFluidCompat.subscribe(this, this.tanks[0].getTankType(), this.worldObj, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
         com.hbm.hashup.space.api.SpaceFluidCompat.subscribe(this, this.tanks[1].getTankType(), this.worldObj, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
         if (this.tanks[2].getFill() > 0) {
            com.hbm.hashup.space.api.SpaceFluidCompat.sendFluid(this, this.tanks[2], this.worldObj, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
         }

         if (this.tanks[3].getFill() > 0) {
            com.hbm.hashup.space.api.SpaceFluidCompat.sendFluid(this, this.tanks[3], this.worldObj, pos.getX(), pos.getY(), pos.getZ(), pos.getDir());
         }
      }
   }

   public DirPos[] getConPos() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.DOWN);
      return new DirPos[]{
         new DirPos(this.xCoord + rot.offsetX * 2, this.yCoord, this.zCoord + rot.offsetZ * 2, rot),
         new DirPos(this.xCoord + rot.offsetX * 2 + dir.offsetX * 2, this.yCoord, this.zCoord + rot.offsetZ * 2 + dir.offsetZ * 2, rot),
         new DirPos(this.xCoord + rot.offsetX * 2 - dir.offsetX * 2, this.yCoord, this.zCoord + rot.offsetZ * 2 - dir.offsetZ * 2, rot),
         new DirPos(this.xCoord + rot.offsetX * 1 + dir.offsetX * 3, this.yCoord, this.zCoord + rot.offsetZ * 1 + dir.offsetZ * 3, dir),
         new DirPos(this.xCoord - rot.offsetX * 1 + dir.offsetX * 3, this.yCoord, this.zCoord - rot.offsetZ * 1 + dir.offsetZ * 3, dir),
         new DirPos(this.xCoord - rot.offsetX * 2, this.yCoord, this.zCoord - rot.offsetZ * 2, rot.getOpposite()),
         new DirPos(this.xCoord - rot.offsetX * 2 + dir.offsetX * 2, this.yCoord, this.zCoord - rot.offsetZ * 2 + dir.offsetZ * 2, rot.getOpposite()),
         new DirPos(this.xCoord - rot.offsetX * 2 - dir.offsetX * 2, this.yCoord, this.zCoord - rot.offsetZ * 2 - dir.offsetZ * 2, rot.getOpposite()),
         new DirPos(this.xCoord + rot.offsetX * 1 - dir.offsetX * 3, this.yCoord, this.zCoord + rot.offsetZ * 1 - dir.offsetZ * 3, dir.getOpposite()),
         new DirPos(this.xCoord - rot.offsetX * 1 - dir.offsetX * 3, this.yCoord, this.zCoord - rot.offsetZ * 1 - dir.offsetZ * 3, dir.getOpposite())
      };
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].readFromNBT(nbt, "t" + i);
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].writeToNBT(nbt, "t" + i);
      }
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 3, this.yCoord, this.zCoord - 3, this.xCoord + 3, this.yCoord + 3, this.zCoord + 3);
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

         for (int i = 0; i < this.tanks.length; i++) {
            this.tanks[i].writeToNBT(data, "t" + i);
         }

         nbt.setTag("persistent", data);
      }
   }

   @Override
   public void readNBT(NBTTagCompound nbt) {
      NBTTagCompound data = nbt.getCompoundTag("persistent");

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].readFromNBT(data, "t" + i);
      }
   }
}
