package com.hbm.entity.projectile;

import com.hbm.explosion.vanillant.ExplosionVNT;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.particle.helper.ExplosionCreator;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.init.Blocks;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.world.World;

public class EntityTorpedo extends EntityThrowable {
   public EntityTorpedo(World world) {
      super(world);
      this.ignoreFrustumCheck = true;
      this.isImmuneToFire = true;
   }

   public void onUpdate() {
      if (!this.worldObj.isRemote && this.ticksExisted == 1) {
         for (int i = 0; i < 15; i++) {
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "bf");
            PacketThreading.createAllAroundThreadedPacket(
               new AuxParticlePacketNT(
                  data,
                  this.posX + (this.rand.nextDouble() - 0.5) * 2.0,
                  this.posY + (this.rand.nextDouble() - 0.5) * 1.0,
                  this.posZ + (this.rand.nextDouble() - 0.5) * 2.0
               ),
               new TargetPoint(this.dimension, this.posX, this.posY, this.posZ, 150.0)
            );
         }
      }

      this.lastTickPosX = this.prevPosX = this.posX;
      this.lastTickPosY = this.prevPosY = this.posY;
      this.lastTickPosZ = this.prevPosZ = this.posZ;
      this.setPosition(this.posX + this.motionX, this.posY + this.motionY, this.posZ + this.motionZ);
      this.motionY -= 0.04;
      if (this.motionY < -2.5) {
         this.motionY = -2.5;
      }

      if (this.worldObj.getBlock((int)this.posX, (int)this.posY, (int)this.posZ) != Blocks.air && !this.worldObj.isRemote) {
         this.setDead();
         ExplosionCreator.composeEffectStandard(this.worldObj, this.posX, this.posY + 1.0, this.posZ);
         ExplosionVNT vnt = new ExplosionVNT(this.worldObj, this.posX, this.posY, this.posZ, 20.0F);
         vnt.makeStandard();
         vnt.explode();
      }
   }

   protected void onImpact(MovingObjectPosition p_70184_1_) {
   }

   @SideOnly(Side.CLIENT)
   public boolean isInRangeToRenderDist(double distance) {
      return distance < 25000.0;
   }
}
