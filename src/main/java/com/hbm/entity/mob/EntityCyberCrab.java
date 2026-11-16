package com.hbm.entity.mob;

import api.hbm.entity.IRadiationImmune;
import com.hbm.entity.projectile.EntityBullet;
import com.hbm.lib.ModDamageSource;
import net.minecraft.command.IEntitySelector;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIArrowAttack;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAIPanic;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public class EntityCyberCrab extends EntityMob implements IRangedAttackMob, IRadiationImmune {
   private static final IEntitySelector selector = new IEntitySelector() {
      public boolean isEntityApplicable(Entity p_82704_1_) {
         return !(p_82704_1_ instanceof EntityCyberCrab) && !(p_82704_1_ instanceof EntityCreeper);
      }
   };

   public EntityCyberCrab(World p_i1733_1_) {
      super(p_i1733_1_);
      this.setSize(0.75F, 0.35F);
      this.getNavigator().setAvoidsWater(true);
      if (!(this instanceof EntityTaintCrab)) {
         this.tasks.addTask(0, new EntityAIPanic(this, 0.75));
      }

      this.tasks.addTask(1, new EntityAIWander(this, 0.5));
      this.tasks.addTask(4, this.arrowAI());
      this.targetTasks.addTask(1, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
      this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityLiving.class, 0, true, true, selector));
   }

   protected EntityAIArrowAttack arrowAI() {
      return new EntityAIArrowAttack(this, 0.5, 60, 80, 15.0F);
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(4.0);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.75);
   }

   public boolean attackEntityFrom(DamageSource source, float amount) {
      return ModDamageSource.getIsTau(source) ? false : super.attackEntityFrom(source, amount);
   }

   public boolean isAIEnabled() {
      return true;
   }

   public int getMaxSafePointTries() {
      return this.getAttackTarget() == null ? 3 : 3 + (int)(this.getHealth() - 1.0F);
   }

   protected void entityInit() {
      super.entityInit();
   }

   public void writeEntityToNBT(NBTTagCompound p_70014_1_) {
      super.writeEntityToNBT(p_70014_1_);
   }

   public void readEntityFromNBT(NBTTagCompound p_70037_1_) {
      super.readEntityFromNBT(p_70037_1_);
   }

   public void onUpdate() {
      super.onUpdate();
      if (this.isInWater() || this.isWet() || this.isBurning()) {
         this.attackEntityFrom(DamageSource.generic, 10.0F);
      }

      if (this.getHealth() <= 0.0F) {
         this.setDead();
         if (this instanceof EntityTaintCrab) {
            this.worldObj.createExplosion(this, this.posX, this.posY, this.posZ, 3.0F, false);
         } else {
            this.worldObj.createExplosion(this, this.posX, this.posY, this.posZ, 0.1F, false);
         }
      }
   }

   protected String getHurtSound() {
      return "hbm:entity.cybercrab";
   }

   protected String getDeathSound() {
      return "hbm:entity.cybercrab";
   }

   public void onDeath(DamageSource p_70645_1_) {
      super.onDeath(p_70645_1_);
   }

   public boolean attackEntityAsMob(Entity p_70652_1_) {
      return true;
   }

   public void attackEntityWithRangedAttack(EntityLivingBase entity, float f) {
      EntityBullet bullet = new EntityBullet(this.worldObj, this, entity, 1.6F, 2.0F);
      bullet.setIsCritical(true);
      bullet.setTau(true);
      bullet.damage = 3.0;
      this.worldObj.spawnEntityInWorld(bullet);
      this.playSound("hbm:weapon.sawShoot", 1.0F, 2.0F);
   }
}
