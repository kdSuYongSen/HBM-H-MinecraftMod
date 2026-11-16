package com.hbm.tileentity.turret;

import com.hbm.config.WeaponConfig;
import com.hbm.handler.CasingEjector;
import com.hbm.handler.guncfg.GunDGKFactory;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.inventory.gui.GUITurretHoward;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.factory.XFactoryTurret;
import com.hbm.lib.ModDamageSource;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.particle.SpentCasing;
import com.hbm.util.EntityDamageUtil;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class TileEntityTurretHoward extends TileEntityTurretRadarCommandBase {
   static List<Integer> configs = new ArrayList<>();
   int loaded;
   int timer;
   public float spin;
   public float lastSpin;
   protected static CasingEjector ejector = new CasingEjector().setAngleRange(0.01F, 0.01F).setMotion(0.0, 0.0, -0.1);

   @Override
   protected List<Integer> getAmmoList() {
      return configs;
   }

   @Override
   public String getName() {
      return "container.turretHoward";
   }

   @Override
   public double getHeightOffset() {
      return 2.25;
   }

   @Override
   public double getDecetorGrace() {
      return 3.0;
   }

   @Override
   public double getTurretYawSpeed() {
      return 12.0;
   }

   @Override
   public double getTurretPitchSpeed() {
      return 8.0;
   }

   @Override
   public double getTurretElevation() {
      return 90.0;
   }

   @Override
   public double getTurretDepression() {
      return 50.0;
   }

   @Override
   public double getDecetorRange() {
      return 250.0;
   }

   @Override
   public double getBarrelLength() {
      return 3.25;
   }

   @Override
   public long getMaxPower() {
      return 50000L;
   }

   @Override
   public long getConsumption() {
      return 500L;
   }

   @Override
   public void updateEntity() {
      if (this.worldObj.isRemote) {
         this.lastSpin = this.spin;
         if (this.tPos != null) {
            this.spin += 45.0F;
         }

         if (this.spin >= 360.0F) {
            this.spin -= 360.0F;
            this.lastSpin -= 360.0F;
         }
      } else if (this.loaded <= 0) {
         BulletConfig conf = this.getFirstConfigLoaded();
         if (conf != null) {
            this.conusmeAmmo(conf.ammo);
            this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:turret.howard_reload", 4.0F, 1.0F);
            this.loaded = 100;
         }
      }

      super.updateEntity();
   }

   @Override
   public void updateFiringTick() {
      this.timer++;
      if (this.loaded > 0 && this.tPos != null) {
         SpentCasing cfg = GunDGKFactory.CASINGDGK;
         this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:turret.howard_fire", 4.0F, 0.9F + this.worldObj.rand.nextFloat() * 0.3F);
         this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:turret.howard_fire", 4.0F, 1.0F + this.worldObj.rand.nextFloat() * 0.3F);

         for (int i = 0; i < 2; i++) {
            this.cachedCasingConfig = cfg;
            this.spawnCasing();
         }

         if (this.timer % 2 == 0) {
            this.loaded--;
            if (this.worldObj.rand.nextInt(100) + 1 <= WeaponConfig.ciwsHitrate) {
               EntityDamageUtil.attackEntityFromIgnoreIFrame(this.target, ModDamageSource.shrapnel, this.getBaseDamage() + this.worldObj.rand.nextInt(2));
            }

            Vec3 pos = this.getTurretPos();
            Vec3 vec = Vec3.createVectorHelper(this.getBarrelLength(), 0.0, 0.0);
            vec.rotateAroundZ((float)(-this.rotationPitch));
            vec.rotateAroundY((float)(-(this.rotationYaw + (Math.PI / 2))));
            Vec3 hOff = Vec3.createVectorHelper(0.0, 0.25, 0.0);
            hOff.rotateAroundZ((float)(-this.rotationPitch));
            hOff.rotateAroundY((float)(-(this.rotationYaw + (Math.PI / 2))));

            for (int i = 0; i < 2; i++) {
               if (i == 1) {
                  hOff.xCoord *= -1.0;
                  hOff.yCoord *= -1.0;
                  hOff.zCoord *= -1.0;
               }

               NBTTagCompound data = new NBTTagCompound();
               data.setString("type", "vanillaExt");
               data.setString("mode", "largeexplode");
               data.setFloat("size", 1.5F);
               data.setByte("count", (byte)1);
               PacketThreading.createAllAroundThreadedPacket(
                  new AuxParticlePacketNT(
                     data, pos.xCoord + vec.xCoord + hOff.xCoord, pos.yCoord + vec.yCoord + hOff.yCoord, pos.zCoord + vec.zCoord + hOff.zCoord
                  ),
                  new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord, this.yCoord, this.zCoord, 50.0)
               );
            }
         }
      }
   }

   @Override
   public float getBaseDamage() {
      return XFactoryTurret.TURRET_HOWARD_DAMAGE.get();
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.loaded = nbt.getInteger("loaded");
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setInteger("loaded", this.loaded);
   }

   @Override
   protected Vec3 getCasingSpawnPos() {
      Vec3 pos = this.getTurretPos();
      Vec3 vec = Vec3.createVectorHelper(-0.875, 0.2, -0.125);
      vec.rotateAroundZ((float)(-this.rotationPitch));
      vec.rotateAroundY((float)(-(this.rotationYaw + (Math.PI / 2))));
      return Vec3.createVectorHelper(pos.xCoord + vec.xCoord, pos.yCoord + vec.yCoord, pos.zCoord + vec.zCoord);
   }

   @Override
   protected CasingEjector getEjector() {
      return ejector.setMotion(0.4, 0.0, 0.0).setAngleRange(0.02F, 0.03F);
   }

   @Override
   public boolean usesCasings() {
      return true;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUITurretHoward(player.inventory, this);
   }

   static {
      configs.add(XFactoryTurret.dgk_normal.id);
   }
}
