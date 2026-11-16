package com.hbm.tileentity.turret;

import com.hbm.entity.projectile.EntityBulletBaseMK4;
import com.hbm.inventory.gui.GUITurretRichard;
import com.hbm.items.weapon.sedna.BulletConfig;
import com.hbm.items.weapon.sedna.factory.XFactoryRocket;
import com.hbm.items.weapon.sedna.factory.XFactoryTurret;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class TileEntityTurretRichard extends TileEntityTurretBaseNT {
   static List<Integer> configs = new ArrayList<>();
   int timer;
   public int loaded;
   int reload;
   private boolean isTurretPacket = false;

   @Override
   protected List<Integer> getAmmoList() {
      return configs;
   }

   @Override
   public String getName() {
      return "container.turretRichard";
   }

   @Override
   public double getTurretDepression() {
      return 25.0;
   }

   @Override
   public double getTurretElevation() {
      return 25.0;
   }

   @Override
   public double getBarrelLength() {
      return 1.25;
   }

   @Override
   public long getMaxPower() {
      return 10000L;
   }

   @Override
   public double getDecetorGrace() {
      return 8.0;
   }

   @Override
   public double getDecetorRange() {
      return 64.0;
   }

   @Override
   public void updateEntity() {
      super.updateEntity();
      if (!this.worldObj.isRemote) {
         if (this.reload > 0) {
            this.reload--;
            if (this.reload == 0) {
               this.loaded = 17;
            }
         }

         if (this.loaded <= 0 && this.reload <= 0 && this.getFirstConfigLoaded() != null) {
            this.reload = 100;
         }

         if (this.getFirstConfigLoaded() == null) {
            this.loaded = 0;
         }

         this.isTurretPacket = true;
         this.networkPackNT(250);
         this.isTurretPacket = false;
      }
   }

   @Override
   public void serialize(ByteBuf buf) {
      if (this.isTurretPacket) {
         buf.writeBoolean(true);
         buf.writeInt(this.loaded);
      } else {
         buf.writeBoolean(false);
         super.serialize(buf);
      }
   }

   @Override
   public void deserialize(ByteBuf buf) {
      if (buf.readBoolean()) {
         this.loaded = buf.readInt();
      } else {
         super.deserialize(buf);
      }
   }

   @Override
   public void updateFiringTick() {
      if (this.reload <= 0) {
         this.timer++;
         if (this.timer > 0 && this.timer % 10 == 0) {
            BulletConfig conf = this.getFirstConfigLoaded();
            if (conf != null) {
               this.spawnBullet(conf);
               this.conusmeAmmo(conf.ammo);
               this.worldObj.playSoundEffect(this.xCoord, this.yCoord, this.zCoord, "hbm:turret.richard_fire", 2.0F, 1.0F);
               this.loaded--;
            } else {
               this.loaded = 0;
            }
         }
      }
   }

   @Override
   public float getBaseDamage() {
      return XFactoryTurret.TURRET_RICHARD_DAMAGE.get();
   }

   @Override
   public void spawnBullet(BulletConfig bullet) {
      Vec3 pos = this.getTurretPos();
      Vec3 vec = Vec3.createVectorHelper(this.getBarrelLength(), 0.0, 0.0);
      vec.rotateAroundZ((float)(-this.rotationPitch));
      vec.rotateAroundY((float)(-(this.rotationYaw + (Math.PI / 2))));
      EntityBulletBaseMK4 proj = new EntityBulletBaseMK4(
         this.worldObj, bullet, this.getBaseDamage(), bullet.spread, (float)this.rotationYaw, (float)this.rotationPitch
      );
      proj.setPositionAndRotation(pos.xCoord + vec.xCoord, pos.yCoord + vec.yCoord, pos.zCoord + vec.zCoord, proj.rotationYaw, proj.rotationPitch);
      proj.lockonTarget = this.target;
      this.worldObj.spawnEntityInWorld(proj);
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

   @SideOnly(Side.CLIENT)
   @Override
   public Object provideGUI(int ID, EntityPlayer player, World world, int x, int y, int z) {
      return new GUITurretRichard(player.inventory, this);
   }

   static {
      for (BulletConfig cfg : XFactoryRocket.rocket_ml) {
         configs.add(cfg.id);
      }
   }
}
