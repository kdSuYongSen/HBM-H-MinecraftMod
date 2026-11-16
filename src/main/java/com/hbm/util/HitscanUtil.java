package com.hbm.util;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockMetalFence;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;

public class HitscanUtil {
   public static final HitscanUtil.CollisionHandler STANDARD_COLLISION = new HitscanUtil.CollisionHandler();
   public static final HitscanUtil.CollisionHandlerBullet BULLET_COLLISION = new HitscanUtil.CollisionHandlerBullet();

   public MovingObjectPosition hitscanBlocksCompat(World world, Vec3 start, Vec3 end, boolean collideFluids, boolean requiresPooledBB, boolean returnMissMOP) {
      return this.hitscanBlocks(world, start, end, 200, collideFluids, requiresPooledBB, returnMissMOP, STANDARD_COLLISION);
   }

   public MovingObjectPosition hitscanBlocks(
      World world,
      Vec3 start,
      Vec3 end,
      int iterations,
      boolean collideFluids,
      boolean requiresBoundingBox,
      boolean returnLastMOP,
      HitscanUtil.CollisionHandler collisions
   ) {
      if (Double.isNaN(start.xCoord) || Double.isNaN(start.yCoord) || Double.isNaN(start.zCoord)) {
         return null;
      } else if (!Double.isNaN(end.xCoord) && !Double.isNaN(end.yCoord) && !Double.isNaN(end.zCoord)) {
         int eX = MathHelper.floor_double(end.xCoord);
         int eY = MathHelper.floor_double(end.yCoord);
         int eZ = MathHelper.floor_double(end.zCoord);
         int sX = MathHelper.floor_double(start.xCoord);
         int sY = MathHelper.floor_double(start.yCoord);
         int sZ = MathHelper.floor_double(start.zCoord);
         MovingObjectPosition mop = collisions.tryCollide(world, sX, sY, sZ, 0, start, end, requiresBoundingBox, collideFluids, false);
         if (mop != null) {
            return mop;
         } else {
            MovingObjectPosition lastMop = null;
            Vec3NT vec = new Vec3NT(0.0, 0.0, 0.0);

            while (iterations-- >= 0) {
               if (Double.isNaN(start.xCoord) || Double.isNaN(start.yCoord) || Double.isNaN(start.zCoord)) {
                  return null;
               }

               if (sX == eX && sY == eY && sZ == eZ) {
                  return returnLastMOP ? lastMop : null;
               }

               boolean movesAlongX = true;
               boolean movesAlongY = true;
               boolean movesAlongZ = true;
               double subX = 999.0;
               double subY = 999.0;
               double subZ = 999.0;
               if (eX > sX) {
                  subX = sX + 1.0;
               } else if (eX < sX) {
                  subX = sX + 0.0;
               } else {
                  movesAlongX = false;
               }

               if (eY > sY) {
                  subY = sY + 1.0;
               } else if (eY < sY) {
                  subY = sY + 0.0;
               } else {
                  movesAlongY = false;
               }

               if (eZ > sZ) {
                  subZ = sZ + 1.0;
               } else if (eZ < sZ) {
                  subZ = sZ + 0.0;
               } else {
                  movesAlongZ = false;
               }

               double stepX = 999.0;
               double stepY = 999.0;
               double stepZ = 999.0;
               double deltaX = end.xCoord - start.xCoord;
               double deltaY = end.yCoord - start.yCoord;
               double deltaZ = end.zCoord - start.zCoord;
               if (movesAlongX) {
                  stepX = (subX - start.xCoord) / deltaX;
               }

               if (movesAlongY) {
                  stepY = (subY - start.yCoord) / deltaY;
               }

               if (movesAlongZ) {
                  stepZ = (subZ - start.zCoord) / deltaZ;
               }

               byte facing;
               if (stepX < stepY && stepX < stepZ) {
                  if (eX > sX) {
                     facing = 4;
                  } else {
                     facing = 5;
                  }

                  start.xCoord = subX;
                  start.yCoord += deltaY * stepX;
                  start.zCoord += deltaZ * stepX;
               } else if (stepY < stepZ) {
                  if (eY > sY) {
                     facing = 0;
                  } else {
                     facing = 1;
                  }

                  start.xCoord += deltaX * stepY;
                  start.yCoord = subY;
                  start.zCoord += deltaZ * stepY;
               } else {
                  if (eZ > sZ) {
                     facing = 2;
                  } else {
                     facing = 3;
                  }

                  start.xCoord += deltaX * stepZ;
                  start.yCoord += deltaY * stepZ;
                  start.zCoord = subZ;
               }

               vec.setComponents(start.xCoord, start.yCoord, start.zCoord);
               sX = (int)(vec.xCoord = MathHelper.floor_double(start.xCoord));
               if (facing == 5) {
                  sX--;
                  vec.xCoord++;
               }

               sY = (int)(vec.yCoord = MathHelper.floor_double(start.yCoord));
               if (facing == 1) {
                  sY--;
                  vec.yCoord++;
               }

               sZ = (int)(vec.zCoord = MathHelper.floor_double(start.zCoord));
               if (facing == 3) {
                  sZ--;
                  vec.zCoord++;
               }

               mop = collisions.tryCollide(world, sX, sY, sZ, facing, start, end, requiresBoundingBox, collideFluids, true);
               if (mop != null) {
                  if (mop.typeOfHit == MovingObjectType.BLOCK) {
                     return mop;
                  }

                  lastMop = mop;
               }
            }

            return returnLastMOP ? lastMop : null;
         }
      } else {
         return null;
      }
   }

   public static MovingObjectPosition collisionRayTrace(
      World world, int x, int y, int z, Block block, Vec3 start, Vec3 end, double minX, double maxX, double minY, double maxY, double minZ, double maxZ
   ) {
      start = start.addVector(-x, -y, -z);
      end = end.addVector(-x, -y, -z);
      Vec3 negX = start.getIntermediateWithXValue(end, minX);
      Vec3 posX = start.getIntermediateWithXValue(end, maxX);
      Vec3 negY = start.getIntermediateWithYValue(end, minY);
      Vec3 posY = start.getIntermediateWithYValue(end, maxY);
      Vec3 negZ = start.getIntermediateWithZValue(end, minZ);
      Vec3 posZ = start.getIntermediateWithZValue(end, maxZ);
      if (!isVecInsideYZBounds(negX, minY, maxY, minZ, maxZ)) {
         negX = null;
      }

      if (!isVecInsideYZBounds(posX, minY, maxY, minZ, maxZ)) {
         posX = null;
      }

      if (!isVecInsideXZBounds(negY, minX, maxX, minZ, maxZ)) {
         negY = null;
      }

      if (!isVecInsideXZBounds(posY, minX, maxX, minZ, maxZ)) {
         posY = null;
      }

      if (!isVecInsideXYBounds(negZ, minX, maxX, minY, maxY)) {
         negZ = null;
      }

      if (!isVecInsideXYBounds(posZ, minX, maxX, minY, maxY)) {
         posZ = null;
      }

      Vec3 impact = null;
      if (negX != null && (impact == null || start.squareDistanceTo(negX) < start.squareDistanceTo(impact))) {
         impact = negX;
      }

      if (posX != null && (impact == null || start.squareDistanceTo(posX) < start.squareDistanceTo(impact))) {
         impact = posX;
      }

      if (negY != null && (impact == null || start.squareDistanceTo(negY) < start.squareDistanceTo(impact))) {
         impact = negY;
      }

      if (posY != null && (impact == null || start.squareDistanceTo(posY) < start.squareDistanceTo(impact))) {
         impact = posY;
      }

      if (negZ != null && (impact == null || start.squareDistanceTo(negZ) < start.squareDistanceTo(impact))) {
         impact = negZ;
      }

      if (posZ != null && (impact == null || start.squareDistanceTo(posZ) < start.squareDistanceTo(impact))) {
         impact = posZ;
      }

      if (impact == null) {
         return null;
      } else {
         byte facing = -1;
         if (impact == negX) {
            facing = 4;
         }

         if (impact == posX) {
            facing = 5;
         }

         if (impact == negY) {
            facing = 0;
         }

         if (impact == posY) {
            facing = 1;
         }

         if (impact == negZ) {
            facing = 2;
         }

         if (impact == posZ) {
            facing = 3;
         }

         return new MovingObjectPosition(x, y, z, facing, impact.addVector(x, y, z));
      }
   }

   public static boolean isVecInsideYZBounds(Vec3 vec, double minY, double maxY, double minZ, double maxZ) {
      return vec == null ? false : vec.yCoord >= minY && vec.yCoord <= maxY && vec.zCoord >= minZ && vec.zCoord <= maxZ;
   }

   public static boolean isVecInsideXZBounds(Vec3 vec, double minX, double maxX, double minZ, double maxZ) {
      return vec == null ? false : vec.xCoord >= minX && vec.xCoord <= maxX && vec.zCoord >= minZ && vec.zCoord <= maxZ;
   }

   public static boolean isVecInsideXYBounds(Vec3 vec, double minX, double maxX, double minY, double maxY) {
      return vec == null ? false : vec.xCoord >= minX && vec.xCoord <= maxX && vec.yCoord >= minY && vec.yCoord <= maxY;
   }

   public static class CollisionHandler {
      public MovingObjectPosition tryCollide(
         World world, int x, int y, int z, int facing, Vec3 start, Vec3 end, boolean requiresBoundingBox, boolean collideFluids, boolean returnMiss
      ) {
         Block block = world.getBlock(x, y, z);
         int meta = world.getBlockMetadata(x, y, z);
         if (requiresBoundingBox && block.getCollisionBoundingBoxFromPool(world, x, y, z) == null) {
            return null;
         } else if (block.canCollideCheck(meta, collideFluids)) {
            return block.collisionRayTrace(world, x, y, z, start, end);
         } else {
            return returnMiss ? new MovingObjectPosition(x, y, z, facing, start, false) : null;
         }
      }
   }

   public static class CollisionHandlerBullet extends HitscanUtil.CollisionHandler {
      @Override
      public MovingObjectPosition tryCollide(
         World world, int x, int y, int z, int facing, Vec3 start, Vec3 end, boolean requiresBoundingBox, boolean collideFluids, boolean returnMiss
      ) {
         Block block = world.getBlock(x, y, z);
         int meta = world.getBlockMetadata(x, y, z);
         boolean canCollide = true;
         if (block == Blocks.iron_bars) {
            canCollide = false;
         }

         if (block == ModBlocks.steel_grate) {
            canCollide = false;
         }

         if (block == ModBlocks.steel_grate_wide) {
            canCollide = false;
         }

         if (block == ModBlocks.fence_metal && !((BlockMetalFence)ModBlocks.fence_metal).hasPost(world, x, y, z, meta)) {
            canCollide = false;
         }

         if (requiresBoundingBox && block.getCollisionBoundingBoxFromPool(world, x, y, z) == null) {
            return null;
         } else if (canCollide && block.canCollideCheck(meta, collideFluids)) {
            return this.handleSpecial(world, x, y, z, start, end, block, meta);
         } else {
            return returnMiss ? new MovingObjectPosition(x, y, z, facing, start, false) : null;
         }
      }

      public MovingObjectPosition handleSpecial(World world, int x, int y, int z, Vec3 start, Vec3 end, Block block, int meta) {
         return block != Blocks.fence && block != Blocks.nether_brick_fence && block != ModBlocks.fence_metal
            ? block.collisionRayTrace(world, x, y, z, start, end)
            : HitscanUtil.collisionRayTrace(world, x, y, z, block, start, end, 0.375, 0.0, 0.375, 0.625, 1.0, 0.625);
      }
   }
}
