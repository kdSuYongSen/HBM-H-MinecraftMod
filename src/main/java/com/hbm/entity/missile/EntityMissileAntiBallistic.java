package com.hbm.entity.missile;

import api.hbm.entity.IRadarDetectable;
import api.hbm.entity.IRadarDetectableNT;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.UnmodifiableIterator;
import com.hbm.entity.logic.IChunkLoader;
import com.hbm.entity.projectile.EntityThrowableInterp;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.main.MainRegistry;
import com.hbm.tileentity.machine.TileEntityMachineRadarNT;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeChunkManager;
import net.minecraftforge.common.ForgeChunkManager.Ticket;
import net.minecraftforge.common.ForgeChunkManager.Type;

public class EntityMissileAntiBallistic extends EntityThrowableInterp implements IChunkLoader, IRadarDetectable, IRadarDetectableNT {
   private Ticket loaderTicket;
   public Entity tracking;
   public double velocity;
   protected int activationTimer;
   public static double baseSpeed = 1.5;
   List<ChunkCoordIntPair> loadedChunks = new ArrayList<>();

   public EntityMissileAntiBallistic(World world) {
      super(world);
      this.setSize(1.5F, 1.5F);
      this.motionY = baseSpeed;
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      this.init(ForgeChunkManager.requestTicket(MainRegistry.instance, this.worldObj, Type.ENTITY));
   }

   @Override
   protected double motionMult() {
      return this.velocity;
   }

   @Override
   public boolean doesImpactEntities() {
      return false;
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      if (!this.worldObj.isRemote) {
         if (this.velocity < 6.0) {
            this.velocity += 0.1;
         }

         if (this.activationTimer < 40) {
            this.activationTimer++;
            this.motionY = baseSpeed;
         } else {
            Entity prevTracking = this.tracking;
            if (this.tracking == null || this.tracking.isDead) {
               this.targetMissile();
            }

            if (prevTracking == null && this.tracking != null) {
               ExplosionLarge.spawnShock(this.worldObj, this.posX, this.posY, this.posZ, 24, 3.0);
            }

            if (this.tracking != null && !this.tracking.isDead) {
               this.aimAtTarget();
            } else if (this.ticksExisted > 600) {
               this.setDead();
            }
         }

         this.loadNeighboringChunks((int)Math.floor(this.posX / 16.0), (int)Math.floor(this.posZ / 16.0));
         if (this.posY > 2000.0 && (this.tracking == null || this.tracking.isDead)) {
            this.setDead();
         }
      } else {
         Vec3 vec = Vec3.createVectorHelper(this.motionX, this.motionY, this.motionZ).normalize();
         NBTTagCompound data = new NBTTagCompound();
         data.setString("type", "ABMContrail");
         data.setDouble("posX", this.posX - vec.xCoord);
         data.setDouble("posY", this.posY - vec.yCoord);
         data.setDouble("posZ", this.posZ - vec.zCoord);
         MainRegistry.proxy.effectNT(data);
      }

      float f2 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
      this.rotationYaw = (float)(Math.atan2(this.motionX, this.motionZ) * 180.0 / Math.PI);
      this.rotationPitch = (float)(Math.atan2(this.motionY, f2) * 180.0 / Math.PI) - 90.0F;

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

   protected void targetMissile() {
      Entity closest = null;
      double dist = 1000.0;

      for (Entity e : TileEntityMachineRadarNT.matchingEntities) {
         if (e.dimension == this.dimension && e instanceof EntityMissileBaseNT && !(e instanceof EntityMissileStealth)) {
            Vec3 vec = Vec3.createVectorHelper(e.posX - this.posX, e.posY - this.posY, e.posZ - this.posZ);
            if (vec.lengthVector() < dist) {
               closest = e;
            }
         }
      }

      this.tracking = closest;
   }

   protected void aimAtTarget() {
      Vec3 delta = Vec3.createVectorHelper(this.tracking.posX - this.posX, this.tracking.posY - this.posY, this.tracking.posZ - this.posZ);
      double intercept = delta.lengthVector() / (baseSpeed * this.velocity);
      Vec3 predicted = Vec3.createVectorHelper(
         this.tracking.posX + (this.tracking.posX - this.tracking.lastTickPosX) * intercept,
         this.tracking.posY + (this.tracking.posY - this.tracking.lastTickPosY) * intercept,
         this.tracking.posZ + (this.tracking.posZ - this.tracking.lastTickPosZ) * intercept
      );
      Vec3 motion = Vec3.createVectorHelper(predicted.xCoord - this.posX, predicted.yCoord - this.posY, predicted.zCoord - this.posZ).normalize();
      if (delta.lengthVector() < 10.0 && this.activationTimer >= 40) {
         this.setDead();
         ExplosionLarge.explode(this.worldObj, this.posX, this.posY, this.posZ, 15.0F, true, false, false);
      }

      this.motionX = motion.xCoord * baseSpeed;
      this.motionY = motion.yCoord * baseSpeed;
      this.motionZ = motion.zCoord * baseSpeed;
   }

   @Override
   protected void onImpact(MovingObjectPosition mop) {
      if (this.activationTimer >= 40) {
         this.setDead();
         ExplosionLarge.explode(this.worldObj, this.posX, this.posY, this.posZ, 20.0F, true, false, false);
      }
   }

   @Override
   public double getGravityVelocity() {
      return 0.0;
   }

   @Override
   protected float getAirDrag() {
      return 1.0F;
   }

   @Override
   protected float getWaterDrag() {
      return 1.0F;
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbt) {
      super.readEntityFromNBT(nbt);
      this.velocity = nbt.getDouble("veloc");
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbt) {
      super.writeEntityToNBT(nbt);
      nbt.setDouble("veloc", this.velocity);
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

   public void loadNeighboringChunks(int newChunkX, int newChunkZ) {
      if (!this.worldObj.isRemote && this.loaderTicket != null) {
         UnmodifiableIterator i = ImmutableSet.copyOf(this.loaderTicket.getChunkList()).iterator();

         while (i.hasNext()) {
            ChunkCoordIntPair chunk = (ChunkCoordIntPair)i.next();
            ForgeChunkManager.unforceChunk(this.loaderTicket, chunk);
         }

         this.loadedChunks.clear();

         for (int ix = -1; ix <= 1; ix++) {
            for (int j = -1; j <= 1; j++) {
               this.loadedChunks.add(new ChunkCoordIntPair(newChunkX + ix, newChunkZ + j));
            }
         }

         for (ChunkCoordIntPair chunk : this.loadedChunks) {
            ForgeChunkManager.forceChunk(this.loaderTicket, chunk);
         }
      }
   }

   public void setDead() {
      super.setDead();
      this.clearChunkLoader();
   }

   public void clearChunkLoader() {
      if (!this.worldObj.isRemote && this.loaderTicket != null) {
         ForgeChunkManager.releaseTicket(this.loaderTicket);
         this.loaderTicket = null;
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public boolean isInRangeToRenderDist(double distance) {
      return true;
   }

   @Override
   public IRadarDetectable.RadarTargetType getTargetType() {
      return IRadarDetectable.RadarTargetType.MISSILE_AB;
   }

   @Override
   public String getUnlocalizedName() {
      return "radar.target.abm";
   }

   @Override
   public int getBlipLevel() {
      return 10;
   }

   @Override
   public boolean canBeSeenBy(Object radar) {
      return true;
   }

   @Override
   public boolean paramsApplicable(IRadarDetectableNT.RadarScanParams params) {
      return params.scanMissiles;
   }

   @Override
   public boolean suppliesRedstone(IRadarDetectableNT.RadarScanParams params) {
      return false;
   }
}
