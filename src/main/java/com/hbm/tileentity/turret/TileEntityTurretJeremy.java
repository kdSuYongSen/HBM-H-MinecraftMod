package com.hbm.tileentity.turret;

import com.hbm.handler.threading.PacketThreading;
import com.hbm.inventory.gui.GUITurretJeremy;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.factory.XFactoryTurret;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.particle.helper.CasingCreator;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class TileEntityTurretJeremy extends TileEntityTurretBaseNT {
   static List<Integer> configs = new ArrayList<>();
   int timer;
   int reload;

   @Override
   protected List<Integer> getAmmoList() {
      return configs;
   }

   @Override
   public String getName() {
      return "container.turretJeremy";
   }

   @Override
   public double getDecetorGrace() {
      return 16.0;
   }

   @Override
   public double getTurretDepression() {
      return 45.0;
   }

   @Override
   public long getMaxPower() {
      return 10000L;
   }

   @Override
   public double getBarrelLength() {
      return 4.25;
   }

   @Override
   public double getDecetorRange() {
      return 80.0;
   }

   @Override
   public void updateEntity() {
      if (this.reload > 0) {
         this.reload--;
      }

      if (this.reload == 1) {
         this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:turret.jeremy_reload", 2.0F, 1.0F);
      }

      super.updateEntity();
   }

   @Override
   public void updateFiringTick() {
      this.timer++;
      if (this.timer % 40 == 0) {
         BulletConfig conf = this.getFirstConfigLoaded();
         if (conf != null) {
            this.cachedCasingConfig = conf.casing;
            this.spawnBullet(conf);
            this.conusmeAmmo(conf.ammo);
            this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:turret.jeremy_fire", 4.0F, 1.0F);
            Vec3 pos = this.getTurretPos();
            Vec3 vec = Vec3.createVectorHelper(this.getBarrelLength(), 0.0, 0.0);
            vec.rotateAroundZ((float)(-this.rotationPitch));
            vec.rotateAroundY((float)(-(this.rotationYaw + (Math.PI / 2))));
            this.reload = 20;
            NBTTagCompound data = new NBTTagCompound();
            data.setString("type", "vanillaExt");
            data.setString("mode", "largeexplode");
            data.setFloat("size", 0.0F);
            data.setByte("count", (byte)5);
            PacketThreading.createAllAroundThreadedPacket(
               new AuxParticlePacketNT(data, pos.xCoord + vec.xCoord, pos.yCoord + vec.yCoord, pos.zCoord + vec.zCoord),
               new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord, this.yCoord, this.zCoord, 50.0)
            );
         }
      }
   }

   @Override
   public float getBaseDamage() {
      return XFactoryTurret.TURRET_JEREMY_DAMAGE.get();
   }

   @Override
   protected void spawnCasing() {
      if (this.cachedCasingConfig != null) {
         Vec3 spawn = this.getCasingSpawnPos();
         float yaw = (float)Math.toDegrees(this.rotationYaw);
         float pitch = (float)(-Math.toDegrees(this.rotationPitch));
         CasingCreator.composeEffect(
            this.worldObj,
            spawn.xCoord,
            spawn.yCoord,
            spawn.zCoord,
            yaw,
            pitch,
            -0.2,
            -0.2,
            0.0,
            0.01,
            -5.0F,
            0.0F,
            this.cachedCasingConfig.getName(),
            true,
            100,
            0.5,
            20
         );
         this.cachedCasingConfig = null;
      }
   }

   @Override
   protected Vec3 getCasingSpawnPos() {
      Vec3 pos = this.getTurretPos();
      Vec3 vec = Vec3.createVectorHelper(-2.0, 0.0, 0.0);
      vec.rotateAroundZ((float)(-this.rotationPitch));
      vec.rotateAroundY((float)(-(this.rotationYaw + (Math.PI / 2))));
      return Vec3.createVectorHelper(pos.xCoord + vec.xCoord, pos.yCoord + vec.yCoord, pos.zCoord + vec.zCoord);
   }

   @Override
   public boolean usesCasings() {
      return true;
   }

   @Override
   public int casingDelay() {
      return 22;
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUITurretJeremy(player.inventory, this);
   }

   static {
      configs.add(XFactoryTurret.shell_normal.id);
      configs.add(XFactoryTurret.shell_explosive.id);
      configs.add(XFactoryTurret.shell_ap.id);
      configs.add(XFactoryTurret.shell_du.id);
      configs.add(XFactoryTurret.shell_w9.id);
   }
}
