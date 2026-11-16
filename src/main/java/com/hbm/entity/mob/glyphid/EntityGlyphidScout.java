package com.hbm.entity.mob.glyphid;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.MobConfig;
import com.hbm.entity.logic.EntityWaypoint;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.main.ResourceManager;
import com.hbm.world.feature.GlyphidHive;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;

public class EntityGlyphidScout extends EntityGlyphid {
   boolean hasTarget = false;
   int timer;
   int scoutingRange = 45;
   int minDistanceToHive = 8;
   boolean useLargeHive = false;
   float largeHiveChance = MobConfig.largeHiveChance;

   public EntityGlyphidScout(World world) {
      super(world);
      this.setSize(1.25F, 0.75F);
   }

   @Override
   public boolean attackEntityAsMob(Entity victum) {
      if (super.attackEntityAsMob(victum) && victum instanceof EntityLivingBase) {
         ((EntityLivingBase)victum).addPotionEffect(new PotionEffect(Potion.poison.id, 200, 3));
         return true;
      } else {
         return false;
      }
   }

   @Override
   public ResourceLocation getSkin() {
      return ResourceManager.glyphid_scout_tex;
   }

   @Override
   public double getScale() {
      return 0.75;
   }

   @Override
   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(GlyphidStats.getStats().getScout().health);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(GlyphidStats.getStats().getScout().speed);
      this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(GlyphidStats.getStats().getScout().damage);
   }

   @Override
   public GlyphidStats.StatBundle getStats() {
      return GlyphidStats.getStats().statsScout;
   }

   @Override
   public boolean isArmorBroken(float amount) {
      return this.rand.nextInt(100) <= Math.min(Math.pow(amount, 2.0), 100.0);
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      if (this.entityToAttack != null && this.ticksExisted % 60 == 0) {
         this.entityToAttack = this.findPlayerToAttack();
      }

      if ((this.getCurrentTask() != 2 || this.getCurrentTask() != 5) && this.taskWaypoint == null) {
         if (MobConfig.rampantGlyphidGuidance && PollutionHandler.targetCoords != null) {
            if (!this.hasTarget) {
               Vec3 dirVec = playerBaseDirFinder(Vec3.createVectorHelper(this.posX, this.posY, this.posZ), this.getPlayerTargetDirection());
               EntityWaypoint target = new EntityWaypoint(this.worldObj);
               target.setLocationAndAngles(dirVec.xCoord, dirVec.yCoord, dirVec.zCoord, 0.0F, 0.0F);
               target.maxAge = 300;
               target.radius = 6;
               target.setWaypointType(2);
               this.worldObj.spawnEntityInWorld(target);
               this.hasTarget = true;
               this.setCurrentTask(1, target);
            }

            if (super.isAtDestination()) {
               this.setCurrentTask(2, null);
               this.hasTarget = false;
            }
         } else {
            this.setCurrentTask(2, null);
         }
      }

      if (this.getCurrentTask() == 2 || this.getCurrentTask() == 5) {
         if (!this.worldObj.isRemote && !this.hasTarget) {
            if (this.scoutingRange != 60 && this.hasNuclearGlyphidNearby()) {
               this.setCurrentTask(5, null);
            }

            if (this.expandHive()) {
               this.addPotionEffect(new PotionEffect(Potion.fireResistance.id, 3600, 1));
               this.hasTarget = true;
            }
         }

         if (this.taskWaypoint == null && this.hasTarget) {
            this.hasTarget = false;
         }

         if (this.getCurrentTask() == 5 && super.isAtDestination() && this.canBuildHiveHere()) {
            this.communicate(5, this.taskWaypoint);
         }

         if (this.ticksExisted % 10 == 0 && this.isAtDestination()) {
            this.timer++;
            if (!this.worldObj.isRemote && this.canBuildHiveHere()) {
               if (this.timer == 1) {
                  EntityWaypoint additional = new EntityWaypoint(this.worldObj);
                  additional.setLocationAndAngles(this.posX, this.posY, this.posZ, 0.0F, 0.0F);
                  additional.setWaypointType(0);
                  EntityWaypoint home = new EntityWaypoint(this.worldObj);
                  home.setWaypointType(1);
                  home.setAdditionalWaypoint(additional);
                  home.setLocationAndAngles(this.homeX, this.homeY, this.homeZ, 0.0F, 0.0F);
                  home.maxAge = 1200;
                  home.radius = 6;
                  this.worldObj.spawnEntityInWorld(home);
                  this.taskWaypoint = home;
                  this.addPotionEffect(new PotionEffect(Potion.moveSlowdown.id, 800, 10));
                  this.communicate(1, this.taskWaypoint);
               } else if (this.timer >= 5) {
                  this.worldObj.newExplosion(this, this.posX, this.posY, this.posZ, 5.0F, false, false);
                  GlyphidHive.generateSmall(
                     this.worldObj,
                     (int)Math.floor(this.posX),
                     (int)Math.floor(this.posY),
                     (int)Math.floor(this.posZ),
                     this.rand,
                     this.dataWatcher.getWatchableObjectByte(18) != 0,
                     false
                  );
                  this.setDead();
               } else {
                  this.communicate(4, this.taskWaypoint);
               }
            }
         }
      }
   }

   public boolean canBuildHiveHere() {
      int length = this.useLargeHive ? 16 : 8;

      for (int i = 0; i < 8; i++) {
         float angle = (float)Math.toRadians(22.5 * i);
         Vec3 rot = Vec3.createVectorHelper(0.0, 0.0, length);
         rot.rotateAroundY(angle);
         Vec3 pos = Vec3.createVectorHelper(this.posX, this.posY + 1.0, this.posZ);
         Vec3 nextPos = Vec3.createVectorHelper(this.posX + rot.xCoord, this.posY + 1.0, this.posZ + rot.zCoord);
         MovingObjectPosition mop = this.worldObj.rayTraceBlocks(pos, nextPos);
         if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK) {
            Block block = this.worldObj.getBlock(mop.blockX, mop.blockY, mop.blockZ);
            if (block == ModBlocks.glyphid_base) {
               this.setCurrentTask(0, null);
               this.hasTarget = false;
               return false;
            }
         }
      }

      return true;
   }

   @Override
   public boolean isAtDestination() {
      return this.getCurrentTask() == 2 && super.isAtDestination();
   }

   public boolean hasNuclearGlyphidNearby() {
      int radius = 8;
      AxisAlignedBB bb = AxisAlignedBB.getBoundingBox(
         this.posX - radius, this.posY - radius, this.posZ - radius, this.posX + radius, this.posY + radius, this.posZ + radius
      );

      for (Entity e : this.worldObj.getEntitiesWithinAABBExcludingEntity(this, bb)) {
         if (e instanceof EntityGlyphidNuclear) {
            return true;
         }
      }

      return false;
   }

   @Override
   public boolean expandHive() {
      int nestX = this.rand.nextInt(this.homeX + this.scoutingRange - (this.homeX - this.scoutingRange)) + (this.homeX - this.scoutingRange);
      int nestZ = this.rand.nextInt(this.homeZ + this.scoutingRange - (this.homeZ - this.scoutingRange)) + (this.homeZ - this.scoutingRange);
      int nestY = this.worldObj.getHeightValue(nestX, nestZ);
      Block b = this.worldObj.getBlock(nestX, nestY - 1, nestZ);
      boolean distanceCheck = Vec3.createVectorHelper(nestX - this.homeX, nestY - this.homeY, nestZ - this.homeZ).lengthVector() > this.minDistanceToHive;
      if (distanceCheck && b.getMaterial() != Material.air && b.isNormalCube() && b != ModBlocks.glyphid_base) {
         if (b == ModBlocks.basalt) {
            this.useLargeHive = true;
            this.largeHiveChance /= 2.0F;
            this.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 1200, 3));
         }

         if (!this.worldObj.isRemote) {
            EntityWaypoint nest = new EntityWaypoint(this.worldObj);
            nest.setWaypointType(this.getCurrentTask());
            nest.radius = 5;
            if (this.useLargeHive) {
               nest.setHighPriority();
            }

            nest.setLocationAndAngles(nestX, nestY, nestZ, 0.0F, 0.0F);
            this.worldObj.spawnEntityInWorld(nest);
            this.taskWaypoint = nest;
            this.setCurrentTask(this.getCurrentTask(), this.taskWaypoint);
            this.communicate(2, this.taskWaypoint);
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public void carryOutTask() {
      if (!this.worldObj.isRemote && this.taskWaypoint == null) {
         switch (this.getCurrentTask()) {
            case 3:
               this.removePotionEffect(Potion.moveSlowdown.id);
               this.addPotionEffect(new PotionEffect(Potion.moveSpeed.id, 400, 4));
               EntityWaypoint additional = new EntityWaypoint(this.worldObj);
               additional.setLocationAndAngles(this.posX, this.posY, this.posZ, 0.0F, 0.0F);
               additional.setWaypointType(0);
               EntityWaypoint home = new EntityWaypoint(this.worldObj);
               home.setWaypointType(2);
               home.setAdditionalWaypoint(additional);
               home.setHighPriority();
               home.radius = 6;
               home.setLocationAndAngles(this.homeX, this.homeY, this.homeZ, 0.0F, 0.0F);
               this.worldObj.spawnEntityInWorld(home);
               this.communicate(4, home);
               break;
            case 5:
               this.scoutingRange = 60;
               this.minDistanceToHive = 20;
         }
      }

      super.carryOutTask();
   }

   @Override
   public boolean useExtendedTargeting() {
      return false;
   }

   @Override
   protected Entity findPlayerToAttack() {
      return this.isPotionActive(Potion.blindness) ? null : this.worldObj.getClosestVulnerablePlayerToEntity(this, 10.0);
   }

   public static Vec3 playerBaseDirFinder(Vec3 currentLocation, Vec3 target) {
      Vec3 dirVec = currentLocation.subtract(target).normalize();
      return Vec3.createVectorHelper(
         currentLocation.xCoord + dirVec.xCoord * 10.0, currentLocation.yCoord + dirVec.yCoord * 10.0, currentLocation.zCoord + dirVec.zCoord * 10.0
      );
   }

   protected Vec3 getPlayerTargetDirection() {
      EntityPlayer player = this.worldObj.getClosestPlayerToEntity(this, 300.0);
      return player != null ? Vec3.createVectorHelper(player.posX, player.posY, player.posZ) : PollutionHandler.targetCoords;
   }

   public boolean isValidLightLevel() {
      int x = MathHelper.floor_double(this.posX);
      int y = MathHelper.floor_double(this.boundingBox.minY);
      int z = MathHelper.floor_double(this.posZ);
      int skylightSubtracted = this.worldObj.skylightSubtracted;
      if (this.worldObj.isThundering()) {
         this.worldObj.skylightSubtracted = 10;
      }

      int light = this.worldObj.getChunkFromChunkCoords(x >> 4, z >> 4).getBlockLightValue(x & 15, y, z & 15, this.worldObj.skylightSubtracted);
      this.worldObj.skylightSubtracted = skylightSubtracted;
      return light <= 7;
   }
}
