package com.hbm.entity.item;

import api.hbm.conveyor.IConveyorBelt;
import api.hbm.conveyor.IEnterableBlock;
import com.hbm.config.ServerConfig;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.ExplosionEffectTiny;
import com.hbm.lib.Library;
import com.hbm.util.fauxpointtwelve.BlockPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public abstract class EntityMovingConveyorObject extends Entity {
   protected int turnProgress;
   protected double syncPosX;
   protected double syncPosY;
   protected double syncPosZ;
   @SideOnly(Side.CLIENT)
   protected double velocityX;
   @SideOnly(Side.CLIENT)
   protected double velocityY;
   @SideOnly(Side.CLIENT)
   protected double velocityZ;

   public EntityMovingConveyorObject(World world) {
      super(world);
      this.noClip = true;
   }

   public boolean canBeCollidedWith() {
      return true;
   }

   public boolean canAttackWithItem() {
      return true;
   }

   public boolean hitByEntity(Entity attacker) {
      if (attacker instanceof EntityPlayer) {
         this.setDead();
      }

      return false;
   }

   protected boolean canTriggerWalking() {
      return true;
   }

   public void onUpdate() {
      if (this.worldObj.isRemote) {
         if (this.turnProgress > 0) {
            double interpX = this.posX + (this.syncPosX - this.posX) / this.turnProgress;
            double interpY = this.posY + (this.syncPosY - this.posY) / this.turnProgress;
            double interpZ = this.posZ + (this.syncPosZ - this.posZ) / this.turnProgress;
            this.turnProgress--;
            this.setPosition(interpX, interpY, interpZ);
         } else {
            this.setPosition(this.posX, this.posY, this.posZ);
         }
      }

      if (!this.worldObj.isRemote) {
         this.ticksExisted++;
         if (this.ticksExisted <= 5) {
            return;
         }

         if ((this.ticksExisted + this.getEntityId()) % 400 == 0) {
            List<EntityMovingConveyorObject> objs = this.worldObj
               .getEntitiesWithinAABB(EntityMovingConveyorObject.class, this.boundingBox.expand(0.125, 0.125, 0.125));
            if (objs.size() >= ServerConfig.CONVEYOR_CRAM_MAX.get()) {
               for (EntityMovingConveyorObject obj : objs) {
                  obj.setDead();
               }

               ExplosionVNT vnt = new ExplosionVNT(this.worldObj, this.posX, this.posY + 0.125, this.posZ, 1.0F, this);
               vnt.setSFX(new ExplosionEffectTiny());
               vnt.explode();
               int x = (int)Math.floor(this.posX);
               int y = (int)Math.floor(this.posY);
               int z = (int)Math.floor(this.posZ);
               if (this.worldObj.getBlock(x, y, z) instanceof IConveyorBelt && this.ticksExisted > 400 && ServerConfig.CONVEYOR_CRAM_EXPLODE.get()) {
                  this.worldObj.func_147480_a(x, y, z, false);
               }
            }
         }

         int blockX = (int)Math.floor(this.posX);
         int blockY = (int)Math.floor(this.posY);
         int blockZ = (int)Math.floor(this.posZ);
         Block b = this.worldObj.getBlock(blockX, blockY, blockZ);
         boolean isOnConveyor = b instanceof IConveyorBelt
            && ((IConveyorBelt)b).canItemStay(this.worldObj, blockX, blockY, blockZ, Vec3.createVectorHelper(this.posX, this.posY, this.posZ));
         if (!isOnConveyor) {
            if (this.onLeaveConveyor()) {
               return;
            }
         } else {
            Vec3 target = ((IConveyorBelt)b)
               .getTravelLocation(this.worldObj, blockX, blockY, blockZ, Vec3.createVectorHelper(this.posX, this.posY, this.posZ), this.getMoveSpeed());
            this.motionX = target.xCoord - this.posX;
            this.motionY = target.yCoord - this.posY;
            this.motionZ = target.zCoord - this.posZ;
         }

         BlockPos lastPos = new BlockPos(this.posX, this.posY, this.posZ);
         this.moveEntity(this.motionX, this.motionY, this.motionZ);
         BlockPos newPos = new BlockPos(this.posX, this.posY, this.posZ);
         if (!lastPos.equals(newPos)) {
            Block newBlock = this.worldObj.getBlock(newPos.getX(), newPos.getY(), newPos.getZ());
            if (newBlock instanceof IEnterableBlock) {
               ForgeDirection dir = ForgeDirection.UNKNOWN;
               if (lastPos.getX() > newPos.getX() && lastPos.getY() == newPos.getY() && lastPos.getZ() == newPos.getZ()) {
                  dir = Library.POS_X;
               } else if (lastPos.getX() < newPos.getX() && lastPos.getY() == newPos.getY() && lastPos.getZ() == newPos.getZ()) {
                  dir = Library.NEG_X;
               } else if (lastPos.getX() == newPos.getX() && lastPos.getY() > newPos.getY() && lastPos.getZ() == newPos.getZ()) {
                  dir = Library.POS_Y;
               } else if (lastPos.getX() == newPos.getX() && lastPos.getY() < newPos.getY() && lastPos.getZ() == newPos.getZ()) {
                  dir = Library.NEG_Y;
               } else if (lastPos.getX() == newPos.getX() && lastPos.getY() == newPos.getY() && lastPos.getZ() > newPos.getZ()) {
                  dir = Library.POS_Z;
               } else if (lastPos.getX() == newPos.getX() && lastPos.getY() == newPos.getY() && lastPos.getZ() < newPos.getZ()) {
                  dir = Library.NEG_Z;
               }

               IEnterableBlock enterable = (IEnterableBlock)newBlock;
               this.enterBlock(enterable, newPos, dir);
            } else if (!newBlock.getMaterial().isSolid()) {
               newBlock = this.worldObj.getBlock(newPos.getX(), newPos.getY() - 1, newPos.getZ());
               if (newBlock instanceof IEnterableBlock) {
                  IEnterableBlock enterable = (IEnterableBlock)newBlock;
                  this.enterBlockFalling(enterable, newPos);
               }
            }
         }
      }
   }

   public abstract void enterBlock(IEnterableBlock var1, BlockPos var2, ForgeDirection var3);

   public void enterBlockFalling(IEnterableBlock enterable, BlockPos pos) {
      this.enterBlock(enterable, pos.add(0, -1, 0), ForgeDirection.UP);
   }

   public abstract boolean onLeaveConveyor();

   public double getMoveSpeed() {
      return 0.0625;
   }

   @SideOnly(Side.CLIENT)
   public void setVelocity(double motionX, double motionY, double motionZ) {
      this.velocityX = this.motionX = motionX;
      this.velocityY = this.motionY = motionY;
      this.velocityZ = this.motionZ = motionZ;
   }

   @SideOnly(Side.CLIENT)
   public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int theNumberThree) {
      this.syncPosX = x;
      this.syncPosY = y;
      this.syncPosZ = z;
      this.turnProgress = theNumberThree + 2;
      this.motionX = this.velocityX;
      this.motionY = this.velocityY;
      this.motionZ = this.velocityZ;
   }
}
