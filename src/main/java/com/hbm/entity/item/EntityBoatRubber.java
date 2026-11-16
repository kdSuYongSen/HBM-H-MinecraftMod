package com.hbm.entity.item;

import com.hbm.items.ModItems;
import com.hbm.util.TrackerUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EntityTrackerEntry;
import net.minecraft.entity.item.EntityBoat;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

public class EntityBoatRubber extends Entity {
   private boolean isBoatEmpty = true;
   private double speedMultiplier = 0.07;
   private int boatPosRotationIncrements;
   private double boatX;
   private double boatY;
   private double boatZ;
   private double boatYaw;
   private double boatPitch;
   @SideOnly(Side.CLIENT)
   private double velocityX;
   @SideOnly(Side.CLIENT)
   private double velocityY;
   @SideOnly(Side.CLIENT)
   private double velocityZ;
   public float prevRenderYaw;

   public EntityBoatRubber(World world) {
      super(world);
      this.preventEntitySpawning = true;
      this.setSize(1.5F, 0.6F);
      this.yOffset = this.height / 2.0F;
   }

   public EntityBoatRubber(World world, double x, double y, double z) {
      this(world);
      this.setPosition(x, y + this.yOffset, z);
      this.motionX = 0.0;
      this.motionY = 0.0;
      this.motionZ = 0.0;
      this.prevPosX = x;
      this.prevPosY = y;
      this.prevPosZ = z;
   }

   protected void entityInit() {
      this.dataWatcher.addObject(17, new Integer(0));
      this.dataWatcher.addObject(18, new Integer(1));
      this.dataWatcher.addObject(19, new Float(0.0F));
   }

   protected boolean canTriggerWalking() {
      return false;
   }

   public AxisAlignedBB getCollisionBox(Entity entity) {
      return entity.boundingBox;
   }

   public AxisAlignedBB getBoundingBox() {
      return this.boundingBox;
   }

   public boolean canBePushed() {
      return true;
   }

   public double getMountedYOffset() {
      return this.height * 0.0 - 0.3;
   }

   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (this.isEntityInvulnerable()) {
         return false;
      } else if (!this.worldObj.isRemote && !this.isDead) {
         this.setForwardDirection(-this.getForwardDirection());
         this.setTimeSinceHit(10);
         this.setDamageTaken(this.getDamageTaken() + amount * 10.0F);
         this.setBeenAttacked();
         boolean hitByCreative = source.getEntity() instanceof EntityPlayer && ((EntityPlayer)source.getEntity()).capabilities.isCreativeMode;
         if (hitByCreative || this.getDamageTaken() > 40.0F) {
            if (this.riddenByEntity != null) {
               this.riddenByEntity.mountEntity(this);
            }

            if (!hitByCreative) {
               this.dropBoat();
            }

            this.setDead();
         }

         return true;
      } else {
         return true;
      }
   }

   @SideOnly(Side.CLIENT)
   public void performHurtAnimation() {
      this.setForwardDirection(-this.getForwardDirection());
      this.setTimeSinceHit(10);
      this.setDamageTaken(this.getDamageTaken() * 11.0F);
   }

   public boolean canBeCollidedWith() {
      return !this.isDead;
   }

   @SideOnly(Side.CLIENT)
   public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int interp) {
      if (this.isBoatEmpty) {
         this.boatPosRotationIncrements = interp;
      } else {
         double d3 = x - this.posX;
         double d4 = y - this.posY;
         double d5 = z - this.posZ;
         double d6 = d3 * d3 + d4 * d4 + d5 * d5;
         if (d6 <= 1.0) {
            return;
         }

         this.boatPosRotationIncrements = 3;
      }

      this.boatX = x;
      this.boatY = y;
      this.boatZ = z;
      this.boatYaw = yaw;
      this.boatPitch = pitch;
      this.motionX = this.velocityX;
      this.motionY = this.velocityY;
      this.motionZ = this.velocityZ;
   }

   @SideOnly(Side.CLIENT)
   public void setVelocity(double x, double y, double z) {
      this.velocityX = this.motionX = x;
      this.velocityY = this.motionY = y;
      this.velocityZ = this.motionZ = z;
   }

   public void onUpdate() {
      super.onUpdate();
      if (this.getTimeSinceHit() > 0) {
         this.setTimeSinceHit(this.getTimeSinceHit() - 1);
      }

      if (this.getDamageTaken() > 0.0F) {
         this.setDamageTaken(this.getDamageTaken() - 1.0F);
      }

      this.prevPosX = this.posX;
      this.prevPosY = this.posY;
      this.prevPosZ = this.posZ;
      byte b0 = 5;
      double d0 = 0.0;

      for (int i = 0; i < b0; i++) {
         double d1 = this.boundingBox.minY + (this.boundingBox.maxY - this.boundingBox.minY) * (i + 0) / b0 - 0.125;
         double d3 = this.boundingBox.minY + (this.boundingBox.maxY - this.boundingBox.minY) * (i + 1) / b0 - 0.125;
         AxisAlignedBB axisalignedbb = AxisAlignedBB.getBoundingBox(
            this.boundingBox.minX, d1, this.boundingBox.minZ, this.boundingBox.maxX, d3, this.boundingBox.maxZ
         );
         if (this.worldObj.isAABBInMaterial(axisalignedbb, Material.water)) {
            d0 += 1.0 / b0;
         }
      }

      if (this.worldObj.isRemote && this.isBoatEmpty) {
         if (this.boatPosRotationIncrements > 0) {
            double x = this.posX + (this.boatX - this.posX) / this.boatPosRotationIncrements;
            double y = this.posY + (this.boatY - this.posY) / this.boatPosRotationIncrements;
            double z = this.posZ + (this.boatZ - this.posZ) / this.boatPosRotationIncrements;
            double yaw = MathHelper.wrapAngleTo180_double(this.boatYaw - this.rotationYaw);
            this.rotationYaw = (float)(this.rotationYaw + yaw / this.boatPosRotationIncrements);
            this.rotationPitch = (float)(this.rotationPitch + (this.boatPitch - this.rotationPitch) / this.boatPosRotationIncrements);
            this.boatPosRotationIncrements--;
            this.setPosition(x, y, z);
         } else {
            double x = this.posX + this.motionX;
            double y = this.posY + this.motionY;
            double z = this.posZ + this.motionZ;
            this.setPosition(x, y, z);
            if (this.onGround) {
               this.motionX *= 0.5;
               this.motionY *= 0.5;
               this.motionZ *= 0.5;
            }

            this.passiveDeccelerate();
         }
      } else {
         if (d0 < 1.0) {
            double d2 = d0 * 2.0 - 1.0;
            this.motionY += 0.04 * d2;
         } else {
            if (this.motionY < 0.0) {
               this.motionY /= 2.0;
            }

            this.motionY += 0.007F;
         }

         double prevSpeedSq = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
         this.isAirBorne = false;
         if (this.riddenByEntity != null && this.riddenByEntity instanceof EntityLivingBase) {
            EntityLivingBase entitylivingbase = (EntityLivingBase)this.riddenByEntity;
            if (entitylivingbase.moveForward != 0.0F || entitylivingbase.moveStrafing != 0.0F) {
               Vec3 dir = Vec3.createVectorHelper(0.0, 0.0, 1.0);
               dir.rotateAroundY((float)(-((this.rotationYaw + 90.0F) * Math.PI / 180.0)));
               this.motionX = this.motionX + dir.xCoord * this.speedMultiplier * entitylivingbase.moveForward * 0.05;
               this.motionZ = this.motionZ + dir.zCoord * this.speedMultiplier * entitylivingbase.moveForward * 0.05;
               float prevYaw = this.rotationYaw;
               this.rotationYaw = this.rotationYaw - entitylivingbase.moveStrafing * 3.0F;
               Vec3 newMotion = Vec3.createVectorHelper(this.motionX, 0.0, this.motionZ);
               newMotion.rotateAroundY((float)(-(this.rotationYaw - prevYaw) * Math.PI / 180.0));
               this.motionX = newMotion.xCoord;
               this.motionZ = newMotion.zCoord;
               EntityTrackerEntry entry = TrackerUtil.getTrackerEntry((WorldServer)this.worldObj, this.getEntityId());
               entry.lastYaw = MathHelper.floor_float(this.rotationYaw * 256.0F / 360.0F) + 10;
            }
         } else {
            this.motionX *= 0.95;
            this.motionY *= 0.95;
            this.motionZ *= 0.95;
         }

         double speedSq = Math.sqrt(this.motionX * this.motionX + this.motionZ * this.motionZ);
         if (speedSq > 0.5) {
            double d4 = 0.5 / speedSq;
            this.motionX *= d4;
            this.motionZ *= d4;
            speedSq = 0.5;
         }

         if (speedSq > prevSpeedSq && this.speedMultiplier < 0.5) {
            this.speedMultiplier = this.speedMultiplier + (0.5 - this.speedMultiplier) / 50.0;
            if (this.speedMultiplier > 0.5) {
               this.speedMultiplier = 0.5;
            }
         } else {
            this.speedMultiplier = this.speedMultiplier - (this.speedMultiplier - 0.07) / 35.0;
            if (this.speedMultiplier < 0.07) {
               this.speedMultiplier = 0.07;
            }
         }

         for (int index = 0; index < 4; index++) {
            int x = MathHelper.floor_double(this.posX + (index % 2 - 0.5) * 0.8);
            int z = MathHelper.floor_double(this.posZ + (index / 2 - 0.5) * 0.8);

            for (int yOff = 0; yOff < 2; yOff++) {
               int y = MathHelper.floor_double(this.posY) + yOff;
               Block block = this.worldObj.getBlock(x, y, z);
               if (block == Blocks.snow_layer) {
                  this.worldObj.setBlockToAir(x, y, z);
                  this.isCollidedHorizontally = false;
               } else if (block == Blocks.waterlily) {
                  this.worldObj.func_147480_a(x, y, z, true);
                  this.isCollidedHorizontally = false;
               }
            }
         }

         if (this.onGround) {
            this.motionX *= 0.5;
            this.motionY *= 0.5;
            this.motionZ *= 0.5;
         }

         this.moveEntity(this.motionX, this.motionY, this.motionZ);
         if (this.isCollidedHorizontally && prevSpeedSq > 0.2) {
            this.motionX *= 0.25;
            this.motionY *= 0.25;
            this.motionZ *= 0.25;
         } else {
            this.passiveDeccelerate();
         }

         this.rotationPitch = 0.0F;
         if (!(this.riddenByEntity instanceof EntityLivingBase)) {
            double yaw = this.rotationYaw;
            double deltaX = this.prevPosX - this.posX;
            double deltaZ = this.prevPosZ - this.posZ;
            if (deltaX * deltaX + deltaZ * deltaZ > 0.001) {
               yaw = (float)(Math.atan2(deltaZ, deltaX) * 180.0 / Math.PI);
            }

            double rotationSpeed = MathHelper.wrapAngleTo180_double(yaw - this.rotationYaw);
            if (rotationSpeed > 20.0) {
               rotationSpeed = 20.0;
            }

            if (rotationSpeed < -20.0) {
               rotationSpeed = -20.0;
            }

            this.rotationYaw = (float)(this.rotationYaw + rotationSpeed);
         }

         this.setRotation(this.rotationYaw, this.rotationPitch);
         if (!this.worldObj.isRemote) {
            List list = this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.expand(0.2, 0.0, 0.2));
            if (list != null && !list.isEmpty()) {
               for (int k1 = 0; k1 < list.size(); k1++) {
                  Entity entity = (Entity)list.get(k1);
                  if (entity != this.riddenByEntity && entity.canBePushed() && (entity instanceof EntityBoatRubber || entity instanceof EntityBoat)) {
                     entity.applyEntityCollision(this);
                  }
               }
            }

            if (this.riddenByEntity != null && this.riddenByEntity.isDead) {
               this.riddenByEntity = null;
            }
         }
      }

      double moX = this.prevPosX - this.posX;
      double moZ = this.prevPosZ - this.posZ;
      double prevSpeedSqx = Math.sqrt(moX * moX + moZ * moZ);
      if (prevSpeedSqx > 0.2625) {
         double cosYaw = Math.cos(this.rotationYaw * Math.PI / 180.0);
         double sinYaw = Math.sin(this.rotationYaw * Math.PI / 180.0);

         for (double j = 0.0; j < 1.0 + prevSpeedSqx * 60.0; j++) {
            double offset = this.rand.nextFloat() * 2.0F - 1.0F;
            double side = (this.rand.nextInt(2) * 2 - 1) * 0.7;
            if (this.rand.nextBoolean()) {
               double magX = this.posX - cosYaw * offset * 0.8 + sinYaw * side;
               double magZ = this.posZ - sinYaw * offset * 0.8 - cosYaw * side;
               this.worldObj.spawnParticle("splash", magX, this.posY - 0.125, magZ, moX, 0.1, moZ);
            } else {
               double magX = this.posX + cosYaw + sinYaw * offset * 0.7;
               double magZ = this.posZ + sinYaw - cosYaw * offset * 0.7;
               this.worldObj.spawnParticle("splash", magX, this.posY - 0.125, magZ, moX, 0.1, moZ);
            }
         }
      }
   }

   protected void passiveDeccelerate() {
      this.motionX *= 0.99;
      this.motionY *= 0.95;
      this.motionZ *= 0.99;
   }

   public void updateRiderPosition() {
      if (this.riddenByEntity != null) {
         double offX = Math.cos(this.rotationYaw * Math.PI / 180.0) * 0.4;
         double offZ = Math.sin(this.rotationYaw * Math.PI / 180.0) * 0.4;
         this.riddenByEntity.setPosition(this.posX + offX, this.posY + this.getMountedYOffset() + this.riddenByEntity.getYOffset(), this.posZ + offZ);
         if (this.riddenByEntity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer)this.riddenByEntity;
            player.renderYawOffset = MathHelper.wrapAngleTo180_float(this.rotationYaw + 90.0F);
         }
      }
   }

   protected void writeEntityToNBT(NBTTagCompound p_70014_1_) {
   }

   protected void readEntityFromNBT(NBTTagCompound p_70037_1_) {
   }

   @SideOnly(Side.CLIENT)
   public float getShadowSize() {
      return 0.0F;
   }

   public boolean interactFirst(EntityPlayer player) {
      if (this.riddenByEntity != null && this.riddenByEntity instanceof EntityPlayer && this.riddenByEntity != player) {
         return true;
      } else {
         if (!this.worldObj.isRemote) {
            player.mountEntity(this);
         }

         return true;
      }
   }

   protected void updateFallState(double fall, boolean onGround) {
      int x = MathHelper.floor_double(this.posX);
      int y = MathHelper.floor_double(this.posY);
      int z = MathHelper.floor_double(this.posZ);
      if (onGround) {
         if (this.fallDistance > 5.0F) {
            this.fall(this.fallDistance);
            if (!this.worldObj.isRemote && !this.isDead) {
               this.setDead();
               this.dropBoat();
            }

            this.fallDistance = 0.0F;
         }
      } else if (this.worldObj.getBlock(x, y - 1, z).getMaterial() != Material.water && fall < 0.0) {
         this.fallDistance = (float)(this.fallDistance - fall);
      }
   }

   public void dropBoat() {
      this.func_145778_a(ModItems.boat_rubber, 1, 0.0F);
   }

   public void setDamageTaken(float amount) {
      this.dataWatcher.updateObject(19, amount);
   }

   public float getDamageTaken() {
      return this.dataWatcher.getWatchableObjectFloat(19);
   }

   public void setTimeSinceHit(int time) {
      this.dataWatcher.updateObject(17, time);
   }

   public int getTimeSinceHit() {
      return this.dataWatcher.getWatchableObjectInt(17);
   }

   public void setForwardDirection(int dir) {
      this.dataWatcher.updateObject(18, dir);
   }

   public int getForwardDirection() {
      return this.dataWatcher.getWatchableObjectInt(18);
   }

   @SideOnly(Side.CLIENT)
   public void setIsBoatEmpty(boolean empty) {
      this.isBoatEmpty = empty;
   }
}
