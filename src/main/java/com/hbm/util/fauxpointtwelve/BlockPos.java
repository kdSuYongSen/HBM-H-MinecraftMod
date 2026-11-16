package com.hbm.util.fauxpointtwelve;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.MathHelper;
import net.minecraftforge.common.util.ForgeDirection;

public class BlockPos implements Cloneable {
   private int x;
   private int y;
   private int z;

   public BlockPos(int x, int y, int z) {
      this.x = x;
      this.y = y;
      this.z = z;
   }

   public BlockPos(TileEntity te) {
      this(te.xCoord, te.yCoord, te.zCoord);
   }

   public BlockPos(double x, double y, double z) {
      this(MathHelper.floor_double(x), MathHelper.floor_double(y), MathHelper.floor_double(z));
   }

   public BlockPos mutate(int x, int y, int z) {
      this.x = x;
      this.y = y;
      this.z = z;
      return this;
   }

   public boolean compare(int x, int y, int z) {
      return this.x == x && this.y == y && this.z == z;
   }

   public BlockPos add(int x, int y, int z) {
      return x == 0 && y == 0 && z == 0 ? this : new BlockPos(this.getX() + x, this.getY() + y, this.getZ() + z);
   }

   public BlockPos add(double x, double y, double z) {
      return x == 0.0 && y == 0.0 && z == 0.0 ? this : new BlockPos(this.getX() + x, this.getY() + y, this.getZ() + z);
   }

   public BlockPos add(BlockPos vec) {
      return this.add(vec.getX(), vec.getY(), vec.getZ());
   }

   public BlockPos rotate(Rotation rotationIn) {
      switch (rotationIn) {
         case NONE:
         default:
            return this;
         case CLOCKWISE_90:
            return new BlockPos(-this.getZ(), this.getY(), this.getX());
         case CLOCKWISE_180:
            return new BlockPos(-this.getX(), this.getY(), -this.getZ());
         case COUNTERCLOCKWISE_90:
            return new BlockPos(this.getZ(), this.getY(), -this.getX());
      }
   }

   public BlockPos offset(ForgeDirection dir) {
      return this.offset(dir, 1);
   }

   public BlockPos offset(ForgeDirection dir, int distance) {
      return new BlockPos(this.x + dir.offsetX * distance, this.y + dir.offsetY * distance, this.z + dir.offsetZ * distance);
   }

   public int getX() {
      return this.x;
   }

   public int getY() {
      return this.y;
   }

   public int getZ() {
      return this.z;
   }

   @Override
   public int hashCode() {
      return getIdentity(this.getX(), this.getY(), this.getZ());
   }

   public static int getIdentity(int x, int y, int z) {
      return (y + z * 27644437) * 27644437 + x;
   }

   @Override
   public boolean equals(Object toCompare) {
      if (this == toCompare) {
         return true;
      } else if (!(toCompare instanceof BlockPos)) {
         return false;
      } else {
         BlockPos pos = (BlockPos)toCompare;
         if (this.getX() != pos.getX()) {
            return false;
         } else {
            return this.getY() != pos.getY() ? false : this.getZ() == pos.getZ();
         }
      }
   }

   public BlockPos clone() {
      try {
         return (BlockPos)super.clone();
      } catch (Exception var2) {
         return null;
      }
   }
}
