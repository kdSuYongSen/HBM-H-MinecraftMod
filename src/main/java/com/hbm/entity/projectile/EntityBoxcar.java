package com.hbm.entity.projectile;

import com.hbm.blocks.ModBlocks;
import com.hbm.explosion.ExplosionLarge;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.lib.ModDamageSource;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityBoxcar extends EntityThrowable {
   public EntityBoxcar(World p_i1582_1_) {
      super(p_i1582_1_);
      this.ignoreFrustumCheck = true;
      this.isImmuneToFire = true;
   }

   public void onUpdate() {
      if (!this.worldObj.isRemote && this.ticksExisted == 1) {
         for (int i = 0; i < 50; i++) {
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "bf");
            PacketThreading.createAllAroundThreadedPacket(
               new AuxParticlePacketNT(
                  data,
                  this.posX + (this.rand.nextDouble() - 0.5) * 3.0,
                  this.posY + (this.rand.nextDouble() - 0.5) * 15.0,
                  this.posZ + (this.rand.nextDouble() - 0.5) * 3.0
               ),
               new TargetPoint(this.dimension, this.posX, this.posY, this.posZ, 150.0)
            );
         }
      }

      this.lastTickPosX = this.prevPosX = this.posX;
      this.lastTickPosY = this.prevPosY = this.posY;
      this.lastTickPosZ = this.prevPosZ = this.posZ;
      this.setPosition(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
      this.motionY -= 0.03;
      if (this.motionY < -1.5) {
         this.motionY = -1.5;
      }

      if (this.worldObj.getBlock((int)this.posX, (int)this.posY, (int)this.posZ) != Blocks.air) {
         this.worldObj.playSoundEffect(this.posX, this.posY, this.posZ, "hbm:weapon.trainImpact", 100.0F, 1.0F);
         this.setDead();
         ExplosionLarge.spawnShock(this.worldObj, this.posX, this.posY + 1.0, this.posZ, 24, 3.0);
         ExplosionLarge.spawnShock(this.worldObj, this.posX, this.posY + 1.0, this.posZ, 24, 2.5);
         ExplosionLarge.spawnShock(this.worldObj, this.posX, this.posY + 1.0, this.posZ, 24, 2.0);

         for (Entity e : this.worldObj
            .getEntitiesWithinAABBExcludingEntity(
               null, AxisAlignedBB.getBoundingBox(this.posX - 2.0, this.posY - 2.0, this.posZ - 2.0, this.posX + 2.0, this.posY + 2.0, this.posZ + 2.0)
            )) {
            e.attackEntityFrom(ModDamageSource.boxcar, 1000.0F);
         }

         if (!this.worldObj.isRemote) {
            this.worldObj.setBlock((int)Math.floor(this.posX), (int)Math.floor(this.posY + 0.5), (int)Math.floor(this.posZ), ModBlocks.boxcar);
         }
      }
   }

   protected void onImpact(MovingObjectPosition p_70184_1_) {
   }

   @SideOnly(Side.CLIENT)
   public boolean isInRangeToRenderDist(double distance) {
      return distance < 25000.0;
   }
}
