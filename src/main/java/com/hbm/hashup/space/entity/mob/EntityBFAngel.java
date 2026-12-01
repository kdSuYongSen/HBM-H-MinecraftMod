// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/entity/mob/EntityBFAngel.java（1:1，仅重写包名）
package com.hbm.hashup.space.entity.mob;

import api.hbm.entity.IRadiationImmune;
import com.hbm.hashup.space.api.entity.ISuffocationImmune;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.trait.CBT_Invasion;
import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.entity.projectile.EntityBulletBaseNT;
import com.hbm.entity.projectile.EntityBulletBeamBase;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.items.ModItems;
import com.hbm.items.weapon.sedna.factory.XFactoryEnergy;
import com.hbm.items.weapon.sedna.factory.XFactoryFlamer;
import com.hbm.lib.ModDamageSource;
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
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.Potion;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatStyle;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.EnumDifficulty;
import net.minecraft.world.World;
import com.hbm.hashup.space.content.SpaceItems;

public class EntityBFAngel extends EntityFlying implements IMob, IBossDisplayData, IRadiationImmune, ISuffocationImmune {
   public int courseChangeCooldown;
   public int scanCooldown;
   public int hurtCooldown;
   public int beamTimer;
   private Entity target;
   private List<Entity> secondaries = new ArrayList<>();
   private double lockedX;
   private double lockedY;
   private double lockedZ;
   private int aoeCooldown = 0;
   private int aoeStage = 0;
   private int aoeTimer = 0;
   private Vec3[] strikepositions = new Vec3[3];
   private int[] strikeTimers = new int[3];
   private boolean[] strikeArmed = new boolean[3];
   public int gatlingCharge;
   public boolean isChargingGatling;

   public EntityBFAngel(World p_i1587_1_) {
      super(p_i1587_1_);
      this.setSize(5.0F, 4.0F);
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
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(10000.0);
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
         this.setWaypoint(wX, Math.max(this.worldObj.getHeightValue(wX, wZ) + this.rand.nextInt(15), (int)this.target.posY - 5), wZ);
         this.courseChangeCooldown = 40 + this.rand.nextInt(20);
      }

      if (!this.worldObj.isRemote) {
         if (this.beamTimer <= 0 && this.getBeam()) {
            this.setBeam(false);
         }

         if (this.target != null) {
            double var13 = Math.abs(this.target.posX - this.posX) + Math.abs(this.target.posZ - this.posZ);
         }

         if (this.beamTimer > 0) {
            this.beamTimer--;
            if (!this.getBeam()) {
            }

            int ix = (int)Math.floor(this.posX);
            int iz = (int)Math.floor(this.posZ);
            int iy = 0;
            int i = (int)Math.ceil(this.posY);

            while (i >= 0) {
               i--;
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
            if (!this.secondaries.isEmpty()) {
               Entity ex = this.secondaries.get(this.rand.nextInt(this.secondaries.size()));
               if (!ex.isEntityAlive()) {
                  this.secondaries.remove(ex);
                  ex = null;
               }
            }

            if (this.target != null) {
               if (!this.isChargingGatling) {
                  this.isChargingGatling = true;
                  this.gatlingCharge = 70;
               } else {
                  if (this.gatlingCharge > 10) {
                     this.lockedX = this.target.posX;
                     this.lockedY = this.target.posY;
                     this.lockedZ = this.target.posZ;
                  }

                  this.gatlingCharge--;
                  if (this.gatlingCharge == 30) {
                     this.worldObj.playSoundAtEntity(this, "hbmhashup:entity.bfatalk", 10.0F, 1.0F);
                  }

                  if (this.gatlingCharge <= 0) {
                     this.fireBeamAt(this.lockedX, this.lockedY, this.lockedZ);
                     this.isChargingGatling = false;
                     this.gatlingCharge = 0;
                  }
               }
            }
         } else if (this.ticksExisted % 20 == 0) {
            if (!this.secondaries.isEmpty()) {
               Entity ex = this.secondaries.get(this.rand.nextInt(this.secondaries.size()));
               if (ex.isEntityAlive()) {
                  this.rocketAttack(ex);
               } else {
                  this.secondaries.remove(ex);
               }
            } else if (this.target != null) {
               this.rocketAttack(this.target);
            }
         } else if (this.ticksExisted % 4 == 2 && this.target != null) {
            this.rocketAttack(this.target);
         }
      }

      if (this.target != null) {
         if (this.aoeCooldown <= 0 && this.aoeStage == 0) {
            this.aoeStage = 1;

            for (int i = 0; i < 3; i++) {
               double offsetX = (this.rand.nextDouble() - 0.5) * 12.0;
               double offsetZ = (this.rand.nextDouble() - 0.5) * 12.0;
               this.strikepositions[i] = Vec3.createVectorHelper(this.target.posX + offsetX, this.target.posY, this.target.posZ + offsetZ);
               this.strikeTimers[i] = -i * 4;
               this.strikeArmed[i] = true;
            }

            this.aoeCooldown = 200;
         }

         for (int i = 0; i < 3; i++) {
            if (this.strikeArmed[i]) {
               this.strikeTimers[i]++;
               if (this.strikeTimers[i] >= 0) {
                  Vec3 pos = this.strikepositions[i];
                  if (this.strikeTimers[i] < 60 && this.strikeTimers[i] % 5 == 0) {
                     NBTTagCompound fx = new NBTTagCompound();
                     fx.setString("type", "vanillaburst");
                     fx.setString("mode", "reddust");
                     fx.setDouble("motion", 0.2);
                     fx.setInteger("count", 35);
                     this.worldObj.playSoundEffect(pos.xCoord, pos.yCoord, pos.zCoord, "hbm:weapon.stingerLockOn", 1.0F, 1.0F);
                     PacketThreading.createAllAroundThreadedPacket(
                        new AuxParticlePacketNT(fx, pos.xCoord, pos.yCoord, pos.zCoord),
                        new TargetPoint(this.dimension, pos.xCoord, pos.yCoord, pos.zCoord, 100.0)
                     );
                  }

                  if (this.strikeTimers[i] >= 60) {
                     this.fireDownwardBeamAt(pos.xCoord, pos.yCoord, pos.zCoord);
                     this.strikeArmed[i] = false;
                  }
               }
            }
         }

         boolean allDone = true;

         for (int ix = 0; ix < 3; ix++) {
            if (this.strikeArmed[ix]) {
               allDone = false;
               break;
            }
         }

         if (allDone) {
            this.aoeStage = 0;
         }

         if (this.aoeCooldown > 0) {
            this.aoeCooldown--;
         }
      }

      this.motionX = 0.0;
      this.motionY = 0.0;
      this.motionZ = 0.0;
      if (this.target != null) {
         if (this.courseChangeCooldown <= 0) {
            double angle = this.rand.nextDouble() * Math.PI * 2.0;
            double radius = 15 + this.rand.nextInt(10);
            int targetX = (int)(this.target.posX + Math.cos(angle) * radius);
            int targetZ = (int)(this.target.posZ + Math.sin(angle) * radius);
            int targetY = (int)(this.target.posY + 5.0 + this.rand.nextInt(5));
            this.setWaypoint(targetX, targetY, targetZ);
            this.courseChangeCooldown = 85;
         }

         if (this.courseChangeCooldown <= 10) {
            double dx = this.getX() - this.posX;
            double dy = this.getY() - this.posY;
            double dz = this.getZ() - this.posZ;
            Vec3 dir = Vec3.createVectorHelper(dx, dy, dz).normalize();
            double t = this.courseChangeCooldown / 15.0;
            double dashSpeed = 2.0 * t;
            this.motionX = dir.xCoord * dashSpeed;
            this.motionY = dir.yCoord * dashSpeed;
            this.motionZ = dir.zCoord * dashSpeed;
         }

         this.courseChangeCooldown--;
      }

      if (this.target != null) {
         double dx = this.target.posX - this.posX;
         double dy = this.target.posY + this.target.height * 0.5 - (this.posY + 1.0);
         double dz = this.target.posZ - this.posZ;
         float targetYaw = (float)(Math.atan2(dz, dx) * 180.0 / Math.PI) + 90.0F;
         float delta = MathHelper.wrapAngleTo180_float(targetYaw - this.rotationYaw);
         this.rotationYaw += delta * 0.15F;
         double dist = Math.sqrt(dx * dx + dz * dz);
         float targetPitch = (float)(-(Math.atan2(dy, dist) * -180.0 / Math.PI));
         this.rotationPitch = this.rotationPitch + (targetPitch - this.rotationPitch) * 0.1F;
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
         NBTTagCompound data = new NBTTagCompound();
         data.setString("type", "tinytot");
         PacketThreading.createAllAroundThreadedPacket(
            new AuxParticlePacketNT(data, this.posX, this.posY + 0.5, this.posZ), new TargetPoint(this.dimension, this.posX, this.posY, this.posZ, 250.0)
         );
         this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "hbm:weapon.mukeExplosion", 15.0F, 1.0F);
         this.entityDropItem(new ItemStack(SpaceItems.core_angel, 1, 0), 1.0F);

         for (EntityPlayer player : this.worldObj.getEntitiesWithinAABB(EntityPlayer.class, this.boundingBox.expand(200.0, 200.0, 200.0))) {
            player.addChatComponentMessage(
               new ChatComponentText("Stars are starting to flicker...").setChatStyle(new ChatStyle().setColor(EnumChatFormatting.RED))
            );
         }

         CelestialBody body = CelestialBody.getBody(this.worldObj);
         CBT_Invasion invasion = body.getTrait(CBT_Invasion.class);
         if (invasion == null) {
            body.modifyTraits(new CBT_Invasion(0, 122.0, false));
         }
      }

      super.onDeathUpdate();
   }

   private void fireBeamAt(double x, double y, double z) {
      double spawnX = this.posX - 1.0;
      double spawnY = this.posY + 4.0;
      double spawnZ = this.posZ;
      EntityBulletBeamBase bullet = new EntityBulletBeamBase(this, XFactoryEnergy.energy_tesla_overcharge.setKnockback(0.0F), 8.0F);
      bullet.setPosition(spawnX, spawnY, spawnZ);
      Vec3 delta = Vec3.createVectorHelper(x - spawnX, y - spawnY, z - spawnZ);
      bullet.setRotationsFromVector(delta);
      bullet.performHitscanExternal(250.0);
      this.worldObj.spawnEntityInWorld(bullet);
      this.playSound("hbmhashup:entity.bfashoot", 5.0F, 1.0F);
   }

   private void fireDownwardBeamAt(double x, double y, double z) {
      double spawnY = y + 40.0;
      EntityBulletBeamBase bullet = new EntityBulletBeamBase(this, XFactoryEnergy.energy_tesla_overcharge.setKnockback(0.0F), 6.0F);
      bullet.setPosition(x, spawnY, z);
      Vec3 delta = Vec3.createVectorHelper(0.0, -1.0, 0.0);
      bullet.setRotationsFromVector(delta);
      bullet.performHitscanExternal(250.0);
      this.worldObj.spawnEntityInWorld(bullet);
      this.playSound("hbmhashup:entity.bfashoot", 5.0F, 1.0F);
   }

   private void rocketAttack(Entity e) {
      Vec3 heading = Vec3.createVectorHelper(e.posX - this.posX, e.posY + e.height / 2.0 - this.posY - 0.5, e.posZ - this.posZ);
      heading = heading.normalize();
      EntityBulletBaseMK4 bullet = new EntityBulletBaseMK4(this, XFactoryFlamer.flame_balefire.setKnockback(0.0F), 0.5F, 1.0F, 0.0, 0.0, 0.0);
      bullet.setThrower(this);
      double speed = 1.0;
      bullet.motionX = heading.xCoord * speed;
      bullet.motionY = heading.yCoord * speed;
      bullet.motionZ = heading.zCoord * speed;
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
