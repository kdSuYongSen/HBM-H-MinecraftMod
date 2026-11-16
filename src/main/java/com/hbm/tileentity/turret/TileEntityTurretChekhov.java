package com.hbm.tileentity.turret;

import com.hbm.handler.CasingEjector;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.inventory.gui.GUITurretChekhov;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.factory.XFactory50;
import com.hbm.items.weapon.sedna.factory.XFactoryTurret;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class TileEntityTurretChekhov extends TileEntityTurretBaseNT {
   static List<Integer> configs = new ArrayList<>();
   int timer;
   protected static CasingEjector ejector = new CasingEjector().setMotion(-0.8, 0.8, 0.0).setAngleRange(0.1F, 0.1F);
   public float spin;
   public float lastSpin;
   private float accel;
   private boolean manual;

   @Override
   protected List<Integer> getAmmoList() {
      return configs;
   }

   @Override
   public String getName() {
      return "container.turretChekhov";
   }

   @Override
   public double getTurretElevation() {
      return 45.0;
   }

   @Override
   public long getMaxPower() {
      return 10000L;
   }

   @Override
   public double getBarrelLength() {
      return 3.5;
   }

   @Override
   public double getAcceptableInaccuracy() {
      return 15.0;
   }

   @Override
   public void updateFiringTick() {
      this.timer++;
      if (this.timer > 20 && this.timer % this.getDelay() == 0) {
         BulletConfig conf = this.getFirstConfigLoaded();
         if (conf != null) {
            this.cachedCasingConfig = conf.casing;
            this.spawnBullet(conf);
            this.conusmeAmmo(conf.ammo);
            this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:turret.chekhov_fire", 2.0F, 1.0F);
            Vec3 pos = this.getTurretPos();
            Vec3 vec = Vec3.createVectorHelper(this.getBarrelLength(), 0.0, 0.0);
            vec.rotateAroundZ((float)(-this.rotationPitch));
            vec.rotateAroundY((float)(-(this.rotationYaw + (Math.PI / 2))));
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "vanillaExt");
            data.setString("mode", "largeexplode");
            data.setFloat("size", 1.5F);
            data.setByte("count", (byte)1);
            PacketThreading.createAllAroundThreadedPacket(
               new AuxParticlePacketNT(data, pos.xCoord + vec.xCoord, pos.yCoord + vec.yCoord, pos.zCoord + vec.zCoord),
               new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord, this.yCoord, this.zCoord, 50.0)
            );
         }
      }
   }

   @Override
   public float getBaseDamage() {
      return XFactoryTurret.TURRET_CHEKHOV_DAMAGE.get();
   }

   @Override
   protected Vec3 getCasingSpawnPos() {
      Vec3 pos = this.getTurretPos();
      Vec3 vec = Vec3.createVectorHelper(-1.125, 0.125, 0.25);
      vec.rotateAroundZ((float)(-this.rotationPitch));
      vec.rotateAroundY((float)(-(this.rotationYaw + (Math.PI / 2))));
      return Vec3.createVectorHelper(pos.xCoord + vec.xCoord, pos.yCoord + vec.yCoord, pos.zCoord + vec.zCoord);
   }

   @Override
   protected CasingEjector getEjector() {
      return ejector;
   }

   public int getDelay() {
      return 2;
   }

   @Override
   public void updateEntity() {
      super.updateEntity();
      if (this.worldObj.isRemote) {
         if (this.tPos == null && !this.manual) {
            this.accel = Math.max(0.0F, this.accel -= 2.0F);
         } else {
            this.accel = Math.min(45.0F, this.accel += 2.0F);
         }

         this.manual = false;
         this.lastSpin = this.spin;
         this.spin = this.spin + this.accel;
         if (this.spin >= 360.0F) {
            this.spin -= 360.0F;
            this.lastSpin -= 360.0F;
         }
      } else if (this.tPos == null && !this.manual) {
         this.timer--;
         if (this.timer > 20) {
            this.timer = 20;
         }

         if (this.timer < 0) {
            this.timer = 0;
         }
      }
   }

   @Override
   public void manualSetup() {
      this.manual = true;
   }

   @Override
   public boolean usesCasings() {
      return true;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUITurretChekhov(player.inventory, this);
   }

   static {
      configs.add(XFactory50.bmg50_sp.id);
      configs.add(XFactory50.bmg50_fmj.id);
      configs.add(XFactory50.bmg50_jhp.id);
      configs.add(XFactory50.bmg50_ap.id);
      configs.add(XFactory50.bmg50_du.id);
   }
}
