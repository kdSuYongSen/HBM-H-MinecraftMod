package com.hbm.tileentity.turret;

import com.hbm.handler.CasingEjector;
import com.hbm.handler.threading.PacketThreading;
import com.hbm.inventory.container.ContainerTurretBase;
import com.hbm.inventory.gui.GUITurretSentry;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.factory.XFactory9mm;
import com.hbm.items.weapon.sedna.factory.XFactoryTurret;
import com.hbm.lib.Library;
import com.hbm.packet.toclient.AuxParticlePacketNT;
import com.hbm.tileentity.IGUIProvider;
import com.hbm.tileentity.TilePort;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class TileEntityTurretSentry extends TileEntityTurretBaseNT implements IGUIProvider {
   protected boolean didJustShootLeft = false;
   protected boolean retractingLeft = false;
   public double barrelLeftPos = 0.0;
   public double lastBarrelLeftPos = 0.0;
   protected boolean didJustShootRight = false;
   protected boolean retractingRight = false;
   public double barrelRightPos = 0.0;
   public double lastBarrelRightPos = 0.0;
   static List<Integer> configs = new ArrayList<>();
   boolean shotSide = false;
   int timer;
   protected static CasingEjector ejector = new CasingEjector().setMotion(-0.3, 0.6, 0.0).setAngleRange(0.01F, 0.01F);

   @Override
   public TilePort.PortDef[] getPorts() {
      if (this.cachedPorts == null) {
         this.cachedPorts = new TilePort.PortDef[]{TilePort.PortDef.make(this.xCoord, this.yCoord, this.zCoord, Library.NEG_Y)};
      }

      return this.cachedPorts;
   }

   @Override
   protected List<Integer> getAmmoList() {
      return configs;
   }

   @Override
   public String getName() {
      return "container.turretSentry";
   }

   @Override
   public double getTurretDepression() {
      return 20.0;
   }

   @Override
   public double getTurretElevation() {
      return 20.0;
   }

   @Override
   public int getDecetorInterval() {
      return 10;
   }

   @Override
   public double getDecetorRange() {
      return 24.0;
   }

   @Override
   public double getDecetorGrace() {
      return 2.0;
   }

   @Override
   public long getMaxPower() {
      return 1000L;
   }

   @Override
   public long getConsumption() {
      return 5L;
   }

   @Override
   public double getBarrelLength() {
      return 1.25;
   }

   @Override
   public double getAcceptableInaccuracy() {
      return 15.0;
   }

   @Override
   public boolean hasThermalVision() {
      return false;
   }

   @Override
   public Vec3 getHorizontalOffset() {
      return Vec3.createVectorHelper(0.5, 0.0, 0.5);
   }

   @Override
   public void updateEntity() {
      if (this.worldObj.isRemote) {
         this.lastBarrelLeftPos = this.barrelLeftPos;
         this.lastBarrelRightPos = this.barrelRightPos;
         float retractSpeed = 0.5F;
         float pushSpeed = 0.25F;
         if (this.retractingLeft) {
            this.barrelLeftPos += retractSpeed;
            if (this.barrelLeftPos >= 1.0) {
               this.retractingLeft = false;
            }
         } else {
            this.barrelLeftPos -= pushSpeed;
            if (this.barrelLeftPos < 0.0) {
               this.barrelLeftPos = 0.0;
            }
         }

         if (this.retractingRight) {
            this.barrelRightPos += retractSpeed;
            if (this.barrelRightPos >= 1.0) {
               this.retractingRight = false;
            }
         } else {
            this.barrelRightPos -= pushSpeed;
            if (this.barrelRightPos < 0.0) {
               this.barrelRightPos = 0.0;
            }
         }
      }

      super.updateEntity();
   }

   @Override
   public void updateFiringTick() {
      this.timer++;
      if (this.timer % 10 == 0) {
         BulletConfig conf = this.getFirstConfigLoaded();
         if (conf != null) {
            this.cachedCasingConfig = conf.casing;
            this.spawnBullet(conf);
            this.conusmeAmmo(conf.ammo);
            this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:turret.sentry_fire", 2.0F, 1.0F);
            Vec3 pos = this.getTurretPos();
            Vec3 vec = Vec3.createVectorHelper(this.getBarrelLength(), 0.0, 0.0);
            vec.rotateAroundZ((float)(-this.rotationPitch));
            vec.rotateAroundY((float)(-(this.rotationYaw + (Math.PI / 2))));
            Vec3 side = Vec3.createVectorHelper(0.125 * (this.shotSide ? 1 : -1), 0.0, 0.0);
            side.rotateAroundY((float)(-this.rotationYaw));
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
      return XFactoryTurret.TURRET_BROWN_DAMAGE.get();
   }

   @Override
   protected Vec3 getCasingSpawnPos() {
      Vec3 pos = this.getTurretPos();
      Vec3 vec = Vec3.createVectorHelper(0.0, 0.25, -0.125);
      vec.rotateAroundZ((float)(-this.rotationPitch));
      vec.rotateAroundY((float)(-(this.rotationYaw + (Math.PI / 2))));
      return Vec3.createVectorHelper(pos.xCoord + vec.xCoord, pos.yCoord + vec.yCoord, pos.zCoord + vec.zCoord);
   }

   @Override
   protected CasingEjector getEjector() {
      return ejector.setMotion(0.2, 0.2, 0.0);
   }

   @Override
   public boolean usesCasings() {
      return true;
   }

   @Override
   protected void seekNewTarget() {
      Entity lastTarget = this.target;
      super.seekNewTarget();
      if (lastTarget != this.target && this.target != null) {
         this.worldObj.playSoundAtEntity(this.target, "hbm:turret.sentry_lockon", 2.0F, 1.5F);
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      super.serialize(buf);
      buf.writeBoolean(this.didJustShootLeft);
      buf.writeBoolean(this.didJustShootRight);
      this.didJustShootLeft = false;
      this.didJustShootRight = false;
   }

   @Override
   public void deserialize(ByteBuf buf) {
      super.deserialize(buf);
      this.retractingLeft = buf.readBoolean();
      this.retractingRight = buf.readBoolean();
   }

   @Override
   public Container provideContainer(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new ContainerTurretBase(player.inventory, this);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUITurretSentry(player.inventory, this);
   }

   static {
      configs.add(XFactory9mm.p9_sp.id);
      configs.add(XFactory9mm.p9_fmj.id);
      configs.add(XFactory9mm.p9_jhp.id);
      configs.add(XFactory9mm.p9_ap.id);
   }
}
