// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityAlgaeFilm.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import com.hbm.hashup.space.api.fluid.IFluidStandardTransceiver;
import com.hbm.hashup.space.dim.orbit.WorldProviderOrbit;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.TileEntityMachineBase;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.api.SpaceFluidCompat;

public class TileEntityAlgaeFilm extends TileEntityMachineBase implements IFluidStandardTransceiver {
   public FluidTank[] tanks = new FluidTank[2];
   public boolean canOperate;

   public TileEntityAlgaeFilm() {
      super(0);
      this.tanks[0] = new FluidTank(Fluids.CARBONDIOXIDE, 8000);
      this.tanks[1] = new FluidTank(Fluids.OXYGEN, 8000);
   }

   @Override
   public String getName() {
      return "container.algaeFilm";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.canOperate = this.worldObj.provider instanceof WorldProviderOrbit;
         if (this.canOperate && this.worldObj.rand.nextBoolean() && this.tanks[0].getFill() > 0 && this.tanks[1].getFill() < this.tanks[1].getMaxFill()) {
            this.tanks[0].setFill(this.tanks[0].getFill() - 1);
            this.tanks[1].setFill(this.tanks[1].getFill() + 1);
         }

         ForgeDirection d = ForgeDirection.getOrientation(this.getBlockMetadata()).getRotation(ForgeDirection.UP);
         ForgeDirection[] dirs = new ForgeDirection[]{d, d.getOpposite()};

         for (ForgeDirection dir : dirs) {
            com.hbm.hashup.space.api.SpaceFluidCompat.subscribe(this, this.tanks[0].getTankType(), this.worldObj, this.xCoord + dir.offsetX, this.yCoord + dir.offsetY, this.zCoord + dir.offsetZ, dir);
            com.hbm.hashup.space.api.SpaceFluidCompat.sendFluid(this, this.tanks[1], this.worldObj, this.xCoord + dir.offsetX, this.yCoord + dir.offsetY, this.zCoord + dir.offsetZ, dir);
         }

         this.networkPackNT(20);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeBoolean(this.canOperate);

      for (FluidTank tank : this.tanks) {
         tank.serialize(buf);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.canOperate = buf.readBoolean();

      for (FluidTank tank : this.tanks) {
         tank.deserialize(buf);
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].writeToNBT(nbt, "t" + i);
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);

      for (int i = 0; i < this.tanks.length; i++) {
         this.tanks[i].readFromNBT(nbt, "t" + i);
      }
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
}
