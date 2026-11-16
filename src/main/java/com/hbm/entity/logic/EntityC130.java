package com.hbm.entity.logic;

import com.hbm.entity.item.EntityParachuteCrate;
import com.hbm.itempool.ItemPool;
import com.hbm.main.MainRegistry;
import com.hbm.sound.AudioWrapper;
import com.hbm.util.EnumUtil;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class EntityC130 extends EntityPlaneBase {
   protected AudioWrapper audio;
   public EntityC130.C130PayloadType payload = EntityC130.C130PayloadType.SUPPLIES;

   public EntityC130(World world) {
      super(world);
      this.ignoreFrustumCheck = true;
      this.setSize(8.0F, 4.0F);
   }

   @Override
   public void onUpdate() {
      super.onUpdate();
      if (this.worldObj.isRemote) {
         if (this.getDataWatcher().getWatchableObjectFloat(17) > 0.0F) {
            if (this.audio == null || !this.audio.isPlaying()) {
               this.audio = MainRegistry.proxy
                  .getLoopedSound("hbm:entity.bomberLoop", (float)this.posX, (float)this.posY, (float)this.posZ, 2.0F, 250.0F, 1.0F, 20);
               this.audio.startSound();
            }

            this.audio.keepAlive();
            this.audio.updatePosition((float)this.posX, (float)this.posY, (float)this.posZ);
         } else if (this.audio != null && this.audio.isPlaying()) {
            this.audio.stopSound();
            this.audio = null;
         }
      }

      if (!this.worldObj.isRemote && this.ticksExisted == this.getLifetime() / 2 && this.health > 0.0F) {
         EntityParachuteCrate crate = new EntityParachuteCrate(this.worldObj);
         crate.setPosition(this.posX - this.motionX * 7.0, this.posY - 10.0, this.posZ - this.motionZ * 7.0);
         if (this.payload == EntityC130.C130PayloadType.SUPPLIES) {
            for (int i = 0; i < 5; i++) {
               crate.items.add(ItemPool.getStack("POOL_SUPPLIES", this.rand));
            }
         }

         if (this.payload == EntityC130.C130PayloadType.WEAPONS) {
            int amount = 1 + this.rand.nextInt(2);

            for (int i = 0; i < amount; i++) {
               crate.items.add(ItemPool.getStack("POOL_WEAPONS", this.rand));
            }

            for (int i = 0; i < 6; i++) {
               crate.items.add(ItemPool.getStack("POOL_AMMO", this.rand));
            }
         }

         this.worldObj.spawnEntityInWorld(crate);
      }
   }

   @Override
   protected void readEntityFromNBT(NBTTagCompound nbt) {
      super.readEntityFromNBT(nbt);
      this.payload = EnumUtil.grabEnumSafely(EntityC130.C130PayloadType.class, nbt.getInteger("payload"));
   }

   @Override
   protected void writeEntityToNBT(NBTTagCompound nbt) {
      super.writeEntityToNBT(nbt);
      nbt.setInteger("payload", this.payload.ordinal());
   }

   public void fac(World world, double x, double y, double z, EntityC130.C130PayloadType payload) {
      Vec3 vector = Vec3.createVectorHelper(world.rand.nextDouble() - 0.5, 0.0, world.rand.nextDouble() - 0.5);
      vector = vector.normalize();
      vector.xCoord *= 2.0;
      vector.zCoord *= 2.0;
      this.payload = payload;
      this.setLocationAndAngles(x - vector.xCoord * 100.0, y + 100.0, z - vector.zCoord * 100.0, 0.0F, 0.0F);
      this.loadNeighboringChunks((int)(x / 16.0), (int)(z / 16.0));
      this.motionX = vector.xCoord;
      this.motionZ = vector.zCoord;
      this.motionY = 0.0;
      this.rotation();
   }

   public static enum C130PayloadType {
      SUPPLIES,
      WEAPONS,
      A_FUCKING_FUEL_TRUCK;
   }
}
