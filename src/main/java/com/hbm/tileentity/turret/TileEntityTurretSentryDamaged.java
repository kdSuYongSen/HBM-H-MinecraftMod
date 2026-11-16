package com.hbm.tileentity.turret;

import com.hbm.handler.threading.PacketThreading;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.factory.XFactory9mm;
import com.hbm.items.weapon.sedna.factory.XFactoryTurret;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;

public class TileEntityTurretSentryDamaged extends TileEntityTurretSentry {
   @Override
   public boolean hasPower() {
      return true;
   }

   @Override
   public boolean isOn() {
      return true;
   }

   @Override
   public double getTurretYawSpeed() {
      return 3.0;
   }

   @Override
   public double getTurretPitchSpeed() {
      return 2.0;
   }

   @Override
   public boolean hasThermalVision() {
      return false;
   }

   @Override
   public boolean entityAcceptableTarget(Entity e) {
      return e instanceof EntityPlayer && ((EntityPlayer)e).capabilities.isCreativeMode ? false : e instanceof EntityLivingBase;
   }

   @Override
   public void updateFiringTick() {
      this.timer++;
      if (this.timer % 10 == 0) {
         BulletConfig conf = XFactory9mm.p9_fmj;
         if (conf != null) {
            Vec3 pos = this.getTurretPos();
            Vec3 vec = Vec3.createVectorHelper(0.0, 0.0, 0.0);
            Vec3 side = Vec3.createVectorHelper(0.0, 0.0, 0.0);
            this.cachedCasingConfig = conf.casing;
            if (this.shotSide) {
               this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:turret.sentry_fire", 2.0F, 1.0F);
               this.spawnBullet(conf);
               vec = Vec3.createVectorHelper(this.getBarrelLength(), 0.0, 0.0);
               vec.rotateAroundZ((float)(-this.rotationPitch));
               vec.rotateAroundY((float)(-(this.rotationYaw + (Math.PI / 2))));
               side = Vec3.createVectorHelper(0.125 * (this.shotSide ? 1 : -1), 0.0, 0.0);
               side.rotateAroundY((float)(-this.rotationYaw));
            } else {
               this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:turret.sentry_fire", 2.0F, 0.75F);
               if (this.usesCasings()) {
                  if (this.casingDelay() == 0) {
                     this.spawnCasing();
                  } else {
                     this.casingDelay = this.casingDelay();
                  }
               }
            }

            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "vanillaExt");
            data.setString("mode", "largeexplode");
            data.setFloat("size", 1.0F);
            data.setByte("count", (byte)1);
            PacketThreading.createAllAroundThreadedPacket(
               new AuxParticlePacketNT(data, pos.xCoord + vec.xCoord + side.xCoord, pos.yCoord + vec.yCoord, pos.zCoord + vec.zCoord + side.zCoord),
               new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord, this.yCoord, this.zCoord, 50.0)
            );
            if (this.shotSide) {
               this.didJustShootLeft = true;
            } else {
               this.didJustShootRight = true;
            }

            this.shotSide = !this.shotSide;
         }
      }
   }

   @Override
   public float getBaseDamage() {
      return XFactoryTurret.TURRET_EDWIN_DAMAGE.get();
   }
}
