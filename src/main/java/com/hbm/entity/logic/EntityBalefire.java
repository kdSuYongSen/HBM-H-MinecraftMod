package com.hbm.entity.logic;

import com.hbm.config.GeneralConfig;
import com.hbm.explosion.ExplosionBalefire;
import com.hbm.explosion.ExplosionNukeGeneric;
import com.hbm.main.MainRegistry;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import org.apache.logging.log4j.Level;

public class EntityBalefire extends EntityExplosionChunkloading {
   public int age = 0;
   public int destructionRange = 0;
   public ExplosionBalefire exp;
   public int speed = 1;
   public boolean did = false;

   protected void readEntityFromNBT(NBTTagCompound nbt) {
      this.age = nbt.getInteger("age");
      this.destructionRange = nbt.getInteger("destructionRange");
      this.speed = nbt.getInteger("speed");
      this.did = nbt.getBoolean("did");
      this.exp = new ExplosionBalefire((int)this.posX, (int)this.posY, (int)this.posZ, this.worldObj, this.destructionRange);
      this.exp.readFromNbt(nbt, "exp_");
      this.did = true;
   }

   protected void writeEntityToNBT(NBTTagCompound nbt) {
      nbt.setInteger("age", this.age);
      nbt.setInteger("destructionRange", this.destructionRange);
      nbt.setInteger("speed", this.speed);
      nbt.setBoolean("did", this.did);
      if (this.exp != null) {
         this.exp.saveToNbt(nbt, "exp_");
      }
   }

   public EntityBalefire(World p_i1582_1_) {
      super(p_i1582_1_);
   }

   public void onUpdate() {
      super.onUpdate();
      if (!this.worldObj.isRemote) {
         this.loadChunk((int)Math.floor(this.posX / 16.0), (int)Math.floor(this.posZ / 16.0));
      }

      if (!this.did) {
         if (GeneralConfig.enableExtendedLogging && !this.worldObj.isRemote) {
            MainRegistry.logger
               .log(
                  Level.INFO,
                  "[NUKE] Initialized BF explosion at " + this.posX + " / " + this.posY + " / " + this.posZ + " with strength " + this.destructionRange + "!"
               );
         }

         this.exp = new ExplosionBalefire((int)this.posX, (int)this.posY, (int)this.posZ, this.worldObj, this.destructionRange);
         this.did = true;
      }

      this.speed++;
      boolean flag = false;

      for (int i = 0; i < this.speed; i++) {
         flag = this.exp.update();
         if (flag) {
            this.clearChunkLoader();
            this.setDead();
         }
      }

      if (!flag) {
         ExplosionNukeGeneric.dealDamage(this.worldObj, this.posX, this.posY, this.posZ, this.destructionRange * 2);
      }

      this.age++;
   }
}
