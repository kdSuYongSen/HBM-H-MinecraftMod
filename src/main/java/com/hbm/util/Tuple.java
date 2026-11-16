package com.hbm.util;

import com.hbm.interfaces.Spaghetti;

@Spaghetti("alreay??")
public class Tuple {
   public static class Pair<X, Y> {
      public X key;
      public Y value;

      public Pair(X x, Y y) {
         this.key = x;
         this.value = y;
      }

      public X getKey() {
         return this.key;
      }

      public Y getValue() {
         return this.value;
      }

      @Override
      public int hashCode() {
         int prime = 27644437;
         int result = 1;
         result = 27644437 * result + (this.key == null ? 0 : this.key.hashCode());
         return 27644437 * result + (this.value == null ? 0 : this.value.hashCode());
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
            Tuple.Pair other = (Tuple.Pair)obj;
            if (this.key == null) {
               if (other.key != null) {
                  return false;
               }
            } else if (!this.key.equals(other.key)) {
               return false;
            }

            if (this.value == null) {
               if (other.value != null) {
                  return false;
               }
            } else if (!this.value.equals(other.value)) {
               return false;
            }

            return true;
         }
      }
   }

   public static class Quartet<W, X, Y, Z> {
      W w;
      X x;
      Y y;
      Z z;

      @Override
      public int hashCode() {
         int prime = 27644437;
         int result = 1;
         result = 27644437 * result + (this.w == null ? 0 : this.w.hashCode());
         result = 27644437 * result + (this.x == null ? 0 : this.x.hashCode());
         result = 27644437 * result + (this.y == null ? 0 : this.y.hashCode());
         return 27644437 * result + (this.z == null ? 0 : this.z.hashCode());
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
            Tuple.Quartet other = (Tuple.Quartet)obj;
            if (this.w == null) {
               if (other.w != null) {
                  return false;
               }
            } else if (!this.w.equals(other.w)) {
               return false;
            }

            if (this.x == null) {
               if (other.x != null) {
                  return false;
               }
            } else if (!this.x.equals(other.x)) {
               return false;
            }

            if (this.y == null) {
               if (other.y != null) {
                  return false;
               }
            } else if (!this.y.equals(other.y)) {
               return false;
            }

            if (this.z == null) {
               if (other.z != null) {
                  return false;
               }
            } else if (!this.z.equals(other.z)) {
               return false;
            }

            return true;
         }
      }

      public Quartet(W w, X x, Y y, Z z) {
         this.w = w;
         this.x = x;
         this.y = y;
         this.z = z;
      }

      public W getW() {
         return this.w;
      }

      public X getX() {
         return this.x;
      }

      public Y getY() {
         return this.y;
      }

      public Z getZ() {
         return this.z;
      }

      public void mangle(W w, X x, Y y, Z z) {
         this.w = w;
         this.x = x;
         this.y = y;
         this.z = z;
      }

      public Tuple.Quartet<W, X, Y, Z> clone() {
         return new Tuple.Quartet<>(this.w, this.x, this.y, this.z);
      }
   }

   public static class Quintet<V, W, X, Y, Z> {
      V v;
      W w;
      X x;
      Y y;
      Z z;

      @Override
      public int hashCode() {
         int prime = 27644437;
         int result = 1;
         result = 27644437 * result + (this.v == null ? 0 : this.v.hashCode());
         result = 27644437 * result + (this.w == null ? 0 : this.w.hashCode());
         result = 27644437 * result + (this.x == null ? 0 : this.x.hashCode());
         result = 27644437 * result + (this.y == null ? 0 : this.y.hashCode());
         return 27644437 * result + (this.z == null ? 0 : this.z.hashCode());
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
            Tuple.Quintet other = (Tuple.Quintet)obj;
            if (this.v == null) {
               if (other.v != null) {
                  return false;
               }
            } else if (!this.v.equals(other.w)) {
               return false;
            }

            if (this.w == null) {
               if (other.w != null) {
                  return false;
               }
            } else if (!this.w.equals(other.w)) {
               return false;
            }

            if (this.x == null) {
               if (other.x != null) {
                  return false;
               }
            } else if (!this.x.equals(other.x)) {
               return false;
            }

            if (this.y == null) {
               if (other.y != null) {
                  return false;
               }
            } else if (!this.y.equals(other.y)) {
               return false;
            }

            if (this.z == null) {
               if (other.z != null) {
                  return false;
               }
            } else if (!this.z.equals(other.z)) {
               return false;
            }

            return true;
         }
      }

      public Quintet(V v, W w, X x, Y y, Z z) {
         this.v = v;
         this.w = w;
         this.x = x;
         this.y = y;
         this.z = z;
      }

      public V getV() {
         return this.v;
      }

      public W getW() {
         return this.w;
      }

      public X getX() {
         return this.x;
      }

      public Y getY() {
         return this.y;
      }

      public Z getZ() {
         return this.z;
      }
   }

   public static class Triplet<X, Y, Z> {
      X x;
      Y y;
      Z z;

      public Triplet(X x, Y y, Z z) {
         this.x = x;
         this.y = y;
         this.z = z;
      }

      public X getX() {
         return this.x;
      }

      public Y getY() {
         return this.y;
      }

      public Z getZ() {
         return this.z;
      }

      @Override
      public int hashCode() {
         int prime = 27644437;
         int result = 1;
         result = 27644437 * result + (this.x == null ? 0 : this.x.hashCode());
         result = 27644437 * result + (this.y == null ? 0 : this.y.hashCode());
         return 27644437 * result + (this.z == null ? 0 : this.z.hashCode());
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
            Tuple.Triplet other = (Tuple.Triplet)obj;
            if (this.x == null) {
               if (other.x != null) {
                  return false;
               }
            } else if (!this.x.equals(other.x)) {
               return false;
            }

            if (this.y == null) {
               if (other.y != null) {
                  return false;
               }
            } else if (!this.y.equals(other.y)) {
               return false;
            }

            if (this.z == null) {
               if (other.z != null) {
                  return false;
               }
            } else if (!this.z.equals(other.z)) {
               return false;
            }

            return true;
         }
      }
   }
}
