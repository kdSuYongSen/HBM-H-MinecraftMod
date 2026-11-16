package com.hbm.entity.mob;

import api.hbm.entity.IRadiationImmune;
import com.hbm.entity.projectile.EntityBullet;
import com.hbm.entity.projectile.EntityChopperMine;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.interfaces.Spaghetti;
import com.hbm.items.ModItems;
import com.hbm.lib.Library;
import com.hbm.lib.ModDamageSource;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityFlying;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.monster.IMob;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;

@Spaghetti("this sucks complete donkey shit")
public class EntityHunterChopper extends EntityFlying implements IMob, IBossDisplayData, IRadiationImmune {
   public int courseChangeCooldown;
   public double waypointX;
   public double waypointY;
   public double waypointZ;
   private Entity targetedEntity;
   public int prevAttackCounter;
   public int attackCounter;
   public int mineDropCounter;
   public boolean isDying = false;

   public EntityHunterChopper(World p_i1735_1_) {
      super(p_i1735_1_);
      this.setSize(8.25F, 3.0F);
      this.isImmuneToFire = true;
      this.experienceValue = 500;
      this.ignoreFrustumCheck = true;
   }

   @SideOnly(Side.CLIENT)
   public boolean func_110182_bF() {
      return this.dataWatcher.getWatchableObjectByte(16) != 0;
   }

   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (source != ModDamageSource.shrapnel
         && source != ModDamageSource.nuclearBlast
         && source != ModDamageSource.blackhole
         && !source.isExplosion()
         && !ModDamageSource.getIsTau(source)
         && !ModDamageSource.getIsSubatomic(source)) {
         amount *= 0.1F;
      }

      if (!this.isEntityInvulnerable() && !(source instanceof EntityDamageSource) && !(this.getHealth() <= 0.1F)) {
         if (amount >= this.getHealth()) {
            this.initDeath();
            this.setIsDying(true);
            this.setHealth(0.1F);
            return false;
         } else {
            if (this.rand.nextInt(15) == 0 && !this.worldObj.isRemote && !this.isDying) {
               this.worldObj.createExplosion(this, this.posX, this.posY, this.posZ, 5.0F, true);
               this.dropDamageItem();
            }

            for (int j = 0; j < 3; j++) {
               double d0 = this.rand.nextDouble() / 20.0 * this.rand.nextInt(2) == 0.0 ? -1.0 : 1.0;
               double d1 = this.rand.nextDouble() / 20.0 * this.rand.nextInt(2) == 0.0 ? -1.0 : 1.0;
               double d2 = this.rand.nextDouble() / 20.0 * this.rand.nextInt(2) == 0.0 ? -1.0 : 1.0;

               for (int i = 0; i < 8; i++) {
                  if (this.worldObj.isRemote) {
                     this.worldObj.spawnParticle("fireworksSpark", this.posX, this.posY, this.posZ, d0 * i * 0.25, d1 * i * 0.25, d2 * i * 0.25);
                  }
               }
            }

            return super.attackEntityFrom(source, amount);
         }
      } else {
         return false;
      }
   }

   protected void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, (byte)0);
      this.dataWatcher.addObject(21, 0.0F);
      this.dataWatcher.addObject(22, 0.0F);
      this.dataWatcher.addObject(23, (byte)0);
   }

   protected void applyEntityAttributes() {
      super.applyEntityAttributes();
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(750.0);
   }

   protected void updateEntityActionState() {
      if (!this.worldObj.isRemote && this.worldObj.difficultySetting == EnumDifficulty.PEACEFUL) {
         this.setDead();
      }

      if (!this.isDying) {
         this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "hbm:misc.nullChopper", 10.0F, 0.5F);
         this.prevAttackCounter = this.attackCounter;
         double d0 = this.waypointX - this.posX;
         double d1 = this.waypointY - this.posY;
         double d2 = this.waypointZ - this.posZ;
         double d3 = d0 * d0 + d1 * d1 + d2 * d2;
         if (d3 < 1.0 || d3 > 3600.0) {
            if (this.targetedEntity != null) {
               this.waypointX = this.targetedEntity.posX + (this.rand.nextFloat() * 2.0F - 1.0F) * 16.0F;
               this.waypointZ = this.targetedEntity.posZ + (this.rand.nextFloat() * 2.0F - 1.0F) * 16.0F;
               this.waypointY = this.worldObj.getHeightValue((int)this.waypointX, (int)this.waypointZ) + 10 + this.rand.nextInt(15);
            } else {
               this.waypointX = this.posX + (this.rand.nextFloat() * 2.0F - 1.0F) * 16.0F;
               this.waypointZ = this.posZ + (this.rand.nextFloat() * 2.0F - 1.0F) * 16.0F;
               this.waypointY = this.worldObj.getHeightValue((int)this.waypointX, (int)this.waypointZ) + 10 + this.rand.nextInt(15);
            }
         }

         if (this.courseChangeCooldown-- <= 0) {
            this.courseChangeCooldown = this.courseChangeCooldown + this.rand.nextInt(5) + 2;
            d3 = MathHelper.sqrt_double(d3);
            if (this.isCourseTraversable(this.waypointX, this.waypointY, this.waypointZ, d3)) {
               this.motionX += d0 / d3 * 0.1;
               this.motionY += d1 / d3 * 0.1;
               this.motionZ += d2 / d3 * 0.1;
            } else {
               this.waypointX = this.posX + (this.rand.nextFloat() * 2.0F - 1.0F) * 16.0F;
               this.waypointZ = this.posZ + (this.rand.nextFloat() * 2.0F - 1.0F) * 16.0F;
               this.waypointY = this.worldObj.getHeightValue((int)this.waypointX, (int)this.waypointZ) + 10 + this.rand.nextInt(15);
            }
         }

         if (this.targetedEntity != null && this.targetedEntity.isDead) {
            this.targetedEntity = null;
         }

         if (this.targetedEntity == null || this.attackCounter <= 0) {
            this.targetedEntity = Library.getClosestEntityForChopper(this.worldObj, this.posX, this.posY, this.posZ, 250.0);
         }

         double d4 = 64.0;
         if (this.targetedEntity != null && this.targetedEntity.getDistanceSqToEntity(this) < d4 * d4) {
            double d8 = 2.0;
            Vec3 vec3 = this.getLook(1.0F);
            double xStart = this.posX + vec3.xCoord * d8;
            double yStart = this.posY - 0.5;
            double zStart = this.posZ + vec3.zCoord * d8;
            double d5 = this.targetedEntity.posX - xStart;
            double d6 = this.targetedEntity.boundingBox.minY + this.targetedEntity.height / 2.0F - yStart;
            double d7 = this.targetedEntity.posZ - zStart;
            this.attackCounter++;
            if (this.attackCounter >= 200) {
               this.attackCounter -= 200;
            }

            if (this.attackCounter % 2 == 0 && this.attackCounter >= 120) {
               this.worldObj.playSoundAtEntity(this, "hbm:weapon.osiprShoot", 10.0F, 1.0F);
               EntityBullet entityarrow = new EntityBullet(this.worldObj, this, 3.0F, 35, 45, false, "chopper");
               Vec3 vec2 = Vec3.createVectorHelper(d5 - 1.0 + this.rand.nextInt(3), d6 - 1.0 + this.rand.nextInt(3), d7 - 1.0 + this.rand.nextInt(3))
                  .normalize();
               double motion = 3.0;
               entityarrow.motionX = vec2.xCoord * motion;
               entityarrow.motionY = vec2.yCoord * motion;
               entityarrow.motionZ = vec2.zCoord * motion;
               entityarrow.setDamage(3 + this.rand.nextInt(5));
               entityarrow.posX = xStart;
               entityarrow.posY = yStart;
               entityarrow.posZ = zStart;
               this.worldObj.spawnEntityInWorld(entityarrow);
            }

            if (this.attackCounter == 80) {
               this.worldObj.playSoundAtEntity(this, "hbm:entity.chopperCharge", 5.0F, 1.0F);
            }

            this.mineDropCounter++;
            if (this.mineDropCounter > 100 && this.rand.nextInt(15) == 0) {
               this.worldObj.playSoundAtEntity(this, "hbm:entity.chopperDrop", 15.0F, 1.0F);
               EntityChopperMine mine = new EntityChopperMine(this.worldObj, this.posX, this.posY - 0.5, this.posZ, 0.0, -0.3, 0.0, this);
               this.mineDropCounter = 0;
               this.worldObj.spawnEntityInWorld(mine);
               if (this.rand.nextInt(3) == 0) {
                  EntityChopperMine mine1 = new EntityChopperMine(this.worldObj, this.posX, this.posY - 0.5, this.posZ, 1.0, -0.3, 0.0, this);
                  EntityChopperMine mine2 = new EntityChopperMine(this.worldObj, this.posX, this.posY - 0.5, this.posZ, 0.0, -0.3, 1.0, this);
                  EntityChopperMine mine3 = new EntityChopperMine(this.worldObj, this.posX, this.posY - 0.5, this.posZ, -1.0, -0.3, 0.0, this);
                  EntityChopperMine mine4 = new EntityChopperMine(this.worldObj, this.posX, this.posY - 0.5, this.posZ, 0.0, -0.3, -1.0, this);
                  this.worldObj.spawnEntityInWorld(mine1);
                  this.worldObj.spawnEntityInWorld(mine2);
                  this.worldObj.spawnEntityInWorld(mine3);
                  this.worldObj.spawnEntityInWorld(mine4);
               }
            }
         } else if (this.attackCounter > 0) {
            this.attackCounter = 0;
         }

         if (!this.worldObj.isRemote) {
            byte b1 = this.dataWatcher.getWatchableObjectByte(16);
            byte b0 = (byte)(this.attackCounter > 10 ? 1 : 0);
            if (b1 != b0) {
               this.dataWatcher.updateObject(16, b0);
            }
         }
      } else {
         this.motionY -= 0.08;
         if (Math.sqrt(Math.pow(this.motionX, 2.0) + Math.pow(this.motionZ, 2.0)) * 1.2 < 1.8) {
            this.motionX *= 1.2;
            this.motionZ *= 1.2;
         }

         if (this.rand.nextInt(20) == 0) {
            this.worldObj.createExplosion(this, this.posX, this.posY, this.posZ, 5.0F, true);
         }

         if (!this.worldObj.isRemote) {
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "exhaust");
            data.setString("mode", "meteor");
            data.setInteger("count", 10);
            data.setDouble("width", 1.0);
            PacketThreading.createAllAroundThreadedPacket(
               new AuxParticlePacketNT(data, this.posX, this.posY, this.posZ), new TargetPoint(this.dimension, this.posX, this.posY, this.posZ, 100.0)
            );
         }

         this.rotationYaw += 20.0F;
         if (this.onGround) {
            this.worldObj.createExplosion(this, this.posX, this.posY, this.posZ, 15.0F, true);
            this.dropItems();
            this.setDead();
         }

         if (this.ticksExisted % 2 == 0) {
            this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "hbm:misc.nullCrashing", 10.0F, 0.5F);
         }
      }

      if (this.targetedEntity == null) {
         float f3 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
         if (this.rotationYaw - (float)(Math.atan2(this.motionX, this.motionZ) * 180.0 / Math.PI) >= 10.0F) {
            this.prevRotationYaw = this.rotationYaw -= 10.0F;
         }

         if (this.rotationYaw - (float)(Math.atan2(this.motionX, this.motionZ) * 180.0 / Math.PI) <= -10.0F) {
            this.prevRotationYaw = this.rotationYaw += 10.0F;
         }

         if (this.rotationYaw - (float)(Math.atan2(this.motionX, this.motionZ) * 180.0 / Math.PI) < 10.0F
            && this.rotationYaw - (float)(Math.atan2(this.motionX, this.motionZ) * 180.0 / Math.PI) > 10.0F) {
            this.prevRotationYaw = this.rotationYaw = (float)(Math.atan2(this.motionX, this.motionZ) * 180.0 / Math.PI);
         }

         this.prevRotationPitch = this.rotationPitch = (float)(Math.atan2(this.motionY, f3) * 180.0 / Math.PI);
      } else {
         float f3x = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
         if (this.rotationYaw - (float)(Math.atan2(this.posX - this.targetedEntity.posX, this.posZ - this.targetedEntity.posZ) * 180.0 / Math.PI) >= 10.0F) {
            this.prevRotationYaw = this.rotationYaw -= 10.0F;
         }

         if (this.rotationYaw - (float)(Math.atan2(this.posX - this.targetedEntity.posX, this.posZ - this.targetedEntity.posZ) * 180.0 / Math.PI) <= -10.0F) {
            this.prevRotationYaw = this.rotationYaw += 10.0F;
         }

         if (this.rotationYaw - (float)(Math.atan2(this.posX - this.targetedEntity.posX, this.posZ - this.targetedEntity.posZ) * 180.0 / Math.PI) < 10.0F
            && this.rotationYaw - (float)(Math.atan2(this.posX - this.targetedEntity.posX, this.posZ - this.targetedEntity.posZ) * 180.0 / Math.PI) > 10.0F) {
            this.prevRotationYaw = this.rotationYaw = (float)(
               Math.atan2(this.posX - this.targetedEntity.posX, this.posZ - this.targetedEntity.posZ) * 180.0 / Math.PI
            );
         }

         this.prevRotationPitch = this.rotationPitch = (float)(Math.atan2(this.motionY, f3x) * 180.0 / Math.PI);
         this.getLook(1.0F);
      }

      if (this.rotationPitch <= 330.0F && this.rotationPitch >= 30.0F) {
         if (this.rotationPitch < 180.0F) {
            this.rotationPitch = 30.0F;
         }

         if (this.rotationPitch >= 180.0F) {
            this.rotationPitch = 330.0F;
         }
      }
   }

   private boolean isCourseTraversable(double p_70790_1_, double p_70790_3_, double p_70790_5_, double p_70790_7_) {
      double d4 = (this.waypointX - this.posX) / p_70790_7_;
      double d5 = (this.waypointY - this.posY) / p_70790_7_;
      double d6 = (this.waypointZ - this.posZ) / p_70790_7_;
      AxisAlignedBB axisalignedbb = this.boundingBox.copy();

      for (int i = 1; i < p_70790_7_; i++) {
         axisalignedbb.offset(d4, d5, d6);
         if (!this.worldObj.getCollidingBoundingBoxes(this, axisalignedbb).isEmpty()) {
            return false;
         }
      }

      return true;
   }

   protected String getHurtSound() {
      return null;
   }

   protected String getDeathSound() {
      return null;
   }

   protected void dropItems() {
      this.dropItem(ModItems.combine_scrap, this.rand.nextInt(8) + 1);
      this.dropItem(ModItems.plate_combine_steel, this.rand.nextInt(5) + 1);
   }

   protected float getSoundVolume() {
      return 10.0F;
   }

   public boolean getCanSpawnHere() {
      return this.rand.nextInt(20) == 0 && super.getCanSpawnHere() && this.worldObj.difficultySetting != EnumDifficulty.PEACEFUL;
   }

   public int getMaxSpawnedInChunk() {
      return 1;
   }

   public void writeEntityToNBT(NBTTagCompound p_70014_1_) {
      super.writeEntityToNBT(p_70014_1_);
   }

   public void readEntityFromNBT(NBTTagCompound p_70037_1_) {
      super.readEntityFromNBT(p_70037_1_);
   }

   @SideOnly(Side.CLIENT)
   public boolean isInRangeToRenderDist(double distance) {
      return distance < 25000.0;
   }

   public void initDeath() {
      this.worldObj.createExplosion(this, this.posX, this.posY, this.posZ, 10.0F, true);
      if (!this.isDying) {
         this.worldObj.playSoundAtEntity(this, "hbm:entity.chopperDamage", 10.0F, 1.0F);
      }

      this.isDying = true;
   }

   public void dropDamageItem() {
      int i = this.rand.nextInt(10);
      if (i < 6) {
         this.dropItem(ModItems.combine_scrap, 1);
      } else {
         this.dropItem(ModItems.plate_combine_steel, 1);
      }
   }

   public void setIsDying(boolean b) {
      this.dataWatcher.updateObject(23, (byte)(b ? 1 : 0));
   }

   public boolean getIsDying() {
      return this.dataWatcher.getWatchableObjectByte(23) == 1;
   }
}
