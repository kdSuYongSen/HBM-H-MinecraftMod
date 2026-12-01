// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityDysonConverterTU.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import api.hbm.tile.IHeatSource;
import com.hbm.hashup.space.tileentity.IDysonConverter;
import com.hbm.tileentity.TileEntityMachineBase;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraftforge.common.util.ForgeDirection;

public class TileEntityDysonConverterTU extends TileEntityMachineBase implements IDysonConverter, IHeatSource {
   public int heatEnergy;
   AxisAlignedBB bb = null;

   public TileEntityDysonConverterTU() {
      super(0);
   }

   @Override
   public String getName() {
      return "container.machineDysonConverterTU";
   }

   @Override
   public void updateEntity() {
   }

   @Override
   public boolean provideEnergy(int x, int y, int z, long energy) {
      ForgeDirection dir = ForgeDirection.getOrientation(this.getBlockMetadata() - 10);
      int rx = this.xCoord + dir.offsetX * 6;
      int ry = this.yCoord + 1;
      int rz = this.zCoord + dir.offsetZ * 6;
      if (x != rx || y != ry || z != rz) {
         return false;
      } else if (energy > 2147483647L) {
         this.heatEnergy = Integer.MAX_VALUE;
         return true;
      } else {
         this.heatEnergy = (int)(this.heatEnergy + energy);
         if (this.heatEnergy < 0) {
            this.heatEnergy = Integer.MAX_VALUE;
         }

         return true;
      }
   }

   @Override
   public long maximumEnergy() {
      return 2147483647L;
   }

   @Override
   public int getHeatStored() {
      return this.heatEnergy;
   }

   @Override
   public void useUpHeat(int heat) {
      this.heatEnergy = Math.max(0, this.heatEnergy - heat);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.heatEnergy = nbt.getInteger("heatEnergy");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("heatEnergy", this.heatEnergy);
   }

   public AxisAlignedBB getRenderBoundingBox() {
      if (this.bb == null) {
         this.bb = AxisAlignedBB.getBoundingBox(this.xCoord - 6, this.yCoord, this.zCoord - 6, this.xCoord + 7, this.yCoord + 6, this.zCoord + 7);
      }

      return this.bb;
   }

   @SideOnly(Side.CLIENT)
   public double getMaxRenderDistanceSquared() {
      return 65536.0;
   }
}
