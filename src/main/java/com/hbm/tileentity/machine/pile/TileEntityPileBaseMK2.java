package com.hbm.tileentity.machine.pile;

import com.hbm.tileentity.TileEntityTickingBase;
import com.hbm.util.Compat;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

public class TileEntityPileBaseMK2 extends TileEntityTickingBase {
   public TileEntityPileCore cachedCore;
   public int coreX;
   public int coreY = -999;
   public int coreZ;

   public TileEntityPileBaseMK2 setCore(int x, int y, int z) {
      this.coreX = x;
      this.coreY = y;
      this.coreZ = z;
      return this;
   }

   @Override
   public void updateEntity() {
      if (!this.worldObj.isRemote && this.coreY >= 0) {
         TileEntityPileCore controller = this.getCore();
         if ((controller == null || controller.isInvalid()) && this.worldObj.getChunkProvider().chunkExists(this.coreX >> 4, this.coreZ >> 4)) {
            this.getBlockType().breakBlock(this.worldObj, this.xCoord, this.yCoord, this.zCoord, this.getBlockType(), this.getBlockMetadata());
         }
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.coreX = nbt.getInteger("cX");
      this.coreY = nbt.getInteger("cY");
      this.coreZ = nbt.getInteger("cZ");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("cX", this.coreX);
      nbt.setInteger("cY", this.coreY);
      nbt.setInteger("cZ", this.coreZ);
   }

   public void markDirty() {
      if (this.worldObj != null) {
         this.worldObj.markTileEntityChunkModified(this.xCoord, this.yCoord, this.zCoord, this);
      }
   }

   public TileEntityPileCore getCore() {
      if (this.cachedCore != null && !this.cachedCore.isInvalid()) {
         return this.cachedCore;
      } else {
         if (this.worldObj.getChunkProvider().chunkExists(this.coreX >> 4, this.coreZ >> 4)) {
            TileEntity tile = Compat.getTileStandard(this.worldObj, this.coreX, this.coreY, this.coreZ);
            if (tile instanceof TileEntityPileCore) {
               TileEntityPileCore core = (TileEntityPileCore)tile;
               this.cachedCore = core;
               return core;
            }
         }

         return null;
      }
   }
}
