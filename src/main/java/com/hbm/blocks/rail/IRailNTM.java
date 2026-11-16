package com.hbm.blocks.rail;

import com.hbm.util.fauxpointtwelve.BlockPos;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public interface IRailNTM {
   Vec3 getSnappingPos(World var1, int var2, int var3, int var4, double var5, double var7, double var9);

   Vec3 getTravelLocation(
      World var1,
      int var2,
      int var3,
      int var4,
      double var5,
      double var7,
      double var9,
      double var11,
      double var13,
      double var15,
      double var17,
      IRailNTM.RailContext var19,
      IRailNTM.MoveContext var20
   );

   IRailNTM.TrackGauge getGauge(World var1, int var2, int var3, int var4);

   public static class MoveContext {
      public IRailNTM.RailCheckType type;
      public double collisionBogieDistance;
      public boolean collision = false;
      public double overshoot;

      public MoveContext(IRailNTM.RailCheckType type, double collisionBogieDistance) {
         this.type = type;
         this.collisionBogieDistance = collisionBogieDistance;
      }
   }

   public static enum RailCheckType {
      CORE,
      FRONT,
      BACK,
      OTHER;
   }

   public static class RailContext {
      public float yaw;
      public double overshoot;
      public BlockPos pos;

      public IRailNTM.RailContext yaw(float y) {
         this.yaw = y;
         return this;
      }

      public IRailNTM.RailContext dist(double d) {
         this.overshoot = d;
         return this;
      }

      public IRailNTM.RailContext pos(BlockPos d) {
         this.pos = d;
         return this;
      }
   }

   public static enum TrackGauge {
      STANDARD,
      NARROW;
   }
}
