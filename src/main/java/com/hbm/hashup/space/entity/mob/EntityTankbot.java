// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/entity/mob/EntityTankbot.java（1:1，仅重写包名）
package com.hbm.hashup.space.entity.mob;

import api.hbm.entity.IRadiationImmune;
import com.hbm.hashup.space.api.entity.ISuffocationImmune;
import com.hbm.hashup.space.entity.mob.ai.EntityAIStepTowardsTarget;
import com.hbm.hashup.space.entity.mob.ai.EntityAITankshell;
import com.hbm.particle.helper.ExplosionCreator;
import com.hbm.util.ParticleUtil;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.IAnimals;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityEgg;
import net.minecraft.potion.Potion;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.world.World;

public class EntityTankbot extends EntityMob implements IMob, IRadiationImmune, IAnimals, ISuffocationImmune {
   private int stepTimer = 0;
   public double headTargetYaw;
   public double currentHeadYaw;
   public EntityLivingBase targetEntityLiving;
   private static final IEntitySelector selector = new IEntitySelector() {
      public boolean isEntityApplicable(Entity p_82704_1_) {
         return !(p_82704_1_ instanceof EntityTankbot);
      }
   };

   public EntityTankbot(World p_i1733_1_) {
      super(p_i1733_1_);
      this.setSize(2.45F, 3.25F);
      this.getNavigator().setAvoidsWater(true);
      this.deathTime = -50;
      this.isImmuneToFire = true;
      this.renderDistanceWeight = 24.0;
      this.targetTasks.addTask(1, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
      this.tasks.addTask(5, new EntityAIWander(this, 0.2));
      this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityLiving.class, 0, true, true, selector));
      this.targetTasks.addTask(3, new EntityAIHurtByTarget(this, false));
      this.tasks.addTask(3, new EntityAIStepTowardsTarget(this, 50.0, 0.2, 200, 20, 0.6));
      this.tasks.addTask(4, new EntityAITankshell(this, true, true, 2, 10, 30));
   }

   protected void onDeathUpdate() {
      if (this.deathTime == -30) {
         this.worldObj.playSoundAtEntity(this, "hbm:entity.chopperDamage", 10.0F, 1.0F);
      }

      if (this.deathTime >= -30 && !this.worldObj.isRemote) {
         ParticleUtil.spawnGasFlame(this.worldObj, this.posX, this.posY + 1.0, this.posZ, this.rand.nextGaussian(), 0.4, this.rand.nextGaussian());
      }

      if (this.deathTime == -5 && !this.worldObj.isRemote) {
         this.worldObj.newExplosion(this, this.posX, this.posY, this.posZ, 5.0F, true, false);
         ExplosionCreator.composeEffectSmall(this.worldObj, this.posX, this.posY, this.posZ);
         this.setDead();
      }

      super.onDeathUpdate();
   }

   protected Entity findPlayerToAttack() {
      return this.isPotionActive(Potion.blindness) ? null : this.worldObj.getClosestVulnerablePlayerToEntity(this, 64.0);
   }

   protected void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(20, 0);
   }

   protected boolean canDespawn() {
      return false;
   }

   public void setAttackTarget(EntityLivingBase entity) {
      super.setAttackTarget(entity);
      this.dataWatcher.updateObject(20, entity != null ? entity.getEntityId() : 0);
   }

   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (source instanceof EntityDamageSourceIndirect
         && ((EntityDamageSourceIndirect)source).getSourceOfDamage() instanceof EntityEgg
         && this.rand.nextInt(10) == 0) {
         this.experienceValue = 0;
         this.setHealth(0.0F);
         return true;
      } else {
         if (source.isFireDamage()) {
            amount = 0.0F;
         }

         if (source.isMagicDamage()) {
            amount = 0.0F;
         }

         if (source.isProjectile()) {
            amount *= 0.25F;
         }

         if (source.isExplosion()) {
            amount *= 0.5F;
         }

         if (amount > 50.0F) {
            amount = 50.0F + (amount - 50.0F) * 0.25F;
         }

         return super.attackEntityFrom(source, amount);
      }
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(60.0);
      this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(15.0);
      this.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1.0);
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(180.0);
   }

   protected String getHurtSound() {
      return "hbm:entity.cybercrab";
   }

   public boolean isAIEnabled() {
      return true;
   }

   public void onUpdate() {
      super.onUpdate();
      float targetYaw = this.rotationYawHead;
      float currentYaw = this.rotationYaw;
      float maxYawChange = 1.0F;
      float yawDifference = targetYaw - currentYaw;

      while (yawDifference < -180.0F) {
         yawDifference += 360.0F;
      }

      while (yawDifference >= 180.0F) {
         yawDifference -= 360.0F;
      }

      if (yawDifference > maxYawChange) {
         yawDifference = maxYawChange;
      }

      if (yawDifference < -maxYawChange) {
         yawDifference = -maxYawChange;
      }

      this.rotationYaw += yawDifference;
   }
}
