package com.hbm.entity.mob;

import api.hbm.entity.IRadiationImmune;
import com.hbm.entity.mob.ai.EntityAIMaskmanCasualApproach;
import com.hbm.entity.mob.ai.EntityAIMaskmanLasergun;
import com.hbm.entity.mob.ai.EntityAIMaskmanMinigun;
import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import com.hbm.util.ArmorUtil;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAIHurtByTarget;
import net.minecraft.entity.ai.EntityAILookIdle;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.EntityAIWander;
import net.minecraft.entity.ai.EntityAIWatchClosest;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityEgg;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;
import net.minecraft.world.World;

public class EntityMaskMan extends EntityMob implements IBossDisplayData, IRadiationImmune {
   public EntityMaskMan(World world) {
      super(world);
      this.tasks.addTask(1, new EntityAISwimming(this));
      this.tasks.addTask(2, new EntityAIMaskmanCasualApproach(this, EntityPlayer.class, 1.0, false));
      this.tasks.addTask(2, new EntityAIMaskmanMinigun(this, true, true, 3));
      this.tasks.addTask(3, new EntityAIMaskmanLasergun(this, true, true));
      this.tasks.addTask(3, new EntityAIWander(this, 1.0));
      this.tasks.addTask(4, new EntityAILookIdle(this));
      this.tasks.addTask(5, new EntityAIWatchClosest(this, EntityPlayer.class, 8.0F));
      this.targetTasks.addTask(1, new EntityAIHurtByTarget(this, false));
      this.targetTasks.addTask(2, new EntityAINearestAttackableTarget(this, EntityPlayer.class, 0, true));
      this.setSize(2.0F, 5.0F);
      this.isImmuneToFire = true;
      this.experienceValue = 100;
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.25);
      this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(100.0);
      this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(15.0);
      this.getEntityAttribute(SharedMonsterAttributes.knockbackResistance).setBaseValue(1.0);
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(1000.0);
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
            amount *= 0.5F;
         }

         if (source.isExplosion()) {
            amount *= 0.5F;
         }

         if (amount > 50.0F) {
            amount = 50.0F + (amount - 50.0F) * 0.5F;
         }

         return super.attackEntityFrom(source, amount);
      }
   }

   public void onUpdate() {
      super.onUpdate();
      if (this.prevHealth >= this.getMaxHealth() / 2.0F && this.getHealth() < this.getMaxHealth() / 2.0F && this.isEntityAlive()) {
         this.prevHealth = this.getHealth();
         if (!this.worldObj.isRemote) {
            this.worldObj.createExplosion(this, this.posX, this.posY + 4.0, this.posZ, 2.5F, true);
         }
      }
   }

   public void onDeath(DamageSource source) {
      super.onDeath(source);

      for (EntityPlayer player : this.worldObj.getEntitiesWithinAABB(EntityPlayer.class, this.boundingBox.expand(100.0, 100.0, 100.0))) {
         player.triggerAchievement(MainRegistry.bossMaskman);
      }
   }

   public boolean isAIEnabled() {
      return true;
   }

   protected boolean canDespawn() {
      return false;
   }

   protected void dropFewItems(boolean bool, int i) {
      if (!this.worldObj.isRemote) {
         ItemStack mask = new ItemStack(ModItems.gas_mask_m65);
         ArmorUtil.installGasMaskFilter(mask, new ItemStack(ModItems.gas_mask_filter_combo));
         this.entityDropItem(mask, 0.0F);
         this.dropItem(ModItems.coin_maskman, 1);
         this.dropItem(ModItems.bottled_cloud, 1);
         this.dropItem(Items.skull, 1);
      }
   }
}
