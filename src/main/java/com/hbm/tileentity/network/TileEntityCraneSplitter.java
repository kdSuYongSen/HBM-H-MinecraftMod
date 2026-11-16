package com.hbm.tileentity.network;

import com.hbm.tileentity.TileEntityLoadedBase;
import io.netty.buffer.ByteBuf;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

public class TileEntityCraneSplitter extends TileEntityLoadedBase {
   private boolean position;
   private byte remaining;
   public byte leftRatio = 1;
   public byte rightRatio = 1;

   public ItemStack[] splitStack(ItemStack stack) {
      int left = 0;
      int right = 0;
      int count = stack.stackSize;
      if (this.remaining <= 0) {
         this.remaining = this.position ? this.rightRatio : this.leftRatio;
      }

      while (count > 0) {
         int toExtract = Math.min(this.remaining, count);
         this.remaining = (byte)(this.remaining - toExtract);
         count -= toExtract;
         if (this.position) {
            right += toExtract;
         } else {
            left += toExtract;
         }

         if (this.remaining <= 0) {
            this.position = !this.position;
            this.remaining = this.position ? this.rightRatio : this.leftRatio;
         }
      }

      ItemStack leftStack = stack.copy();
      ItemStack rightStack = stack.copy();
      leftStack.stackSize = left;
      rightStack.stackSize = right;
      this.worldObj.markTileEntityChunkModified(this.xCoord, this.yCoord, this.zCoord, this);
      return new ItemStack[]{leftStack, rightStack};
   }

   public void updateEntity() {
      if (!this.worldObj.isRemote) {
         this.networkPackNT(15);
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.position = nbt.getBoolean("pos");
      this.remaining = nbt.getByte("count");
      this.leftRatio = (byte)Math.max(nbt.getByte("left"), 1);
      this.rightRatio = (byte)Math.max(nbt.getByte("right"), 1);
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setBoolean("pos", this.position);
      nbt.setByte("count", this.remaining);
      nbt.setByte("left", this.leftRatio);
      nbt.setByte("right", this.rightRatio);
   }

   @Override
   public void serialize(ByteBuf buf) {
      buf.writeByte(this.leftRatio);
      buf.writeByte(this.rightRatio);
   }

   @Override
   public void deserialize(ByteBuf buf) {
      this.leftRatio = buf.readByte();
      this.rightRatio = buf.readByte();
   }
}
