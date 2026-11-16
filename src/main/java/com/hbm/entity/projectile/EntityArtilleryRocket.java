package com.hbm.entity.projectile;

import api.hbm.entity.IRadarDetectable;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.UnmodifiableIterator;
import com.hbm.entity.logic.IChunkLoader;
import com.hbm.entity.projectile.rocketbehavior.IRocketSteeringBehavior;
import com.hbm.entity.projectile.rocketbehavior.IRocketTargetingBehavior;
import com.hbm.entity.projectile.rocketbehavior.RocketSteeringBallisticArc;
import com.hbm.entity.projectile.rocketbehavior.RocketTargetingPredictive;
import com.hbm.items.weapon.ItemAmmoHIMARS;
import com.hbm.main.MainRegistry;
import com.hbm.util.Vec3NT;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraftforge.common.ForgeChunkManager;
import net.minecraftforge.common.ForgeChunkManager.Ticket;
import net.minecraftforge.common.ForgeChunkManager.Type;

public class EntityArtilleryRocket extends EntityThrowableInterp implements IChunkLoader, IRadarDetectable {
   private Ticket loaderTicket;
   public Entity targetEntity = null;
   public Vec3 lastTargetPos;
   public IRocketTargetingBehavior targeting;
   public IRocketSteeringBehavior steering;
   public int health = 100;
   protected double lastRenderX = 0.0;
   protected double lastRenderY = 0.0;
   protected double lastRenderZ = 0.0;
   protected Vec3NT delta = new Vec3NT(0.0, 0.0, 0.0);
   protected double path = 0.0;
   List<ChunkCoordIntPair> loadedChunks = new ArrayList<>();

   public EntityArtilleryRocket(World world) {
      super(world);
      this.ignoreFrustumCheck = true;
      this.targeting = new RocketTargetingPredictive();
      this.steering = new RocketSteeringBallisticArc();
   }

   @Override
   protected void entityInit() {
      this.init(ForgeChunkManager.requestTicket(MainRegistry.instance, this.worldObj, Type.ENTITY));
      this.dataWatcher.addObject(10, new Integer(0));
   }

   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (this.isEntityInvulnerable()) {
         return false;
      } else {
         if (this.health > 0 && !this.worldObj.isRemote) {
            this.health -= (int)amount;
            if (this.health <= 0) {
               this.setDead();
            }
         }

         return true;
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public boolean isInRangeToRenderDist(double distance) {
      return true;
   }

   public EntityArtilleryRocket setType(int type) {
      this.dataWatcher.updateObject(10, type);
      return this;
   }

   public ItemAmmoHIMARS.HIMARSRocket getType() {
      try {
         return ItemAmmoHIMARS.itemTypes[this.dataWatcher.getWatchableObjectInt(10)];
      } catch (Exception var2) {
         return ItemAmmoHIMARS.itemTypes[0];
      }
   }

   public EntityArtilleryRocket setTarget(Entity target) {
      this.targetEntity = target;
      this.setTarget(target.posX, target.posY - target.yOffset + target.height / 2.0, target.posZ);
      return this;
   }

   public EntityArtilleryRocket setTarget(double x, double y, double z) {
      this.lastTargetPos = Vec3.createVectorHelper(x, y, z);
      return this;
   }

   public Vec3 getLastTarget() {
      return this.lastTargetPos;
   }

   @Override
   public void onUpdate() {
      if (this.worldObj.isRemote) {
         this.lastTickPosX = this.posX;
         this.lastTickPosY = this.posY;
         this.lastTickPosZ = this.posZ;
      }

      super.onUpdate();
      if (!this.worldObj.isRemote) {
         Vec3NT delta = new Vec3NT(this.lastTargetPos.xCoord - this.posX, this.lastTargetPos.yCoord - this.posY, this.lastTargetPos.zCoord - this.posZ);
         double momentum = Math.sqrt(this.motionX * this.motionX + this.motionY * this.motionY + this.motionZ * this.motionZ) * this.motionMult();
         if (delta.lengthVector() <= momentum * 1.5) {
            this.disableSteering(delta, momentum);
         } else {
            if (this.targeting != null && this.targetEntity != null) {
               this.targeting.recalculateTargetPosition(this, this.targetEntity);
            }

            if (this.steering != null) {
               this.steering.adjustCourse(this, 10.0, 15.0);
            }
         }

         this.loadNeighboringChunks((int)Math.floor(this.posX / 16.0), (int)Math.floor(this.posZ / 16.0));
         this.getType().onUpdate(this);
      }
   }

   public void onRenderTick(float interp) {
      double x = this.lastTickPosX + (this.posX - this.lastTickPosX) * interp;
      double y = this.lastTickPosY + (this.posY - this.lastTickPosY) * interp;
      double z = this.lastTickPosZ + (this.posZ - this.lastTickPosZ) * interp;
      if (this.lastRenderX == 0.0) {
         this.lastRenderX = x;
      }

      if (this.lastRenderY == 0.0) {
         this.lastRenderY = y;
      }

      if (this.lastRenderZ == 0.0) {
         this.lastRenderZ = z;
      }

      this.delta.setComponents(this.lastRenderX - this.posX, this.lastRenderY - this.posY, this.lastRenderZ - this.posZ);
      double stepSize = 4.0;
      this.path = this.path + this.delta.lengthVector();
      this.delta.normalizeSelf();

      while (this.path >= stepSize) {
         NBTTagCompound data = new NBTTagCompound();
         data.setDouble("posX", x - this.delta.xCoord * this.path);
         data.setDouble("posY", y - this.delta.yCoord * this.path);
         data.setDouble("posZ", z - this.delta.zCoord * this.path);
         data.setString("type", "exKerosene");
         MainRegistry.proxy.effectNT(data);
         this.path -= stepSize;
      }

      this.lastRenderX = x;
      this.lastRenderY = y;
      this.lastRenderZ = z;
   }

   @Override
   protected void onImpact(MovingObjectPosition mop) {
      if (!this.worldObj.isRemote) {
         this.getType().onImpact(this, mop);
      }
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

   public void killAndClear() {
      this.setDead();
      this.clearChunkLoader();
   }

   public void clearChunkLoader() {
      if (!this.worldObj.isRemote && this.loaderTicket != null) {
         ForgeChunkManager.releaseTicket(this.loaderTicket);
         this.loaderTicket = null;
      }
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbt) {
      super.writeEntityToNBT(nbt);
      if (this.lastTargetPos == null) {
         this.lastTargetPos = Vec3.createVectorHelper(this.posX, this.posY, this.posZ);
      }

      nbt.setDouble("targetX", this.lastTargetPos.xCoord);
      nbt.setDouble("targetY", this.lastTargetPos.yCoord);
      nbt.setDouble("targetZ", this.lastTargetPos.zCoord);
      nbt.setInteger("type", this.dataWatcher.getWatchableObjectInt(10));
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbt) {
      super.readEntityFromNBT(nbt);
      this.lastTargetPos = Vec3.createVectorHelper(nbt.getDouble("targetX"), nbt.getDouble("targetY"), nbt.getDouble("targetZ"));
      this.dataWatcher.updateObject(10, nbt.getInteger("type"));
   }

   @Override
   protected float getAirDrag() {
      return 1.0F;
   }

   @Override
   public double getGravityVelocity() {
      return this.steering != null ? 0.0 : 0.01;
   }

   @Override
   public IRadarDetectable.RadarTargetType getTargetType() {
      return IRadarDetectable.RadarTargetType.ARTILLERY;
   }

   @Override
   public int approachNum() {
      return 0;
   }

   public void disableSteering(Vec3NT delta, double momentum) {
      if (this.steering != null || this.targeting != null) {
         this.steering = null;
         this.targeting = null;
         delta.normalizeSelf();
         this.motionX = delta.xCoord * momentum / this.motionMult();
         this.motionY = delta.yCoord * momentum / this.motionMult();
         this.motionZ = delta.zCoord * momentum / this.motionMult();
      }
   }
}
