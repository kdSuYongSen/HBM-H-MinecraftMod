package com.hbm.entity.mob.ai;

import net.minecraft.block.Block;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;

public class EntityAIBreaking extends EntityAIBase {
   EntityLivingBase target;
   int[] markedLoc;
   EntityLiving entityDigger;
   int digTick = 0;
   int scanTick = 0;

   public EntityAIBreaking(EntityLiving entity) {
      this.entityDigger = entity;
   }

   public boolean shouldExecute() {
      this.target = this.entityDigger.getAttackTarget();
      if (this.target != null
         && this.entityDigger.getNavigator().noPath()
         && this.entityDigger.getDistanceToEntity(this.target) > 1.0
         && (this.target.onGround || !this.entityDigger.canEntityBeSeen(this.target))) {
         MovingObjectPosition mop = this.GetNextObstical(this.entityDigger, 2.0);
         if (mop == null || mop.typeOfHit != MovingObjectType.BLOCK) {
            return false;
         }

         Block block = this.entityDigger.worldObj.getBlock(mop.blockX, mop.blockY, mop.blockZ);
         if (block.getBlockHardness(this.entityDigger.worldObj, mop.blockX, mop.blockY, mop.blockZ) >= 0.0F) {
            this.markedLoc = new int[]{mop.blockX, mop.blockY, mop.blockZ};
            return true;
         }
      }

      return false;
   }

   public boolean continueExecuting() {
      if (this.markedLoc == null) {
         return false;
      } else {
         Vec3 vector = Vec3.createVectorHelper(
            this.markedLoc[0] - this.entityDigger.posX,
            this.markedLoc[1] - (this.entityDigger.posY + this.entityDigger.getEyeHeight()),
            this.markedLoc[2] - this.entityDigger.posZ
         );
         return this.entityDigger != null && this.entityDigger.isEntityAlive() && vector.lengthVector() <= 4.0;
      }
   }

   public void updateTask() {
      MovingObjectPosition mop = null;
      if (this.entityDigger.ticksExisted % 10 == 0) {
         mop = this.GetNextObstical(this.entityDigger, 2.0);
      }

      if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK) {
         this.markedLoc = new int[]{mop.blockX, mop.blockY, mop.blockZ};
      }

      if (this.markedLoc != null
         && this.markedLoc.length == 3
         && this.entityDigger.worldObj.getBlock(this.markedLoc[0], this.markedLoc[1], this.markedLoc[2]) != Blocks.air) {
         Block block = this.entityDigger.worldObj.getBlock(this.markedLoc[0], this.markedLoc[1], this.markedLoc[2]);
         this.digTick++;
         int health = (int)block.getBlockHardness(this.entityDigger.worldObj, this.markedLoc[0], this.markedLoc[1], this.markedLoc[2]) / 3;
         if (health < 0) {
            this.markedLoc = null;
         } else {
            float str = this.digTick * 0.05F / health;
            if (str >= 1.0F) {
               this.digTick = 0;
               boolean canHarvest = false;
               this.entityDigger.worldObj.func_147480_a(this.markedLoc[0], this.markedLoc[1], this.markedLoc[2], canHarvest);
               this.markedLoc = null;
               if (this.target != null) {
                  this.entityDigger.getNavigator().setPath(this.entityDigger.getNavigator().getPathToEntityLiving(this.target), 1.0);
               }
            } else if (this.digTick % 5 == 0) {
               this.entityDigger
                  .worldObj
                  .playSoundAtEntity(this.entityDigger, block.stepSound.getStepResourcePath(), block.stepSound.getVolume() + 1.0F, block.stepSound.getPitch());
               this.entityDigger.swingItem();
               this.entityDigger
                  .worldObj
                  .destroyBlockInWorldPartially(this.entityDigger.getEntityId(), this.markedLoc[0], this.markedLoc[1], this.markedLoc[2], (int)(str * 10.0F));
            }
         }
      } else {
         this.digTick = 0;
      }
   }

   public void resetTask() {
      this.markedLoc = null;
      this.digTick = 0;
   }

   public MovingObjectPosition GetNextObstical(EntityLivingBase entityLiving, double dist) {
      float f = 1.0F;
      float f1 = entityLiving.prevRotationPitch + (entityLiving.rotationPitch - entityLiving.prevRotationPitch) * f;
      float f2 = entityLiving.prevRotationYaw + (entityLiving.rotationYaw - entityLiving.prevRotationYaw) * f;
      int digWidth = MathHelper.ceiling_double_int(entityLiving.width);
      int digHeight = MathHelper.ceiling_double_int(entityLiving.height);
      int passMax = digWidth * digWidth * digHeight;
      int x = this.scanTick % digWidth - digWidth / 2;
      int y = this.scanTick / (digWidth * digWidth);
      int z = this.scanTick % (digWidth * digWidth) / digWidth - digWidth / 2;
      double rayX = x + entityLiving.posX;
      double rayY = y + entityLiving.posY;
      double rayZ = z + entityLiving.posZ;
      MovingObjectPosition mop = RayCastBlocks(entityLiving.worldObj, rayX, rayY, rayZ, f2, f1, dist, false);
      if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK) {
         Block block = entityLiving.worldObj.getBlock(mop.blockX, mop.blockY, mop.blockZ);
         if (block.getBlockHardness(entityLiving.worldObj, mop.blockX, mop.blockY, mop.blockZ) >= 0.0F) {
            this.scanTick = 0;
            return mop;
         } else {
            this.scanTick = (this.scanTick + 1) % passMax;
            return null;
         }
      } else {
         this.scanTick = (this.scanTick + 1) % passMax;
         return null;
      }
   }

   public static MovingObjectPosition RayCastBlocks(World world, double x, double y, double z, float yaw, float pitch, double dist, boolean liquids) {
      Vec3 vec3 = Vec3.createVectorHelper(x, y, z);
      float f3 = MathHelper.cos(-yaw * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f4 = MathHelper.sin(-yaw * (float) (Math.PI / 180.0) - (float) Math.PI);
      float f5 = -MathHelper.cos(-pitch * (float) (Math.PI / 180.0));
      float f6 = MathHelper.sin(-pitch * (float) (Math.PI / 180.0));
      float f7 = f4 * f5;
      float f8 = f3 * f5;
      Vec3 vec31 = vec3.addVector(f7 * dist, f6 * dist, f8 * dist);
      return RayCastBlocks(world, vec3, vec31, liquids);
   }

   public static MovingObjectPosition RayCastBlocks(World world, Vec3 vector1, Vec3 vector2, boolean liquids) {
      return world.func_147447_a(vector1, vector2, liquids, !liquids, false);
   }
}
