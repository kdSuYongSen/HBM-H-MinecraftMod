package com.hbm.tileentity;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

public class TileEntityData extends TileEntity {
   public int metadata;

   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.metadata = nbt.getInteger("meta");
   }

   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("meta", this.metadata);
   }
}
