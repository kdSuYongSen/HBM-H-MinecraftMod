// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/handler/ThreeInts.java（1:1，仅重写包名）
package com.hbm.hashup.space.handler;

import net.minecraftforge.common.util.ForgeDirection;

public class SpaceThreeInts implements Comparable<SpaceThreeInts> {
   public int x;
   public int y;
   public int z;

   public SpaceThreeInts(int x, int y, int z) {
      this.x = x;
      this.y = y;
      this.z = z;
   }

   @Override
   public int hashCode() {
      int prime = 31;
      int result = 1;
      result = 31 * result + this.x;
      result = 31 * result + this.y;
      return 31 * result + this.z;
   }

   @Override
   public boolean equals(Object obj) {
      if (this == obj) {
         return true;
      } else if (obj == null) {
         return false;
      } else if (this.getClass() != obj.getClass()) {
         return false;
      } else {
         SpaceThreeInts other = (SpaceThreeInts)obj;
         if (this.x != other.x) {
            return false;
         } else {
            return this.y != other.y ? false : this.z == other.z;
         }
      }
   }

   public int compareTo(SpaceThreeInts o) {
      return this.equals(o) ? 0 : 1;
   }

   public SpaceThreeInts getPositionAtOffset(int dx, int dy, int dz) {
      return new SpaceThreeInts(dx + this.x, dy + this.y, dz + this.z);
   }

   public SpaceThreeInts getPositionAtOffset(ForgeDirection dir) {
      return new SpaceThreeInts(dir.offsetX + this.x, dir.offsetY + this.y, dir.offsetZ + this.z);
   }

   public double getDistanceSquared(SpaceThreeInts to) {
      int ox = this.x - to.x;
      int oy = this.y - to.y;
      int oz = this.z - to.z;
      return ox * ox + oy * oy + oz * oz;
   }

   public double getDistance(SpaceThreeInts to) {
      return Math.sqrt(this.getDistanceSquared(to));
   }
}
