// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityAtmosphericCompressor.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.hashup.space.api.fluid.IFluidStandardSender;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.orbit.WorldProviderOrbit;
import com.hbm.hashup.space.dim.trait.CBT_Atmosphere;
import com.hbm.hashup.space.handler.atmosphere.ChunkAtmosphereManager;
import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.hashup.space.inventory.fluid.trait.FT_Gaseous;
import com.hbm.tileentity.TileEntityMachineBase;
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

public class TileEntityAtmosphericCompressor extends TileEntityMachineBase implements IEnergyReceiverMK2, IFluidStandardSender {
   int consumption = 200;
   public float rot;
   public float prevRot;
   private float rotSpeed;
   public long power = 0L;
   public FluidTank tank;
   AxisAlignedBB bb = null;

   public TileEntityAtmosphericCompressor() {
      super(0);
      this.tank = new FluidTank(SpaceFluids.EARTHAIR, 50000);
   }

   @Override
   public String getName() {
      return "container.air";
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.updateConnections();
         CBT_Atmosphere atmosphere = !(this.worldObj.provider instanceof WorldProviderOrbit)
               && !ChunkAtmosphereManager.proxy.hasAtmosphere(this.worldObj, this.xCoord, this.yCoord, this.zCoord)
            ? CelestialBody.getTrait(this.worldObj, CBT_Atmosphere.class)
            : null;
         if (atmosphere == null || !(atmosphere.getPressure() > 0.0)) {
            this.tank.setTankType(Fluids.NONE);
         } else if (!atmosphere.hasFluid(this.tank.getTankType())) {
            this.tank.setTankType(atmosphere.getMainFluid());
         }

         if (this.hasPower() && this.tank.getTankType() != Fluids.NONE && this.tank.getFill() + 200 <= this.tank.getMaxFill()) {
            this.tank.setFill(this.tank.getFill() + 200);
            this.power = this.power - this.getMaxPower() / 50L;
            FT_Gaseous.capture(this.worldObj, this.tank.getTankType(), 200.0);
         }

         this.markDirty();
         this.networkPackNT(50);
      } else {
         float maxSpeed = 30.0F;
         if (this.hasPower()) {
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

   public void cycleGas() {
      CBT_Atmosphere atmosphere = !ChunkAtmosphereManager.proxy.hasAtmosphere(this.worldObj, this.xCoord, this.yCoord, this.zCoord)
         ? CelestialBody.getTrait(this.worldObj, CBT_Atmosphere.class)
         : null;
      if (atmosphere != null) {
         atmosphere.sortDescending();
         FluidType currentFluid = this.tank.getTankType();

         for (int i = 0; i < atmosphere.fluids.size(); i++) {
            if (atmosphere.fluids.get(i).fluid == currentFluid) {
               int targetIndex = i + 1;
               if (targetIndex >= atmosphere.fluids.size()) {
                  targetIndex = 0;
               }

               if (atmosphere.fluids.get(targetIndex).pressure <= 1.0E-4) {
                  targetIndex = 0;
               }

               this.tank.setTankType(atmosphere.fluids.get(targetIndex).fluid);
               break;
            }
         }
      }
   }

   public boolean switchGas(FluidType targetFluid) {
      if (targetFluid == this.tank.getTankType()) {
         return false;
      } else {
         CBT_Atmosphere atmosphere = !ChunkAtmosphereManager.proxy.hasAtmosphere(this.worldObj, this.xCoord, this.yCoord, this.zCoord)
            ? CelestialBody.getTrait(this.worldObj, CBT_Atmosphere.class)
            : null;
         if (atmosphere == null) {
            return false;
         } else {
            for (CBT_Atmosphere.FluidEntry entry : atmosphere.fluids) {
               if (entry.fluid == targetFluid) {
                  this.tank.setTankType(targetFluid);
                  return true;
               }
            }

            return false;
         }
      }
   }

   protected void updateConnections() {
      for (DirPos pos : this.getConPos()) {
         com.hbm.hashup.space.api.SpaceEnergyCompat.trySubscribe(this, this.worldObj, pos);
         com.hbm.hashup.space.api.SpaceFluidCompat.provideAny(this, this.tank, this.worldObj, pos);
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

   public boolean hasPower() {
      return this.power >= this.getMaxPower() / 50L;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.tank.readFromNBT(nbt, "water");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      this.tank.writeToNBT(nbt, "water");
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
      return 1000000L;
   }

   @Override
   public FluidTank[] getSendingTanks() {
      return new FluidTank[]{this.tank};
   }

   @Override
   public FluidTank[] getAllTanks() {
      return new FluidTank[]{this.tank};
   }

   private DirPos[] getConPos() {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      ForgeDirection rot = dir.getRotation(ForgeDirection.DOWN);
      return new DirPos[]{
         new DirPos(this.xCoord - dir.offsetX * 2, this.yCoord, this.zCoord - dir.offsetZ * 2, dir.getOpposite()),
         new DirPos(this.xCoord - dir.offsetX * 2 + rot.offsetX, this.yCoord, this.zCoord - dir.offsetZ * 2 + rot.offsetZ, dir.getOpposite()),
         new DirPos(this.xCoord + dir.offsetX, this.yCoord, this.zCoord + dir.offsetZ, dir),
         new DirPos(this.xCoord + dir.offsetX + rot.offsetX, this.yCoord, this.zCoord + dir.offsetZ + rot.offsetZ, dir),
         new DirPos(this.xCoord - rot.offsetX, this.yCoord, this.zCoord - rot.offsetZ, rot.getOpposite()),
         new DirPos(this.xCoord - dir.offsetX - rot.offsetX, this.yCoord, this.zCoord - dir.offsetZ - rot.offsetZ, rot.getOpposite()),
         new DirPos(this.xCoord + rot.offsetX * 2, this.yCoord, this.zCoord + rot.offsetZ * 2, rot),
         new DirPos(this.xCoord - dir.offsetX + rot.offsetX * 2, this.yCoord, this.zCoord - dir.offsetZ + rot.offsetZ * 2, rot)
      };
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 1, this.yCoord, this.zCoord - 1, this.xCoord + 2, this.yCoord + 10, this.zCoord + 2);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
