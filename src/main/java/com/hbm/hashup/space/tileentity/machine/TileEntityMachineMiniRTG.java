// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityMachineMiniRTG.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import api.hbm.energymk2.IEnergyProviderMK2;
import api.hbm.tile.IInfoProviderEC;
import com.hbm.blocks.ModBlocks;
import com.hbm.tileentity.TileEntityLoadedBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.common.util.ForgeDirection;
import com.hbm.hashup.space.content.SpaceMachineBlocks;
import com.hbm.hashup.space.api.SpaceEnergyCompat;

public class TileEntityMachineMiniRTG extends TileEntityLoadedBase implements IEnergyProviderMK2, IInfoProviderEC {
   public long power;
   boolean tact = false;

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.power = this.power + this.getOutput();
         if (this.power > this.getMaxPower()) {
            this.power = this.getMaxPower();
         }

         for (ForgeDirection dir : ForgeDirection.VALID_DIRECTIONS) {
            com.hbm.hashup.space.api.SpaceEnergyCompat.provide(this, this.worldObj, this.xCoord + dir.offsetX, this.yCoord + dir.offsetY, this.zCoord + dir.offsetZ, dir);
         }
      }
   }

   public long getOutput() {
      return this.getBlockType() == SpaceMachineBlocks.machine_powerrtg ? 2500L : 700L;
   }

   @Override
   public long getMaxPower() {
      return this.getBlockType() == SpaceMachineBlocks.machine_powerrtg ? 50000L : 1400L;
   }

   @Override
   public long getPower() {
      return this.power;
   }

   @Override
   public void setPower(long i) {
      this.power = i;
   }

   @Override
   public void provideExtraInfo(NBTTagCompound data) {
      data.setBoolean("active", true);
      data.setDouble("output", this.getOutput());
   }
}
