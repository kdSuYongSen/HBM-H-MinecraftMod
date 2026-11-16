package com.hbm.entity.mob.siege;

import com.hbm.entity.mob.EntityBurrowingSwingingBase;
import com.hbm.interfaces.NotableComments;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.EntityAISwimming;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.world.World;

@NotableComments
public class EntitySiegeTunneler extends EntityBurrowingSwingingBase {
   public EntitySiegeTunneler(World world) {
      super(world);
      this.tasks.addTask(0, new EntityAISwimming(this));
      this.setSize(1.0F, 1.0F);
      this.yOffset = 0.5F;
   }

   @Override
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
               return false;
            } else {
               damage *= 1.0F - tier.dr;
               return super.attackEntityFrom(source, damage);
            }
         }
      }
   }

   protected void entityInit() {
      super.entityInit();
      this.getDataWatcher().addObject(12, 0);
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getAttributeMap().registerAttribute(SharedMonsterAttributes.attackDamage);
      this.getEntityAttribute(SharedMonsterAttributes.followRange).setBaseValue(40.0);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.15);
      this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(1.0);
   }

   public void setTier(SiegeTier tier) {
      this.getDataWatcher().updateObject(12, tier.id);
      this.getEntityAttribute(SharedMonsterAttributes.attackDamage).applyModifier(new AttributeModifier("Tier Damage Mod", tier.damageMod, 1));
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(tier.health * 0.5);
      this.setHealth(this.getMaxHealth());
   }

   public SiegeTier getTier() {
      SiegeTier tier = SiegeTier.tiers[this.getDataWatcher().getWatchableObjectInt(12)];
      return tier != null ? tier : SiegeTier.CLAY;
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbt) {
      super.writeEntityToNBT(nbt);
      nbt.setInteger("siegeTier", this.getTier().id);
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbt) {
      super.readEntityFromNBT(nbt);
      this.setTier(SiegeTier.tiers[nbt.getInteger("siegeTier")]);
   }

   @Override
   public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
      this.setTier(SiegeTier.tiers[this.rand.nextInt(SiegeTier.getLength())]);
      return super.onSpawnWithEgg(data);
   }
}
