package com.hbm.entity.train;

import com.hbm.blocks.ILookOverlay;
import com.hbm.blocks.rail.IRailNTM;
import com.hbm.items.ModItems;
import com.hbm.util.fauxpointtwelve.BlockPos;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import net.minecraftforge.client.event.RenderGameOverlayEvent.Pre;

public abstract class EntityRailCarBase extends Entity implements ILookOverlay {
   public EntityRailCarBase.LogicalTrainUnit ltu;
   public int ltuIndex = 0;
   public boolean isOnRail = true;
   private int turnProgress;
   private double trainX;
   private double trainY;
   private double trainZ;
   private double trainYaw;
   private double trainPitch;
   private float movementYaw;
   private float movementPitch;
   @SideOnly(Side.CLIENT)
   private double velocityX;
   @SideOnly(Side.CLIENT)
   private double velocityY;
   @SideOnly(Side.CLIENT)
   private double velocityZ;
   public double lastRenderX;
   public double lastRenderY;
   public double lastRenderZ;
   public double renderX;
   public double renderY;
   public double renderZ;
   public double cachedSpeed;
   public EntityRailCarBase coupledFront;
   public EntityRailCarBase coupledBack;
   public boolean initDummies = false;
   public EntityRailCarBase.BoundingBoxDummyEntity[] dummies = new EntityRailCarBase.BoundingBoxDummyEntity[0];

   public EntityRailCarBase(World world) {
      super(world);
   }

   protected void entityInit() {
   }

   protected void readEntityFromNBT(NBTTagCompound nbt) {
   }

   protected void writeEntityToNBT(NBTTagCompound nbt) {
   }

   public boolean interactFirst(EntityPlayer player) {
      if (player.getHeldItem() != null && player.getHeldItem().getItem() == ModItems.coupling_tool) {
         for (EntityRailCarBase neighbor : this.worldObj.getEntitiesWithinAABB(EntityRailCarBase.class, this.boundingBox.expand(2.0, 0.0, 2.0))) {
            if (neighbor != this && neighbor.getGauge() == this.getGauge()) {
               EntityRailCarBase.TrainCoupling closestOwnCoupling = null;
               EntityRailCarBase.TrainCoupling closestNeighborCoupling = null;
               double closestDist = Double.POSITIVE_INFINITY;

               for (EntityRailCarBase.TrainCoupling ownCoupling : EntityRailCarBase.TrainCoupling.values()) {
                  for (EntityRailCarBase.TrainCoupling neighborCoupling : EntityRailCarBase.TrainCoupling.values()) {
                     Vec3 ownPos = this.getCouplingPos(ownCoupling);
                     Vec3 neighborPos = neighbor.getCouplingPos(neighborCoupling);
                     if (ownPos != null && neighborPos != null) {
                        Vec3 delta = Vec3.createVectorHelper(
                           ownPos.xCoord - neighborPos.xCoord, ownPos.yCoord - neighborPos.yCoord, ownPos.zCoord - neighborPos.zCoord
                        );
                        double length = delta.lengthVector();
                        if (length < 1.0 && length < closestDist) {
                           closestDist = length;
                           closestOwnCoupling = ownCoupling;
                           closestNeighborCoupling = neighborCoupling;
                        }
                     }
                  }
               }

               if (closestOwnCoupling != null
                  && closestNeighborCoupling != null
                  && this.getCoupledTo(closestOwnCoupling) == null
                  && neighbor.getCoupledTo(closestNeighborCoupling) == null) {
                  this.couple(closestOwnCoupling, neighbor);
                  neighbor.couple(closestNeighborCoupling, this);
                  if (this.ltu != null) {
                     this.ltu.dissolveTrain();
                  }

                  if (neighbor.ltu != null) {
                     neighbor.ltu.dissolveTrain();
                  }

                  player.swingItem();
                  player.addChatComponentMessage(
                     new ChatComponentText(
                        "Coupled "
                           + this.hashCode()
                           + " ("
                           + closestOwnCoupling.name()
                           + ") to "
                           + neighbor.hashCode()
                           + " ("
                           + closestNeighborCoupling.name()
                           + ")"
                     )
                  );
                  return true;
               }
            }
         }
      }

      if (this.ltu != null) {
         String id = Integer.toHexString(this.ltu.hashCode());

         for (EntityRailCarBase train : this.ltu.trains) {
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "debug");
            data.setInteger("color", 255);
            data.setFloat("scale", 1.5F);
            data.setString("text", id + " (#" + train.ltuIndex + ")");
         }
      }

      return false;
   }

   public void onUpdate() {
      if (this.worldObj.isRemote) {
         this.prevPosX = this.posX;
         this.prevPosY = this.posY;
         this.prevPosZ = this.posZ;
         if (this.turnProgress > 0) {
            this.prevRotationYaw = this.rotationYaw;
            double x = this.posX + (this.trainX - this.posX) / this.turnProgress;
            double y = this.posY + (this.trainY - this.posY) / this.turnProgress;
            double z = this.posZ + (this.trainZ - this.posZ) / this.turnProgress;
            double yaw = MathHelper.wrapAngleTo180_double(this.trainYaw - this.rotationYaw);
            this.rotationYaw = (float)(this.rotationYaw + yaw / this.turnProgress);
            this.rotationPitch = (float)(this.rotationPitch + (this.trainPitch - this.rotationPitch) / this.turnProgress);
            this.turnProgress--;
            this.setPosition(x, y, z);
            this.setRotation(this.rotationYaw, this.rotationPitch);
         } else {
            this.setPosition(this.posX, this.posY, this.posZ);
            this.setRotation(this.rotationYaw, this.rotationPitch);
         }

         BlockPos anchor = this.getCurrentAnchorPos();
         Vec3 frontPos = this.getRelPosAlongRail(
            anchor, this.getLengthSpan(), new IRailNTM.MoveContext(IRailNTM.RailCheckType.FRONT, this.getCollisionSpan() - this.getLengthSpan())
         );
         Vec3 backPos = this.getRelPosAlongRail(
            anchor, -this.getLengthSpan(), new IRailNTM.MoveContext(IRailNTM.RailCheckType.BACK, this.getCollisionSpan() - this.getLengthSpan())
         );
         this.lastRenderX = this.renderX;
         this.lastRenderY = this.renderY;
         this.lastRenderZ = this.renderZ;
         if (frontPos != null && backPos != null) {
            this.renderX = (frontPos.xCoord + backPos.xCoord) / 2.0;
            this.renderY = (frontPos.yCoord + backPos.yCoord) / 2.0;
            this.renderZ = (frontPos.zCoord + backPos.zCoord) / 2.0;
         } else {
            this.renderX = this.posX;
            this.renderY = this.posY;
            this.renderZ = this.posZ;
         }
      } else {
         if (!this.isOnRail) {
            if (this.coupledFront != null) {
               this.coupledFront.couple(this.coupledFront.getCouplingFrom(this), null);
            }

            if (this.coupledBack != null) {
               this.coupledBack.couple(this.coupledBack.getCouplingFrom(this), null);
            }

            this.coupledFront = null;
            this.coupledBack = null;
         }

         if (this.coupledFront != null && this.coupledFront.isDead) {
            this.coupledFront = null;
            if (this.ltu != null) {
               this.ltu.dissolveTrain();
            }
         }

         if (this.coupledBack != null && this.coupledBack.isDead) {
            this.coupledBack = null;
            if (this.ltu != null) {
               this.ltu.dissolveTrain();
            }
         }

         if (this.ltu == null && (this.coupledFront == null || this.coupledBack == null) && this.isOnRail) {
            EntityRailCarBase.LogicalTrainUnit.generateTrain(this);
         }

         if (!this.isOnRail) {
            Vec3 motion = Vec3.createVectorHelper(0.0, 0.0, this.cachedSpeed);
            motion.rotateAroundY((float)(-this.rotationYaw * Math.PI / 180.0));
            this.moveEntity(motion.xCoord, motion.yCoord - 0.04, motion.zCoord);
            this.renderX = this.posX;
            this.renderY = this.posY;
            this.renderZ = this.posZ;
            this.cachedSpeed *= 0.95;
         }

         EntityRailCarBase.DummyConfig[] definitions = this.getDummies();
         if (!this.initDummies) {
            this.dummies = new EntityRailCarBase.BoundingBoxDummyEntity[definitions.length];

            for (int i = 0; i < definitions.length; i++) {
               EntityRailCarBase.DummyConfig def = definitions[i];
               EntityRailCarBase.BoundingBoxDummyEntity dummy = new EntityRailCarBase.BoundingBoxDummyEntity(this.worldObj, this, def.width, def.height);
               Vec3 rot = Vec3.createVectorHelper(def.offset.xCoord, def.offset.yCoord, def.offset.zCoord);
               rot.rotateAroundY((float)(-this.rotationYaw * Math.PI / 180.0));
               double x = this.posX + rot.xCoord;
               double y = this.posY + rot.yCoord;
               double z = this.posZ + rot.zCoord;
               dummy.setPosition(x, y, z);
               dummy.setSize(def.width, def.height);
               this.worldObj.spawnEntityInWorld(dummy);
               this.dummies[i] = dummy;
            }

            this.initDummies = true;
         }

         if (this.renderY != 0.0) {
            for (int i = 0; i < definitions.length; i++) {
               EntityRailCarBase.DummyConfig def = definitions[i];
               EntityRailCarBase.BoundingBoxDummyEntity dummy = this.dummies[i];
               Vec3 rot = Vec3.createVectorHelper(def.offset.xCoord, def.offset.yCoord, def.offset.zCoord);
               rot.rotateAroundX((float)(this.rotationPitch * Math.PI / 180.0));
               rot.rotateAroundY((float)(-this.rotationYaw * Math.PI / 180.0));
               double x = this.renderX + rot.xCoord;
               double y = this.renderY + rot.yCoord;
               double z = this.renderZ + rot.zCoord;
               dummy.setPosition(x, y, z);
            }
         }
      }
   }

   public Vec3 getRelPosAlongRail(BlockPos anchor, double distanceToCover, IRailNTM.MoveContext context) {
      return getRelPosAlongRail(
         anchor, distanceToCover, this.getGauge(), this.worldObj, Vec3.createVectorHelper(this.posX, this.posY, this.posZ), this.rotationYaw, context
      );
   }

   public static Vec3 getRelPosAlongRail(
      BlockPos anchor, double distanceToCover, IRailNTM.TrackGauge gauge, World worldObj, Vec3 next, float yaw, IRailNTM.MoveContext context
   ) {
      if (distanceToCover < 0.0) {
         distanceToCover *= -1.0;
         yaw += 180.0F;
      }

      int it = 0;

      while (++it <= 30) {
         int x = anchor.getX();
         int y = anchor.getY();
         int z = anchor.getZ();
         Block block = worldObj.getBlock(x, y, z);
         Vec3 rot = Vec3.createVectorHelper(0.0, 0.0, 1.0);
         rot.rotateAroundY((float)(-yaw * Math.PI / 180.0));
         if (!(block instanceof IRailNTM)) {
            return null;
         }

         IRailNTM rail = (IRailNTM)block;
         if (it == 1) {
            next = rail.getTravelLocation(
               worldObj, x, y, z, next.xCoord, next.yCoord, next.zCoord, rot.xCoord, rot.yCoord, rot.zCoord, 0.0, new IRailNTM.RailContext(), context
            );
         }

         boolean flip = distanceToCover < 0.0;
         if (rail.getGauge(worldObj, x, y, z) != gauge) {
            return null;
         }

         IRailNTM.RailContext info = new IRailNTM.RailContext();
         Vec3 prev = next;
         next = rail.getTravelLocation(
            worldObj, x, y, z, next.xCoord, next.yCoord, next.zCoord, rot.xCoord, rot.yCoord, rot.zCoord, distanceToCover, info, context
         );
         distanceToCover = info.overshoot;
         anchor = info.pos;
         yaw = generateYaw(next, prev) * (flip ? -1 : 1);
         if (distanceToCover == 0.0) {
            return next;
         }
      }

      return null;
   }

   public static float generateYaw(Vec3 front, Vec3 back) {
      double deltaX = front.xCoord - back.xCoord;
      double deltaZ = front.zCoord - back.zCoord;
      double radians = -Math.atan2(deltaX, deltaZ);
      return (float)MathHelper.wrapAngleTo180_double(radians * 180.0 / Math.PI);
   }

   public static void updateMotion(World world) {
      Set<EntityRailCarBase.LogicalTrainUnit> ltus = new HashSet<>();

      for (Object o : world.loadedEntityList) {
         if (o instanceof EntityRailCarBase) {
            EntityRailCarBase train = (EntityRailCarBase)o;
            if (train.ltu != null) {
               ltus.add(train.ltu);
            }
         }
      }

      for (EntityRailCarBase.LogicalTrainUnit ltu : ltus) {
         double speed = ltu.getTotalSpeed() + ltu.pushForce;
         if (Math.abs(speed) < 0.001) {
            speed = 0.0;
         }

         for (EntityRailCarBase car : ltu.trains) {
            car.cachedSpeed = speed;
         }

         if (ltu.trains.length == 1) {
            EntityRailCarBase train = ltu.trains[0];
            BlockPos anchor = new BlockPos(train.posX, train.posY, train.posZ);
            Vec3 newPos = train.getRelPosAlongRail(anchor, speed, new IRailNTM.MoveContext(IRailNTM.RailCheckType.CORE, 0.0));
            if (newPos == null) {
               train.derail();
               ltu.dissolveTrain();
            } else {
               train.setPosition(newPos.xCoord, newPos.yCoord, newPos.zCoord);
               anchor = train.getCurrentAnchorPos();
               Vec3 frontPos = train.getRelPosAlongRail(
                  anchor, train.getLengthSpan(), new IRailNTM.MoveContext(IRailNTM.RailCheckType.FRONT, train.getCollisionSpan() - train.getLengthSpan())
               );
               Vec3 backPos = train.getRelPosAlongRail(
                  anchor, -train.getLengthSpan(), new IRailNTM.MoveContext(IRailNTM.RailCheckType.BACK, train.getCollisionSpan() - train.getLengthSpan())
               );
               if (frontPos != null && backPos != null) {
                  ltu.setRenderPos(train, frontPos, backPos);
                  ltu.pushForce = 0.0;
                  ltu.collideTrain(speed);
               } else {
                  train.derail();
                  ltu.dissolveTrain();
               }
            }
         } else {
            if (speed == 0.0) {
               ltu.combineWagons();
            } else {
               ltu.moveTrainByApproach(speed);
            }

            ltu.pushForce = 0.0;
            ltu.collideTrain(speed);
         }
      }
   }

   public abstract double getCurrentSpeed();

   public abstract double getMaxRailSpeed();

   public abstract IRailNTM.TrackGauge getGauge();

   public abstract double getLengthSpan();

   public abstract double getCollisionSpan();

   public BlockPos getCurrentAnchorPos() {
      return new BlockPos(this.posX, this.posY + 0.25, this.posZ);
   }

   public void derail() {
      this.isOnRail = false;
   }

   @SideOnly(Side.CLIENT)
   public void setPositionAndRotation2(double posX, double posY, double posZ, float yaw, float pitch, int turnProg) {
      this.trainX = posX;
      this.trainY = posY;
      this.trainZ = posZ;
      this.trainPitch = pitch;
      this.turnProgress = turnProg + 2;
      this.motionX = this.velocityX;
      this.motionY = this.velocityY;
      this.motionZ = this.velocityZ;
      this.trainYaw = this.movementYaw;
      this.trainPitch = this.movementPitch;
   }

   @SideOnly(Side.CLIENT)
   public void setVelocity(double mX, double mY, double mZ) {
      this.movementYaw = (float)this.motionX * 360.0F;
      this.movementPitch = (float)this.motionY * 360.0F;
      this.velocityX = this.motionX = mX;
      this.velocityY = this.motionY = mY;
      this.velocityZ = this.motionZ = mZ;
   }

   public EntityRailCarBase.DummyConfig[] getDummies() {
      return new EntityRailCarBase.DummyConfig[0];
   }

   public double getCouplingDist(EntityRailCarBase.TrainCoupling coupling) {
      return 0.0;
   }

   public Vec3 getCouplingPos(EntityRailCarBase.TrainCoupling coupling) {
      double dist = this.getCouplingDist(coupling);
      if (dist <= 0.0) {
         return null;
      } else {
         if (coupling == EntityRailCarBase.TrainCoupling.BACK) {
            dist *= -1.0;
         }

         Vec3 rot = Vec3.createVectorHelper(0.0, 0.0, dist);
         rot.rotateAroundY((float)(-this.rotationYaw * Math.PI / 180.0));
         rot.xCoord = rot.xCoord + this.renderX;
         rot.yCoord = rot.yCoord + this.renderY;
         rot.zCoord = rot.zCoord + this.renderZ;
         return rot;
      }
   }

   public EntityRailCarBase getCoupledTo(EntityRailCarBase.TrainCoupling coupling) {
      return coupling == EntityRailCarBase.TrainCoupling.FRONT
         ? this.coupledFront
         : (coupling == EntityRailCarBase.TrainCoupling.BACK ? this.coupledBack : null);
   }

   public EntityRailCarBase.TrainCoupling getCouplingFrom(EntityRailCarBase coupledTo) {
      return coupledTo == this.coupledFront
         ? EntityRailCarBase.TrainCoupling.FRONT
         : (coupledTo == this.coupledBack ? EntityRailCarBase.TrainCoupling.BACK : null);
   }

   public void couple(EntityRailCarBase.TrainCoupling coupling, EntityRailCarBase to) {
      if (coupling == EntityRailCarBase.TrainCoupling.FRONT) {
         this.coupledFront = to;
      }

      if (coupling == EntityRailCarBase.TrainCoupling.BACK) {
         this.coupledBack = to;
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public void printHook(Pre event, World world, int x, int y, int z) {
   }

   public static class BoundingBoxDummyEntity extends Entity implements ILookOverlay {
      private int turnProgress;
      private double trainX;
      private double trainY;
      private double trainZ;
      public EntityRailCarBase train;

      public BoundingBoxDummyEntity(World world) {
         this(world, null, 1.0F, 1.0F);
      }

      public BoundingBoxDummyEntity(World world, EntityRailCarBase train, float width, float height) {
         super(world);
         this.setSize(width, height);
         this.train = train;
         if (train != null) {
            this.dataWatcher.updateObject(3, train.getEntityId());
         }
      }

      protected void setSize(float width, float height) {
         super.setSize(width, height);
         this.dataWatcher.updateObject(4, width);
         this.dataWatcher.updateObject(5, height);
      }

      protected void entityInit() {
         this.dataWatcher.addObject(3, new Integer(0));
         this.dataWatcher.addObject(4, new Float(1.0F));
         this.dataWatcher.addObject(5, new Float(1.0F));
      }

      protected void writeEntityToNBT(NBTTagCompound nbt) {
      }

      public boolean writeToNBTOptional(NBTTagCompound nbt) {
         return false;
      }

      public void readEntityFromNBT(NBTTagCompound nbt) {
         this.setDead();
      }

      public boolean canBePushed() {
         return true;
      }

      public boolean canBeCollidedWith() {
         return !this.isDead;
      }

      public boolean attackEntityFrom(DamageSource source, float amount) {
         return this.train != null ? this.train.attackEntityFrom(source, amount) : super.attackEntityFrom(source, amount);
      }

      public boolean interactFirst(EntityPlayer player) {
         return this.train != null ? this.train.interactFirst(player) : super.interactFirst(player);
      }

      public void onUpdate() {
         if (!this.worldObj.isRemote) {
            if (this.train == null || this.train.isDead) {
               this.setDead();
            }
         } else {
            if (this.turnProgress > 0) {
               this.prevRotationYaw = this.rotationYaw;
               double x = this.posX + (this.trainX - this.posX) / this.turnProgress;
               double y = this.posY + (this.trainY - this.posY) / this.turnProgress;
               double z = this.posZ + (this.trainZ - this.posZ) / this.turnProgress;
               this.turnProgress--;
               this.setPosition(x, y, z);
            } else {
               this.setPosition(this.posX, this.posY, this.posZ);
            }

            this.setSize(this.dataWatcher.getWatchableObjectFloat(4), this.dataWatcher.getWatchableObjectFloat(5));
         }
      }

      @SideOnly(Side.CLIENT)
      public void setPositionAndRotation2(double posX, double posY, double posZ, float yaw, float pitch, int turnProg) {
         this.trainX = posX;
         this.trainY = posY;
         this.trainZ = posZ;
         this.turnProgress = turnProg + 2;
      }

      @Override
      public void printHook(Pre event, World world, int x, int y, int z) {
         Entity e = this.worldObj.getEntityByID(this.dataWatcher.getWatchableObjectInt(3));
         if (e instanceof EntityRailCarBase) {
            ((EntityRailCarBase)e).printHook(event, world, x, y, z);
         }
      }
   }

   public static class DummyConfig {
      public Vec3 offset;
      public float width;
      public float height;

      public DummyConfig(float width, float height, Vec3 offset) {
         this.width = width;
         this.height = height;
         this.offset = offset;
      }
   }

   public static class LogicalTrainUnit {
      protected double pushForce;
      protected EntityRailCarBase[] trains;

      public static EntityRailCarBase.LogicalTrainUnit generateTrain(EntityRailCarBase train) {
         List<EntityRailCarBase> links = new ArrayList<>();
         Set<EntityRailCarBase> brake = new HashSet<>();
         EntityRailCarBase.LogicalTrainUnit ltu = new EntityRailCarBase.LogicalTrainUnit();
         if (train.coupledFront == null && train.coupledBack == null) {
            ltu.trains = new EntityRailCarBase[]{train};
            train.ltu = ltu;
            train.ltuIndex = 0;
            return ltu;
         } else {
            EntityRailCarBase current = train;
            EntityRailCarBase next = null;

            do {
               next = null;
               if (current.coupledFront != null && !brake.contains(current.coupledFront)) {
                  next = current.coupledFront;
               }

               if (current.coupledBack != null && !brake.contains(current.coupledBack)) {
                  next = current.coupledBack;
               }

               links.add(current);
               brake.add(current);
               current = next;
            } while (next != null);

            ltu.trains = new EntityRailCarBase[links.size()];

            for (int i = 0; i < ltu.trains.length; ltu.trains[i].ltuIndex = i++) {
               ltu.trains[i] = links.get(i);
               ltu.trains[i].ltu = ltu;
            }

            return ltu;
         }
      }

      public void dissolveTrain() {
         for (EntityRailCarBase train : this.trains) {
            train.ltu = null;
            train.ltuIndex = 0;
         }
      }

      public void combineWagons() {
         if (this.trains.length > 1) {
            boolean odd = this.trains.length % 2 == 1;
            int centerIndex = odd ? this.trains.length / 2 : this.trains.length / 2 - 1;
            EntityRailCarBase center = this.trains[centerIndex];
            EntityRailCarBase prev = center;

            for (int i = centerIndex - 1; i >= 0; i--) {
               EntityRailCarBase next = this.trains[i];
               this.moveWagonTo(prev, next);
               prev = next;
            }

            prev = center;

            for (int i = centerIndex + 1; i < this.trains.length; i++) {
               EntityRailCarBase next = this.trains[i];
               this.moveWagonTo(prev, next);
               prev = next;
            }
         }
      }

      public void moveWagonTo(EntityRailCarBase moveTo, EntityRailCarBase moving) {
         EntityRailCarBase.TrainCoupling prevCouple = moveTo.getCouplingFrom(moving);
         EntityRailCarBase.TrainCoupling nextCouple = moving.getCouplingFrom(moveTo);
         Vec3 prevLoc = moveTo.getCouplingPos(prevCouple);
         Vec3 nextLoc = moving.getCouplingPos(nextCouple);
         Vec3 delta = Vec3.createVectorHelper(prevLoc.xCoord - nextLoc.xCoord, 0.0, prevLoc.zCoord - nextLoc.zCoord);
         double len = delta.lengthVector();
         len /= 0.5 / (len * len) + 1.0;
         BlockPos anchor = new BlockPos(moving.posX, moving.posY, moving.posZ);
         Vec3 trainPos = Vec3.createVectorHelper(moving.posX, moving.posY, moving.posZ);
         float yaw = EntityRailCarBase.generateYaw(prevLoc, nextLoc);
         Vec3 newPos = EntityRailCarBase.getRelPosAlongRail(
            anchor, len, moving.getGauge(), moving.worldObj, trainPos, yaw, new IRailNTM.MoveContext(IRailNTM.RailCheckType.CORE, 0.0)
         );
         moving.setPosition(newPos.xCoord, newPos.yCoord, newPos.zCoord);
         anchor = moving.getCurrentAnchorPos();
         Vec3 frontPos = moving.getRelPosAlongRail(
            anchor, moving.getLengthSpan(), new IRailNTM.MoveContext(IRailNTM.RailCheckType.FRONT, moving.getCollisionSpan() - moving.getLengthSpan())
         );
         Vec3 backPos = moving.getRelPosAlongRail(
            anchor, -moving.getLengthSpan(), new IRailNTM.MoveContext(IRailNTM.RailCheckType.BACK, moving.getCollisionSpan() - moving.getLengthSpan())
         );
         if (frontPos != null && backPos != null) {
            this.setRenderPos(moving, frontPos, backPos);
         } else {
            moving.derail();
            this.dissolveTrain();
         }
      }

      @Deprecated
      public void moveTrain() {
         EntityRailCarBase prev = this.trains[0];
         EntityRailCarBase.TrainCoupling dir = prev.getCouplingFrom(null);
         double totalSpeed = 0.0;
         double maxSpeed = Double.POSITIVE_INFINITY;

         for (EntityRailCarBase train : this.trains) {
            boolean con = train.getCouplingFrom(prev) == dir;
            double speed = train.getCurrentSpeed();
            if (!con) {
               speed *= -1.0;
            }

            totalSpeed += speed;
            maxSpeed = Math.min(maxSpeed, train.getMaxRailSpeed());
            prev = train;
         }

         if (Math.abs(totalSpeed) > maxSpeed) {
            totalSpeed = maxSpeed * Math.signum(totalSpeed);
         }

         this.moveTrainBy(totalSpeed);
      }

      @Deprecated
      public void moveTrainBy(double totalSpeed) {
         for (EntityRailCarBase train : this.trains) {
            BlockPos anchor = train.getCurrentAnchorPos();
            Vec3 corePos = train.getRelPosAlongRail(anchor, totalSpeed, new IRailNTM.MoveContext(IRailNTM.RailCheckType.CORE, 0.0));
            if (corePos == null) {
               train.derail();
               this.dissolveTrain();
               return;
            }

            train.setPosition(corePos.xCoord, corePos.yCoord, corePos.zCoord);
            anchor = train.getCurrentAnchorPos();
            Vec3 frontPos = train.getRelPosAlongRail(anchor, train.getLengthSpan(), new IRailNTM.MoveContext(IRailNTM.RailCheckType.FRONT, 0.0));
            Vec3 backPos = train.getRelPosAlongRail(anchor, -train.getLengthSpan(), new IRailNTM.MoveContext(IRailNTM.RailCheckType.BACK, 0.0));
            if (frontPos == null || backPos == null) {
               train.derail();
               this.dissolveTrain();
               return;
            }

            train.renderX = (frontPos.xCoord + backPos.xCoord) / 2.0;
            train.renderY = (frontPos.yCoord + backPos.yCoord) / 2.0;
            train.renderZ = (frontPos.zCoord + backPos.zCoord) / 2.0;
            train.prevRotationYaw = train.rotationYaw;
            train.rotationYaw = train.movementYaw = EntityRailCarBase.generateYaw(frontPos, backPos);
            train.motionX = train.rotationYaw / 360.0;
            train.velocityChanged = true;
         }
      }

      public double getTotalSpeed() {
         EntityRailCarBase prev = this.trains[0];
         double totalSpeed = 0.0;
         double maxSpeed = Double.POSITIVE_INFINITY;
         boolean reverseTheReverse = prev.getCouplingFrom(null) == EntityRailCarBase.TrainCoupling.BACK;
         if (this.trains.length == 1) {
            return prev.getCurrentSpeed();
         } else {
            for (EntityRailCarBase train : this.trains) {
               boolean reverse = false;
               EntityRailCarBase conFront = train.getCoupledTo(EntityRailCarBase.TrainCoupling.FRONT);
               EntityRailCarBase conBack = train.getCoupledTo(EntityRailCarBase.TrainCoupling.BACK);
               if (conFront != null && conFront.ltuIndex > train.ltuIndex) {
                  reverse = true;
               }

               if (conBack != null && conBack.ltuIndex < train.ltuIndex) {
                  reverse = true;
               }

               reverse ^= reverseTheReverse;
               double speed = train.getCurrentSpeed();
               if (reverse) {
                  speed *= -1.0;
               }

               totalSpeed += speed;
               maxSpeed = Math.min(maxSpeed, train.getMaxRailSpeed());
            }

            if (Math.abs(totalSpeed) > maxSpeed) {
               totalSpeed = maxSpeed * Math.signum(totalSpeed);
            }

            return totalSpeed;
         }
      }

      public void moveTrainByApproach(double speed) {
         EntityRailCarBase previous = null;
         EntityRailCarBase first = this.trains[0];
         boolean forward = speed > 0.0;
         boolean order = forward ^ first.getCouplingFrom(null) == EntityRailCarBase.TrainCoupling.BACK;

         for (int i = order ? 0 : this.trains.length - 1; order ? i < this.trains.length : i >= 0; i += order ? 1 : -1) {
            EntityRailCarBase current = this.trains[i];
            if (previous == null) {
               if (first == current) {
                  speed *= -1.0;
               }

               boolean inReverse = first.getCouplingFrom(null) == current.getCouplingFrom(null);
               int sigNum = inReverse ? 1 : -1;
               BlockPos anchor = current.getCurrentAnchorPos();
               Vec3 frontPos = current.getRelPosAlongRail(
                  anchor,
                  (speed + current.getLengthSpan()) * -sigNum,
                  new IRailNTM.MoveContext(IRailNTM.RailCheckType.FRONT, current.getCollisionSpan() - current.getLengthSpan())
               );
               if (frontPos == null) {
                  current.derail();
                  this.dissolveTrain();
                  return;
               }

               anchor = current.getCurrentAnchorPos();
               Vec3 corePos = current.getRelPosAlongRail(anchor, speed * -sigNum, new IRailNTM.MoveContext(IRailNTM.RailCheckType.CORE, 0.0));
               current.setPosition(corePos.xCoord, corePos.yCoord, corePos.zCoord);
               Vec3 backPos = current.getRelPosAlongRail(
                  anchor,
                  (speed - current.getLengthSpan()) * -sigNum,
                  new IRailNTM.MoveContext(IRailNTM.RailCheckType.BACK, current.getCollisionSpan() - current.getLengthSpan())
               );
               if (frontPos == null || backPos == null) {
                  current.derail();
                  this.dissolveTrain();
                  return;
               }

               this.setRenderPos(current, inReverse ? backPos : frontPos, inReverse ? frontPos : backPos);
            } else {
               this.moveWagonTo(previous, current);
            }

            previous = current;
         }
      }

      public void setRenderPos(EntityRailCarBase current, Vec3 frontPos, Vec3 backPos) {
         current.renderX = (frontPos.xCoord + backPos.xCoord) / 2.0;
         current.renderY = (frontPos.yCoord + backPos.yCoord) / 2.0;
         current.renderZ = (frontPos.zCoord + backPos.zCoord) / 2.0;
         current.prevRotationYaw = current.rotationYaw;
         current.rotationYaw = current.movementYaw = EntityRailCarBase.generateYaw(frontPos, backPos);
         Vec3 delta = Vec3.createVectorHelper(frontPos.xCoord - backPos.xCoord, frontPos.yCoord - backPos.yCoord, frontPos.zCoord - backPos.zCoord);
         current.rotationPitch = current.movementPitch = (float)(Math.asin(delta.yCoord / delta.lengthVector()) * 180.0 / Math.PI);
         current.motionX = current.rotationYaw / 360.0;
         current.motionY = current.rotationPitch / 360.0;
         current.velocityChanged = true;
      }

      public void collideTrain(double speed) {
         EntityRailCarBase collidingTrain = speed > 0.0 ? this.trains[0] : this.trains[this.trains.length - 1];
         List<EntityRailCarBase> intersect = collidingTrain.worldObj
            .getEntitiesWithinAABB(EntityRailCarBase.class, collidingTrain.boundingBox.expand(1.0, 1.0, 1.0));
         EntityRailCarBase collidesWith = null;

         for (EntityRailCarBase train : intersect) {
            if (train.ltu != null && train.ltu != this) {
               collidesWith = train;
               break;
            }
         }

         if (collidesWith != null) {
            Vec3 delta = Vec3.createVectorHelper(collidingTrain.posX - collidesWith.posX, 0.0, collidingTrain.posZ - collidesWith.posZ);
            double totalSpan = collidingTrain.getCollisionSpan() + collidesWith.getCollisionSpan();
            double diff = delta.lengthVector();
            if (!(diff > totalSpan)) {
               double push = totalSpan - diff;
               EntityRailCarBase[][] whatever = new EntityRailCarBase[][]{{collidingTrain, collidesWith}, {collidesWith, collidingTrain}};

               for (EntityRailCarBase[] array : whatever) {
                  EntityRailCarBase.LogicalTrainUnit ltu = array[0].ltu;
                  if (ltu.trains.length == 1) {
                     Vec3 rot = Vec3.createVectorHelper(0.0, 0.0, array[0].getCollisionSpan());
                     rot.rotateAroundX((float)(array[0].rotationPitch * Math.PI / 180.0));
                     rot.rotateAroundY((float)(-array[0].rotationYaw * Math.PI / 180.0));
                     Vec3 forward = Vec3.createVectorHelper(array[1].posX - (array[0].posX + rot.xCoord), 0.0, array[1].posZ - (array[0].posZ + rot.zCoord));
                     Vec3 backward = Vec3.createVectorHelper(array[1].posX - (array[0].posX - rot.xCoord), 0.0, array[1].posZ - (array[0].posZ - rot.zCoord));
                     if (forward.lengthVector() > backward.lengthVector()) {
                        ltu.pushForce += push;
                     } else {
                        ltu.pushForce -= push;
                     }
                  } else if (array[0].ltuIndex < ltu.trains.length / 2) {
                     ltu.pushForce -= push;
                  } else {
                     ltu.pushForce += push;
                  }
               }
            }
         }
      }
   }

   public static enum TrainCoupling {
      FRONT,
      BACK;
   }
}
