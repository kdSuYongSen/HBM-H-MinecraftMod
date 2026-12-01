// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/entity/logic/EntityBalefire.java（1:1，仅重写包名）
package com.hbm.hashup.space.entity.logic;

import com.hbm.config.GeneralConfig;
import com.hbm.hashup.space.explosion.SpaceExplosionBalefire;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.explosion.ExplosionNukeGeneric;
import com.hbm.main.MainRegistry;
import com.hbm.util.ContaminationUtil;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;
import org.apache.logging.log4j.Level;
import com.hbm.entity.logic.EntityExplosionChunkloading;

public class SpaceEntityBalefire extends EntityExplosionChunkloading {
   public int age = 0;
   public int destructionRange = 0;
   public SpaceExplosionBalefire exp;
   public int speed = 1;
   public boolean did = false;
   public boolean antimatter = false;

   protected void readEntityFromNBT(NBTTagCompound nbt) {
      this.age = nbt.getInteger("age");
      this.destructionRange = nbt.getInteger("destructionRange");
      this.speed = nbt.getInteger("speed");
      this.did = nbt.getBoolean("did");
      this.antimatter = nbt.getBoolean("antimatter");
      this.exp = new SpaceExplosionBalefire((int)this.posX, (int)this.posY, (int)this.posZ, this.worldObj, this.destructionRange, this.antimatter);
      this.exp.readFromNbt(nbt, "exp_");
      this.did = true;
   }

   protected void writeEntityToNBT(NBTTagCompound nbt) {
      nbt.setInteger("age", this.age);
      nbt.setInteger("destructionRange", this.destructionRange);
      nbt.setInteger("speed", this.speed);
      nbt.setBoolean("did", this.did);
      nbt.setBoolean("antimatter", this.antimatter);
      if (this.exp != null) {
         this.exp.saveToNbt(nbt, "exp_");
      }
   }

   public SpaceEntityBalefire(World p_i1582_1_) {
      super(p_i1582_1_);
   }

   public void onUpdate() {
      super.onUpdate();
      if (!this.did) {
         if (GeneralConfig.enableExtendedLogging && !this.worldObj.isRemote) {
            MainRegistry.logger
               .log(
                  Level.INFO,
                  "[NUKE] Initialized BF explosion at " + this.posX + " / " + this.posY + " / " + this.posZ + " with strength " + this.destructionRange + "!"
               );
         }

         this.exp = new SpaceExplosionBalefire((int)this.posX, (int)this.posY, (int)this.posZ, this.worldObj, this.destructionRange, this.antimatter);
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

      if (!this.worldObj.isRemote && this.antimatter && this.ticksExisted < 10) {
         this.radiate(40000 * this.destructionRange, this.destructionRange * 2);
      }

      if (this.rand.nextInt(5) == 0) {
         this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "random.explode", 10000.0F, 0.8F + this.rand.nextFloat() * 0.2F);
      }

      if (!flag) {
         this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "ambient.weather.thunder", 10000.0F, 0.8F + this.rand.nextFloat() * 0.2F);
         ExplosionNukeGeneric.dealDamage(this.worldObj, this.posX, this.posY, this.posZ, this.destructionRange * 2);
      }

      this.age++;
   }

   private void radiate(float rads, double range) {
      for (EntityLivingBase e : this.worldObj
         .getEntitiesWithinAABB(
            EntityLivingBase.class, AxisAlignedBB.getBoundingBox(this.posX, this.posY, this.posZ, this.posX, this.posY, this.posZ).expand(range, range, range)
         )) {
         Vec3 vec = Vec3.createVectorHelper(e.posX - this.posX, e.posY + e.getEyeHeight() - this.posY, e.posZ - this.posZ);
         double len = vec.lengthVector();
         vec = vec.normalize();
         float res = 0.0F;

         for (int i = 1; i < len; i++) {
            int ix = (int)Math.floor(this.posX + vec.xCoord * i);
            int iy = (int)Math.floor(this.posY + vec.yCoord * i);
            int iz = (int)Math.floor(this.posZ + vec.zCoord * i);
            res += this.worldObj.getBlock(ix, iy, iz).getExplosionResistance(null);
         }

         if (res < 1.0F) {
            res = 1.0F;
         }

         float var16 = rads / res;
         var16 /= (float)(len * len);
         ContaminationUtil.contaminate(e, ContaminationUtil.HazardType.RADIATION, ContaminationUtil.ContaminationType.CREATIVE, var16);
         if (var16 >= 500.0F && (!(e instanceof EntityPlayer) || !((EntityPlayer)e).capabilities.isCreativeMode)) {
            e.setHealth(0.0F);
            ExplosionLarge.spawnShock(this.worldObj, e.posX, e.posY, e.posZ, 10, 10.0);
            e.setDead();
         }
      }

      this.age++;
   }

   public SpaceEntityBalefire antimatter() {
      this.antimatter = true;
      return this;
   }
}
