package com.hbm.entity.logic;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.UnmodifiableIterator;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.lib.ModDamageSource;
import com.hbm.main.MainRegistry;
import com.hbm.particle.helper.ExplosionSmallCreator;
import com.hbm.util.ParticleUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeChunkManager;
import net.minecraftforge.common.ForgeChunkManager.Ticket;
import net.minecraftforge.common.ForgeChunkManager.Type;

public abstract class EntityPlaneBase extends Entity implements IChunkLoader {
   protected int turnProgress;
   protected double syncPosX;
   protected double syncPosY;
   protected double syncPosZ;
   protected double syncYaw;
   protected double syncPitch;
   @SideOnly(Side.CLIENT)
   protected double velocityX;
   @SideOnly(Side.CLIENT)
   protected double velocityY;
   @SideOnly(Side.CLIENT)
   protected double velocityZ;
   private Ticket loaderTicket;
   private List<ChunkCoordIntPair> loadedChunks = new ArrayList<>();
   public float health = this.getMaxHealth();
   public int timer = this.getLifetime();

   public EntityPlaneBase(World world) {
      super(world);
   }

   public float getMaxHealth() {
      return 50.0F;
   }

   public int getLifetime() {
      return 200;
   }

   public boolean canBeCollidedWith() {
      return this.health > 0.0F;
   }

   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (source == ModDamageSource.nuclearBlast) {
         return false;
      } else if (this.isEntityInvulnerable()) {
         return false;
      } else {
         if (!this.isDead && !this.worldObj.isRemote && this.health > 0.0F) {
            this.health -= amount;
            if (this.health <= 0.0F) {
               this.killPlane();
            }
         }

         return true;
      }
   }

   protected void killPlane() {
      ExplosionSmallCreator.composeEffect(this.worldObj, this.posX, this.posY, this.posZ, 25, 3.5F, 2.0F);
      this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "hbm:entity.planeShotDown", 25.0F, 1.0F);
   }

   protected void entityInit() {
      this.init(ForgeChunkManager.requestTicket(MainRegistry.instance, this.worldObj, Type.ENTITY));
      this.dataWatcher.addObject(17, new Float(50.0F));
   }

   @Override
   public void init(Ticket ticket) {
      if (!this.worldObj.isRemote && ticket != null) {
         if (this.loaderTicket == null) {
            this.loaderTicket = ticket;
            this.loaderTicket.bindEntity(this);
            this.loaderTicket.getModData();
         }

         ForgeChunkManager.forceChunk(this.loaderTicket, new ChunkCoordIntPair(this.chunkCoordX, this.chunkCoordZ));
      }
   }

   public void onUpdate() {
      if (!this.worldObj.isRemote) {
         this.dataWatcher.updateObject(17, this.health);
      } else {
         this.health = this.dataWatcher.getWatchableObjectFloat(17);
      }

      if (this.worldObj.isRemote) {
         this.lastTickPosX = this.posX;
         this.lastTickPosY = this.posY;
         this.lastTickPosZ = this.posZ;
         if (this.turnProgress > 0) {
            double interpX = this.posX + (this.syncPosX - this.posX) / this.turnProgress;
            double interpY = this.posY + (this.syncPosY - this.posY) / this.turnProgress;
            double interpZ = this.posZ + (this.syncPosZ - this.posZ) / this.turnProgress;
            double d = MathHelper.wrapAngleTo180_double(this.syncYaw - this.rotationYaw);
            this.rotationYaw = (float)(this.rotationYaw + d / this.turnProgress);
            this.rotationPitch = (float)(this.rotationPitch + (this.syncPitch - this.rotationPitch) / this.turnProgress);
            this.turnProgress--;
            this.setPosition(interpX, interpY, interpZ);
         } else {
            this.setPosition(this.posX, this.posY, this.posZ);
         }
      } else {
         this.lastTickPosX = this.prevPosX = this.posX;
         this.lastTickPosY = this.prevPosY = this.posY;
         this.lastTickPosZ = this.prevPosZ = this.posZ;
         this.setPosition(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
         this.rotation();
         if (this.health <= 0.0F) {
            this.motionY -= 0.025;

            for (int i = 0; i < 10; i++) {
               ParticleUtil.spawnGasFlame(
                  this.worldObj,
                  this.posX + this.rand.nextGaussian() * 0.5 - this.motionX * 2.0,
                  this.posY + this.rand.nextGaussian() * 0.5 - this.motionY * 2.0,
                  this.posZ + this.rand.nextGaussian() * 0.5 - this.motionZ * 2.0,
                  0.0,
                  0.1,
                  0.0
               );
            }

            if (!this.worldObj.getBlock((int)this.posX, (int)this.posY, (int)this.posZ).isAir(this.worldObj, (int)this.posX, (int)this.posY, (int)this.posZ)
               || this.posY < 0.0) {
               this.setDead();
               new ExplosionVNT(this.worldObj, this.posX, this.posY, this.posZ, 15.0F).makeStandard().explode();
               this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "hbm:entity.planeCrash", 25.0F, 1.0F);
               return;
            }
         } else {
            this.motionY = 0.0;
         }

         if (this.ticksExisted > this.timer) {
            this.setDead();
         }

         this.loadNeighboringChunks((int)Math.floor(this.posX / 16.0), (int)Math.floor(this.posZ / 16.0));
      }
   }

   protected void rotation() {
      float motionHorizontal = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
      this.rotationYaw = (float)(Math.atan2(this.motionX, this.motionZ) * 180.0 / Math.PI);
      this.rotationPitch = (float)(Math.atan2(this.motionY, motionHorizontal) * 180.0 / Math.PI) - 90.0F;

      while (this.rotationPitch - this.prevRotationPitch < -180.0F) {
         this.prevRotationPitch -= 360.0F;
      }

      while (this.rotationPitch - this.prevRotationPitch >= 180.0F) {
         this.prevRotationPitch += 360.0F;
      }

      while (this.rotationYaw - this.prevRotationYaw < -180.0F) {
         this.prevRotationYaw -= 360.0F;
      }

      while (this.rotationYaw - this.prevRotationYaw >= 180.0F) {
         this.prevRotationYaw += 360.0F;
      }
   }

   @SideOnly(Side.CLIENT)
   public void setVelocity(double velX, double velY, double velZ) {
      this.velocityX = this.motionX = velX;
      this.velocityY = this.motionY = velY;
      this.velocityZ = this.motionZ = velZ;
   }

   @SideOnly(Side.CLIENT)
   public void setPositionAndRotation2(double x, double y, double z, float yaw, float pitch, int theNumberThree) {
      this.syncPosX = x;
      this.syncPosY = y;
      this.syncPosZ = z;
      this.syncYaw = yaw;
      this.syncPitch = pitch;
      this.turnProgress = theNumberThree;
      this.motionX = this.velocityX;
      this.motionY = this.velocityY;
      this.motionZ = this.velocityZ;
   }

   public void setDead() {
      super.setDead();
      this.clearChunkLoader();
   }

   protected void readEntityFromNBT(NBTTagCompound nbt) {
      this.ticksExisted = nbt.getInteger("ticksExisted");
      this.getDataWatcher().updateObject(17, nbt.getFloat("health"));
   }

   protected void writeEntityToNBT(NBTTagCompound nbt) {
      nbt.setInteger("ticksExisted", this.ticksExisted);
      nbt.setFloat("health", this.getDataWatcher().getWatchableObjectFloat(17));
   }

   public void clearChunkLoader() {
      if (!this.worldObj.isRemote && this.loaderTicket != null) {
         ForgeChunkManager.releaseTicket(this.loaderTicket);
         this.loaderTicket = null;
      }
   }

   public void loadNeighboringChunks(int newChunkX, int newChunkZ) {
      if (!this.worldObj.isRemote && this.loaderTicket != null) {
         UnmodifiableIterator var3 = ImmutableSet.copyOf(this.loaderTicket.getChunkList()).iterator();

         while (var3.hasNext()) {
            ChunkCoordIntPair chunk = (ChunkCoordIntPair)var3.next();
            ForgeChunkManager.unforceChunk(this.loaderTicket, chunk);
         }

         this.loadedChunks.clear();
         this.loadedChunks.add(new ChunkCoordIntPair(newChunkX, newChunkZ));

         for (ChunkCoordIntPair chunk : this.loadedChunks) {
            ForgeChunkManager.forceChunk(this.loaderTicket, chunk);
         }
      }
   }

   @SideOnly(Side.CLIENT)
   public boolean isInRangeToRenderDist(double distance) {
      return true;
   }
}
