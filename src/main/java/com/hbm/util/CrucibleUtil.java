package com.hbm.util;

import api.hbm.block.ICrucibleAcceptor;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.NTMMaterial;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public class CrucibleUtil {
   public static Mats.MaterialStack pourSingleStack(
      World world, double x, double y, double z, double range, boolean safe, Mats.MaterialStack stack, int quanta, Vec3 impactPosHolder
   ) {
      Vec3 start = Vec3.createVectorHelper(x, y, z);
      Vec3 end = Vec3.createVectorHelper(x, y - range, z);
      MovingObjectPosition[] mopHolder = new MovingObjectPosition[1];
      ICrucibleAcceptor acc = getPouringTarget(world, start, end, mopHolder);
      MovingObjectPosition mop = mopHolder[0];
      if (acc == null) {
         spill(mop, safe, stack, quanta, impactPosHolder);
         return stack;
      } else {
         Mats.MaterialStack ret = tryPourStack(world, acc, mop, stack, impactPosHolder);
         if (ret != null) {
            return ret;
         } else {
            spill(mop, safe, stack, quanta, impactPosHolder);
            return stack;
         }
      }
   }

   public static Mats.MaterialStack pourFullStack(
      World world, double x, double y, double z, double range, boolean safe, List<Mats.MaterialStack> stacks, int quanta, Vec3 impactPosHolder
   ) {
      if (stacks.isEmpty()) {
         return null;
      } else {
         Vec3 start = Vec3.createVectorHelper(x, y, z);
         Vec3 end = Vec3.createVectorHelper(x, y - range, z);
         MovingObjectPosition[] mopHolder = new MovingObjectPosition[1];
         ICrucibleAcceptor acc = getPouringTarget(world, start, end, mopHolder);
         MovingObjectPosition mop = mopHolder[0];
         if (acc == null) {
            return spill(mop, safe, stacks, quanta, impactPosHolder);
         } else {
            for (Mats.MaterialStack stack : stacks) {
               if (stack.material != null) {
                  int amountToPour = Math.min(stack.amount, quanta);
                  Mats.MaterialStack toPour = new Mats.MaterialStack(stack.material, amountToPour);
                  Mats.MaterialStack left = tryPourStack(world, acc, mop, toPour, impactPosHolder);
                  if (left != null) {
                     stack.amount = stack.amount - (amountToPour - left.amount);
                     return new Mats.MaterialStack(stack.material, stack.amount - left.amount);
                  }
               }
            }

            return spill(mop, safe, stacks, quanta, impactPosHolder);
         }
      }
   }

   public static Mats.MaterialStack tryPourStack(World world, ICrucibleAcceptor acc, MovingObjectPosition mop, Mats.MaterialStack stack, Vec3 impactPosHolder) {
      Vec3 hit = mop.hitVec;
      if (stack.material.smeltable != NTMMaterial.SmeltingBehavior.SMELTABLE) {
         return null;
      } else if (acc.canAcceptPartialPour(
         world, mop.blockX, mop.blockY, mop.blockZ, hit.xCoord, hit.yCoord, hit.zCoord, ForgeDirection.getOrientation(mop.sideHit), stack
      )) {
         Mats.MaterialStack left = acc.pour(
            world, mop.blockX, mop.blockY, mop.blockZ, hit.xCoord, hit.yCoord, hit.zCoord, ForgeDirection.getOrientation(mop.sideHit), stack
         );
         if (left == null) {
            left = new Mats.MaterialStack(stack.material, 0);
         }

         impactPosHolder.xCoord = hit.xCoord;
         impactPosHolder.yCoord = hit.yCoord;
         impactPosHolder.zCoord = hit.zCoord;
         return left;
      } else {
         return null;
      }
   }

   public static ICrucibleAcceptor getPouringTarget(World world, Vec3 start, Vec3 end, MovingObjectPosition[] mopHolder) {
      MovingObjectPosition mop = world.func_147447_a(start, end, true, true, true);
      if (mopHolder != null) {
         mopHolder[0] = mop;
      }

      if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK) {
         Block b = world.getBlock(mop.blockX, mop.blockY, mop.blockZ);
         return !(b instanceof ICrucibleAcceptor) ? null : (ICrucibleAcceptor)b;
      } else {
         return null;
      }
   }

   public static Mats.MaterialStack spill(MovingObjectPosition mop, boolean safe, List<Mats.MaterialStack> stacks, int quanta, Vec3 impactPos) {
      Mats.MaterialStack top = stacks.get(0);
      Mats.MaterialStack ret = spill(mop, safe, top, quanta, impactPos);
      stacks.removeIf(o -> o.amount <= 0);
      return ret;
   }

   public static Mats.MaterialStack spill(MovingObjectPosition mop, boolean safe, Mats.MaterialStack stack, int quanta, Vec3 impactPos) {
      if (safe) {
         return null;
      } else {
         Mats.MaterialStack toWaste = new Mats.MaterialStack(stack.material, Math.min(stack.amount, quanta));
         stack.amount = stack.amount - toWaste.amount;
         if (impactPos != null && mop != null) {
            impactPos.xCoord = mop.hitVec.xCoord;
            impactPos.yCoord = mop.hitVec.yCoord;
            impactPos.zCoord = mop.hitVec.zCoord;
         }

         return toWaste;
      }
   }
}
