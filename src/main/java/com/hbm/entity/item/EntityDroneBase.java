package com.hbm.entity.item;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public abstract class EntityDroneBase extends Entity {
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
   public double targetX = -1.0;
   public double targetY = -1.0;
   public double targetZ = -1.0;

   public EntityDroneBase(World world) {
      super(world);
      this.setSize(0.75F, 0.75F);
   }

   public void setTarget(double x, double y, double z) {
      this.targetX = x;
      this.targetY = y;
      this.targetZ = z;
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
      return false;
   }

   protected void entityInit() {
      this.dataWatcher.addObject(10, new Byte((byte)0));
   }

   public void setAppearance(int style) {
      this.dataWatcher.updateObject(10, (byte)style);
   }

   public int getAppearance() {
      return this.dataWatcher.getWatchableObjectByte(10);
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

         this.worldObj.spawnParticle("smoke", this.posX + 1.125, this.posY + 0.75, this.posZ, 0.0, -0.2, 0.0);
         this.worldObj.spawnParticle("smoke", this.posX - 1.125, this.posY + 0.75, this.posZ, 0.0, -0.2, 0.0);
         this.worldObj.spawnParticle("smoke", this.posX, this.posY + 0.75, this.posZ + 1.125, 0.0, -0.2, 0.0);
         this.worldObj.spawnParticle("smoke", this.posX, this.posY + 0.75, this.posZ - 1.125, 0.0, -0.2, 0.0);
      } else {
         this.motionX = 0.0;
         this.motionY = 0.0;
         this.motionZ = 0.0;
         if (this.targetY != -1.0) {
            Vec3 dist = Vec3.createVectorHelper(this.targetX - this.posX, this.targetY - this.posY, this.targetZ - this.posZ);
            double speed = Math.min(this.getSpeed(), dist.lengthVector());
            dist = dist.normalize();
            this.motionX = dist.xCoord * speed;
            this.motionY = dist.yCoord * speed;
            this.motionZ = dist.zCoord * speed;
         }

         if (this.isCollidedHorizontally) {
            this.motionY++;
         }

         this.loadNeighboringChunks();
         this.moveEntity(this.motionX, this.motionY, this.motionZ);
      }

      super.onUpdate();
   }

   protected void loadNeighboringChunks() {
   }

   public double getSpeed() {
      return 0.125;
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
      this.turnProgress = theNumberThree;
      this.motionX = this.velocityX;
      this.motionY = this.velocityY;
      this.motionZ = this.velocityZ;
   }

   protected void writeEntityToNBT(NBTTagCompound nbt) {
      nbt.setDouble("tX", this.targetX);
      nbt.setDouble("tY", this.targetY);
      nbt.setDouble("tZ", this.targetZ);
      nbt.setByte("app", this.dataWatcher.getWatchableObjectByte(10));
   }

   protected void readEntityFromNBT(NBTTagCompound nbt) {
      if (nbt.hasKey("tY")) {
         this.targetX = nbt.getDouble("tX");
         this.targetY = nbt.getDouble("tY");
         this.targetZ = nbt.getDouble("tZ");
      }

      this.dataWatcher.updateObject(10, nbt.getByte("app"));
   }
}
