package com.hbm.entity.projectile;

import com.hbm.blocks.bomb.BlockDetonatable;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.BlockAllocatorStandard;
import com.hbm.explosion.vanillant.standard.BlockMutatorFire;
import com.hbm.explosion.vanillant.standard.BlockProcessorNoDamage;
import com.hbm.explosion.vanillant.standard.BlockProcessorStandard;
import com.hbm.explosion.vanillant.standard.EntityProcessorStandard;
import com.hbm.explosion.vanillant.standard.ExplosionEffectStandard;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.handler.BulletConfigSyncingUtil;
import com.hbm.handler.BulletConfiguration;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.main.MainRegistry;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.potion.HbmPotion;
import com.hbm.util.BobMathUtil;
import com.hbm.util.Tuple;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.ReflectionHelper;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.World;

@Deprecated
public class EntityBulletBaseNT extends EntityThrowableInterp implements IBulletBase {
   private BulletConfiguration config;
   public float overrideDamage;
   public double prevRenderX;
   public double prevRenderY;
   public double prevRenderZ;
   public final List<Tuple.Pair<Vec3, Double>> trailNodes = new ArrayList<>();

   @Override
   public double prevX() {
      return this.prevRenderX;
   }

   @Override
   public double prevY() {
      return this.prevRenderY;
   }

   @Override
   public double prevZ() {
      return this.prevRenderZ;
   }

   @Override
   public void prevX(double d) {
      this.prevRenderX = d;
   }

   @Override
   public void prevY(double d) {
      this.prevRenderY = d;
   }

   @Override
   public void prevZ(double d) {
      this.prevRenderZ = d;
   }

   @Override
   public List<Tuple.Pair<Vec3, Double>> nodes() {
      return this.trailNodes;
   }

   public BulletConfiguration getConfig() {
      return this.config;
   }

   public EntityBulletBaseNT(World world) {
      super(world);
      this.renderDistanceWeight = 10.0;
      this.setSize(0.5F, 0.5F);
   }

   public EntityBulletBaseNT(World world, int config) {
      super(world);
      this.config = BulletConfigSyncingUtil.pullConfig(config);
      this.dataWatcher.updateObject(18, config);
      this.dataWatcher.updateObject(16, (byte)this.config.style);
      this.dataWatcher.updateObject(17, (byte)this.config.trail);
      this.renderDistanceWeight = 10.0;
      if (this.config == null) {
         this.setDead();
      } else {
         this.setSize(0.5F, 0.5F);
      }
   }

   public EntityBulletBaseNT(World world, int config, EntityLivingBase entity) {
      super(world);
      this.config = BulletConfigSyncingUtil.pullConfig(config);
      this.dataWatcher.updateObject(18, config);
      this.dataWatcher.updateObject(16, (byte)this.config.style);
      this.dataWatcher.updateObject(17, (byte)this.config.trail);
      this.thrower = entity;
      boolean offsetShot = true;
      boolean accuracyBoost = false;
      this.setLocationAndAngles(entity.posX, entity.posY + entity.getEyeHeight(), entity.posZ, entity.rotationYaw, entity.rotationPitch);
      if (offsetShot) {
         double sideOffset = 0.16;
         this.posX = this.posX - MathHelper.cos(this.rotationYaw / 180.0F * (float) Math.PI) * sideOffset;
         this.posY -= 0.1;
         this.posZ = this.posZ - MathHelper.sin(this.rotationYaw / 180.0F * (float) Math.PI) * sideOffset;
      } else {
         this.posY -= 0.1;
      }

      this.setPosition(this.posX, this.posY, this.posZ);
      this.motionX = -MathHelper.sin(this.rotationYaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.rotationPitch / 180.0F * (float) Math.PI);
      this.motionZ = MathHelper.cos(this.rotationYaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.rotationPitch / 180.0F * (float) Math.PI);
      this.motionY = -MathHelper.sin(this.rotationPitch / 180.0F * (float) Math.PI);
      this.renderDistanceWeight = 10.0;
      this.setSize(0.5F, 0.5F);
      this.setThrowableHeading(this.motionX, this.motionY, this.motionZ, 1.0F, this.config.spread * (accuracyBoost ? 0.25F : 1.0F));
   }

   public EntityBulletBaseNT(World world, int config, EntityLivingBase entity, EntityLivingBase target, float motion, float deviation) {
      super(world);
      this.config = BulletConfigSyncingUtil.pullConfig(config);
      this.dataWatcher.updateObject(18, config);
      this.dataWatcher.updateObject(16, (byte)this.config.style);
      this.dataWatcher.updateObject(17, (byte)this.config.trail);
      this.thrower = entity;
      this.renderDistanceWeight = 10.0;
      this.setSize(0.5F, 0.5F);
      this.posY = entity.posY + entity.getEyeHeight() - 0.1F;
      double d0 = target.posX - entity.posX;
      double d1 = target.boundingBox.minY + target.height / 3.0F - this.posY;
      double d2 = target.posZ - entity.posZ;
      double d3 = MathHelper.sqrt_double(d0 * d0 + d2 * d2);
      if (d3 >= 1.0E-7) {
         float f2 = (float)(Math.atan2(d2, d0) * 180.0 / Math.PI) - 90.0F;
         float f3 = (float)(-(Math.atan2(d1, d3) * 180.0 / Math.PI));
         double d4 = d0 / d3;
         double d5 = d2 / d3;
         this.setLocationAndAngles(entity.posX + d4, this.posY, entity.posZ + d5, f2, f3);
         this.yOffset = 0.0F;
         this.setThrowableHeading(d0, d1, d2, motion, deviation);
      }
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, (byte)0);
      this.dataWatcher.addObject(17, (byte)0);
      this.dataWatcher.addObject(18, 0);
   }

   @Override
   public void onUpdate() {
      if (this.config == null) {
         this.config = BulletConfigSyncingUtil.pullConfig(this.dataWatcher.getWatchableObjectInt(18));
      }

      if (this.config == null) {
         this.setDead();
      } else {
         if (!this.worldObj.isRemote) {
            if (this.config.maxAge == 0) {
               if (this.config.bntUpdate != null) {
                  this.config.bntUpdate.behaveUpdate(this);
               }

               this.setDead();
               return;
            }

            if (this.ticksExisted > this.config.maxAge) {
               this.setDead();
            }
         }

         if (this.config.bntUpdate != null) {
            this.config.bntUpdate.behaveUpdate(this);
         }

         this.prevPosX = this.posX;
         this.prevPosY = this.posY;
         this.prevPosZ = this.posZ;
         super.onUpdate();
         if (this.worldObj.isRemote && !this.config.vPFX.isEmpty()) {
            Vec3 vec = Vec3.createVectorHelper(this.posX - this.prevPosX, this.posY - this.prevPosY, this.posZ - this.prevPosZ);
            double motion = Math.max(vec.lengthVector(), 0.1);
            vec = vec.normalize();

            for (double d = 0.0; d < motion; d += 0.5) {
               NBTTagCompound nbt = new NBTTagCompound();
               nbt.setString("type", "vanillaExt");
               nbt.setString("mode", this.config.vPFX);
               nbt.setDouble("posX", this.posX - vec.xCoord * d);
               nbt.setDouble("posY", this.posY - vec.yCoord * d);
               nbt.setDouble("posZ", this.posZ - vec.zCoord * d);
               MainRegistry.proxy.effectNT(nbt);
            }
         }
      }
   }

   @Override
   protected void onImpact(MovingObjectPosition mop) {
      if (mop.typeOfHit == MovingObjectType.BLOCK) {
         boolean hRic = this.rand.nextInt(100) < this.config.HBRC;
         boolean doesRic = this.config.doesRicochet && hRic;
         if (!doesRic) {
            this.setPosition(mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord);
            this.onBlockImpact(mop.blockX, mop.blockY, mop.blockZ, mop.sideHit);
         }

         if (doesRic) {
            Vec3 face = null;
            switch (mop.sideHit) {
               case 0:
                  face = Vec3.createVectorHelper(0.0, -1.0, 0.0);
                  break;
               case 1:
                  face = Vec3.createVectorHelper(0.0, 1.0, 0.0);
                  break;
               case 2:
                  face = Vec3.createVectorHelper(0.0, 0.0, 1.0);
                  break;
               case 3:
                  face = Vec3.createVectorHelper(0.0, 0.0, -1.0);
                  break;
               case 4:
                  face = Vec3.createVectorHelper(-1.0, 0.0, 0.0);
                  break;
               case 5:
                  face = Vec3.createVectorHelper(1.0, 0.0, 0.0);
            }

            if (face != null) {
               Vec3 vel = Vec3.createVectorHelper(this.motionX, this.motionY, this.motionZ);
               vel.normalize();
               boolean lRic = this.rand.nextInt(100) < this.config.LBRC;
               double angle = Math.abs(BobMathUtil.getCrossAngle(vel, face) - 90.0);
               if (hRic || angle <= this.config.ricochetAngle && lRic) {
                  switch (mop.sideHit) {
                     case 0:
                     case 1:
                        this.motionY *= -1.0;
                        break;
                     case 2:
                     case 3:
                        this.motionZ *= -1.0;
                        break;
                     case 4:
                     case 5:
                        this.motionX *= -1.0;
                  }

                  if (this.config.plink == 1) {
                     this.worldObj.playSoundAtEntity(this, "hbm:weapon.ricochet", 0.25F, 1.0F);
                  }

                  if (this.config.plink == 2) {
                     this.worldObj.playSoundAtEntity(this, "hbm:weapon.gBounce", 1.0F, 1.0F);
                  }

                  this.setPosition(mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord);
               } else if (!this.worldObj.isRemote) {
                  this.setPosition(mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord);
                  this.onBlockImpact(mop.blockX, mop.blockY, mop.blockZ, mop.sideHit);
               }

               this.motionX = this.motionX * this.config.bounceMod;
               this.motionY = this.motionY * this.config.bounceMod;
               this.motionZ = this.motionZ * this.config.bounceMod;
            }
         }
      }

      if (mop.entityHit != null) {
         DamageSource damagesource = this.config.getDamage(this, this.thrower);
         Entity victim = mop.entityHit;
         if (!this.config.doesPenetrate) {
            this.setPosition(mop.hitVec.xCoord, mop.hitVec.yCoord, mop.hitVec.zCoord);
            this.onEntityImpact(victim);
         } else {
            this.onEntityHurt(victim);
         }

         float damage = this.rand.nextFloat() * (this.config.dmgMax - this.config.dmgMin) + this.config.dmgMin;
         if (this.overrideDamage != 0.0F) {
            damage = this.overrideDamage;
         }

         boolean headshot = false;
         if (victim instanceof EntityLivingBase && this.config.headshotMult > 1.0F) {
            EntityLivingBase living = (EntityLivingBase)victim;
            double head = living.height - living.getEyeHeight();
            if (living.isEntityAlive() && mop.hitVec != null && mop.hitVec.yCoord > living.posY + living.height - head * 2.0) {
               damage *= this.config.headshotMult;
               headshot = true;
            }
         }

         if (victim != null && !victim.attackEntityFrom(damagesource, damage)) {
            try {
               Field lastDamage = ReflectionHelper.findField(EntityLivingBase.class, new String[]{"lastDamage", "field_110153_bc"});
               float dmg = damage + lastDamage.getFloat(victim);
               if (!victim.attackEntityFrom(damagesource, dmg)) {
                  headshot = false;
               }
            } catch (Exception var10) {
            }
         }

         if (!this.worldObj.isRemote && headshot && victim instanceof EntityLivingBase) {
            EntityLivingBase living = (EntityLivingBase)victim;
            double head = living.height - living.getEyeHeight();
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "vanillaburst");
            data.setInteger("count", 15);
            data.setDouble("motion", 0.1);
            data.setString("mode", "blockdust");
            data.setInteger("block", Block.getIdFromBlock(Blocks.redstone_block));
            PacketThreading.createAllAroundThreadedPacket(
               new AuxParticlePacketNT(data, living.posX, living.posY + living.height - head, living.posZ),
               new TargetPoint(living.dimension, living.posX, living.posY, living.posZ, 50.0)
            );
            this.worldObj.playSoundEffect(victim.posX, victim.posY, victim.posZ, "mob.zombie.woodbreak", 1.0F, 0.95F + this.rand.nextFloat() * 0.2F);
         }
      }
   }

   private void onBlockImpact(int bX, int bY, int bZ, int sideHit) {
      Block block = this.worldObj.getBlock(bX, bY, bZ);
      if (this.config.bntImpact != null) {
         this.config.bntImpact.behaveBlockHit(this, bX, bY, bZ, sideHit);
      }

      if (!this.worldObj.isRemote) {
         if (bY > -1 && !this.inGround) {
            this.setDead();
         }

         if (!this.config.doesPenetrate && bY == -1) {
            this.setDead();
         }
      }

      if (this.config.incendiary > 0 && !this.worldObj.isRemote) {
         if (this.worldObj.rand.nextInt(3) == 0 && this.worldObj.getBlock((int)this.posX, (int)this.posY, (int)this.posZ) == Blocks.air) {
            this.worldObj.setBlock((int)this.posX, (int)this.posY, (int)this.posZ, Blocks.fire);
         }

         if (this.worldObj.rand.nextInt(3) == 0 && this.worldObj.getBlock((int)this.posX + 1, (int)this.posY, (int)this.posZ) == Blocks.air) {
            this.worldObj.setBlock((int)this.posX + 1, (int)this.posY, (int)this.posZ, Blocks.fire);
         }

         if (this.worldObj.rand.nextInt(3) == 0 && this.worldObj.getBlock((int)this.posX - 1, (int)this.posY, (int)this.posZ) == Blocks.air) {
            this.worldObj.setBlock((int)this.posX - 1, (int)this.posY, (int)this.posZ, Blocks.fire);
         }

         if (this.worldObj.rand.nextInt(3) == 0 && this.worldObj.getBlock((int)this.posX, (int)this.posY + 1, (int)this.posZ) == Blocks.air) {
            this.worldObj.setBlock((int)this.posX, (int)this.posY + 1, (int)this.posZ, Blocks.fire);
         }

         if (this.worldObj.rand.nextInt(3) == 0 && this.worldObj.getBlock((int)this.posX, (int)this.posY - 1, (int)this.posZ) == Blocks.air) {
            this.worldObj.setBlock((int)this.posX, (int)this.posY - 1, (int)this.posZ, Blocks.fire);
         }

         if (this.worldObj.rand.nextInt(3) == 0 && this.worldObj.getBlock((int)this.posX, (int)this.posY, (int)this.posZ + 1) == Blocks.air) {
            this.worldObj.setBlock((int)this.posX, (int)this.posY, (int)this.posZ + 1, Blocks.fire);
         }

         if (this.worldObj.rand.nextInt(3) == 0 && this.worldObj.getBlock((int)this.posX, (int)this.posY, (int)this.posZ - 1) == Blocks.air) {
            this.worldObj.setBlock((int)this.posX, (int)this.posY, (int)this.posZ - 1, Blocks.fire);
         }
      }

      if (this.config.explosive > 0.0F && !this.worldObj.isRemote) {
         ExplosionVNT vnt = new ExplosionVNT(this.worldObj, this.posX, this.posY, this.posZ, this.config.explosive, this.thrower);
         vnt.setBlockAllocator(new BlockAllocatorStandard());
         if (this.config.blockDamage) {
            vnt.setBlockProcessor(new BlockProcessorStandard().withBlockEffect(this.config.incendiary > 0 ? new BlockMutatorFire() : null));
         } else {
            vnt.setBlockProcessor(new BlockProcessorNoDamage().withBlockEffect(this.config.incendiary > 0 ? new BlockMutatorFire() : null));
         }

         vnt.setEntityProcessor(new EntityProcessorStandard().allowSelfDamage());
         vnt.setPlayerProcessor(new PlayerProcessorStandard());
         vnt.setSFX(new ExplosionEffectStandard());
         vnt.explode();
      }

      if (this.config.destroysBlocks && !this.worldObj.isRemote) {
         if (block.getBlockHardness(this.worldObj, bX, bY, bZ) <= 120.0F) {
            this.worldObj.func_147480_a(bX, bY, bZ, false);
         }
      } else if (this.config.doesBreakGlass && !this.worldObj.isRemote) {
         if (block == Blocks.glass || block == Blocks.glass_pane || block == Blocks.stained_glass || block == Blocks.stained_glass_pane) {
            this.worldObj.func_147480_a(bX, bY, bZ, false);
         }

         if (block instanceof BlockDetonatable) {
            ((BlockDetonatable)block).onShot(this.worldObj, bX, bY, bZ);
         }
      }
   }

   private void onEntityImpact(Entity e) {
      this.onEntityHurt(e);
      this.onBlockImpact(-1, -1, -1, -1);
   }

   private void onEntityHurt(Entity e) {
      if (this.config.incendiary > 0 && !this.worldObj.isRemote) {
         e.setFire(this.config.incendiary);
      }

      if (this.config.leadChance > 0 && !this.worldObj.isRemote && this.worldObj.rand.nextInt(100) < this.config.leadChance && e instanceof EntityLivingBase) {
         ((EntityLivingBase)e).addPotionEffect(new PotionEffect(HbmPotion.lead.id, 200, 0));
      }

      if (e instanceof EntityLivingBase && this.config.effects != null && !this.config.effects.isEmpty() && !this.worldObj.isRemote) {
         for (PotionEffect effect : this.config.effects) {
            ((EntityLivingBase)e).addPotionEffect(new PotionEffect(effect));
         }
      }
   }

   @Override
   public boolean doesPenetrate() {
      return this.config.doesPenetrate;
   }

   @Override
   public int selfDamageDelay() {
      return this.config.selfDamageDelay;
   }

   @Override
   protected double headingForceMult() {
      return 1.0;
   }

   @Override
   public double getGravityVelocity() {
      return this.config.gravity;
   }

   @Override
   protected double motionMult() {
      return this.config.velocity;
   }

   @Override
   protected float getAirDrag() {
      return 1.0F;
   }

   @Override
   protected float getWaterDrag() {
      return 1.0F;
   }

   public boolean writeToNBTOptional(NBTTagCompound nbt) {
      return false;
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbt) {
      super.readEntityFromNBT(nbt);
      this.setDead();
   }

   public interface IBulletHitBehaviorNT {
      void behaveEntityHit(EntityBulletBaseNT var1, Entity var2);
   }

   public interface IBulletHurtBehaviorNT {
      void behaveEntityHurt(EntityBulletBaseNT var1, Entity var2);
   }

   public interface IBulletImpactBehaviorNT {
      void behaveBlockHit(EntityBulletBaseNT var1, int var2, int var3, int var4, int var5);
   }

   public interface IBulletRicochetBehaviorNT {
      void behaveBlockRicochet(EntityBulletBaseNT var1, int var2, int var3, int var4);
   }

   public interface IBulletUpdateBehaviorNT {
      void behaveUpdate(EntityBulletBaseNT var1);
   }
}
