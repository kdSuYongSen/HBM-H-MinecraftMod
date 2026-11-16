package com.hbm.tileentity.turret;

import com.hbm.handler.threading.PacketThreading;
import com.hbm.inventory.gui.GUITurretTauon;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.factory.XFactoryAccelerator;
import com.hbm.items.weapon.sedna.factory.XFactoryTurret;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.util.DamageResistanceHandler;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class TileEntityTurretTauon extends TileEntityTurretBaseNT {
   static List<Integer> configs = new ArrayList<>();
   int timer;
   public int beam;
   public float spin;
   public float lastSpin;
   public double lastDist;
   private boolean shot = false;

   @Override
   protected List<Integer> getAmmoList() {
      return configs;
   }

   @Override
   public String getName() {
      return "container.turretTauon";
   }

   @Override
   public double getDecetorGrace() {
      return 3.0;
   }

   @Override
   public double getTurretYawSpeed() {
      return 9.0;
   }

   @Override
   public double getTurretPitchSpeed() {
      return 6.0;
   }

   @Override
   public double getTurretElevation() {
      return 35.0;
   }

   @Override
   public double getTurretDepression() {
      return 35.0;
   }

   @Override
   public double getDecetorRange() {
      return 128.0;
   }

   @Override
   public double getBarrelLength() {
      return 1.9375;
   }

   @Override
   public long getMaxPower() {
      return 100000L;
   }

   @Override
   public long getConsumption() {
      return 1000L;
   }

   @Override
   public void updateEntity() {
      if (this.worldObj.isRemote) {
         if (this.tPos != null) {
            Vec3 pos = this.getTurretPos();
            double length = Vec3.createVectorHelper(this.tPos.xCoord - pos.xCoord, this.tPos.yCoord - pos.yCoord, this.tPos.zCoord - pos.zCoord).lengthVector();
            this.lastDist = length;
         }

         if (this.beam > 0) {
            this.beam--;
         }

         this.lastSpin = this.spin;
         if (this.tPos != null) {
            this.spin += 45.0F;
         }

         if (this.spin >= 360.0F) {
            this.spin -= 360.0F;
            this.lastSpin -= 360.0F;
         }
      }

      super.updateEntity();
   }

   @Override
   public void updateFiringTick() {
      this.timer++;
      if (this.timer % 5 == 0) {
         BulletConfig conf = this.getFirstConfigLoaded();
         if (conf != null && this.target != null) {
            this.target
               .attackEntityFrom(
                  BulletConfig.getDamage(null, null, DamageResistanceHandler.DamageClass.SUBATOMIC),
                  this.getBaseDamage() * (1.0F + this.worldObj.rand.nextFloat() / 3.0F)
               );
            this.conusmeAmmo(conf.ammo);
            this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:weapon.tauShoot", 4.0F, 0.9F + this.worldObj.rand.nextFloat() * 0.3F);
            this.shot = true;
            this.networkPackNT(250);
            this.shot = false;
            Vec3 pos = this.getTurretPos();
            Vec3 vec = Vec3.createVectorHelper(this.getBarrelLength(), 0.0, 0.0);
            vec.rotateAroundZ((float)(-this.rotationPitch));
            vec.rotateAroundY((float)(-(this.rotationYaw + (Math.PI / 2))));
            NBTTagCompound dPart = new NBTTagCompound();
            dPart.setString("type", "tau");
            dPart.setByte("count", (byte)5);
            PacketThreading.createAllAroundThreadedPacket(
               new AuxParticlePacketNT(dPart, pos.xCoord + vec.xCoord, pos.yCoord + vec.yCoord, pos.zCoord + vec.zCoord),
               new TargetPoint(this.worldObj.provider.dimensionId, this.xCoord, this.yCoord, this.zCoord, 50.0)
            );
         }
      }
   }

   @Override
   public float getBaseDamage() {
      return XFactoryTurret.TURRET_TAUON_DAMAGE.get();
   }

   @Override
   public void serialize(ByteBuf buf) {
      if (this.shot) {
         buf.writeBoolean(true);
      } else {
         buf.writeBoolean(false);
         super.serialize(buf);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      boolean shot = buf.readBoolean();
      if (shot) {
         this.beam = 3;
      } else {
         super.deserialize(buf);
      }
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUITurretTauon(player.inventory, this);
   }

   static {
      configs.add(XFactoryAccelerator.tau_uranium.id);
   }
}
