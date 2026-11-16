package com.hbm.entity.mob.siege;

import com.hbm.entity.mob.EntityUFOBase;
import com.hbm.entity.projectile.EntitySiegeLaser;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.lib.ModDamageSource;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.util.ContaminationUtil;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityLivingData;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.boss.IBossDisplayData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSource;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntitySiegeCraft extends EntityUFOBase implements IBossDisplayData {
   private int attackCooldown;
   private int beamCountdown;

   public EntitySiegeCraft(World world) {
      super(world);
      this.setSize(7.0F, 1.0F);
      this.isImmuneToFire = true;
      this.ignoreFrustumCheck = true;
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

   protected void onDeathUpdate() {
      this.beamCountdown = 200;
      this.setBeam(false);
      this.motionY -= 0.05;
      if (this.deathTime == 19 && !this.worldObj.isRemote) {
         NBTTagCompound data = new NBTTagCompound();
         data.setString("type", "tinytot");
         PacketThreading.createAllAroundThreadedPacket(
            new AuxParticlePacketNT(data, this.posX, this.posY + 0.5, this.posZ), new TargetPoint(this.dimension, this.posX, this.posY, this.posZ, 250.0)
         );
         this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "hbm:weapon.mukeExplosion", 15.0F, 1.0F);
      }

      super.onDeathUpdate();
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      this.getDataWatcher().addObject(12, 0);
      this.getDataWatcher().addObject(13, 0.0F);
      this.getDataWatcher().addObject(14, 0.0F);
      this.getDataWatcher().addObject(15, 0.0F);
      this.getDataWatcher().addObject(16, (byte)0);
   }

   public void setTier(SiegeTier tier) {
      this.getDataWatcher().updateObject(12, tier.id);
      this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).setBaseValue(tier.speedMod);
      this.getEntityAttribute(SharedMonsterAttributes.maxHealth).setBaseValue(tier.health * 25.0F);
      this.setHealth(this.getMaxHealth());
   }

   public SiegeTier getTier() {
      SiegeTier tier = SiegeTier.tiers[this.getDataWatcher().getWatchableObjectInt(12)];
      return tier != null ? tier : SiegeTier.CLAY;
   }

   public void setBeam(boolean beam) {
      this.getDataWatcher().updateObject(16, Byte.valueOf((byte)(beam ? 1 : 0)));
   }

   public boolean getBeam() {
      return this.getDataWatcher().getWatchableObjectByte(16) == 1;
   }

   public void setLockon(double x, double y, double z) {
      this.getDataWatcher().updateObject(13, (float)x);
      this.getDataWatcher().updateObject(14, (float)y);
      this.getDataWatcher().updateObject(15, (float)z);
   }

   public Vec3 getLockon() {
      return Vec3.createVectorHelper(
         this.getDataWatcher().getWatchableObjectFloat(13),
         this.getDataWatcher().getWatchableObjectFloat(14),
         this.getDataWatcher().getWatchableObjectFloat(15)
      );
   }

   @Override
   protected int getScanRange() {
      return 100;
   }

   @Override
   protected int targetHeightOffset() {
      return 7 + this.rand.nextInt(5);
   }

   @Override
   protected int wanderHeightOffset() {
      return 10 + this.rand.nextInt(2);
   }

   @Override
   protected void updateEntityActionState() {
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

         if (this.beamCountdown > 0) {
            this.beamCountdown--;
         }

         if (this.rand.nextInt(50) == 0) {
            NBTTagCompound dPart = new NBTTagCompound();
            dPart.setString("type", "tau");
            dPart.setByte("count", (byte)(2 + this.rand.nextInt(3)));
            PacketThreading.createAllAroundThreadedPacket(
               new AuxParticlePacketNT(
                  dPart, this.posX + this.rand.nextGaussian() * 2.0, this.posY + this.rand.nextGaussian(), this.posZ + this.rand.nextGaussian() * 2.0
               ),
               new TargetPoint(this.worldObj.provider.dimensionId, this.posX, this.posY, this.posZ, 50.0)
            );
         }

         boolean beam = false;
         if (this.target != null && this.beamCountdown > 0) {
            if (this.beamCountdown >= 60 && this.beamCountdown < 120) {
               double x = this.target.posX;
               double y = this.target.posY + this.target.height * 0.5;
               double z = this.target.posZ;
               this.setLockon(x, y, z);
               if (this.beamCountdown == 110) {
                  this.worldObj.playSoundAtEntity(this.target, "hbm:weapon.stingerLockOn", 2.0F, 0.75F);
               }
            }

            if (this.beamCountdown >= 40 && this.beamCountdown < 100) {
               Vec3 lockon = this.getLockon();
               NBTTagCompound fx = new NBTTagCompound();
               fx.setString("type", "vanillaburst");
               fx.setString("mode", "reddust");
               fx.setDouble("motion", 0.2);
               fx.setInteger("count", 5);
               PacketThreading.createAllAroundThreadedPacket(
                  new AuxParticlePacketNT(fx, lockon.xCoord, lockon.yCoord, lockon.zCoord),
                  new TargetPoint(this.dimension, lockon.xCoord, lockon.yCoord, lockon.zCoord, 100.0)
               );
            }

            if (this.beamCountdown < 40) {
               Vec3 lockon = this.getLockon();
               if (this.beamCountdown == 39) {
                  this.worldObj
                     .playSoundEffect(lockon.xCoord, lockon.yCoord, lockon.zCoord, "hbm:entity.ufoBlast", 5.0F, 0.9F + this.worldObj.rand.nextFloat() * 0.2F);
               }

               for (Entity e : this.worldObj
                  .getEntitiesWithinAABBExcludingEntity(
                     this,
                     AxisAlignedBB.getBoundingBox(lockon.xCoord, lockon.yCoord, lockon.zCoord, lockon.xCoord, lockon.yCoord, lockon.zCoord)
                        .expand(2.0, 2.0, 2.0)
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
               data.setString("type", "plasmablast");
               data.setFloat("r", 0.0F);
               data.setFloat("g", 0.75F);
               data.setFloat("b", 1.0F);
               data.setFloat("pitch", -90.0F + this.rand.nextFloat() * 180.0F);
               data.setFloat("yaw", this.rand.nextFloat() * 180.0F);
               data.setFloat("scale", 5.0F);
               PacketThreading.createAllAroundThreadedPacket(
                  new AuxParticlePacketNT(data, lockon.xCoord, lockon.yCoord, lockon.zCoord),
                  new TargetPoint(this.dimension, lockon.xCoord, lockon.yCoord, lockon.zCoord, 150.0)
               );
               beam = true;
            }
         } else {
            this.beamCountdown = 300;
         }

         this.setBeam(beam);
         if (this.attackCooldown == 0 && this.target != null) {
            this.attackCooldown = 30 + this.rand.nextInt(10);
            double x = this.posX;
            double y = this.posY;
            double z = this.posZ;
            Vec3 vec = Vec3.createVectorHelper(this.target.posX - x, this.target.posY + this.target.height * 0.5 - y, this.target.posZ - z).normalize();
            SiegeTier tier = this.getTier();
            float health = this.getHealth() / this.getMaxHealth();
            int r = (int)(255.0F * (1.0F - health));
            int g = (int)(255.0F * health);
            int b = 0;
            int color = r << 16 | g << 8 | b;

            for (int i = 0; i < 7; i++) {
               Vec3 copy = Vec3.createVectorHelper(vec.xCoord, vec.yCoord, vec.zCoord);
               copy.rotateAroundY((float) (Math.PI / 180.0) * (i - 3) * 5.0F);
               EntitySiegeLaser laser = new EntitySiegeLaser(this.worldObj, this);
               laser.setPosition(x, y, z);
               laser.setThrowableHeading(copy.xCoord, copy.yCoord, copy.zCoord, 1.0F, 0.0F);
               laser.setColor(color);
               laser.setDamage(tier.damageMod);
               laser.setBreakChance(tier.laserBreak * 2.0F);
               if (tier.laserIncendiary) {
                  laser.setIncendiary();
               }

               this.worldObj.spawnEntityInWorld(laser);
            }

            this.playSound("hbm:weapon.ballsLaser", 2.0F, 1.0F);
         }
      }

      if (this.courseChangeCooldown > 0) {
         this.approachPosition(this.target == null ? 0.25 : 0.5 + this.getEntityAttribute(SharedMonsterAttributes.movementSpeed).getAttributeValue() * 1.0);
      }
   }

   @Override
   protected void setCourseWithoutTaget() {
      int x = (int)Math.floor(this.posX + this.rand.nextGaussian() * 15.0);
      int z = (int)Math.floor(this.posZ + this.rand.nextGaussian() * 15.0);
      this.setWaypoint(x, this.worldObj.getHeightValue(x, z) + 5 + this.rand.nextInt(6), z);
   }

   public void writeEntityToNBT(NBTTagCompound nbt) {
      super.writeEntityToNBT(nbt);
      nbt.setInteger("siegeTier", this.getTier().id);
   }

   public void readEntityFromNBT(NBTTagCompound nbt) {
      super.readEntityFromNBT(nbt);
      this.setTier(SiegeTier.tiers[nbt.getInteger("siegeTier")]);
   }

   public IEntityLivingData onSpawnWithEgg(IEntityLivingData data) {
      this.setTier(SiegeTier.tiers[this.rand.nextInt(SiegeTier.getLength())]);
      return super.onSpawnWithEgg(data);
   }

   protected void dropFewItems(boolean byPlayer, int fortune) {
      if (byPlayer) {
         for (ItemStack drop : this.getTier().dropItem) {
            this.entityDropItem(drop.copy(), 0.0F);
         }
      }
   }
}
