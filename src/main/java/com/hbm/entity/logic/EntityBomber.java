package com.hbm.entity.logic;

import com.hbm.config.GeneralConfig;
import com.hbm.entity.projectile.EntityBombletZeta;
import com.hbm.entity.projectile.EntityBoxcar;
import com.hbm.explosion.ExplosionChaos;
import com.hbm.interfaces.NotableComments;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

@NotableComments
public class EntityBomber extends EntityPlaneBase {
   int bombStart = 75;
   int bombStop = 125;
   int bombRate = 3;
   int type = 0;
   protected AudioWrapper audio;

   public EntityBomber(World world) {
      super(world);
      this.ignoreFrustumCheck = true;
      this.setSize(8.0F, 4.0F);
   }

   @Override
   public void entityInit() {
      super.entityInit();
      this.dataWatcher.addObject(16, (byte)0);
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      if (this.worldObj.isRemote) {
         if (this.getDataWatcher().getWatchableObjectFloat(17) > 0.0F) {
            if (this.audio == null || !this.audio.isPlaying()) {
               int bomberType = this.dataWatcher.getWatchableObjectByte(16);
               this.audio = MainRegistry.proxy
                  .getLoopedSound(
                     bomberType <= 4 ? "hbm:entity.bomberSmallLoop" : "hbm:entity.bomberLoop",
                     (float)this.posX,
                     (float)this.posY,
                     (float)this.posZ,
                     2.0F,
                     250.0F,
                     1.0F,
                     20
                  );
               this.audio.startSound();
            }

            this.audio.keepAlive();
            this.audio.updatePosition((float)this.posX, (float)this.posY, (float)this.posZ);
         } else if (this.audio != null && this.audio.isPlaying()) {
            this.audio.stopSound();
            this.audio = null;
         }
      }

      if (!this.worldObj.isRemote
         && this.health > 0.0F
         && this.ticksExisted > this.bombStart
         && this.ticksExisted < this.bombStop
         && this.ticksExisted % this.bombRate == 0) {
         if (this.type == 3) {
            this.worldObj
               .playSoundEffect(
                  this.posX + 0.5, this.posY + 0.5, this.posZ + 0.5, "random.fizz", 5.0F, 2.6F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.8F
               );
            ExplosionChaos.spawnPoisonCloud(this.worldObj, this.posX, this.posY - 1.0, this.posZ, 10, 0.5, 3);
         } else if (this.type != 5) {
            if (this.type == 6) {
               this.worldObj
                  .playSoundEffect(this.posX + 0.5, this.posY + 0.5, this.posZ + 0.5, "hbm:weapon.missileTakeOff", 10.0F, 0.9F + this.rand.nextFloat() * 0.2F);
               EntityBoxcar rocket = new EntityBoxcar(this.worldObj);
               rocket.posX = this.posX + this.rand.nextDouble() - 0.5;
               rocket.posY = this.posY - this.rand.nextDouble();
               rocket.posZ = this.posZ + this.rand.nextDouble() - 0.5;
               this.worldObj.spawnEntityInWorld(rocket);
            } else if (this.type == 7) {
               this.worldObj
                  .playSoundEffect(
                     this.posX + 0.5, this.posY + 0.5, this.posZ + 0.5, "random.fizz", 5.0F, 2.6F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.8F
                  );
               ExplosionChaos.spawnPoisonCloud(
                  this.worldObj, this.posX, this.worldObj.getHeightValue((int)this.posX, (int)this.posZ) + 2, this.posZ, 10, 1.0, 2
               );
            } else {
               this.worldObj
                  .playSoundEffect(this.posX + 0.5, this.posY + 0.5, this.posZ + 0.5, "hbm:entity.bombWhistle", 10.0F, 0.9F + this.rand.nextFloat() * 0.2F);
               EntityBombletZeta zeta = new EntityBombletZeta(this.worldObj);
               zeta.rotation();
               zeta.type = this.type;
               zeta.posX = this.posX + this.rand.nextDouble() - 0.5;
               zeta.posY = this.posY - this.rand.nextDouble();
               zeta.posZ = this.posZ + this.rand.nextDouble() - 0.5;
               if (this.type == 0) {
                  zeta.motionX = this.motionX + this.rand.nextGaussian() * 0.15;
                  zeta.motionZ = this.motionZ + this.rand.nextGaussian() * 0.15;
               } else {
                  zeta.motionX = this.motionX;
                  zeta.motionZ = this.motionZ;
               }

               this.worldObj.spawnEntityInWorld(zeta);
            }
         }
      }
   }

   public void fac(World world, double x, double y, double z) {
      Vec3 vector = Vec3.createVectorHelper(world.rand.nextDouble() - 0.5, 0.0, world.rand.nextDouble() - 0.5);
      vector = vector.normalize();
      vector.xCoord = vector.xCoord * (GeneralConfig.enableBomberShortMode ? 1.0 : 2.0);
      vector.zCoord = vector.zCoord * (GeneralConfig.enableBomberShortMode ? 1.0 : 2.0);
      this.setLocationAndAngles(x - vector.xCoord * 100.0, y + 50.0, z - vector.zCoord * 100.0, 0.0F, 0.0F);
      this.loadNeighboringChunks((int)(x / 16.0), (int)(z / 16.0));
      this.motionX = vector.xCoord;
      this.motionZ = vector.zCoord;
      this.motionY = 0.0;
      this.rotation();
      int i = 1;
      int rand = world.rand.nextInt(7);
      switch (rand) {
         case 0:
         case 1:
            i = 1;
            break;
         case 2:
         case 3:
            i = 2;
            break;
         case 4:
            i = 5;
            break;
         case 5:
            i = 6;
            break;
         case 6:
            i = 7;
      }

      if (world.rand.nextInt(100) == 0) {
         rand = world.rand.nextInt(4);
         switch (rand) {
            case 0:
               i = 0;
               break;
            case 1:
               i = 3;
               break;
            case 2:
               i = 4;
               break;
            case 3:
               i = 8;
         }
      }

      this.getDataWatcher().updateObject(16, (byte)i);
      this.setSize(8.0F, 4.0F);
   }

   public static EntityBomber statFacCarpet(World world, double x, double y, double z) {
      EntityBomber bomber = new EntityBomber(world);
      bomber.timer = 200;
      bomber.bombStart = 50;
      bomber.bombStop = 100;
      bomber.bombRate = 2;
      bomber.fac(world, x, y, z);
      bomber.type = 0;
      return bomber;
   }

   public static EntityBomber statFacNapalm(World world, double x, double y, double z) {
      EntityBomber bomber = new EntityBomber(world);
      bomber.timer = 200;
      bomber.bombStart = 50;
      bomber.bombStop = 100;
      bomber.bombRate = 5;
      bomber.fac(world, x, y, z);
      bomber.type = 1;
      return bomber;
   }

   public static EntityBomber statFacChlorine(World world, double x, double y, double z) {
      EntityBomber bomber = new EntityBomber(world);
      bomber.timer = 200;
      bomber.bombStart = 50;
      bomber.bombStop = 100;
      bomber.bombRate = 4;
      bomber.fac(world, x, y, z);
      bomber.type = 2;
      return bomber;
   }

   public static EntityBomber statFacOrange(World world, double x, double y, double z) {
      EntityBomber bomber = new EntityBomber(world);
      bomber.timer = 200;
      bomber.bombStart = 75;
      bomber.bombStop = 125;
      bomber.bombRate = 1;
      bomber.fac(world, x, y, z);
      bomber.type = 3;
      return bomber;
   }

   public static EntityBomber statFacABomb(World world, double x, double y, double z) {
      EntityBomber bomber = new EntityBomber(world);
      bomber.timer = 200;
      bomber.bombStart = 60;
      bomber.bombStop = 70;
      bomber.bombRate = 65;
      bomber.fac(world, x, y, z);
      int i = 1;
      int rand = world.rand.nextInt(3);
      switch (rand) {
         case 0:
            i = 5;
            break;
         case 1:
            i = 6;
            break;
         case 2:
            i = 7;
      }

      if (world.rand.nextInt(100) == 0) {
         i = 8;
      }

      bomber.getDataWatcher().updateObject(16, (byte)i);
      bomber.type = 4;
      return bomber;
   }

   public static EntityBomber statFacStinger(World world, double x, double y, double z) {
      EntityBomber bomber = new EntityBomber(world);
      bomber.timer = 200;
      bomber.bombStart = 50;
      bomber.bombStop = 150;
      bomber.bombRate = 10;
      bomber.fac(world, x, y, z);
      bomber.getDataWatcher().updateObject(16, (byte)4);
      bomber.type = 5;
      return bomber;
   }

   public static EntityBomber statFacBoxcar(World world, double x, double y, double z) {
      EntityBomber bomber = new EntityBomber(world);
      bomber.timer = 200;
      bomber.bombStart = 50;
      bomber.bombStop = 150;
      bomber.bombRate = 10;
      bomber.fac(world, x, y, z);
      bomber.getDataWatcher().updateObject(16, (byte)6);
      bomber.type = 6;
      return bomber;
   }

   public static EntityBomber statFacPC(World world, double x, double y, double z) {
      EntityBomber bomber = new EntityBomber(world);
      bomber.timer = 200;
      bomber.bombStart = 75;
      bomber.bombStop = 125;
      bomber.bombRate = 1;
      bomber.fac(world, x, y, z);
      bomber.getDataWatcher().updateObject(16, (byte)6);
      bomber.type = 7;
      return bomber;
   }

   @Override
   protected void readEntityFromNBT(NBTTagCompound nbt) {
      super.readEntityFromNBT(nbt);
      this.bombStart = nbt.getInteger("bombStart");
      this.bombStop = nbt.getInteger("bombStop");
      this.bombRate = nbt.getInteger("bombRate");
      this.type = nbt.getInteger("type");
      this.getDataWatcher().updateObject(16, nbt.getByte("style"));
      this.setSize(8.0F, 4.0F);
   }

   @Override
   protected void writeEntityToNBT(NBTTagCompound nbt) {
      super.writeEntityToNBT(nbt);
      nbt.setInteger("bombStart", this.bombStart);
      nbt.setInteger("bombStop", this.bombStop);
      nbt.setInteger("bombRate", this.bombRate);
      nbt.setInteger("type", this.type);
      nbt.setByte("style", this.getDataWatcher().getWatchableObjectByte(16));
   }
}
