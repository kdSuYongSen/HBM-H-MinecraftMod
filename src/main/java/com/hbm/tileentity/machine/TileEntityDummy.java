package com.hbm.tileentity.machine;

import com.hbm.interfaces.IMultiblock;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

public class TileEntityDummy extends TileEntity {
   public int targetX;
   public int targetY;
   public int targetZ;

   public void updateEntity() {
      if (!this.worldObj.isRemote && !(this.worldObj.getBlock(this.targetX, this.targetY, this.targetZ) instanceof IMultiblock)) {
         this.worldObj.func_147480_a(this.xCoord, this.yCoord, this.zCoord, false);
      }
   }

   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.targetX = nbt.getInteger("tx");
      this.targetY = nbt.getInteger("ty");
      this.targetZ = nbt.getInteger("tz");
   }

   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("tx", this.targetX);
      nbt.setInteger("ty", this.targetY);
      nbt.setInteger("tz", this.targetZ);
   }
}
