package com.hbm.util.fauxpointtwelve;

import com.hbm.interfaces.Spaghetti;
import net.minecraftforge.common.util.ForgeDirection;

public enum Rotation {
   NONE,
   CLOCKWISE_90,
   CLOCKWISE_180,
   COUNTERCLOCKWISE_90;

   @Spaghetti("thanks for the cool code, mojang")
   public Rotation add(Rotation rotation) {
      switch (rotation) {
         case CLOCKWISE_180:
            switch (this) {
               case NONE:
                  return CLOCKWISE_180;
               case CLOCKWISE_90:
                  return COUNTERCLOCKWISE_90;
               case CLOCKWISE_180:
                  return NONE;
               case COUNTERCLOCKWISE_90:
                  return CLOCKWISE_90;
            }
         case COUNTERCLOCKWISE_90:
            switch (this) {
               case NONE:
                  return COUNTERCLOCKWISE_90;
               case CLOCKWISE_90:
                  return NONE;
               case CLOCKWISE_180:
                  return CLOCKWISE_90;
               case COUNTERCLOCKWISE_90:
                  return CLOCKWISE_180;
            }
         case CLOCKWISE_90:
            switch (this) {
               case NONE:
                  return CLOCKWISE_90;
               case CLOCKWISE_90:
                  return CLOCKWISE_180;
               case CLOCKWISE_180:
                  return COUNTERCLOCKWISE_90;
               case COUNTERCLOCKWISE_90:
                  return NONE;
            }
         default:
            return this;
      }
   }

   public static Rotation getBlockRotation(ForgeDirection dir) {
      switch (dir) {
         case NORTH:
            return NONE;
         case SOUTH:
            return CLOCKWISE_180;
         case EAST:
            return COUNTERCLOCKWISE_90;
         case WEST:
            return CLOCKWISE_90;
         default:
            return NONE;
      }
   }
}
