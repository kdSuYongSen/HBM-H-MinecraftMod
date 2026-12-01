// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityMachineSolarPanel.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import api.hbm.energymk2.IEnergyProviderMK2;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.orbit.WorldProviderOrbit;
import com.hbm.tileentity.TileEntityLoadedBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumSkyBlock;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.api.SpaceEnergyCompat;

public class TileEntityMachineSolarPanel extends TileEntityLoadedBase implements IEnergyProviderMK2 {
   private long power;
   private long maxpwr = 1000L;

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         int sun = this.worldObj.getSavedLightValue(EnumSkyBlock.Sky, this.xCoord, this.yCoord, this.zCoord) - this.worldObj.skylightSubtracted - 11;

         for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            com.hbm.hashup.space.api.SpaceEnergyCompat.provide(this, this.worldObj, this.xCoord + dir.offsetX, this.yCoord + dir.offsetY, this.zCoord + dir.offsetZ, dir);
         }

         if (sun <= 0 || !this.worldObj.canBlockSeeTheSky(this.xCoord, this.yCoord + 1, this.zCoord)) {
            return;
         }

         this.power = this.power + this.getOutput(sun);
         if (this.power > this.getMaxPower()) {
            this.power = this.getMaxPower();
         }
      }
   }

   public long getOutput(int sun) {
      float sunPower = this.worldObj.provider instanceof WorldProviderOrbit
         ? ((WorldProviderOrbit)this.worldObj.provider).getSunPower()
         : CelestialBody.getBody(this.worldObj).getSunPower();
      return MathHelper.ceiling_float_int(sun * 25 * sunPower);
   }

   @Override
   public long getPower() {
      return this.power;
   }

   public AxisAlignedBB getRenderBoundingBox() {
      return TileEntity.INFINITE_EXTENT_AABB;
   }

   @Override
   public void setPower(long power) {
      this.power = power;
   }

   @Override
   public long getMaxPower() {
      return this.maxpwr;
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.power = nbt.getLong("power");
      this.maxpwr = nbt.getLong("maxpwr");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("power", this.power);
      nbt.setLong("maxpwr", this.maxpwr);
   }
}
