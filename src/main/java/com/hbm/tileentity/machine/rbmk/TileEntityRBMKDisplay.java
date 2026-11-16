package com.hbm.tileentity.machine.rbmk;

import com.hbm.tileentity.TileEntityLoadedBase;
import com.hbm.util.BufferUtil;
import com.hbm.util.Compat;
import io.netty.buffer.ByteBuf;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

public class TileEntityRBMKDisplay extends TileEntityLoadedBase {
   private int targetX;
   private int targetY;
   private int targetZ;
   private byte rotation;
   public TileEntityRBMKConsole.RBMKColumn[] columns = new TileEntityRBMKConsole.RBMKColumn[49];

   public void updateEntity() {
      if (!this.worldObj.isRemote && this.worldObj.getTotalWorldTime() % 10L == 0L) {
         this.rescan();
         this.networkPackNT(50);
      }
   }

   public void setTarget(int x, int y, int z) {
      this.targetX = x;
      this.targetY = y;
      this.targetZ = z;
      this.markDirty();
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);

      for (TileEntityRBMKConsole.RBMKColumn column : this.columns) {
         if (column != null && column.type != null) {
            buf.writeByte((byte)column.type.ordinal());
            BufferUtil.writeNBT(buf, column.data);
         } else {
            buf.writeByte(-1);
         }
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);

      for (int i = 0; i < this.columns.length; i++) {
         byte ordinal = buf.readByte();
         if (ordinal == -1) {
            this.columns[i] = null;
         } else {
            this.columns[i] = new TileEntityRBMKConsole.RBMKColumn(TileEntityRBMKConsole.ColumnType.values()[ordinal], BufferUtil.readNBT(buf));
         }
      }
   }

   private void rescan() {
      for (int index = 0; index < this.columns.length; index++) {
         int rx = this.getXFromIndex(index);
         int rz = this.getZFromIndex(index);
         TileEntity te = Compat.getTileStandard(this.worldObj, this.targetX + rx, this.targetY, this.targetZ + rz);
         if (te instanceof TileEntityRBMKBase) {
            TileEntityRBMKBase rbmk = (TileEntityRBMKBase)te;
            this.columns[index] = new TileEntityRBMKConsole.RBMKColumn(rbmk.getConsoleType(), rbmk.getNBTForConsole());
            this.columns[index].data.setDouble("heat", rbmk.heat);
            this.columns[index].data.setDouble("maxHeat", rbmk.maxHeat());
            this.columns[index].data.setByte("indicator", (byte)rbmk.craneIndicator);
            if (te instanceof TileEntityRBMKControlManual) {
               TileEntityRBMKControlManual control = (TileEntityRBMKControlManual)te;
               if (control.color != null) {
                  this.columns[index].data.setByte("color", (byte)control.color.ordinal());
               } else {
                  this.columns[index].data.setByte("color", (byte)-1);
               }
            }
         } else {
            this.columns[index] = null;
         }
      }
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.targetX = nbt.getInteger("tX");
      this.targetY = nbt.getInteger("tY");
      this.targetZ = nbt.getInteger("tZ");
      this.rotation = nbt.getByte("rotation");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("tX", this.targetX);
      nbt.setInteger("tY", this.targetY);
      nbt.setInteger("tZ", this.targetZ);
      nbt.setByte("rotation", this.rotation);
   }

   public void rotate() {
      this.rotation = (byte)((this.rotation + 1) % 4);
   }

   public int getXFromIndex(int col) {
      int i = col % 7 - 3;
      int j = col / 7 - 3;
      switch (this.rotation) {
         case 0:
            return i;
         case 1:
            return -j;
         case 2:
            return -i;
         case 3:
            return j;
         default:
            return i;
      }
   }

   public int getZFromIndex(int col) {
      int i = col % 7 - 3;
      int j = col / 7 - 3;
      switch (this.rotation) {
         case 0:
            return j;
         case 1:
            return i;
         case 2:
            return -j;
         case 3:
            return -i;
         default:
            return j;
      }
   }
}
