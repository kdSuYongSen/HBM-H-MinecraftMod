package com.hbm.entity.projectile;

import com.hbm.blocks.ModBlocks;
import com.hbm.explosion.ExplosionNT;
import com.hbm.lib.ModDamageSource;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityShrapnel extends EntityThrowable {
   public EntityShrapnel(World p_i1773_1_) {
      super(p_i1773_1_);
      this.isImmuneToFire = true;
   }

   public EntityShrapnel(World p_i1774_1_, EntityLivingBase p_i1774_2_) {
      super(p_i1774_1_, p_i1774_2_);
   }

   public void entityInit() {
      this.dataWatcher.addObject(16, (byte)0);
   }

   public EntityShrapnel(World p_i1775_1_, double p_i1775_2_, double p_i1775_4_, double p_i1775_6_) {
      super(p_i1775_1_, p_i1775_2_, p_i1775_4_, p_i1775_6_);
   }

   public void onUpdate() {
      super.onUpdate();
      if (this.worldObj.isRemote && this.dataWatcher.getWatchableObjectByte(16) == 1) {
         this.worldObj.spawnParticle("flame", this.posX, this.posY, this.posZ, 0.0, 0.0, 0.0);
      }
   }

   protected void onImpact(MovingObjectPosition mop) {
      if (mop.entityHit != null) {
         byte b0 = 15;
         mop.entityHit.attackEntityFrom(ModDamageSource.shrapnel, b0);
      }

      if (this.ticksExisted > 5) {
         if (!this.worldObj.isRemote) {
            this.setDead();
         }

         int b = this.dataWatcher.getWatchableObjectByte(16);
         if (b != 2 && b != 4) {
            if (this.dataWatcher.getWatchableObjectByte(16) == 3) {
               if (this.worldObj.getBlock(mop.blockX, mop.blockY + 1, mop.blockZ).isReplaceable(this.worldObj, mop.blockX, mop.blockY + 1, mop.blockZ)) {
                  this.worldObj.setBlock(mop.blockX, mop.blockY + 1, mop.blockZ, ModBlocks.mud_block);
               }
            } else {
               for (int i = 0; i < 5; i++) {
                  this.worldObj.spawnParticle("lava", this.posX, this.posY, this.posZ, 0.0, 0.0, 0.0);
               }
            }
         } else if (!this.worldObj.isRemote) {
            if (this.motionY < -0.2) {
               if (this.worldObj.getBlock(mop.blockX, mop.blockY + 1, mop.blockZ).isReplaceable(this.worldObj, mop.blockX, mop.blockY + 1, mop.blockZ)) {
                  this.worldObj.setBlock(mop.blockX, mop.blockY + 1, mop.blockZ, b == 2 ? ModBlocks.volcanic_lava_block : ModBlocks.rad_lava_block);
               }

               for (int x = mop.blockX - 1; x <= mop.blockX + 1; x++) {
                  for (int y = mop.blockY; y <= mop.blockY + 2; y++) {
                     for (int z = mop.blockZ - 1; z <= mop.blockZ + 1; z++) {
                        if (this.worldObj.getBlock(x, y, z) == Blocks.air) {
                           this.worldObj.setBlock(x, y, z, ModBlocks.gas_monoxide);
                        }
                     }
                  }
               }
            }

            if (this.motionY > 0.0) {
               ExplosionNT explosion = new ExplosionNT(this.worldObj, null, mop.blockX + 0.5, mop.blockY + 0.5, mop.blockZ + 0.5, 7.0F);
               explosion.addAttrib(ExplosionNT.ExAttrib.NODROP);
               explosion.addAttrib(b == 2 ? ExplosionNT.ExAttrib.LAVA_V : ExplosionNT.ExAttrib.LAVA_R);
               explosion.addAttrib(ExplosionNT.ExAttrib.NOSOUND);
               explosion.addAttrib(ExplosionNT.ExAttrib.ALLMOD);
               explosion.addAttrib(ExplosionNT.ExAttrib.NOHURT);
               explosion.explode();
            }
         }

         this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "random.fizz", 1.0F, 1.0F);
      }
   }

   public void setTrail(boolean b) {
      this.dataWatcher.updateObject(16, (byte)(b ? 1 : 0));
   }

   public void setVolcano(boolean b) {
      this.dataWatcher.updateObject(16, (byte)(b ? 2 : 0));
   }

   public void setWatz(boolean b) {
      this.dataWatcher.updateObject(16, (byte)(b ? 3 : 0));
   }

   public void setRadVolcano(boolean b) {
      this.dataWatcher.updateObject(16, (byte)(b ? 4 : 0));
   }

   public boolean writeToNBTOptional(NBTTagCompound nbt) {
      return false;
   }

   public void readEntityFromNBT(NBTTagCompound nbt) {
      super.readEntityFromNBT(nbt);
      this.setDead();
   }
}
