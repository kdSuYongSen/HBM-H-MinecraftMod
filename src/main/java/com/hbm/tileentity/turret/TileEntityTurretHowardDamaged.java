package com.hbm.tileentity.turret;

import com.hbm.config.WeaponConfig;
import com.hbm.handler.guncfg.GunDGKFactory;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.items.weapon.sedna.factory.XFactoryTurret;
import com.hbm.lib.ModDamageSource;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.util.EntityDamageUtil;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class TileEntityTurretHowardDamaged extends TileEntityTurretHoward {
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
   public double getDecetorRange() {
      return 16.0;
   }

   @Override
   public double getDecetorGrace() {
      return 5.0;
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
      if (this.tPos != null && this.timer % 4 == 0) {
         this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:turret.howard_fire", 4.0F, 0.7F + this.worldObj.rand.nextFloat() * 0.3F);
         this.cachedCasingConfig = GunDGKFactory.CASINGDGK;
         this.spawnCasing();
         if (this.worldObj.rand.nextInt(100) + 1 <= WeaponConfig.ciwsHitrate * 0.5) {
            EntityDamageUtil.attackEntityFromIgnoreIFrame(this.target, ModDamageSource.shrapnel, this.getBaseDamage() + this.worldObj.rand.nextInt(2));
         }

         Vec3 pos = this.getTurretPos();
         Vec3 vec = Vec3.createVectorHelper(this.getBarrelLength(), 0.0, 0.0);
         vec.rotateAroundZ((float)(-this.rotationPitch));
         vec.rotateAroundY((float)(-(this.rotationYaw + (Math.PI / 2))));
         Vec3 hOff = Vec3.createVectorHelper(0.0, 0.25, 0.0);
         hOff.rotateAroundZ((float)(-this.rotationPitch));
         hOff.rotateAroundY((float)(-(this.rotationYaw + (Math.PI / 2))));
         NBTTagCompound data = new NBTTagCompound();
         data.setString("type", "vanillaExt");
         data.setString("mode", "largeexplode");
         data.setFloat("size", 1.5F);
         data.setByte("count", (byte)1);
         PacketThreading.createAllAroundThreadedPacket(
            new AuxParticlePacketNT(data, pos.xCoord + vec.xCoord + hOff.xCoord, pos.yCoord + vec.yCoord + hOff.yCoord, pos.zCoord + vec.zCoord + hOff.zCoord),
            new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord, this.yCoord, this.zCoord, 50.0)
         );
      }
   }

   @Override
   public float getBaseDamage() {
      return XFactoryTurret.TURRET_METHUSALEM_DAMAGE.get();
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return null;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return null;
   }
}
