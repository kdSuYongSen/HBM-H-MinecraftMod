package com.hbm.entity.mob.botprime;

import com.hbm.entity.mob.ai.EntityAINearestAttackableTargetNT;
import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class EntityBOTPrimeHead extends EntityBOTPrimeBase implements IBossDisplayData {
   public EntityBOTPrimeHead(World world) {
      super(world);
      this.experienceValue = 1000;
      this.wasNearGround = false;
      this.attackRange = 150.0;
      this.setSize(3.0F, 3.0F);
      this.maxSpeed = 1.0;
      this.fallSpeed = 0.006;
      this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
      this.targetTasks.addTask(2, new EntityAINearestAttackableTargetNT(this, EntityPlayer.class, 0, false, false, null, 128.0));
      this.ignoreFrustumCheck = true;
   }

   @Override
   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.15);
   }

   @Override
   public boolean getIsHead() {
      return true;
   }

   @Override
   public boolean attackEntityFrom(DamageSource par1DamageSource, float par2) {
      if (super.attackEntityFrom(par1DamageSource, par2)) {
         this.dmgCooldown = 10;
         return true;
      } else {
         return false;
      }
   }

   public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
      this.setHeadID(this.getEntityId());
      int x = MathHelper.floor_double(this.posX);
      int y = MathHelper.floor_double(this.posY);
      int z = MathHelper.floor_double(this.posZ);

      for (int i = 0; i < 74; i++) {
         EntityBOTPrimeBody bodyPart = new EntityBOTPrimeBody(this.worldObj);
         bodyPart.setPartNumber(i);
         bodyPart.setPosition(x, y, z);
         bodyPart.setHeadID(this.getEntityId());
         this.worldObj.spawnEntityInWorld(bodyPart);
      }

      this.setPosition(x, y, z);
      this.spawnPoint.set(x, y, z);
      return super.onSpawnWithEgg(data);
   }

   protected void updateAITasks() {
      this.updateEntityActionState();
      super.updateAITasks();
      this.updateHeadMovement();
      if (this.getHealth() < this.getMaxHealth() && this.ticksExisted % 6 == 0) {
         if (this.targetedEntity != null) {
            this.heal(1.0F);
         } else if (this.recentlyHit == 0) {
            this.heal(4.0F);
         }
      }

      if (this.targetedEntity == null || !(this.targetedEntity.getDistanceSqToEntity(this) < this.attackRange * this.attackRange)) {
         this.attackCounter = 0;
      } else if (this.canEntityBeSeenThroughNonSolids(this.targetedEntity)) {
         this.attackCounter++;
         if (this.attackCounter == 30) {
            this.laserAttack(this.targetedEntity, true);
            this.attackCounter = 0;
         }
      } else {
         this.attackCounter = 0;
      }
   }

   public void onUpdate() {
      super.onUpdate();
      double dx = this.motionX;
      double dy = this.motionY;
      double dz = this.motionZ;
      float f3 = MathHelper.sqrt_double(dx * dx + dz * dz);
      this.prevRotationYaw = this.rotationYaw = (float)(Math.atan2(dx, dz) * 180.0 / Math.PI);
      this.prevRotationPitch = this.rotationPitch = (float)(Math.atan2(dy, f3) * 180.0 / Math.PI);
   }

   public void onDeath(DamageSource p_70645_1_) {
      super.onDeath(p_70645_1_);

      for (EntityPlayer player : this.worldObj.getEntitiesWithinAABB(EntityPlayer.class, this.boundingBox.expand(200.0, 200.0, 200.0))) {
         player.triggerAchievement(MainRegistry.bossWorm);
         player.inventory.addItemStackToInventory(new ItemStack(ModItems.coin_worm));
      }
   }

   @Override
   public float getAttackStrength(Entity target) {
      return 1000.0F;
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbt) {
      super.writeEntityToNBT(nbt);
      nbt.setInteger("spawnX", this.spawnPoint.posX);
      nbt.setInteger("spawnY", this.spawnPoint.posY);
      nbt.setInteger("spawnZ", this.spawnPoint.posZ);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbt) {
      super.readEntityFromNBT(nbt);
      this.spawnPoint.set(nbt.getInteger("spawnX"), nbt.getInteger("spawnY"), nbt.getInteger("spawnZ"));
   }

   protected void updateHeadMovement() {
      double deltaX = this.waypointX - this.posX;
      double deltaY = this.waypointY - this.posY;
      double deltaZ = this.waypointZ - this.posZ;
      double deltaSq = deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ;
      if (this.courseChangeCooldown-- <= 0) {
         this.courseChangeCooldown = this.courseChangeCooldown + this.getRNG().nextInt(5) + 2;
         deltaSq = MathHelper.sqrt_double(deltaSq);
         if (this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ < this.maxSpeed) {
            if (!this.isCourseTraversable()) {
               deltaSq *= 8.0;
            }

            double moverSpeed = this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getBaseValue();
            this.motionX += deltaX / deltaSq * moverSpeed;
            this.motionY += deltaY / deltaSq * moverSpeed;
            this.motionZ += deltaZ / deltaSq * moverSpeed;
         }
      }

      if (!this.isCourseTraversable()) {
         this.motionY = this.motionY - this.fallSpeed;
      }

      if (this.dmgCooldown > 0) {
         this.dmgCooldown--;
      }

      this.aggroCooldown--;
      if (this.getAttackTarget() != null) {
         if (this.aggroCooldown <= 0) {
            this.targetedEntity = this.getAttackTarget();
            this.aggroCooldown = 20;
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
      if (this.targetedEntity != null && this.targetedEntity.getDistanceSqToEntity(this) < this.attackRange * this.attackRange) {
         if (!this.wasNearGround && !this.canFly) {
            this.waypointX = this.targetedEntity.posX;
            this.waypointY = 10.0;
            this.waypointZ = this.targetedEntity.posZ;
            if (this.posY < 15.0) {
               this.wasNearGround = true;
            }
         } else {
            this.waypointX = this.targetedEntity.posX;
            this.waypointY = this.targetedEntity.posY;
            this.waypointZ = this.targetedEntity.posZ;
            if (this.getRNG().nextInt(80) == 0 && this.posY > this.surfaceY && !this.isCourseTraversable()) {
               this.wasNearGround = false;
            }
         }
      }
   }
}
