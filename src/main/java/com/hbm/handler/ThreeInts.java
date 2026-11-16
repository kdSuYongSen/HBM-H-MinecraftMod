package com.hbm.handler;

public class ThreeInts implements Comparable {
   public int x;
   public int y;
   public int z;

   public ThreeInts(int x, int y, int z) {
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
         ThreeInts other = (ThreeInts)obj;
         if (this.x != other.x) {
            return false;
         } else {
            return this.y != other.y ? false : this.z == other.z;
         }
      }
   }

   @Override
   public int compareTo(Object o) {
      return this.equals(o) ? 0 : 1;
   }
}
