package com.hbm.entity.missile;

import api.hbm.entity.IRadarDetectableNT;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.UnmodifiableIterator;
import com.hbm.entity.logic.IChunkLoader;
import com.hbm.entity.projectile.EntityThrowableInterp;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.BlockAllocatorStandard;
import com.hbm.explosion.vanillant.standard.BlockMutatorFire;
import com.hbm.explosion.vanillant.standard.BlockProcessorStandard;
import com.hbm.explosion.vanillant.standard.EntityProcessorCross;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.items.weapon.ItemMissile;
import com.hbm.main.MainRegistry;
import com.hbm.util.TrackerUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.EntityTrackerEntry;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.util.MovingObjectPosition.MovingObjectType;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.ForgeChunkManager;
import net.minecraftforge.common.ForgeChunkManager.Ticket;
import net.minecraftforge.common.ForgeChunkManager.Type;

public abstract class EntityMissileBaseNT extends EntityThrowableInterp implements IChunkLoader, IRadarDetectableNT {
   public int startX;
   public int startZ;
   public int targetX;
   public int targetZ;
   public double velocity;
   public double decelY;
   public double accelXZ;
   public boolean isCluster = false;
   private Ticket loaderTicket;
   public int health = 50;
   List<ChunkCoordIntPair> loadedChunks = new ArrayList<>();

   public EntityMissileBaseNT(World world) {
      super(world);
      this.ignoreFrustumCheck = true;
      this.startX = (int)this.posX;
      this.startZ = (int)this.posZ;
      this.targetX = (int)this.posX;
      this.targetZ = (int)this.posZ;
   }

   public EntityMissileBaseNT(World world, float x, float y, float z, int a, int b) {
      super(world);
      this.ignoreFrustumCheck = true;
      this.setLocationAndAngles(x, y, z, 0.0F, 0.0F);
      this.startX = (int)x;
      this.startZ = (int)z;
      this.targetX = a;
      this.targetZ = b;
      this.motionY = 2.0;
      Vec3 vector = Vec3.createVectorHelper(this.targetX - this.startX, 0.0, this.targetZ - this.startZ);
      this.accelXZ = this.decelY = 1.0 / vector.lengthVector();
      this.decelY *= 2.0;
      this.velocity = 0.0;
      this.rotationYaw = (float)(Math.atan2(this.targetX - this.posX, this.targetZ - this.posZ) * 180.0 / Math.PI);
      this.setSize(1.5F, 1.5F);
   }

   public abstract ItemStack getMissileItemForInfo();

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
      return !params.smartMode || !(this.motionY >= 0.0);
   }

   @Override
   protected void entityInit() {
      super.entityInit();
      this.init(ForgeChunkManager.requestTicket(MainRegistry.instance, this.worldObj, Type.ENTITY));
      this.dataWatcher.addObject(3, new Byte((byte)5));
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
      this.lastTickPosX = this.posX;
      this.lastTickPosY = this.posY;
      this.lastTickPosZ = this.posZ;
      super.onUpdate();
      if (this.velocity < 4.0) {
         this.velocity = this.velocity + MathHelper.clamp_double(this.ticksExisted / 60.0 * 0.05, 0.0, 0.05);
      }

      if (!this.worldObj.isRemote) {
         if (this.hasPropulsion()) {
            this.motionY = this.motionY - this.decelY * this.velocity;
            Vec3 vector = Vec3.createVectorHelper(this.targetX - this.startX, 0.0, this.targetZ - this.startZ);
            vector = vector.normalize();
            vector.xCoord = vector.xCoord * this.accelXZ;
            vector.zCoord = vector.zCoord * this.accelXZ;
            if (this.motionY > 0.0) {
               this.motionX = this.motionX + vector.xCoord * this.velocity;
               this.motionZ = this.motionZ + vector.zCoord * this.velocity;
            }

            if (this.motionY < 0.0) {
               this.motionX = this.motionX - vector.xCoord * this.velocity;
               this.motionZ = this.motionZ - vector.zCoord * this.velocity;
            }
         } else {
            this.motionX *= 0.99;
            this.motionZ *= 0.99;
            if (this.motionY > -1.5) {
               this.motionY -= 0.05;
            }
         }

         if (this.motionY < -1.5 && this.isCluster) {
            this.cluster();
            this.setDead();
            return;
         }

         this.rotationYaw = (float)(Math.atan2(this.targetX - this.posX, this.targetZ - this.posZ) * 180.0 / Math.PI);
         float f2 = MathHelper.sqrt_double(this.motionX * this.motionX + this.motionZ * this.motionZ);
         this.rotationPitch = (float)(Math.atan2(this.motionY, f2) * 180.0 / Math.PI) - 90.0F;

         while (this.rotationPitch - this.prevRotationPitch < -180.0F) {
            this.prevRotationPitch -= 360.0F;
         }

         EntityTrackerEntry tracker = TrackerUtil.getTrackerEntry((WorldServer)this.worldObj, this.getEntityId());
         if (tracker != null) {
            tracker.lastYaw += 100;
         }

         this.loadNeighboringChunks((int)Math.floor(this.posX / 16.0), (int)Math.floor(this.posZ / 16.0));
      } else {
         this.spawnContrail();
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

   public boolean hasPropulsion() {
      return true;
   }

   protected void spawnContrail() {
      this.spawnContrailWithOffset(0.0, 0.0, 0.0);
   }

   protected void spawnContrailWithOffset(double offsetX, double offsetY, double offsetZ) {
      Vec3 vec = Vec3.createVectorHelper(this.lastTickPosX - this.posX, this.lastTickPosY - this.posY, this.lastTickPosZ - this.posZ);
      double len = vec.lengthVector();
      vec = vec.normalize();
      Vec3 thrust = Vec3.createVectorHelper(0.0, 1.0, 0.0);
      thrust.rotateAroundZ(this.rotationPitch * (float) Math.PI / 180.0F);
      thrust.rotateAroundY((this.rotationYaw + 90.0F) * (float) Math.PI / 180.0F);

      for (int i = 0; i < Math.max(Math.min(len, 10.0), 1.0); i++) {
         double j = i - len;
         NBTTagCompound data = new NBTTagCompound();
         data.setDouble("posX", this.posX - vec.xCoord * j + offsetX);
         data.setDouble("posY", this.posY - vec.yCoord * j + offsetY);
         data.setDouble("posZ", this.posZ - vec.zCoord * j + offsetZ);
         data.setString("type", "missileContrail");
         data.setFloat("scale", this.getContrailScale());
         data.setDouble("moX", -thrust.xCoord);
         data.setDouble("moY", -thrust.yCoord);
         data.setDouble("moZ", -thrust.zCoord);
         data.setInteger("maxAge", 60 + this.rand.nextInt(20));
         MainRegistry.proxy.effectNT(data);
      }
   }

   protected float getContrailScale() {
      return 1.0F;
   }

   @Override
   public void readEntityFromNBT(NBTTagCompound nbt) {
      super.readEntityFromNBT(nbt);
      this.motionX = nbt.getDouble("moX");
      this.motionY = nbt.getDouble("moY");
      this.motionZ = nbt.getDouble("moZ");
      this.posX = nbt.getDouble("poX");
      this.posY = nbt.getDouble("poY");
      this.posZ = nbt.getDouble("poZ");
      this.decelY = nbt.getDouble("decel");
      this.accelXZ = nbt.getDouble("accel");
      this.targetX = nbt.getInteger("tX");
      this.targetZ = nbt.getInteger("tZ");
      this.startX = nbt.getInteger("sX");
      this.startZ = nbt.getInteger("sZ");
      this.velocity = nbt.getDouble("veloc");
   }

   @Override
   public void writeEntityToNBT(NBTTagCompound nbt) {
      super.writeEntityToNBT(nbt);
      nbt.setDouble("moX", this.motionX);
      nbt.setDouble("moY", this.motionY);
      nbt.setDouble("moZ", this.motionZ);
      nbt.setDouble("poX", this.posX);
      nbt.setDouble("poY", this.posY);
      nbt.setDouble("poZ", this.posZ);
      nbt.setDouble("decel", this.decelY);
      nbt.setDouble("accel", this.accelXZ);
      nbt.setInteger("tX", this.targetX);
      nbt.setInteger("tZ", this.targetZ);
      nbt.setInteger("sX", this.startX);
      nbt.setInteger("sZ", this.startZ);
      nbt.setDouble("veloc", this.velocity);
   }

   public boolean canBeCollidedWith() {
      return true;
   }

   public boolean attackEntityFrom(DamageSource source, float amount) {
      if (this.isEntityInvulnerable()) {
         return false;
      } else {
         if (this.health > 0 && !this.worldObj.isRemote) {
            this.health = (int)(this.health - amount);
            if (this.health <= 0) {
               this.killMissile();
            }
         }

         return true;
      }
   }

   protected void killMissile() {
      if (!this.isDead) {
         this.setDead();
         ExplosionLarge.explode(this.worldObj, this.posX, this.posY, this.posZ, 5.0F, true, false, true);
         ExplosionLarge.spawnShrapnelShower(this.worldObj, this.posX, this.posY, this.posZ, this.motionX, this.motionY, this.motionZ, 15, 0.075);
         ExplosionLarge.spawnMissileDebris(
            this.worldObj, this.posX, this.posY, this.posZ, this.motionX, this.motionY, this.motionZ, 0.25, this.getDebris(), this.getDebrisRareDrop()
         );
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public boolean isInRangeToRenderDist(double distance) {
      return true;
   }

   @Override
   protected void onImpact(MovingObjectPosition mop) {
      if (mop != null && mop.typeOfHit == MovingObjectType.BLOCK) {
         this.onMissileImpact(mop);
         this.setDead();
      }
   }

   public abstract void onMissileImpact(MovingObjectPosition var1);

   public abstract List<ItemStack> getDebris();

   public abstract ItemStack getDebrisRareDrop();

   public void cluster() {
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

   public void explodeStandard(float strength, int resolution, boolean fire) {
      ExplosionVNT xnt = new ExplosionVNT(this.worldObj, this.posX, this.posY, this.posZ, strength);
      xnt.setBlockAllocator(new BlockAllocatorStandard(resolution));
      xnt.setBlockProcessor(new BlockProcessorStandard().setNoDrop().withBlockEffect(fire ? new BlockMutatorFire() : null));
      xnt.setEntityProcessor(new EntityProcessorCross(7.5).withRangeMod(2.0F));
      xnt.setPlayerProcessor(new PlayerProcessorStandard());
      xnt.explode();
   }

   @Override
   public String getUnlocalizedName() {
      ItemStack item = this.getMissileItemForInfo();
      if (item != null && item.getItem() instanceof ItemMissile) {
         ItemMissile missile = (ItemMissile)item.getItem();
         switch (missile.tier) {
            case TIER0:
               return "radar.target.tier0";
            case TIER1:
               return "radar.target.tier1";
            case TIER2:
               return "radar.target.tier2";
            case TIER3:
               return "radar.target.tier3";
            case TIER4:
               return "radar.target.tier4";
            default:
               return "Unknown";
         }
      } else {
         return "Unknown";
      }
   }

   @Override
   public int getBlipLevel() {
      ItemStack item = this.getMissileItemForInfo();
      if (item != null && item.getItem() instanceof ItemMissile) {
         ItemMissile missile = (ItemMissile)item.getItem();
         switch (missile.tier) {
            case TIER0:
               return 0;
            case TIER1:
               return 1;
            case TIER2:
               return 2;
            case TIER3:
               return 3;
            case TIER4:
               return 4;
            default:
               return 13;
         }
      } else {
         return 13;
      }
   }
}
