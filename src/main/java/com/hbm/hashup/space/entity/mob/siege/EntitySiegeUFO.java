// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/entity/mob/siege/EntitySiegeUFO.java（1:1，仅重写包名）
package com.hbm.hashup.space.entity.mob.siege;

import api.hbm.entity.IRadiationImmune;
import com.hbm.entity.mob.EntityUFOBase;
import com.hbm.entity.projectile.EntityBulletBeamBase;
import com.hbm.items.weapon.sedna.factory.XFactoryEnergy;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import com.hbm.entity.mob.siege.SiegeTier;

public class EntitySiegeUFO extends EntityUFOBase implements IRadiationImmune {
   private int attackCooldown;
   private double lastTargetX;
   private double lastTargetY;
   private double lastTargetZ;
   private int lifetime = 0;
   private boolean isRetreating = false;
   private static final int MAX_LIFETIME = 2400;

   public EntitySiegeUFO(World world) {
      super(world);
      this.setSize(1.5F, 1.0F);
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      this.getDataWatcher().addObject(12, 0);
   }

   public void setTier(SiegeTier tier) {
      this.getDataWatcher().updateObject(12, tier.id);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(tier.speedMod);
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(tier.health * 0.25);
      this.setHealth(this.getMaxHealth());
   }

   public SiegeTier getTier() {
      SiegeTier tier = SiegeTier.tiers[this.getDataWatcher().getWatchableObjectInt(12)];
      return tier != null ? tier : SiegeTier.CLAY;
   }

   public boolean attackEntityFrom(DamageSource source, float damage) {
      if (this.isEntityInvulnerable()) {
         return false;
      } else {
         SiegeTier tier = this.getTier();
         if (tier.fireProof && source.isFireDamage()) {
            this.extinguish();
            return false;
         } else if (tier.noFriendlyFire && source instanceof EntityDamageSource && !(((EntityDamageSource)source).getEntity() instanceof EntityPlayer)) {
            return false;
         } else {
            damage -= tier.dt;
            if (damage < 0.0F) {
               this.worldObj.playSoundAtEntity(this, "random.break", 5.0F, 1.0F + this.rand.nextFloat() * 0.5F);
               return false;
            } else {
               damage *= 1.0F - tier.dr;
               return super.attackEntityFrom(source, damage);
            }
         }
      }
   }

   @Override
   protected void updateEntityActionState() {
      if (!this.worldObj.isRemote) {
         this.lifetime++;
         if (this.lifetime > 2400) {
            this.isRetreating = true;
         }

         if (this.isRetreating) {
            this.target = null;
            this.setWaypoint((int)this.posX, 255, (int)this.posZ);
            this.approachPosition(20.0);
            if (this.posY > 250.0 || this.lifetime > 2700) {
               this.setDead();
               return;
            }
         }
      }

      super.updateEntityActionState();
      if (this.courseChangeCooldown > 0) {
         this.courseChangeCooldown--;
      }

      if (this.scanCooldown > 0) {
         this.scanCooldown--;
      }

      if (!this.worldObj.isRemote) {
         if (this.attackCooldown > 0) {
            this.attackCooldown--;
         }

         if (!this.isRetreating && this.target != null) {
            if (this.lastTargetX == 0.0 && this.lastTargetY == 0.0 && this.lastTargetZ == 0.0) {
               this.lastTargetX = this.target.posX;
               this.lastTargetY = this.target.posY + this.target.getEyeHeight();
               this.lastTargetZ = this.target.posZ;
            }

            if (this.rand.nextInt(10) == 0) {
               this.lastTargetX = this.target.posX;
               this.lastTargetY = this.target.posY + this.target.getEyeHeight();
               this.lastTargetZ = this.target.posZ;
            }

            if (this.attackCooldown == 0) {
               this.attackCooldown = 20 + this.rand.nextInt(25);
               double spawnX = this.posX;
               double spawnY = this.posY;
               double spawnZ = this.posZ;
               EntityBulletBeamBase bullet = new EntityBulletBeamBase(this, XFactoryEnergy.energy_emerald_overcharge.setKnockback(0.0F), 8.0F);
               bullet.setPosition(spawnX, spawnY, spawnZ);
               Vec3 delta = Vec3.createVectorHelper(this.lastTargetX - spawnX, this.lastTargetY - spawnY, this.lastTargetZ - spawnZ);
               bullet.setRotationsFromVector(delta);
               bullet.performHitscanExternal(250.0);
               this.worldObj.spawnEntityInWorld(bullet);
               this.playSound("hbmhashup:entity.bfashoot", 2.0F, 1.0F);
            }
         }
      }

      if (this.courseChangeCooldown > 0) {
         double speed = this.target == null ? 0.5 : 1.0 + this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue() * 1.0;
         if (this.isRetreating) {
            speed *= 2.0;
         }

         this.approachPosition(speed);
      }
   }

   public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
      this.setTier(SiegeTier.tiers[this.rand.nextInt(SiegeTier.getLength())]);
      return super.onSpawnWithEgg(data);
   }

   public void writeEntityToNBT(NBTTagCompound nbt) {
      super.writeEntityToNBT(nbt);
      nbt.setInteger("siegeTier", this.getTier().id);
      nbt.setInteger("lifetime", this.lifetime);
      nbt.setBoolean("isRetreating", this.isRetreating);
   }

   public void readEntityFromNBT(NBTTagCompound nbt) {
      super.readEntityFromNBT(nbt);
      this.setTier(SiegeTier.tiers[nbt.getInteger("siegeTier")]);
      this.lifetime = nbt.getInteger("lifetime");
      this.isRetreating = nbt.getBoolean("isRetreating");
   }

   protected void dropFewItems(boolean byPlayer, int fortune) {
      for (ItemStack drop : this.getTier().dropItem) {
         this.entityDropItem(drop.copy(), 0.0F);
      }
   }
}
