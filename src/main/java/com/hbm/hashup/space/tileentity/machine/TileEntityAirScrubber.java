// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityAirScrubber.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.hashup.space.api.fluid.IFluidStandardSender;
import com.hbm.hashup.space.handler.SpaceThreeInts;
import com.hbm.hashup.space.handler.atmosphere.AtmosphereBlob;
import com.hbm.hashup.space.handler.atmosphere.ChunkAtmosphereManager;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.TileEntityMachineBase;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.api.SpaceEnergyCompat;
import com.hbm.hashup.space.api.SpaceFluidCompat;

public class TileEntityAirScrubber extends TileEntityMachineBase implements IFluidStandardSender, IEnergyReceiverMK2 {
   private TileEntityAirPump pump;
   public FluidTank tank;
   private long power;
   public float rot;
   public float prevRot;
   private float rotSpeed;
   AxisAlignedBB bb = null;

   public TileEntityAirScrubber() {
      super(0);
      this.tank = new FluidTank(Fluids.CARBONDIOXIDE, 16000);
   }

   @Override
   public String getName() {
      return "container.airScrubber";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         if (this.canOperate()
            && this.worldObj.getTotalWorldTime() % 5L == 0L
            && (this.pump == null || this.pump.getFluidPressure() == 0.0 || !this.pump.registerScrubber(this))) {
            this.pump = null;

            for (AtmosphereBlob blob : ChunkAtmosphereManager.proxy.getBlobs(this.worldObj, this.xCoord, this.yCoord, this.zCoord)) {
               if (blob != null) {
                  SpaceThreeInts pos = blob.getRootPosition();
                  TileEntity te = this.worldObj.getTileEntity(pos.x, pos.y, pos.z);
                  if (te != null && te instanceof TileEntityAirPump) {
                     this.pump = (TileEntityAirPump)te;
                     if (this.pump.registerScrubber(this)) {
                        break;
                     }

                     this.pump = null;
                  }
               }
            }
         }

         for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            com.hbm.hashup.space.api.SpaceEnergyCompat.trySubscribe(this, this.worldObj, this.xCoord + dir.offsetX, this.yCoord + dir.offsetY, this.zCoord + dir.offsetZ, dir);
            if (this.tank.getFill() > 0) {
               com.hbm.hashup.space.api.SpaceFluidCompat.sendFluid(this, this.tank, this.worldObj, this.xCoord + dir.offsetX, this.yCoord + dir.offsetY, this.zCoord + dir.offsetZ, dir);
            }
         }

         this.networkPackNT(20);
      } else {
         float maxSpeed = 30.0F;
         if (this.canOperate()) {
            this.rotSpeed = (float)(this.rotSpeed + 0.2);
            if (this.rotSpeed > maxSpeed) {
               this.rotSpeed = maxSpeed;
            }
         } else {
            this.rotSpeed = (float)(this.rotSpeed - 0.1);
            if (this.rotSpeed < 0.0F) {
               this.rotSpeed = 0.0F;
            }
         }

         this.prevRot = this.rot;
         this.rot = this.rot + this.rotSpeed;
         if (this.rot >= 360.0F) {
            this.rot -= 360.0F;
            this.prevRot -= 360.0F;
         }
      }
   }

   public boolean canOperate() {
      return this.power > 200L;
   }

   public int scrub(int amount) {
      if (!this.canOperate()) {
         return 0;
      } else {
         int add = Math.min(this.tank.getMaxFill() - this.tank.getFill(), amount);
         this.tank.setFill(this.tank.getFill() + add);
         this.power -= add * 10;
         return add;
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeLong(this.power);
      this.tank.serialize(buf);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.power = buf.readLong();
      this.tank.deserialize(buf);
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      this.tank.writeToNBT(nbt, "t");
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.tank.readFromNBT(nbt, "t");
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tank};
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
      return 10000L;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord, this.yCoord, this.zCoord, this.xCoord + 1, this.yCoord + 2, this.zCoord + 1);
      }

      return this.bb;
   }
}
