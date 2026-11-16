package com.hbm.entity.projectile;

import com.hbm.config.BombConfig;
import com.hbm.entity.effect.EntityMist;
import com.hbm.entity.logic.EntityNukeExplosionMK5;
import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.explosion.vanillant.standard.BlockAllocatorStandard;
import com.hbm.explosion.vanillant.standard.BlockMutatorFire;
import com.hbm.explosion.vanillant.standard.BlockProcessorStandard;
import com.hbm.explosion.vanillant.standard.EntityProcessorCrossSmooth;
import com.hbm.explosion.vanillant.standard.ExplosionEffectWeapon;
import com.hbm.explosion.vanillant.standard.PlayerProcessorStandard;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.inventory.fluid.Fluids;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MathHelper;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityBombletZeta extends EntityThrowable {
   public int type = 0;

   public EntityBombletZeta(World p_i1582_1_) {
      super(p_i1582_1_);
      this.ignoreFrustumCheck = true;
   }

   public void onUpdate() {
      this.lastTickPosX = this.prevPosX = this.posX;
      this.lastTickPosY = this.prevPosY = this.posY;
      this.lastTickPosZ = this.prevPosZ = this.posZ;
      this.setPosition(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
      this.motionX *= 0.99;
      this.motionZ *= 0.99;
      this.motionY -= 0.05;
      this.rotation();
      if (this.worldObj.getBlock((int)this.posX, (int)this.posY, (int)this.posZ) != Blocks.air && !this.worldObj.isRemote) {
         if (this.type == 0) {
            ExplosionVNT vnt = new ExplosionVNT(this.worldObj, this.posX + 0.5, this.posY + 1.5, this.posZ + 0.5, 4.0F);
            vnt.setBlockAllocator(new BlockAllocatorStandard());
            vnt.setBlockProcessor(new BlockProcessorStandard());
            vnt.setEntityProcessor(new EntityProcessorCrossSmooth(1.0, 100.0F));
            vnt.setPlayerProcessor(new PlayerProcessorStandard());
            vnt.setSFX(new ExplosionEffectWeapon(15, 3.5F, 1.25F));
            vnt.explode();
         }

         if (this.type == 1) {
            ExplosionVNT vnt = new ExplosionVNT(this.worldObj, this.posX + 0.5, this.posY + 1.5, this.posZ + 0.5, 4.0F);
            vnt.setBlockAllocator(new BlockAllocatorStandard());
            vnt.setBlockProcessor(new BlockProcessorStandard().withBlockEffect(new BlockMutatorFire()));
            vnt.setEntityProcessor(new EntityProcessorCrossSmooth(1.0, 100.0F));
            vnt.setPlayerProcessor(new PlayerProcessorStandard());
            vnt.setSFX(new ExplosionEffectWeapon(15, 5.0F, 1.75F));
            vnt.explode();
         }

         if (this.type == 2) {
            this.worldObj
               .playSoundEffect(
                  this.posX + 0.5, this.posY + 0.5, this.posZ + 0.5, "random.fizz", 5.0F, 2.6F + (this.rand.nextFloat() - this.rand.nextFloat()) * 0.8F
               );
            EntityMist mist = new EntityMist(this.worldObj);
            mist.setType(Fluids.CHLORINE);
            mist.setPosition(this.posX - this.motionX, this.posY - this.motionY, this.posZ - this.motionZ);
            mist.setArea(15.0F, 7.5F);
            this.worldObj.spawnEntityInWorld(mist);
         }

         if (this.type == 4) {
            this.worldObj
               .spawnEntityInWorld(EntityNukeExplosionMK5.statFac(this.worldObj, (int)(BombConfig.fatmanRadius * 1.5), this.posX, this.posY, this.posZ));
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "muke");
            if (this.rand.nextInt(100) == 0) {
               data.setBoolean("balefire", true);
            }

            PacketThreading.createAllAroundThreadedPacket(
               new AuxParticlePacketNT(data, this.posX, this.posY + 0.5, this.posZ), new TargetPoint(this.dimension, this.posX, this.posY, this.posZ, 250.0)
            );
            this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "hbm:weapon.mukeExplosion", 15.0F, 1.0F);
         }

         this.setDead();
      }
   }

   public void rotation() {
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

   protected void onImpact(MovingObjectPosition p_70184_1_) {
   }

   @SideOnly(Side.CLIENT)
   public boolean isInRangeToRenderDist(double distance) {
      return distance < 25000.0;
   }
}
