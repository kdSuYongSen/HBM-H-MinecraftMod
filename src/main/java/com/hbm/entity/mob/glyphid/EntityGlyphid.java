package com.hbm.entity.mob.glyphid;

import api.hbm.entity.IResistanceProvider;
import com.hbm.blocks.ModBlocks;
import com.hbm.config.MobConfig;
import com.hbm.entity.logic.EntityWaypoint;
import com.hbm.entity.mob.EntityParasiteMaggot;
import com.hbm.entity.pathfinder.PathFinderUtils;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.BlockAllocatorGlyphidDig;
import com.hbm.explosion.vanillant.standard.BlockProcessorStandard;
import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.items.ModItems;
import com.hbm.lib.ModDamageSource;
import com.hbm.main.ResourceManager;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.util.DamageResistanceHandler;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureAttribute;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.monster.EntityMob;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class EntityGlyphid extends EntityMob implements IResistanceProvider {
   public boolean hasHome = false;
   public int homeX;
   public int homeY;
   public int homeZ;
   protected int currentTask = 0;
   protected int previousTask;
   protected EntityWaypoint previousWaypoint;
   public int taskX;
   public int taskY;
   public int taskZ;
   public int blastSize = Math.min((int)(3.0 * this.getScale()) / 2, 5);
   public int blastResToDig = Math.min((int)(50.0 * (this.getScale() * 2.0)), 150);
   public boolean shouldDig;
   public static final int TASK_IDLE = 0;
   public static final int TASK_RETREAT_FOR_REINFORCEMENTS = 1;
   public static final int TASK_BUILD_HIVE = 2;
   public static final int TASK_INITIATE_RETREAT = 3;
   public static final int TASK_FOLLOW = 4;
   public static final int TASK_TERRAFORM = 5;
   public static final int TASK_DIG = 6;
   protected boolean hasWaypoint = false;
   protected EntityWaypoint taskWaypoint = null;
   public static final int TYPE_NORMAL = 0;
   public static final int TYPE_INFECTED = 1;
   public static final int TYPE_RADIOACTIVE = 2;
   public static final int DW_WALL = 16;
   public static final int DW_ARMOR = 17;
   public static final int DW_SUBTYPE = 18;

   public EntityGlyphid(World world) {
      super(world);
      this.setSize(1.75F, 1.0F);
   }

   public ResourceLocation getSkin() {
      return ResourceManager.glyphid_tex;
   }

   public double getScale() {
      return 1.0;
   }

   protected void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, new Byte((byte)0));
      this.dataWatcher.addObject(17, new Byte((byte)31));
      this.dataWatcher.addObject(18, new Byte((byte)0));
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      int variant = this.dataWatcher.getWatchableObjectByte(18);
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(GlyphidStats.getStats().getGrunt().health);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(GlyphidStats.getStats().getGrunt().speed * (variant == 2 ? 2.0 : 1.0));
      this.getEntityAttribute(SharedMonsterAttributes.attackDamage).setBaseValue(GlyphidStats.getStats().getGrunt().damage * (variant == 2 ? 5.0 : 1.0));
   }

   public GlyphidStats.StatBundle getStats() {
      return GlyphidStats.getStats().statsGrunt;
   }

   @Override
   public float[] getCurrentDTDR(DamageSource damage, float amount, float pierceDT, float pierce) {
      if (!damage.isDamageAbsolute() && !damage.isUnblockable()) {
         GlyphidStats.StatBundle stats = this.getStats();
         float threshold = stats.thresholdMultForArmor * this.getGlyphidArmor() / 5.0F;
         if (damage == ModDamageSource.nuclearBlast) {
            return new float[]{threshold * 0.25F, 0.0F};
         } else if (damage.damageType.equals(DamageResistanceHandler.DamageClass.LASER.name().toLowerCase(Locale.US))) {
            return new float[]{threshold * 0.5F, stats.resistanceMult * 0.5F};
         } else if (damage.damageType.equals(DamageResistanceHandler.DamageClass.ELECTRIC.name().toLowerCase(Locale.US))) {
            return new float[]{threshold * 0.25F, stats.resistanceMult * 0.25F};
         } else if (damage.damageType.equals(DamageResistanceHandler.DamageClass.SUBATOMIC.name().toLowerCase(Locale.US))) {
            return new float[]{0.0F, stats.resistanceMult * 0.1F};
         } else if (damage.isFireDamage()) {
            return new float[]{0.0F, stats.resistanceMult * 0.2F};
         } else {
            return damage.isExplosion() ? new float[]{threshold * 0.5F, stats.resistanceMult * 0.35F} : new float[]{threshold, stats.resistanceMult};
         }
      } else {
         return new float[]{0.0F, 0.0F};
      }
   }

   @Override
   public void onDamageDealt(DamageSource damage, float amount) {
      if (this.isArmorBroken(amount)) {
         this.breakOffArmor();
      }
   }

   public void onUpdate() {
      super.onUpdate();
      if (!this.worldObj.isRemote) {
         if (!this.hasHome) {
            this.homeX = (int)this.posX;
            this.homeY = (int)this.posY;
            this.homeZ = (int)this.posZ;
            this.hasHome = true;
         }

         if (this.isPotionActive(Potion.blindness)) {
            this.onBlinded();
         }

         if (this.getCurrentTask() == 4) {
            if (this.isAtDestination() && !this.hasWaypoint) {
               this.setCurrentTask(0, null);
            }
         } else if (this.getCurrentTask() == 6 && this.ticksExisted % 20 == 0 && this.isAtDestination()) {
            this.swingItem();
            ExplosionVNT vnt = new ExplosionVNT(this.worldObj, this.taskX, this.taskY + 2, this.taskZ, this.blastSize, this);
            vnt.setBlockAllocator(new BlockAllocatorGlyphidDig(this.blastResToDig));
            vnt.setBlockProcessor(new BlockProcessorStandard().setNoDrop());
            vnt.setEntityProcessor(null);
            vnt.setPlayerProcessor(null);
            vnt.explode();
            this.setCurrentTask(this.previousTask, this.previousWaypoint);
         }

         this.setBesideClimbableBlock(this.isCollidedHorizontally);
         if (this.ticksExisted % 100 == 0) {
            this.swingItem();
         }
      }
   }

   protected void dropFewItems(boolean byPlayer, int looting) {
      super.dropFewItems(byPlayer, looting);
      Item drop = this.isBurning() ? ModItems.glyphid_meat_grilled : ModItems.glyphid_meat;
      if (this.rand.nextInt(2) == 0) {
         this.entityDropItem(new ItemStack(drop, (int)this.getScale() * 2 + looting), 0.0F);
      }
   }

   protected Entity findPlayerToAttack() {
      return this.isPotionActive(Potion.blindness) ? null : this.worldObj.getClosestVulnerablePlayerToEntity(this, this.useExtendedTargeting() ? 128.0 : 16.0);
   }

   protected void updateWanderPath() {
      if (this.getCurrentTask() == 0) {
         super.updateWanderPath();
      }
   }

   protected void updateEntityActionState() {
      super.updateEntityActionState();
      if (this.getEntityId() % 3 > 0 && (this.getEntityId() + this.ticksExisted) % 100 == 0) {
         Entity newTarget = this.findPlayerToAttack();
         if (newTarget != null) {
            this.setTarget(newTarget);
         }
      }

      if (!this.isPotionActive(Potion.blindness) && !this.hasPath()) {
         if (this.useExtendedTargeting() && this.entityToAttack != null) {
            this.setPathToEntity(PathFinderUtils.getPathEntityToEntityPartial(this.worldObj, this, this.entityToAttack, 16.0F, true, false, true, true));
         } else if (this.getCurrentTask() != 0) {
            this.worldObj.theProfiler.startSection("stroll");
            if (!this.isAtDestination()) {
               if (this.taskWaypoint != null) {
                  this.taskX = (int)this.taskWaypoint.posX;
                  this.taskY = (int)this.taskWaypoint.posY;
                  this.taskZ = (int)this.taskWaypoint.posZ;
                  if (this.taskWaypoint.highPriority) {
                     this.setTarget(this.taskWaypoint);
                  }
               }

               if (this.hasWaypoint) {
                  if (this.canDig()) {
                     MovingObjectPosition obstacle = this.findWaypointObstruction();
                     if (this.getScale() >= 1.0 && this.getCurrentTask() != 6 && obstacle != null) {
                        this.digToWaypoint(obstacle);
                     } else {
                        Vec3 vec = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
                        int maxDist = (int)(Math.sqrt(vec.squareDistanceTo(this.taskX, this.taskY, this.taskZ)) * 1.2);
                        this.setPathToEntity(
                           PathFinderUtils.getPathEntityToCoordPartial(
                              this.worldObj, this, this.taskX, this.taskY, this.taskZ, maxDist, true, false, true, true
                           )
                        );
                     }
                  } else {
                     Vec3 vec = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
                     int maxDist = (int)(Math.sqrt(vec.squareDistanceTo(this.taskX, this.taskY, this.taskZ)) * 1.2);
                     this.setPathToEntity(
                        PathFinderUtils.getPathEntityToCoordPartial(this.worldObj, this, this.taskX, this.taskY, this.taskZ, maxDist, true, false, true, true)
                     );
                  }
               }
            }

            this.worldObj.theProfiler.endSection();
         }
      }
   }

   protected boolean canDig() {
      return MobConfig.rampantDig;
   }

   public void onBlinded() {
      this.entityToAttack = null;
      this.setPathToEntity(null);
      this.fleeingTick = 80;
      if (this.getScale() >= 1.25 && this.ticksExisted % 20 == 0) {
         for (int i = 0; i < 16; i++) {
            float angle = (float)Math.toRadians(22.5 * i);
            Vec3 rot = Vec3.createVectorHelper(0.0, 0.0, 4.0);
            rot.rotateAroundY(angle);
            Vec3 pos = Vec3.createVectorHelper(this.posX, this.posY + 1.0, this.posZ);
            Vec3 nextPos = Vec3.createVectorHelper(this.posX + rot.xCoord, this.posY + 1.0, this.posZ + rot.zCoord);
            MovingObjectPosition mop = this.worldObj.rayTraceBlocks(pos, nextPos);
            if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK) {
               Block block = this.worldObj.getBlock(mop.blockX, mop.blockY, mop.blockZ);
               if (block == ModBlocks.lantern) {
                  this.rotationYaw = 22.5F * i;
                  this.swingItem();
                  this.worldObj.func_147480_a(mop.blockX, mop.blockY, mop.blockZ, false);
               }
            }
         }
      }
   }

   public boolean useExtendedTargeting() {
      return MobConfig.rampantExtendedTargetting
         || PollutionHandler.getPollution(
               this.worldObj, (int)Math.floor(this.posX), (int)Math.floor(this.posY), (int)Math.floor(this.posZ), PollutionHandler.PollutionType.SOOT
            )
            >= MobConfig.targetingThreshold;
   }

   protected boolean canDespawn() {
      return this.entityToAttack == null && this.getCurrentTask() == 0 && this.ticksExisted > 100;
   }

   public void onDeath(DamageSource source) {
      super.onDeath(source);
      if (!this.worldObj.isRemote && this.doesInfectedSpawnMaggots() && this.dataWatcher.getWatchableObjectByte(18) == 1) {
         int j = 2 + this.rand.nextInt(3);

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

         this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "mob.zombie.woodbreak", 2.0F, 0.95F + this.worldObj.rand.nextFloat() * 0.2F);
         NBTTagCompound vdat = new NBTTagCompound();
         vdat.setString("type", "giblets");
         vdat.setInteger("ent", this.getEntityId());
         PacketThreading.createAllAroundThreadedPacket(
            new AuxParticlePacketNT(vdat, this.posX, this.posY + this.height * 0.5, this.posZ),
            new TargetPoint(this.dimension, this.posX, this.posY + this.height * 0.5, this.posZ, 150.0)
         );
      }
   }

   public boolean attackEntityFrom(DamageSource source, float amount) {
      return source.getEntity() instanceof EntityGlyphid ? false : GlyphidStats.getStats().handleAttack(this, source, amount);
   }

   public boolean attackSuperclass(DamageSource source, float amount) {
      return super.attackEntityFrom(source, amount);
   }

   public boolean doesInfectedSpawnMaggots() {
      return true;
   }

   public boolean isArmorBroken(float amount) {
      return this.rand.nextInt(100) <= Math.min(Math.pow(amount * 0.6, 2.0), 100.0);
   }

   public void breakOffArmor() {
      byte armor = this.dataWatcher.getWatchableObjectByte(17);
      List<Integer> indices = Arrays.asList(0, 1, 2, 3, 4);
      Collections.shuffle(indices);

      for (Integer i : indices) {
         byte bit = (byte)(1 << i);
         if ((armor & bit) > 0) {
            armor = (byte)(armor & ~bit);
            armor = (byte)(armor & 31);
            this.dataWatcher.updateObject(17, armor);
            this.worldObj.playSoundAtEntity(this, "mob.zombie.woodbreak", 1.0F, 1.25F);
            break;
         }
      }
   }

   public int getGlyphidArmor() {
      int total = 0;
      byte armor = this.dataWatcher.getWatchableObjectByte(17);

      for (Integer i : Arrays.asList(0, 1, 2, 3, 4)) {
         total += (armor & 1 << i) != 0 ? 1 : 0;
      }

      return total;
   }

   protected void updateArmSwingProgress() {
      int i = this.swingDuration();
      if (this.isSwingInProgress) {
         this.swingProgressInt++;
         if (this.swingProgressInt >= i) {
            this.swingProgressInt = 0;
            this.isSwingInProgress = false;
         }
      } else {
         this.swingProgressInt = 0;
      }

      this.swingProgress = (float)this.swingProgressInt / i;
   }

   public int swingDuration() {
      return 15;
   }

   public void setInWeb() {
   }

   public boolean isOnLadder() {
      return this.isBesideClimbableBlock();
   }

   public boolean isBesideClimbableBlock() {
      return (this.dataWatcher.getWatchableObjectByte(16) & 1) != 0;
   }

   public void setBesideClimbableBlock(boolean climbable) {
      byte watchable = this.dataWatcher.getWatchableObjectByte(16);
      if (climbable) {
         watchable = (byte)(watchable | 1);
      } else {
         watchable = (byte)(watchable & -2);
      }

      this.dataWatcher.updateObject(16, watchable);
   }

   public boolean attackEntityAsMob(Entity victim) {
      if (this.isSwingInProgress) {
         return false;
      } else {
         this.swingItem();
         if (this.dataWatcher.getWatchableObjectByte(18) == 1 && victim instanceof EntityLivingBase) {
            ((EntityLivingBase)victim).addPotionEffect(new PotionEffect(Potion.poison.id, 100, 2));
            ((EntityLivingBase)victim).addPotionEffect(new PotionEffect(Potion.confusion.id, 100, 0));
         }

         return super.attackEntityAsMob(victim);
      }
   }

   public EnumCreatureAttribute getCreatureAttribute() {
      return EnumCreatureAttribute.ARTHROPOD;
   }

   public int getCurrentTask() {
      return this.currentTask;
   }

   public EntityWaypoint getWaypoint() {
      return this.taskWaypoint;
   }

   public void setCurrentTask(int task, @Nullable EntityWaypoint waypoint) {
      this.currentTask = task;
      this.taskWaypoint = waypoint;
      this.hasWaypoint = waypoint != null;
      if (this.taskWaypoint != null) {
         this.taskX = (int)this.taskWaypoint.posX;
         this.taskY = (int)this.taskWaypoint.posY;
         this.taskZ = (int)this.taskWaypoint.posZ;
         if (this.taskWaypoint.highPriority) {
            this.entityToAttack = null;
            this.setPathToEntity(null);
         }
      }

      this.carryOutTask();
   }

   public void carryOutTask() {
      int task = this.getCurrentTask();
      switch (task) {
         case 1:
            if (this.taskWaypoint != null) {
               this.communicate(4, this.taskWaypoint);
               this.setCurrentTask(4, this.taskWaypoint);
            }
            break;
         case 3:
            if (!this.worldObj.isRemote && this.taskWaypoint == null) {
               EntityWaypoint additional = new EntityWaypoint(this.worldObj);
               additional.setLocationAndAngles(this.posX, this.posY, this.posZ, 0.0F, 0.0F);
               EntityWaypoint home = new EntityWaypoint(this.worldObj);
               home.setWaypointType(1);
               home.setAdditionalWaypoint(additional);
               home.setHighPriority();
               home.setLocationAndAngles(this.homeX, this.homeY, this.homeZ, 0.0F, 0.0F);
               this.worldObj.spawnEntityInWorld(home);
               this.taskWaypoint = home;
               this.communicate(4, home);
               this.setCurrentTask(4, this.taskWaypoint);
            }
            break;
         case 6:
            this.shouldDig = true;
      }
   }

   public void communicate(int task, @Nullable EntityWaypoint waypoint) {
      int radius = waypoint != null ? waypoint.radius : 4;
      AxisAlignedBB bb = AxisAlignedBB.getBoundingBox(this.posX, this.posY, this.posZ, this.posX, this.posY, this.posZ).expand(radius, radius, radius);

      for (Entity e : this.worldObj.getEntitiesWithinAABBExcludingEntity(this, bb)) {
         if (e instanceof EntityGlyphid && !(e instanceof EntityGlyphidScout) && ((EntityGlyphid)e).getCurrentTask() != task) {
            ((EntityGlyphid)e).setCurrentTask(task, waypoint);
         }
      }
   }

   public boolean expandHive() {
      return false;
   }

   public boolean isAtDestination() {
      int destinationRadius = this.taskWaypoint != null ? (int)Math.pow(this.taskWaypoint.radius, 2.0) : 25;
      return this.getDistanceSq(this.taskX, this.taskY, this.taskZ) <= destinationRadius;
   }

   public MovingObjectPosition findWaypointObstruction() {
      Vec3 bugVec = Vec3.createVectorHelper(this.posX, this.posY + this.getEyeHeight(), this.posZ);
      Vec3 waypointVec = Vec3.createVectorHelper(this.taskX, this.taskY, this.taskZ);
      MovingObjectPosition obstruction = this.worldObj.func_147447_a(bugVec, waypointVec, false, true, false);
      if (obstruction != null) {
         Block blockHit = this.worldObj.getBlock(obstruction.blockX, obstruction.blockY, obstruction.blockZ);
         if (blockHit.getExplosionResistance(null) <= this.blastResToDig) {
            return obstruction;
         }
      }

      return null;
   }

   public void digToWaypoint(MovingObjectPosition obstacle) {
      EntityWaypoint target = new EntityWaypoint(this.worldObj);
      target.setLocationAndAngles(obstacle.blockX, obstacle.blockY, obstacle.blockZ, 0.0F, 0.0F);
      target.radius = 5;
      this.worldObj.spawnEntityInWorld(target);
      this.previousTask = this.getCurrentTask();
      this.previousWaypoint = this.getWaypoint();
      this.setCurrentTask(6, target);
      Vec3 vec = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
      int maxDist = (int)(Math.sqrt(vec.squareDistanceTo(this.taskX, this.taskY, this.taskZ)) * 1.2);
      this.setPathToEntity(
         PathFinderUtils.getPathEntityToCoordPartial(this.worldObj, this, this.taskX, this.taskY, this.taskZ, maxDist, true, false, true, true)
      );
      this.communicate(6, target);
   }

   public void writeEntityToNBT(NBTTagCompound nbt) {
      super.writeEntityToNBT(nbt);
      nbt.setByte("armor", this.dataWatcher.getWatchableObjectByte(17));
      nbt.setByte("subtype", this.dataWatcher.getWatchableObjectByte(18));
      nbt.setBoolean("hasHome", this.hasHome);
      nbt.setInteger("homeX", this.homeX);
      nbt.setInteger("homeY", this.homeY);
      nbt.setInteger("homeZ", this.homeZ);
      nbt.setBoolean("hasWaypoint", this.hasWaypoint);
      nbt.setInteger("taskX", this.taskX);
      nbt.setInteger("taskY", this.taskY);
      nbt.setInteger("taskZ", this.taskZ);
      nbt.setInteger("task", this.currentTask);
   }

   public void readEntityFromNBT(NBTTagCompound nbt) {
      super.readEntityFromNBT(nbt);
      this.dataWatcher.updateObject(17, nbt.getByte("armor"));
      this.dataWatcher.updateObject(18, nbt.getByte("subtype"));
      this.hasHome = nbt.getBoolean("hasHome");
      this.homeX = nbt.getInteger("homeX");
      this.homeY = nbt.getInteger("homeY");
      this.homeZ = nbt.getInteger("homeZ");
      this.hasWaypoint = nbt.getBoolean("hasWaypoint");
      this.taskX = nbt.getInteger("taskX");
      this.taskY = nbt.getInteger("taskY");
      this.taskZ = nbt.getInteger("taskZ");
      this.currentTask = nbt.getInteger("task");
   }

   public boolean getCanSpawnHere() {
      return this.worldObj.difficultySetting != EnumDifficulty.PEACEFUL
         && this.worldObj.checkNoEntityCollision(this.boundingBox)
         && this.worldObj.getCollidingBoundingBoxes(this, this.boundingBox).isEmpty()
         && !this.worldObj.isAnyLiquid(this.boundingBox);
   }
}
