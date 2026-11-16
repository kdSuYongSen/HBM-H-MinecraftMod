package com.hbm.entity.mob;

import api.hbm.entity.IRadiationImmune;
import com.hbm.entity.projectile.EntityBulletBaseNT;
import com.hbm.explosion.ExplosionNukeSmall;
import com.hbm.handler.BulletConfigSyncingUtil;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.items.ModItems;
import com.hbm.lib.ModDamageSource;
import com.hbm.main.MainRegistry;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.util.ContaminationUtil;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFlying;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

public class EntityUFO extends EntityFlying implements IMob, IBossDisplayData, IRadiationImmune {
   public int courseChangeCooldown;
   public int scanCooldown;
   public int hurtCooldown;
   public int beamTimer;
   private Entity target;
   private List<Entity> secondaries = new ArrayList<>();

   public EntityUFO(World p_i1587_1_) {
      super(p_i1587_1_);
      this.setSize(15.0F, 4.0F);
      this.isImmuneToFire = true;
      this.experienceValue = 500;
      this.ignoreFrustumCheck = true;
      this.deathTime = -30;
   }

   protected boolean canDespawn() {
      return false;
   }

   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (this.hurtCooldown > 0) {
         return false;
      } else {
         boolean hit = super.attackEntityFrom(source, amount);
         if (hit) {
            this.hurtCooldown = 5;
         }

         return hit;
      }
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(20000.0);
   }

   protected void updateEntityActionState() {
      if (!this.worldObj.isRemote) {
         if (this.worldObj.difficultySetting == EnumDifficulty.PEACEFUL) {
            this.setDead();
            return;
         }

         if (this.hurtCooldown > 0) {
            this.hurtCooldown--;
         }
      }

      if (this.courseChangeCooldown > 0) {
         this.courseChangeCooldown--;
      }

      if (this.scanCooldown > 0) {
         this.scanCooldown--;
      }

      if (this.target != null && !this.target.isEntityAlive()) {
         this.target = null;
      }

      if (this.scanCooldown <= 0) {
         List<Entity> entities = this.worldObj.getEntitiesWithinAABB(Entity.class, this.boundingBox.expand(100.0, 50.0, 100.0));
         this.secondaries.clear();
         this.target = null;

         for (Entity entity : entities) {
            if (entity.isEntityAlive() && this.canAttackClass(entity.getClass())) {
               if (entity instanceof EntityPlayer) {
                  if (((EntityPlayer)entity).capabilities.isCreativeMode || ((EntityPlayer)entity).isPotionActive(Potion.invisibility.id)) {
                     continue;
                  }

                  if (this.target == null) {
                     this.target = entity;
                  } else if (this.getDistanceSqToEntity(entity) < this.getDistanceSqToEntity(this.target)) {
                     this.target = entity;
                  }
               }

               if (entity instanceof EntityLivingBase && this.getDistanceSqToEntity(entity) < 10000.0 && this.canEntityBeSeen(entity) && entity != this.target) {
                  this.secondaries.add(entity);
               }
            }
         }

         if (this.target == null && !this.secondaries.isEmpty()) {
            this.target = this.secondaries.get(this.rand.nextInt(this.secondaries.size()));
         }

         this.scanCooldown = 50;
      }

      if (this.target != null && this.courseChangeCooldown <= 0) {
         Vec3 vec = Vec3.createVectorHelper(this.posX - this.target.posX, 0.0, this.posZ - this.target.posZ);
         if (this.rand.nextInt(3) > 0) {
            vec.rotateAroundY((float) (Math.PI * 2) * this.rand.nextFloat());
         }

         double length = vec.lengthVector();
         double overshoot = 35.0;
         int wX = (int)Math.floor(this.target.posX - vec.xCoord / length * overshoot);
         int wZ = (int)Math.floor(this.target.posZ - vec.zCoord / length * overshoot);
         this.setWaypoint(wX, Math.max(this.worldObj.getHeightValue(wX, wZ) + 20 + this.rand.nextInt(15), (int)this.target.posY + 15), wZ);
         this.courseChangeCooldown = 40 + this.rand.nextInt(20);
      }

      if (!this.worldObj.isRemote) {
         if (this.beamTimer <= 0 && this.getBeam()) {
            this.setBeam(false);
         }

         if (this.target != null) {
            double dist = Math.abs(this.target.posX - this.posX) + Math.abs(this.target.posZ - this.posZ);
            if (dist < 25.0) {
               this.beamTimer = 30;
            }
         }

         if (this.beamTimer > 0) {
            this.beamTimer--;
            if (!this.getBeam()) {
               this.worldObj.playSoundAtEntity(this, "hbm:entity.ufoBeam", 10.0F, 1.0F);
               this.setBeam(true);
            }

            int ix = (int)Math.floor(this.posX);
            int iz = (int)Math.floor(this.posZ);
            int iy = 0;

            for (int i = (int)Math.ceil(this.posY); i >= 0; i--) {
               if (this.worldObj.getBlock(ix, i, iz) != Blocks.air) {
                  iy = i;
                  break;
               }
            }

            if (iy < this.posY) {
               for (Entity e : this.worldObj
                  .getEntitiesWithinAABBExcludingEntity(
                     this, AxisAlignedBB.getBoundingBox(this.posX, iy, this.posZ, this.posX, this.posY, this.posZ).expand(5.0, 0.0, 5.0)
                  )) {
                  if (this.canAttackClass(e.getClass())) {
                     e.attackEntityFrom(ModDamageSource.causeCombineDamage(this, e), 1000.0F);
                     e.setFire(5);
                     if (e instanceof EntityLivingBase) {
                        ContaminationUtil.contaminate(
                           (EntityLivingBase)e, ContaminationUtil.HazardType.RADIATION, ContaminationUtil.ContaminationType.CREATIVE, 5.0F
                        );
                     }
                  }
               }

               NBTTagCompound data = new NBTTagCompound();
               data.setString("type", "ufo");
               PacketThreading.createAllAroundThreadedPacket(
                  new AuxParticlePacketNT(data, this.posX, iy + 0.5, this.posZ), new TargetPoint(this.dimension, this.posX, iy + 0.5, this.posZ, 150.0)
               );
               PacketThreading.createAllAroundThreadedPacket(
                  new AuxParticlePacketNT(data, this.posX + this.motionX * 0.5, iy + 0.5, this.posZ + this.motionZ * 0.5),
                  new TargetPoint(this.dimension, this.posX + this.motionX * 0.5, iy + 0.5, this.posZ + this.motionZ * 0.5, 150.0)
               );
            }
         }

         if (this.ticksExisted % 300 < 200) {
            if (this.ticksExisted % 4 == 0) {
               if (!this.secondaries.isEmpty()) {
                  Entity ex = this.secondaries.get(this.rand.nextInt(this.secondaries.size()));
                  if (!ex.isEntityAlive()) {
                     this.secondaries.remove(ex);
                  } else {
                     this.laserAttack(ex);
                  }
               } else if (this.target != null) {
                  this.laserAttack(this.target);
               }
            } else if (this.ticksExisted % 4 == 2 && this.target != null) {
               this.laserAttack(this.target);
            }
         } else if (this.ticksExisted % 20 == 0) {
            if (!this.secondaries.isEmpty()) {
               Entity ex = this.secondaries.get(this.rand.nextInt(this.secondaries.size()));
               if (!ex.isEntityAlive()) {
                  this.secondaries.remove(ex);
               } else {
                  this.rocketAttack(ex);
               }
            } else if (this.target != null) {
               this.rocketAttack(this.target);
            }
         } else if (this.ticksExisted % 20 == 10 && this.target != null) {
            this.rocketAttack(this.target);
         }
      }

      this.motionX = 0.0;
      this.motionY = 0.0;
      this.motionZ = 0.0;
      if (this.courseChangeCooldown > 0) {
         double deltaX = this.getX() - this.posX;
         double deltaY = this.getY() - this.posY;
         double deltaZ = this.getZ() - this.posZ;
         Vec3 delta = Vec3.createVectorHelper(deltaX, deltaY, deltaZ);
         double len = delta.lengthVector();
         double speed = this.target instanceof EntityPlayer ? 5.0 : 2.0;
         if (len > 5.0) {
            if (this.isCourseTraversable(this.getX(), this.getY(), this.getZ(), len)) {
               this.motionX = delta.xCoord * speed / len;
               this.motionY = delta.yCoord * speed / len;
               this.motionZ = delta.zCoord * speed / len;
            } else {
               this.courseChangeCooldown = 0;
            }
         }
      }
   }

   protected void onDeathUpdate() {
      if (this.getBeam()) {
         this.setBeam(false);
      }

      this.motionY -= 0.05;
      if (this.deathTime == -10) {
         this.worldObj.playSoundAtEntity(this, "hbm:entity.chopperDamage", 10.0F, 1.0F);
      }

      if (this.deathTime == 19 && !this.worldObj.isRemote) {
         this.worldObj.newExplosion(this, this.posX, this.posY, this.posZ, 10.0F, true, true);
         ExplosionNukeSmall.explode(this.worldObj, this.posX, this.posY, this.posZ, ExplosionNukeSmall.PARAMS_MEDIUM);

         for (EntityPlayer player : this.worldObj.getEntitiesWithinAABB(EntityPlayer.class, this.boundingBox.expand(200.0, 200.0, 200.0))) {
            player.triggerAchievement(MainRegistry.bossUFO);
            player.inventory.addItemStackToInventory(new ItemStack(ModItems.coin_ufo));
         }
      }

      super.onDeathUpdate();
   }

   private void laserAttack(Entity e) {
      Vec3 vec = Vec3.createVectorHelper(this.posX - e.posX, 0.0, this.posZ - e.posZ);
      vec.rotateAroundY((float)Math.toRadians(-80 + this.rand.nextInt(160)));
      vec = vec.normalize();
      double pivotX = this.posX - vec.xCoord * 10.0;
      double pivotY = this.posY + 0.5;
      double pivotZ = this.posZ - vec.zCoord * 10.0;
      Vec3 heading = Vec3.createVectorHelper(e.posX - pivotX, e.posY + e.height / 2.0F - pivotY, e.posZ - pivotZ);
      heading = heading.normalize();
      EntityBulletBaseNT bullet = new EntityBulletBaseNT(this.worldObj, BulletConfigSyncingUtil.WORM_LASER);
      bullet.setThrower(this);
      bullet.setPosition(pivotX, pivotY, pivotZ);
      bullet.setThrowableHeading(heading.xCoord, heading.yCoord, heading.zCoord, 2.0F, 0.02F);
      this.worldObj.spawnEntityInWorld(bullet);
      this.playSound("hbm:weapon.ballsLaser", 5.0F, 1.0F);
   }

   private void rocketAttack(Entity e) {
      Vec3 heading = Vec3.createVectorHelper(e.posX - this.posX, e.posY + e.height / 2.0F - this.posY - 0.5, e.posZ - this.posZ);
      heading = heading.normalize();
      EntityBulletBaseNT bullet = new EntityBulletBaseNT(this.worldObj, BulletConfigSyncingUtil.UFO_ROCKET);
      bullet.setThrower(this);
      bullet.setPosition(this.posX, this.posY - 0.5, this.posZ);
      bullet.setThrowableHeading(heading.xCoord, heading.yCoord, heading.zCoord, 2.0F, 0.02F);
      bullet.getEntityData().setInteger("homingTarget", e.getEntityId());
      this.worldObj.spawnEntityInWorld(bullet);
      this.playSound("hbm:turret.richard_fire", 5.0F, 1.0F);
   }

   public boolean canAttackClass(Class clazz) {
      return clazz != this.getClass() && clazz != EntityBulletBaseNT.class;
   }

   protected void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, (byte)0);
      this.dataWatcher.addObject(17, 0);
      this.dataWatcher.addObject(18, 0);
      this.dataWatcher.addObject(19, 0);
   }

   private boolean isCourseTraversable(double p_70790_1_, double p_70790_3_, double p_70790_5_, double p_70790_7_) {
      double d4 = (this.getX() - this.posX) / p_70790_7_;
      double d5 = (this.getY() - this.posY) / p_70790_7_;
      double d6 = (this.getZ() - this.posZ) / p_70790_7_;
      AxisAlignedBB axisalignedbb = this.boundingBox.copy();

      for (int i = 1; i < p_70790_7_; i++) {
         axisalignedbb.offset(d4, d5, d6);
         if (!this.worldObj.getCollidingBoundingBoxes(this, axisalignedbb).isEmpty()) {
            return false;
         }
      }

      return true;
   }

   protected float getSoundVolume() {
      return 10.0F;
   }

   protected String getHurtSound() {
      return "mob.blaze.hit";
   }

   protected String getDeathSound() {
      return null;
   }

   public void writeEntityToNBT(NBTTagCompound p_70014_1_) {
      super.writeEntityToNBT(p_70014_1_);
   }

   public void readEntityFromNBT(NBTTagCompound p_70037_1_) {
      super.readEntityFromNBT(p_70037_1_);
   }

   public void setBeam(boolean b) {
      this.dataWatcher.updateObject(16, (byte)(b ? 1 : 0));
   }

   public boolean getBeam() {
      return this.dataWatcher.getWatchableObjectByte(16) == 1;
   }

   public void setWaypoint(int x, int y, int z) {
      this.dataWatcher.updateObject(17, x);
      this.dataWatcher.updateObject(18, y);
      this.dataWatcher.updateObject(19, z);
   }

   public int getX() {
      return this.dataWatcher.getWatchableObjectInt(17);
   }

   public int getY() {
      return this.dataWatcher.getWatchableObjectInt(18);
   }

   public int getZ() {
      return this.dataWatcher.getWatchableObjectInt(19);
   }

   @SideOnly(Side.CLIENT)
   public boolean isInRangeToRenderDist(double distance) {
      return distance < 500000.0;
   }
}
