package com.hbm.entity.train;

import com.hbm.main.MainRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;

public abstract class EntityRailCarRidable extends EntityRailCarCargo {
   public double engineSpeed;
   public EntityRailCarRidable.SeatDummyEntity[] passengerSeats = new EntityRailCarRidable.SeatDummyEntity[this.getPassengerSeats().length];

   public EntityRailCarRidable(World world) {
      super(world);
   }

   public abstract double getPoweredAcceleration();

   public abstract double getPassivBrake();

   public abstract boolean shouldUseEngineBrake(EntityPlayer var1);

   public abstract double getMaxPoweredSpeed();

   public abstract boolean canAccelerate();

   public void consumeFuel() {
   }

   public double getGravitySpeed() {
      return 0.0;
   }

   @Override
   public double getCurrentSpeed() {
      if (this.riddenByEntity instanceof EntityPlayer) {
         EntityPlayer player = (EntityPlayer)this.riddenByEntity;
         if (this.canAccelerate()) {
            if (player.moveForward > 0.0F) {
               this.engineSpeed = this.engineSpeed + this.getPoweredAcceleration();
               this.consumeFuel();
            } else if (player.moveForward < 0.0F) {
               this.engineSpeed = this.engineSpeed - this.getPoweredAcceleration();
               this.consumeFuel();
            } else if (this.shouldUseEngineBrake(player)) {
               this.engineSpeed = this.engineSpeed * this.getPassivBrake();
            } else {
               this.consumeFuel();
            }
         } else {
            this.engineSpeed = this.engineSpeed * this.getPassivBrake();
         }
      } else {
         this.engineSpeed = this.engineSpeed * this.getPassivBrake();
      }

      double maxSpeed = this.getMaxPoweredSpeed();
      this.engineSpeed = MathHelper.clamp_double(this.engineSpeed, -maxSpeed, maxSpeed);
      return this.engineSpeed + this.getGravitySpeed();
   }

   @Override
   public boolean interactFirst(EntityPlayer player) {
      if (super.interactFirst(player)) {
         return true;
      } else if (this.worldObj.isRemote) {
         return true;
      } else {
         int nearestSeat = this.getNearestSeat(player);
         if (nearestSeat == -1) {
            player.mountEntity(this);
         } else if (nearestSeat >= 0) {
            EntityRailCarRidable.SeatDummyEntity dummySeat = new EntityRailCarRidable.SeatDummyEntity(this.worldObj, this, nearestSeat);
            Vec3 passengerSeat = this.getPassengerSeats()[nearestSeat];
            passengerSeat.rotateAroundY((float)(-this.rotationYaw * Math.PI / 180.0));
            double x = this.renderX + passengerSeat.xCoord;
            double y = this.renderY + passengerSeat.yCoord;
            double z = this.renderZ + passengerSeat.zCoord;
            dummySeat.setPosition(x, y - 1.0, z);
            this.passengerSeats[nearestSeat] = dummySeat;
            this.worldObj.spawnEntityInWorld(dummySeat);
            player.mountEntity(dummySeat);
         }

         return true;
      }
   }

   public int getNearestSeat(EntityPlayer player) {
      double nearestDist = Double.POSITIVE_INFINITY;
      int nearestSeat = -3;
      Vec3[] seats = this.getPassengerSeats();
      Vec3 look = player.getLook(2.0F);
      look.xCoord = look.xCoord + player.posX;
      look.yCoord = look.yCoord + (player.posY + player.eyeHeight - player.yOffset);
      look.zCoord = look.zCoord + player.posZ;

      for (int i = 0; i < seats.length; i++) {
         Vec3 seat = seats[i];
         if (seat != null && this.passengerSeats[i] == null) {
            seat.rotateAroundY((float)(-this.rotationYaw * Math.PI / 180.0));
            double x = this.renderX + seat.xCoord;
            double y = this.renderY + seat.yCoord;
            double z = this.renderZ + seat.zCoord;
            Vec3 delta = Vec3.createVectorHelper(look.xCoord - x, look.yCoord - y, look.zCoord - z);
            double dist = delta.lengthVector();
            if (dist < nearestDist) {
               nearestDist = dist;
               nearestSeat = i;
            }
         }
      }

      if (this.riddenByEntity == null) {
         Vec3 seat = this.getRiderSeatPosition();
         seat.rotateAroundY((float)(-this.rotationYaw * Math.PI / 180.0));
         double x = this.renderX + seat.xCoord;
         double y = this.renderY + seat.yCoord;
         double z = this.renderZ + seat.zCoord;
         Vec3 delta = Vec3.createVectorHelper(look.xCoord - x, look.yCoord - y, look.zCoord - z);
         double dist = delta.lengthVector();
         if (dist < nearestDist) {
            nearestDist = dist;
            nearestSeat = -1;
         }
      }

      return nearestDist > 180.0 ? -2 : nearestSeat;
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      if (!this.worldObj.isRemote) {
         Vec3[] seats = this.getPassengerSeats();

         for (int i = 0; i < this.passengerSeats.length; i++) {
            EntityRailCarRidable.SeatDummyEntity seat = this.passengerSeats[i];
            if (seat != null) {
               if (seat.riddenByEntity == null) {
                  this.passengerSeats[i] = null;
                  seat.setDead();
               } else {
                  Vec3 rot = seats[i];
                  rot.rotateAroundX((float)(this.rotationPitch * Math.PI / 180.0));
                  rot.rotateAroundY((float)(-this.rotationYaw * Math.PI / 180.0));
                  double x = this.renderX + rot.xCoord;
                  double y = this.renderY + rot.yCoord;
                  double z = this.renderZ + rot.zCoord;
                  seat.setPosition(x, y - 1.0, z);
               }
            }
         }
      }
   }

   public void updateRiderPosition() {
      Vec3 offset = this.getRiderSeatPosition();
      offset.rotateAroundX((float)(this.rotationPitch * Math.PI / 180.0));
      offset.rotateAroundY((float)(-this.rotationYaw * Math.PI / 180.0));
      if (this.riddenByEntity != null) {
         this.riddenByEntity.setPosition(this.renderX + offset.xCoord, this.renderY + offset.yCoord, this.renderZ + offset.zCoord);
      }
   }

   public abstract Vec3 getRiderSeatPosition();

   public abstract Vec3[] getPassengerSeats();

   @SideOnly(Side.CLIENT)
   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
      List<String> text = new ArrayList<>();
      text.add("Nearest seat: " + this.getNearestSeat(MainRegistry.proxy.me()));
   }

   public static class SeatDummyEntity extends Entity {
      private int turnProgress;
      private double trainX;
      private double trainY;
      private double trainZ;
      public EntityRailCarRidable train;

      public SeatDummyEntity(World world) {
         super(world);
         this.setSize(0.5F, 0.1F);
      }

      public SeatDummyEntity(World world, EntityRailCarRidable train, int index) {
         this(world);
         this.train = train;
         if (train != null) {
            this.dataWatcher.updateObject(3, train.getEntityId());
         }

         this.dataWatcher.updateObject(4, index);
      }

      protected void entityInit() {
         this.dataWatcher.addObject(3, new Integer(0));
         this.dataWatcher.addObject(4, new Integer(0));
      }

      protected void writeEntityToNBT(NBTTagCompound nbt) {
      }

      public boolean writeToNBTOptional(NBTTagCompound nbt) {
         return false;
      }

      public void readEntityFromNBT(NBTTagCompound nbt) {
         this.setDead();
      }

      public void onUpdate() {
         if (!this.worldObj.isRemote) {
            if (this.train == null || this.train.isDead) {
               this.setDead();
            }
         } else if (this.turnProgress > 0) {
            this.prevRotationYaw = this.rotationYaw;
            double x = this.posX + (this.trainX - this.posX) / this.turnProgress;
            double y = this.posY + (this.trainY - this.posY) / this.turnProgress;
            double z = this.posZ + (this.trainZ - this.posZ) / this.turnProgress;
            this.turnProgress--;
            this.setPosition(x, y, z);
         } else {
            this.setPosition(this.posX, this.posY, this.posZ);
         }
      }

      @SideOnly(Side.CLIENT)
      public void setPositionAndRotation2(double posX, double posY, double posZ, float yaw, float pitch, int turnProg) {
         this.trainX = posX;
         this.trainY = posY;
         this.trainZ = posZ;
         this.turnProgress = turnProg + 2;
      }

      public void updateRiderPosition() {
         if (this.riddenByEntity != null) {
            if (this.train == null) {
               int eid = this.dataWatcher.getWatchableObjectInt(3);
               Entity entity = this.worldObj.getEntityByID(eid);
               if (entity instanceof EntityRailCarRidable) {
                  this.train = (EntityRailCarRidable)entity;
               }
            }

            if (this.train == null) {
               this.riddenByEntity.setPosition(this.posX, this.posY + 1.0, this.posZ);
               return;
            }

            int index = this.dataWatcher.getWatchableObjectInt(4);
            Vec3 rot = this.train.getPassengerSeats()[index];
            rot.rotateAroundX((float)(this.train.rotationPitch * Math.PI / 180.0));
            rot.rotateAroundY((float)(-this.train.rotationYaw * Math.PI / 180.0));
            double x = this.train.renderX + rot.xCoord;
            double y = this.train.renderY + rot.yCoord;
            double z = this.train.renderZ + rot.zCoord;
            this.riddenByEntity.setPosition(x, y, z);
         }
      }
   }
}
