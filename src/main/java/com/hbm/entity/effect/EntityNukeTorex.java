package com.hbm.entity.effect;

import com.hbm.main.MainRegistry;
import com.hbm.util.BobMathUtil;
import com.hbm.util.TrackerUtil;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.awt.Color;
import java.util.ArrayList;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityNukeTorex extends Entity {
   public double coreHeight = 3.0;
   public double convectionHeight = 3.0;
   public double torusWidth = 3.0;
   public double rollerSize = 1.0;
   public double heat = 1.0;
   public double lastSpawnY = -1.0;
   public ArrayList<EntityNukeTorex.Cloudlet> cloudlets = new ArrayList<>();
   public boolean didPlaySound = false;
   public boolean didShake = false;

   public EntityNukeTorex(World world) {
      super(world);
      this.ignoreFrustumCheck = true;
      this.setSize(1.0F, 50.0F);
   }

   protected void entityInit() {
      this.dataWatcher.addObject(10, new Float(1.0F));
      this.dataWatcher.addObject(11, new Integer(0));
   }

   @SideOnly(Side.CLIENT)
   public int getBrightnessForRender(float interp) {
      return 15728880;
   }

   public float getBrightness(float interp) {
      return 1.0F;
   }

   public void onUpdate() {
      double s = 1.5;
      double cs = 1.5;
      int maxAge = this.getMaxAge();
      if (this.worldObj.isRemote) {
         if (this.ticksExisted == 1) {
            this.setScale((float)s);
         }

         if (this.lastSpawnY == -1.0) {
            this.lastSpawnY = this.posY - 3.0;
         }

         if (this.ticksExisted < 100) {
            this.worldObj.lastLightningBolt = 2;
         }

         int spawnTarget = Math.max(this.worldObj.getHeightValue((int)Math.floor(this.posX), (int)Math.floor(this.posZ)) - 3, 1);
         double moveSpeed = 0.5;
         if (Math.abs(spawnTarget - this.lastSpawnY) < moveSpeed) {
            this.lastSpawnY = spawnTarget;
         } else {
            this.lastSpawnY = this.lastSpawnY + moveSpeed * Math.signum(spawnTarget - this.lastSpawnY);
         }

         double range = (this.torusWidth - this.rollerSize) * 0.25;
         double simSpeed = this.getSimulationSpeed();
         int toSpawn = (int)Math.ceil(10.0 * simSpeed * simSpeed);
         int lifetime = Math.min(this.ticksExisted * this.ticksExisted + 200, maxAge - this.ticksExisted + 200);

         for (int i = 0; i < toSpawn; i++) {
            double x = this.posX + this.rand.nextGaussian() * range;
            double z = this.posZ + this.rand.nextGaussian() * range;
            EntityNukeTorex.Cloudlet cloud = new EntityNukeTorex.Cloudlet(x, this.lastSpawnY, z, (float)(this.rand.nextDouble() * 2.0 * Math.PI), 0, lifetime);
            cloud.setScale(1.0F + this.ticksExisted * 0.005F * (float)cs, 5.0F * (float)cs);
            this.cloudlets.add(cloud);
         }

         if (this.ticksExisted < 150) {
            int cloudCount = this.ticksExisted * 5;
            int shockLife = Math.max(300 - this.ticksExisted * 20, 50);

            for (int i = 0; i < cloudCount; i++) {
               Vec3 vec = Vec3.createVectorHelper((this.ticksExisted * 1.5 + this.rand.nextDouble()) * 1.5, 0.0, 0.0);
               float rot = (float)((Math.PI * 2) * this.rand.nextDouble());
               vec.rotateAroundY(rot);
               this.cloudlets
                  .add(
                     new EntityNukeTorex.Cloudlet(
                           vec.xCoord + this.posX,
                           this.worldObj.getHeightValue((int)(vec.xCoord + this.posX) + 1, (int)(vec.zCoord + this.posZ)),
                           vec.zCoord + this.posZ,
                           rot,
                           0,
                           shockLife,
                           EntityNukeTorex.TorexType.SHOCK
                        )
                        .setScale(7.0F, 2.0F)
                        .setMotion(this.ticksExisted > 15 ? 0.75 : 0.0)
                  );
            }

            if (!this.didPlaySound
               && MainRegistry.proxy.me() != null
               && MainRegistry.proxy.me().getDistanceToEntity(this) < (this.ticksExisted * 1.5 + 1.0) * 1.5) {
               MainRegistry.proxy.playSoundClient(this.posX, this.posY, this.posZ, "hbm:weapon.nuclearExplosion", 10000.0F, 1.0F);
               this.didPlaySound = true;
            }
         }

         if (this.ticksExisted < 130.0 * s) {
            lifetime = (int)(lifetime * s);

            for (int i = 0; i < 2; i++) {
               EntityNukeTorex.Cloudlet cloud = new EntityNukeTorex.Cloudlet(
                  this.posX,
                  this.posY + this.coreHeight,
                  this.posZ,
                  (float)(this.rand.nextDouble() * 2.0 * Math.PI),
                  0,
                  lifetime,
                  EntityNukeTorex.TorexType.RING
               );
               cloud.setScale(1.0F + this.ticksExisted * 0.0025F * (float)(cs * cs), 3.0F * (float)(cs * cs));
               this.cloudlets.add(cloud);
            }
         }

         if (this.ticksExisted > 130.0 * s && this.ticksExisted < 600.0 * s) {
            for (int i = 0; i < 20; i++) {
               for (int j = 0; j < 4; j++) {
                  float angle = (float)((Math.PI * 2) * this.rand.nextDouble());
                  Vec3 vec = Vec3.createVectorHelper(this.torusWidth + this.rollerSize * (5.0 + this.rand.nextDouble()), 0.0, 0.0);
                  vec.rotateAroundZ((float)(0.06981317007977318 * j));
                  vec.rotateAroundY(angle);
                  EntityNukeTorex.Cloudlet cloud = new EntityNukeTorex.Cloudlet(
                     this.posX + vec.xCoord,
                     this.posY + this.coreHeight - 5.0 + j * s,
                     this.posZ + vec.zCoord,
                     angle,
                     0,
                     (int)((20 + this.ticksExisted / 10) * (1.0 + this.rand.nextDouble() * 0.1)),
                     EntityNukeTorex.TorexType.CONDENSATION
                  );
                  cloud.setScale(0.125F * (float)cs, 3.0F * (float)cs);
                  this.cloudlets.add(cloud);
               }
            }
         }

         if (this.ticksExisted > 200.0 * s && this.ticksExisted < 600.0 * s) {
            for (int i = 0; i < 20; i++) {
               for (int j = 0; j < 4; j++) {
                  float angle = (float)((Math.PI * 2) * this.rand.nextDouble());
                  Vec3 vec = Vec3.createVectorHelper(this.torusWidth + this.rollerSize * (3.0 + this.rand.nextDouble() * 0.5), 0.0, 0.0);
                  vec.rotateAroundZ((float)(0.06981317007977318 * j));
                  vec.rotateAroundY(angle);
                  EntityNukeTorex.Cloudlet cloud = new EntityNukeTorex.Cloudlet(
                     this.posX + vec.xCoord,
                     this.posY + this.coreHeight + 25.0 + j * cs,
                     this.posZ + vec.zCoord,
                     angle,
                     0,
                     (int)((20 + this.ticksExisted / 10) * (1.0 + this.rand.nextDouble() * 0.1)),
                     EntityNukeTorex.TorexType.CONDENSATION
                  );
                  cloud.setScale(0.125F * (float)cs, 3.0F * (float)cs);
                  this.cloudlets.add(cloud);
               }
            }
         }

         for (EntityNukeTorex.Cloudlet cloud : this.cloudlets) {
            cloud.update();
         }

         this.coreHeight += 0.15 / s;
         this.torusWidth += 0.05 / s;
         this.rollerSize = this.torusWidth * 0.35;
         this.convectionHeight = this.coreHeight + this.rollerSize;
         int maxHeat = (int)(50.0 * cs);
         this.heat = maxHeat - Math.pow(maxHeat * this.ticksExisted / maxAge, 1.0);
         this.cloudlets.removeIf(x -> x.isDead);
      }

      if (!this.worldObj.isRemote && this.ticksExisted > maxAge) {
         this.setDead();
      }
   }

   public EntityNukeTorex setScale(float scale) {
      if (!this.worldObj.isRemote) {
         this.getDataWatcher().updateObject(10, scale);
      }

      this.coreHeight = this.coreHeight / 1.5 * scale;
      this.convectionHeight = this.convectionHeight / 1.5 * scale;
      this.torusWidth = this.torusWidth / 1.5 * scale;
      this.rollerSize = this.rollerSize / 1.5 * scale;
      return this;
   }

   public EntityNukeTorex setType(int type) {
      this.dataWatcher.updateObject(11, type);
      return this;
   }

   public double getSimulationSpeed() {
      int lifetime = this.getMaxAge();
      int simSlow = lifetime / 4;
      int simStop = lifetime / 2;
      int life = this.ticksExisted;
      if (life > simStop) {
         return 0.0;
      } else {
         return life > simSlow ? 1.0 - (double)(life - simSlow) / (simStop - simSlow) : 1.0;
      }
   }

   public double getScale() {
      return this.dataWatcher.getWatchableObjectFloat(10);
   }

   public double getSaturation() {
      double d = (double)this.ticksExisted / this.getMaxAge();
      return 1.0 - d * d * d * d;
   }

   public double getGreying() {
      int lifetime = this.getMaxAge();
      int greying = lifetime * 3 / 4;
      return this.ticksExisted > greying ? 1.0 + (double)(this.ticksExisted - greying) / (lifetime - greying) : 1.0;
   }

   public float getAlpha() {
      int lifetime = this.getMaxAge();
      int fadeOut = lifetime * 3 / 4;
      int life = this.ticksExisted;
      if (life > fadeOut) {
         float fac = (float)(life - fadeOut) / (lifetime - fadeOut);
         return 1.0F - fac;
      } else {
         return 1.0F;
      }
   }

   public int getMaxAge() {
      double s = this.getScale();
      return (int)(900.0 * s);
   }

   protected void writeEntityToNBT(NBTTagCompound nbt) {
   }

   public boolean writeToNBTOptional(NBTTagCompound nbt) {
      return false;
   }

   public void readEntityFromNBT(NBTTagCompound nbt) {
      this.setDead();
   }

   @SideOnly(Side.CLIENT)
   public boolean isInRangeToRenderDist(double distance) {
      return true;
   }

   public static void statFacStandard(World world, double x, double y, double z, float scale) {
      statFac(world, x, y, z, scale, 0);
   }

   public static void statFacBale(World world, double x, double y, double z, float scale) {
      statFac(world, x, y, z, scale, 1);
   }

   public static void statFac(World world, double x, double y, double z, float scale, int type) {
      EntityNukeTorex torex = new EntityNukeTorex(world).setScale(MathHelper.clamp_float((float)BobMathUtil.squirt(scale * 0.01) * 1.5F, 0.5F, 5.0F));
      torex.setType(type);
      torex.setPosition(x, y, z);
      torex.forceSpawn = true;
      world.spawnEntityInWorld(torex);
      TrackerUtil.setTrackingRange(world, torex, 1000);
   }

   public class Cloudlet {
      public double posX;
      public double posY;
      public double posZ;
      public double prevPosX;
      public double prevPosY;
      public double prevPosZ;
      public double motionX;
      public double motionY;
      public double motionZ;
      public int age;
      public int cloudletLife;
      public float angle;
      public boolean isDead = false;
      float rangeMod = 1.0F;
      public float colorMod = 1.0F;
      public Vec3 color;
      public Vec3 prevColor;
      public EntityNukeTorex.TorexType type;
      private float startingScale = 1.0F;
      private float growingScale = 5.0F;
      private double motionMult = 1.0;

      public Cloudlet(double posX, double posY, double posZ, float angle, int age, int maxAge) {
         this(posX, posY, posZ, angle, age, maxAge, EntityNukeTorex.TorexType.STANDARD);
      }

      public Cloudlet(double posX, double posY, double posZ, float angle, int age, int maxAge, EntityNukeTorex.TorexType type) {
         this.posX = posX;
         this.posY = posY;
         this.posZ = posZ;
         this.age = age;
         this.cloudletLife = maxAge;
         this.angle = angle;
         this.rangeMod = 0.3F + EntityNukeTorex.this.rand.nextFloat() * 0.7F;
         this.colorMod = 0.8F + EntityNukeTorex.this.rand.nextFloat() * 0.2F;
         this.type = type;
         this.updateColor();
      }

      private void update() {
         this.age++;
         if (this.age > this.cloudletLife) {
            this.isDead = true;
         }

         this.prevPosX = this.posX;
         this.prevPosY = this.posY;
         this.prevPosZ = this.posZ;
         Vec3 simPos = Vec3.createVectorHelper(EntityNukeTorex.this.posX - this.posX, 0.0, EntityNukeTorex.this.posZ - this.posZ);
         double simPosX = EntityNukeTorex.this.posX + simPos.lengthVector();
         double simPosZ = EntityNukeTorex.this.posZ + 0.0;
         if (this.type == EntityNukeTorex.TorexType.STANDARD) {
            Vec3 convection = this.getConvectionMotion(simPosX, simPosZ);
            Vec3 lift = this.getLiftMotion(simPosX, simPosZ);
            double factor = MathHelper.clamp_double((this.posY - EntityNukeTorex.this.posY) / EntityNukeTorex.this.coreHeight, 0.0, 1.0);
            this.motionX = convection.xCoord * factor + lift.xCoord * (1.0 - factor);
            this.motionY = convection.yCoord * factor + lift.yCoord * (1.0 - factor);
            this.motionZ = convection.zCoord * factor + lift.zCoord * (1.0 - factor);
         } else if (this.type == EntityNukeTorex.TorexType.SHOCK) {
            double factor = MathHelper.clamp_double((this.posY - EntityNukeTorex.this.posY) / EntityNukeTorex.this.coreHeight, 0.0, 1.0);
            Vec3 motion = Vec3.createVectorHelper(1.0, 0.0, 0.0);
            motion.rotateAroundY(this.angle);
            this.motionX = motion.xCoord * factor;
            this.motionY = motion.yCoord * factor;
            this.motionZ = motion.zCoord * factor;
         } else if (this.type == EntityNukeTorex.TorexType.RING) {
            Vec3 motion = this.getRingMotion(simPosX, simPosZ);
            this.motionX = motion.xCoord;
            this.motionY = motion.yCoord;
            this.motionZ = motion.zCoord;
         } else if (this.type == EntityNukeTorex.TorexType.CONDENSATION) {
            Vec3 motion = this.getCondensationMotion();
            this.motionX = motion.xCoord;
            this.motionY = motion.yCoord;
            this.motionZ = motion.zCoord;
         }

         double mult = this.motionMult * EntityNukeTorex.this.getSimulationSpeed();
         this.posX = this.posX + this.motionX * mult;
         this.posY = this.posY + this.motionY * mult;
         this.posZ = this.posZ + this.motionZ * mult;
         this.updateColor();
      }

      private Vec3 getCondensationMotion() {
         Vec3 delta = Vec3.createVectorHelper(this.posX - EntityNukeTorex.this.posX, 0.0, this.posZ - EntityNukeTorex.this.posZ);
         double speed = 2.0E-5 * EntityNukeTorex.this.ticksExisted;
         delta.xCoord *= speed;
         delta.zCoord *= speed;
         return delta;
      }

      private Vec3 getRingMotion(double simPosX, double simPosZ) {
         if (simPosX > EntityNukeTorex.this.posX + EntityNukeTorex.this.torusWidth * 2.0) {
            return Vec3.createVectorHelper(0.0, 0.0, 0.0);
         } else {
            Vec3 torusPos = Vec3.createVectorHelper(
               EntityNukeTorex.this.posX + EntityNukeTorex.this.torusWidth,
               EntityNukeTorex.this.posY + EntityNukeTorex.this.coreHeight * 0.5,
               EntityNukeTorex.this.posZ
            );
            Vec3 delta = Vec3.createVectorHelper(torusPos.xCoord - simPosX, torusPos.yCoord - this.posY, torusPos.zCoord - simPosZ);
            double roller = EntityNukeTorex.this.rollerSize * this.rangeMod * 0.25;
            double dist = delta.lengthVector() / roller - 1.0;
            double func = 1.0 - Math.pow(Math.E, -dist);
            float angle = (float)(func * Math.PI * 0.5);
            Vec3 rot = Vec3.createVectorHelper(-delta.xCoord / dist, -delta.yCoord / dist, -delta.zCoord / dist);
            rot.rotateAroundZ(angle);
            Vec3 motion = Vec3.createVectorHelper(
               torusPos.xCoord + rot.xCoord - simPosX, torusPos.yCoord + rot.yCoord - this.posY, torusPos.zCoord + rot.zCoord - simPosZ
            );
            double speed = 0.001;
            motion.xCoord *= speed;
            motion.yCoord *= speed;
            motion.zCoord *= speed;
            motion = motion.normalize();
            motion.rotateAroundY(this.angle);
            return motion;
         }
      }

      private Vec3 getConvectionMotion(double simPosX, double simPosZ) {
         Vec3 torusPos = Vec3.createVectorHelper(
            EntityNukeTorex.this.posX + EntityNukeTorex.this.torusWidth, EntityNukeTorex.this.posY + EntityNukeTorex.this.coreHeight, EntityNukeTorex.this.posZ
         );
         Vec3 delta = Vec3.createVectorHelper(torusPos.xCoord - simPosX, torusPos.yCoord - this.posY, torusPos.zCoord - simPosZ);
         double roller = EntityNukeTorex.this.rollerSize * this.rangeMod;
         double dist = delta.lengthVector() / roller - 1.0;
         double func = 1.0 - Math.pow(Math.E, -dist);
         float angle = (float)(func * Math.PI * 0.5);
         Vec3 rot = Vec3.createVectorHelper(-delta.xCoord / dist, -delta.yCoord / dist, -delta.zCoord / dist);
         rot.rotateAroundZ(angle);
         Vec3 motion = Vec3.createVectorHelper(
            torusPos.xCoord + rot.xCoord - simPosX, torusPos.yCoord + rot.yCoord - this.posY, torusPos.zCoord + rot.zCoord - simPosZ
         );
         motion = motion.normalize();
         motion.rotateAroundY(this.angle);
         return motion;
      }

      private Vec3 getLiftMotion(double simPosX, double simPosZ) {
         double scale = MathHelper.clamp_double(1.0 - (simPosX - (EntityNukeTorex.this.posX + EntityNukeTorex.this.torusWidth)), 0.0, 1.0);
         Vec3 motion = Vec3.createVectorHelper(
            EntityNukeTorex.this.posX - this.posX,
            EntityNukeTorex.this.posY + EntityNukeTorex.this.convectionHeight - this.posY,
            EntityNukeTorex.this.posZ - this.posZ
         );
         motion = motion.normalize();
         motion.xCoord *= scale;
         motion.yCoord *= scale;
         motion.zCoord *= scale;
         return motion;
      }

      private void updateColor() {
         this.prevColor = this.color;
         double exX = EntityNukeTorex.this.posX;
         double exY = EntityNukeTorex.this.posY + EntityNukeTorex.this.coreHeight;
         double exZ = EntityNukeTorex.this.posZ;
         double distX = exX - this.posX;
         double distY = exY - this.posY;
         double distZ = exZ - this.posZ;
         double distSq = distX * distX + distY * distY + distZ * distZ;
         distSq /= EntityNukeTorex.this.heat;
         double dist = Math.sqrt(distSq);
         dist = Math.max(dist, 1.0);
         double col = 2.0 / dist;
         int type = EntityNukeTorex.this.dataWatcher.getWatchableObjectInt(11);
         if (type == 1) {
            this.color = Vec3.createVectorHelper(Math.max(col * 1.0, 0.25), Math.max(col * 2.0, 0.25), Math.max(col * 0.5, 0.25));
         } else if (type == 2) {
            Color color = Color.getHSBColor(this.angle / 2.0F / (float) Math.PI, 1.0F, 1.0F);
            if (this.type == EntityNukeTorex.TorexType.RING) {
               this.color = Vec3.createVectorHelper(Math.max(col * 1.0, 0.25), Math.max(col * 1.0, 0.25), Math.max(col * 1.0, 0.25));
            } else {
               this.color = Vec3.createVectorHelper(color.getRed() / 255.0, color.getGreen() / 255.0, color.getBlue() / 255.0);
            }
         } else {
            this.color = Vec3.createVectorHelper(Math.max(col * 2.0, 0.25), Math.max(col * 1.5, 0.25), Math.max(col * 0.5, 0.25));
         }
      }

      public Vec3 getInterpPos(float interp) {
         float scale = (float)EntityNukeTorex.this.getScale();
         Vec3 base = Vec3.createVectorHelper(
            this.prevPosX + (this.posX - this.prevPosX) * interp,
            this.prevPosY + (this.posY - this.prevPosY) * interp,
            this.prevPosZ + (this.posZ - this.prevPosZ) * interp
         );
         if (this.type != EntityNukeTorex.TorexType.SHOCK) {
            base.xCoord = (base.xCoord - EntityNukeTorex.this.posX) * scale + EntityNukeTorex.this.posX;
            base.yCoord = (base.yCoord - EntityNukeTorex.this.posY) * scale + EntityNukeTorex.this.posY;
            base.zCoord = (base.zCoord - EntityNukeTorex.this.posZ) * scale + EntityNukeTorex.this.posZ;
         }

         return base;
      }

      public Vec3 getInterpColor(float interp) {
         if (this.type == EntityNukeTorex.TorexType.CONDENSATION) {
            return Vec3.createVectorHelper(1.0, 1.0, 1.0);
         } else {
            double greying = EntityNukeTorex.this.getGreying();
            if (this.type == EntityNukeTorex.TorexType.RING) {
               greying++;
            }

            return Vec3.createVectorHelper(
               (this.prevColor.xCoord + (this.color.xCoord - this.prevColor.xCoord) * interp) * greying,
               (this.prevColor.yCoord + (this.color.yCoord - this.prevColor.yCoord) * interp) * greying,
               (this.prevColor.zCoord + (this.color.zCoord - this.prevColor.zCoord) * interp) * greying
            );
         }
      }

      public float getAlpha() {
         float alpha = (1.0F - (float)this.age / this.cloudletLife) * EntityNukeTorex.this.getAlpha();
         if (this.type == EntityNukeTorex.TorexType.CONDENSATION) {
            alpha = (float)(alpha * 0.25);
         }

         return alpha;
      }

      public float getScale() {
         float base = this.startingScale + (float)this.age / this.cloudletLife * this.growingScale;
         if (this.type != EntityNukeTorex.TorexType.SHOCK) {
            base *= (float)EntityNukeTorex.this.getScale();
         }

         return base;
      }

      public EntityNukeTorex.Cloudlet setScale(float start, float grow) {
         this.startingScale = start;
         this.growingScale = grow;
         return this;
      }

      public EntityNukeTorex.Cloudlet setMotion(double mult) {
         this.motionMult = mult;
         return this;
      }
   }

   public static enum TorexType {
      STANDARD,
      SHOCK,
      RING,
      CONDENSATION;
   }
}
