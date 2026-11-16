package com.hbm.entity.mob.glyphid;

import com.hbm.blocks.ModBlocks;
import com.hbm.entity.logic.EntityWaypoint;
import com.hbm.entity.mob.EntityParasiteMaggot;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.BlockAllocatorStandard;
import com.hbm.explosion.vanillant.standard.BlockMutatorDebris;
import com.hbm.explosion.vanillant.standard.BlockProcessorStandard;
import com.hbm.explosion.vanillant.standard.EntityProcessorStandard;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.main.MainRegistry;
import com.hbm.main.ResourceManager;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class EntityGlyphidNuclear extends EntityGlyphid {
   public int deathTicks;
   public boolean hasWaypoint = false;

   public EntityGlyphidNuclear(World world) {
      super(world);
      this.setSize(2.5F, 1.75F);
      this.isImmuneToFire = true;
   }

   @Override
   public ResourceLocation getSkin() {
      return ResourceManager.glyphid_nuclear_tex;
   }

   @Override
   public double getScale() {
      return 2.0;
   }

   @Override
   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(GlyphidStats.getStats().getNuclear().health);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(GlyphidStats.getStats().getNuclear().speed);
      this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(GlyphidStats.getStats().getNuclear().damage);
   }

   @Override
   public GlyphidStats.StatBundle getStats() {
      return GlyphidStats.getStats().statsNuclear;
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      if (this.ticksExisted % 20 == 0) {
         if (this.isAtDestination() && this.getCurrentTask() == 4) {
            this.setCurrentTask(0, null);
         }

         if (this.getCurrentTask() == 2 && this.getAITarget() == null) {
            this.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 200, 3));
         }

         if (this.getCurrentTask() == 5) {
            this.setHealth(0.0F);
         }
      }
   }

   @Override
   public void communicate(int task, @Nullable EntityWaypoint waypoint) {
      int radius = waypoint != null ? waypoint.radius : 4;
      AxisAlignedBB bb = AxisAlignedBB.getBoundingBox(
         this.posX - radius, this.posY - radius, this.posZ - radius, this.posX + radius, this.posY + radius, this.posZ + radius
      );

      for (Entity e : this.worldObj.getEntitiesWithinAABBExcludingEntity(this, bb)) {
         if (e instanceof EntityGlyphidScout && ((EntityGlyphid)e).getCurrentTask() != task) {
            ((EntityGlyphid)e).setCurrentTask(task, waypoint);
         }
      }
   }

   @Override
   public boolean isArmorBroken(float amount) {
      return this.rand.nextInt(100) <= Math.min(Math.pow(amount * 0.12, 2.0), 100.0);
   }

   @Override
   public boolean doesInfectedSpawnMaggots() {
      return false;
   }

   protected void onDeathUpdate() {
      this.deathTicks++;
      if (!this.hasWaypoint) {
         this.communicate(3, null);
         this.hasWaypoint = true;
      }

      if (this.deathTicks == 90) {
         int radius = 8;
         AxisAlignedBB bb = AxisAlignedBB.getBoundingBox(this.posX, this.posY, this.posZ, this.posX, this.posY, this.posZ).expand(radius, radius, radius);

         for (Entity e : this.worldObj.getEntitiesWithinAABBExcludingEntity(this, bb)) {
            if (e instanceof EntityGlyphid) {
               this.addPotionEffect(new PotionEffect(Potion.field_76434_w.id, 20, 6));
               this.addPotionEffect(new PotionEffect(Potion.fireResistance.id, 300, 1));
            }
         }
      }

      if (this.deathTicks == 100) {
         if (!this.worldObj.isRemote) {
            ExplosionVNT vnt = new ExplosionVNT(this.worldObj, this.posX, this.posY, this.posZ, 25.0F, this);
            if (this.dataWatcher.getWatchableObjectByte(18) == 1) {
               int j = 15 + this.rand.nextInt(6);

               for (int k = 0; k < j; k++) {
                  float f = (k % 2 - 0.5F) * 0.5F;
                  float f1 = (k / 2 - 0.5F) * 0.5F;
                  EntityParasiteMaggot maggot = new EntityParasiteMaggot(this.worldObj);
                  maggot.setLocationAndAngles(this.posX + f, this.posY + 0.5, this.posZ + f1, this.rand.nextFloat() * 360.0F, 0.0F);
                  maggot.motionX = f;
                  maggot.motionZ = f1;
                  maggot.velocityChanged = true;
                  this.worldObj.spawnEntityInWorld(maggot);
               }
            } else {
               vnt.setBlockAllocator(new BlockAllocatorStandard(24));
               vnt.setBlockProcessor(new BlockProcessorStandard().withBlockEffect(new BlockMutatorDebris(ModBlocks.volcanic_lava_block, 0)).setNoDrop());
            }

            vnt.setEntityProcessor(new EntityProcessorStandard());
            vnt.setPlayerProcessor(new PlayerProcessorStandard());
            vnt.explode();
            this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "hbm:weapon.mukeExplosion", 15.0F, 1.0F);
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "muke");
            if (MainRegistry.polaroidID == 11 || this.rand.nextInt(100) == 0) {
               data.setBoolean("balefire", true);
            }

            PacketThreading.createAllAroundThreadedPacket(
               new AuxParticlePacketNT(data, this.posX, this.posY + 0.5, this.posZ), new TargetPoint(this.dimension, this.posX, this.posY, this.posZ, 250.0)
            );
         }

         this.setDead();
      } else if (!this.worldObj.isRemote && this.deathTicks % 10 == 0) {
         this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "hbm:weapon.fstbmbPing", 5.0F, 1.0F);
      }
   }
}
