package com.hbm.entity.mob;

import com.hbm.entity.logic.EntityNukeExplosionMK5;
import com.hbm.explosion.ExplosionNukeGeneric;
import com.hbm.explosion.ExplosionNukeSmall;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.inventory.OreDictManager;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.factory.GunFactory;
import com.hbm.lib.ModDamageSource;
import com.hbm.main.MainRegistry;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.util.ContaminationUtil;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntitySkeleton;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

public class EntityCreeperNuclear extends EntityCreeper {
   public EntityCreeperNuclear(World world) {
      super(world);
      this.fuseTime = 75;
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(50.0);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(0.3);
   }

   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (this.isDead) {
         return false;
      } else if (source != ModDamageSource.radiation && source != ModDamageSource.mudPoisoning) {
         return super.attackEntityFrom(source, amount);
      } else {
         if (this.isEntityAlive()) {
            this.heal(amount);
         }

         return false;
      }
   }

   protected Item getDropItem() {
      return Item.getItemFromBlock(Blocks.tnt);
   }

   protected void dropFewItems(boolean p_70628_1_, int p_70628_2_) {
      super.dropFewItems(p_70628_1_, p_70628_2_);
      if (this.rand.nextInt(3) == 0) {
         this.dropItem(ModItems.coin_creeper, 1);
      }
   }

   public void onDeath(DamageSource p_70645_1_) {
      super.onDeath(p_70645_1_);

      for (EntityPlayer player : this.worldObj.getEntitiesWithinAABB(EntityPlayer.class, this.boundingBox.expand(50.0, 50.0, 50.0))) {
         player.triggerAchievement(MainRegistry.bossCreeper);
      }

      if (p_70645_1_.getEntity() instanceof EntitySkeleton
         || p_70645_1_.isProjectile() && p_70645_1_.getEntity() instanceof EntityArrow && ((EntityArrow)p_70645_1_.getEntity()).shootingEntity == null) {
         this.entityDropItem(OreDictManager.DictFrame.fromOne(ModItems.ammo_standard, GunFactory.EnumAmmo.NUKE_STANDARD), 1.0F);
      }
   }

   public void onUpdate() {
      for (Entity e : this.worldObj.getEntitiesWithinAABBExcludingEntity(this, this.boundingBox.expand(5.0, 5.0, 5.0))) {
         if (e instanceof EntityLivingBase) {
            ContaminationUtil.contaminate((EntityLivingBase)e, ContaminationUtil.HazardType.RADIATION, ContaminationUtil.ContaminationType.CREATIVE, 0.25F);
         }
      }

      super.onUpdate();
      if (this.isEntityAlive() && this.getHealth() < this.getMaxHealth() && this.ticksExisted % 10 == 0) {
         this.heal(1.0F);
      }
   }

   public void func_146077_cc() {
      if (!this.worldObj.isRemote) {
         this.setDead();
         boolean flag = this.worldObj.getGameRules().getGameRuleBooleanValue("mobGriefing");
         if (this.getPowered()) {
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "muke");
            PacketThreading.createAllAroundThreadedPacket(
               new AuxParticlePacketNT(data, this.posX, this.posY + 0.5, this.posZ), new TargetPoint(this.dimension, this.posX, this.posY, this.posZ, 250.0)
            );
            this.worldObj.playSoundEffect(this.posX, this.posY + 0.5, this.posZ, "hbm:weapon.mukeExplosion", 15.0F, 1.0F);
            if (flag) {
               this.worldObj.spawnEntityInWorld(EntityNukeExplosionMK5.statFac(this.worldObj, 50, this.posX, this.posY, this.posZ));
            } else {
               ExplosionNukeGeneric.dealDamage(this.worldObj, this.posX, this.posY + 0.5, this.posZ, 100.0);
            }
         } else if (flag) {
            ExplosionNukeSmall.explode(this.worldObj, this.posX, this.posY + 0.5, this.posZ, ExplosionNukeSmall.PARAMS_MEDIUM);
         } else {
            ExplosionNukeSmall.explode(this.worldObj, this.posX, this.posY + 0.5, this.posZ, ExplosionNukeSmall.PARAMS_SAFE);
         }
      }
   }
}
