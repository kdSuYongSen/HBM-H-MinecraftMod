package com.hbm.entity.mob;

import com.hbm.entity.mob.ai.EntityAINearestAttackableTargetNT;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public abstract class EntityBurrowingSwingingBase extends EntityBurrowingBase {
   protected Entity targetedEntity = null;
   protected boolean wasNearGround = false;
   public int courseChangeCooldown = 0;
   public int aggroCooldown = 0;
   public double waypointX;
   public double waypointY;
   public double waypointZ;
   protected ChunkCoordinates spawnPoint = new ChunkCoordinates();
   public boolean lastInGround = false;

   public EntityBurrowingSwingingBase(World world) {
      super(world);
      this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
      this.targetTasks.addTask(2, new EntityAINearestAttackableTargetNT(this, EntityPlayer.class, 0, false, false, null, 128.0));
   }

   public void onUpdate() {
      this.prevRotationYaw = this.rotationYaw;
      this.prevRotationPitch = this.rotationPitch;
      super.onUpdate();
      double dx = this.motionX;
      double dy = this.motionY;
      double dz = this.motionZ;
      float f3 = MathHelper.sqrt_double(dx * dx + dz * dz);
      this.rotationYaw = (float)(Math.atan2(dx, dz) * 180.0 / Math.PI);
      this.rotationPitch = (float)(Math.atan2(dy, f3) * 180.0 / Math.PI);
      boolean inGround = this.isEntityInsideOpaqueBlock();
      if (this.lastInGround != inGround) {
         this.worldObj.playSoundAtEntity(this, "hbm:block.debris", 1.0F, 1.0F);
         double mod = 0.25;
         if (inGround) {
            mod *= -1.0;
         }

         for (int i = 0; i < 10; i++) {
            double dev = 0.05;
            this.worldObj
               .spawnParticle(
                  "cloud",
                  this.posX,
                  this.posY,
                  this.posZ,
                  this.motionX * mod + this.rand.nextGaussian() * dev,
                  this.motionY * mod + this.rand.nextGaussian() * dev,
                  this.motionZ * mod + this.rand.nextGaussian() * dev
               );
         }
      }

      this.lastInGround = inGround;
   }

   protected void updateAITasks() {
      this.updateEntityActionState();
      super.updateAITasks();
      this.updateSwingingMovement();
   }

   @Override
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

      if (this.ticksExisted % 2 == 0) {
         this.attackEntitiesInList(this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.expand(0.5, 0.5, 0.5)));
      }
   }

   protected void attackEntitiesInList(List<Entity> targets) {
      for (Entity target : targets) {
         if (target instanceof EntityLivingBase && this.canAttackClass(target.getClass())) {
            this.attackEntityAsMob(target);
         }
      }
   }

   public boolean attackEntityAsMob(Entity target) {
      boolean hit = target.attackEntityFrom(
         DamageSource.causeMobDamage(this), (float)this.getEntityAttribute(SharedMonsterAttributes.attackDamage).getAttributeValue()
      );
      if (hit) {
         this.entityAge = 0;
         double tx = (this.boundingBox.minX + this.boundingBox.maxX) / 2.0;
         double tz = (this.boundingBox.minZ + this.boundingBox.maxZ) / 2.0;
         double ty = (this.boundingBox.minY + this.boundingBox.maxY) / 2.0;
         double deltaX = target.posX - tx;
         double deltaZ = target.posZ - tz;
         double deltaY = target.posY - ty;
         double knockback = 0.5 * (deltaX * deltaX + deltaZ * deltaZ + deltaY * deltaY + 0.1);
         target.addVelocity(deltaX / knockback, deltaY / knockback, deltaZ / knockback);
      }

      return hit;
   }

   protected void updateSwingingMovement() {
      double deltaX = this.waypointX - this.posX;
      double deltaY = this.waypointY - this.posY;
      double deltaZ = this.waypointZ - this.posZ;
      double delta = Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
      if (this.courseChangeCooldown-- <= 0) {
         this.courseChangeCooldown = this.courseChangeCooldown + this.getRNG().nextInt(5) + 5;
         double speed = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getBaseValue();
         if (!this.canSupportMovement()) {
            speed /= 4.0;
         }

         this.motionX += deltaX / delta * speed;
         this.motionY += deltaY / delta * speed;
         this.motionZ += deltaZ / delta * speed;
      }

      if (!this.canSupportMovement() && !this.wasNearGround) {
         this.motionY = this.motionY - this.getGravity();
      }

      this.aggroCooldown--;
      if (this.getAttackTarget() != null) {
         if (this.aggroCooldown <= 0) {
            this.targetedEntity = this.getAttackTarget();
            this.aggroCooldown = this.getAggroCooldown();
         }
      } else if (this.targetedEntity == null) {
         this.waypointX = this.spawnPoint.posX - 50 + this.getRNG().nextInt(100);
         this.waypointY = this.spawnPoint.posY - 30 + this.getRNG().nextInt(60);
         this.waypointZ = this.spawnPoint.posZ - 50 + this.getRNG().nextInt(100);
      }

      this.rotationYaw = -((float)(-(Math.atan2(this.motionX, this.motionZ) * 180.0 / Math.PI)));
      this.rotationPitch = (float)(
         -(Math.atan2(this.motionY, MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ)) * 180.0 / Math.PI)
      );
      double range = 100.0;
      if (this.targetedEntity == null || !(this.targetedEntity.getDistanceSqToEntity(this) < range * range)) {
         this.waypointX = this.spawnPoint.posX - 20 + this.getRNG().nextInt(40);
         this.waypointY = this.spawnPoint.posY - 5 + this.getRNG().nextInt(100);
         this.waypointZ = this.spawnPoint.posZ - 20 + this.getRNG().nextInt(40);
      } else if (!this.canSupportMovement() && !this.wasNearGround) {
         this.waypointX = this.targetedEntity.posX;
         this.waypointY = 10.0;
         this.waypointZ = this.targetedEntity.posZ;
         if (this.posY < 15.0) {
            this.wasNearGround = true;
         }
      } else {
         this.waypointX = this.targetedEntity.posX;
         this.waypointY = this.targetedEntity.posY + this.targetedEntity.height * 0.5;
         this.waypointZ = this.targetedEntity.posZ;
         int surface = this.worldObj.getHeightValue(MathHelper.floor_double(this.waypointX), MathHelper.floor_double(this.waypointZ));
         if (this.getRNG().nextInt(80) == 0 && this.posY > surface && !this.canSupportMovement()) {
            this.wasNearGround = false;
         }
      }
   }

   protected double getGravity() {
      return 0.01;
   }

   protected int getAggroCooldown() {
      return 20;
   }

   public void addVelocity(double x, double y, double z) {
   }

   public void writeEntityToNBT(NBTTagCompound nbt) {
      super.writeEntityToNBT(nbt);
      nbt.setInteger("spawnX", this.spawnPoint.posX);
      nbt.setInteger("spawnY", this.spawnPoint.posY);
      nbt.setInteger("spawnZ", this.spawnPoint.posZ);
   }

   public void readEntityFromNBT(NBTTagCompound nbt) {
      super.readEntityFromNBT(nbt);
      this.spawnPoint.set(nbt.getInteger("spawnX"), nbt.getInteger("spawnY"), nbt.getInteger("spawnZ"));
   }

   public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
      int x = MathHelper.floor_double(this.posX);
      int y = MathHelper.floor_double(this.posY);
      int z = MathHelper.floor_double(this.posZ);
      this.spawnPoint.set(x, y, z);
      return super.onSpawnWithEgg(data);
   }
}
