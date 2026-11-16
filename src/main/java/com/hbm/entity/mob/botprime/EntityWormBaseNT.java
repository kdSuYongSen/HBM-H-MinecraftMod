package com.hbm.entity.mob.botprime;

import java.util.List;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public abstract class EntityWormBaseNT extends EntityBurrowingNT {
   public int aggroCooldown = 0;
   public int courseChangeCooldown = 0;
   public double waypointX;
   public double waypointY;
   public double waypointZ;
   protected Entity targetedEntity = null;
   protected boolean canFly = false;
   protected int dmgCooldown = 0;
   protected boolean wasNearGround;
   protected ChunkCoordinates spawnPoint = new ChunkCoordinates();
   protected double attackRange;
   protected double maxSpeed;
   protected double fallSpeed;
   protected double rangeForParts;
   protected EntityLivingBase followed;
   protected int surfaceY;
   private int headID;
   private int partNum;
   protected boolean didCheck;
   protected double maxBodySpeed;
   protected double segmentDistance;
   protected double knockbackDivider;
   public static final IEntitySelector wormSelector = new IEntitySelector() {
      public boolean isEntityApplicable(Entity target) {
         return target instanceof EntityWormBaseNT;
      }
   };

   public EntityWormBaseNT(World world) {
      super(world);
      this.setSize(1.0F, 1.0F);
      this.surfaceY = 60;
      this.renderDistanceWeight = 15.0;
   }

   public int getPartNumber() {
      return this.partNum;
   }

   public void setPartNumber(int num) {
      this.partNum = num;
   }

   public Entity getHead() {
      return this.worldObj.getEntityByID(this.headID);
   }

   public int getHeadID() {
      return this.headID;
   }

   public void setHeadID(int id) {
      this.headID = id;
   }

   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (!this.isEntityInvulnerable()
         && source != DamageSource.drown
         && source != DamageSource.inWall
         && (!(source.getEntity() instanceof EntityWormBaseNT) || ((EntityWormBaseNT)source.getEntity()).getHeadID() != this.getHeadID())) {
         this.setBeenAttacked();
         if (this.getIsHead()) {
            return super.attackEntityFrom(source, amount);
         } else {
            Entity head = this.targetedEntity;
            return head != null ? head.attackEntityFrom(source, amount) : super.attackEntityFrom(source, amount);
         }
      } else {
         return false;
      }
   }

   protected void updateEntityActionState() {
      if (!this.worldObj.isRemote && this.worldObj.difficultySetting == EnumDifficulty.PEACEFUL) {
         this.setDead();
      }

      if (this.targetedEntity != null && this.targetedEntity.isDead) {
         this.targetedEntity = null;
      }

      if (this.posY < -10.0) {
         this.motionY = 1.0;
      } else if (this.posY < 3.0) {
         this.motionY = 0.3;
      }

      if (this.ticksExisted % 5 == 0) {
         this.attackEntitiesInList(this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.expand(0.5, 0.5, 0.5)));
      }
   }

   protected void attackEntitiesInList(List<Entity> targets) {
      for (Entity target : targets) {
         if (target instanceof EntityLivingBase
            && this.canAttackClass(target.getClass())
            && (!(target instanceof EntityWormBaseNT) || ((EntityWormBaseNT)target).getHeadID() != this.getHeadID())) {
            this.attackEntityAsMob(target);
         }
      }
   }

   public boolean canAttackClass(Class clazz) {
      return true;
   }

   public boolean attackEntityAsMob(Entity target) {
      boolean var2 = target.attackEntityFrom(DamageSource.causeMobDamage(this), this.getAttackStrength(target));
      if (var2) {
         this.entityAge = 0;
         double tx = (this.boundingBox.minX + this.boundingBox.maxX) / 2.0;
         double tz = (this.boundingBox.minZ + this.boundingBox.maxZ) / 2.0;
         double ty = (this.boundingBox.minY + this.boundingBox.maxY) / 2.0;
         double deltaX = target.posX - tx;
         double deltaZ = target.posZ - tz;
         double deltaY = target.posY - ty;
         double knockback = this.knockbackDivider * (deltaX * deltaX + deltaZ * deltaZ + deltaY * deltaY + 0.1);
         target.addVelocity(deltaX / knockback, deltaY / knockback, deltaZ / knockback);
      }

      return var2;
   }

   public abstract float getAttackStrength(Entity var1);

   public void addVelocity(double x, double y, double z) {
   }

   public void faceEntity(Entity entity, float yaw, float pitch) {
   }

   protected boolean isCourseTraversable() {
      return this.canFly || this.isEntityInsideOpaqueBlock();
   }

   protected float getSoundVolume() {
      return 5.0F;
   }

   public void setDead() {
      this.playSound(this.getDeathSound(), this.getSoundVolume(), this.getSoundPitch());
      super.setDead();
   }

   public void writeEntityToNBT(NBTTagCompound nbt) {
      super.writeEntityToNBT(nbt);
      nbt.setInteger("wormID", this.getHeadID());
   }

   public void readEntityFromNBT(NBTTagCompound nbt) {
      super.readEntityFromNBT(nbt);
      this.setHeadID(nbt.getInteger("wormID"));
   }

   protected void updateMovement() {
      double targetingRange = 128.0;
      if (this.targetedEntity != null && this.targetedEntity.getDistanceSqToEntity(this) < targetingRange * targetingRange) {
         this.waypointX = this.targetedEntity.posX;
         this.waypointY = this.targetedEntity.posY;
         this.waypointZ = this.targetedEntity.posZ;
      }

      if ((this.ticksExisted % 60 == 0 || this.ticksExisted == 1) && (this.targetedEntity == null || this.followed == null)) {
         this.findEntityToFollow(
            (List<EntityWormBaseNT>)(List) this.worldObj
               .selectEntitiesWithinAABB(EntityLiving.class, this.boundingBox.expand(this.rangeForParts, this.rangeForParts, this.rangeForParts), wormSelector)
         );
      }

      double deltaX = this.waypointX - this.posX;
      double deltaY = this.waypointY - this.posY;
      double deltaZ = this.waypointZ - this.posZ;
      double deltaDist = MathHelper.sqrt_double(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
      if (this.targetedEntity != null) {
         this.faceEntity(this.targetedEntity, 180.0F, 180.0F);
      }

      double speed = Math.max(0.0, Math.min(deltaDist - this.segmentDistance, this.maxBodySpeed));
      if (deltaDist < this.segmentDistance * 0.895) {
         this.motionX *= 0.8;
         this.motionY *= 0.8;
         this.motionZ *= 0.8;
      } else {
         this.motionX = deltaX / deltaDist * speed;
         this.motionY = deltaY / deltaDist * speed;
         this.motionZ = deltaZ / deltaDist * speed;
      }
   }

   protected void findEntityToFollow(List<EntityWormBaseNT> segments) {
      for (EntityWormBaseNT segment : segments) {
         if (segment.getHeadID() == this.getHeadID()) {
            if (segment.getIsHead()) {
               if (this.getPartNumber() == 0) {
                  this.targetedEntity = segment;
               }

               this.followed = segment;
            } else if (segment.getPartNumber() == this.getPartNumber() - 1) {
               this.targetedEntity = segment;
            }
         }
      }

      this.didCheck = true;
   }
}
