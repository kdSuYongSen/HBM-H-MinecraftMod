package com.hbm.saveddata.satellites;

import api.hbm.redstoneoverradio.IRORInteractive;
import com.hbm.entity.logic.EntityOrbitalLaser;
import com.hbm.items.ModItems;
import com.hbm.items.special.ItemSatellite;
import java.util.Locale;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;

public class SatellitePrecisionLaser extends SatelliteBase {
   public static final String CMD_FIRE = "fire";
   public static final String CMD_CANFIRE = "canfire";
   public static final String CMD_SETENTITYTARGET = "setentitytarget";
   public static final int MAX_TARGET_RANGE = 1000;
   public static final int CHARGE_TIME = 100;
   public long lastShot;
   public int targetedEntity = -1;

   @Override
   public String getType() {
      return "ORBITAL_TATOO_REMOVER";
   }

   @Override
   public IChatComponent[] getInfo(World world) {
      boolean canFire = this.lastShot + 100L < world.getTotalWorldTime();
      int cooldown = (int)(this.lastShot + 100L - world.getTotalWorldTime());
      return new IChatComponent[]{
         new ChatComponentTranslation(
            ModItems.satellite.getUnlocalizedName(new ItemStack(ModItems.satellite, 1, ItemSatellite.EnumSatType.PRECISION_LASER.ordinal())) + ".name",
            new Object[0]
         ),
         canFire
            ? new ChatComponentTranslation("satellite.ready", new Object[0])
            : new ChatComponentTranslation("satellite.cooldown", new Object[]{cooldown / 20 + "s"})
      };
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      super.writeToNBT(nbt);
      nbt.setLong("lastShot", this.lastShot);
      nbt.setInteger("targetedEntity", this.targetedEntity);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.lastShot = nbt.getLong("lastShot");
      this.targetedEntity = nbt.getInteger("targetedEntity");
   }

   @Override
   public void onCommandImpl(World world, String... cmd) {
      if (cmd.length > 0) {
         if (!cmd[0].equals("fire")) {
            if (cmd[0].equals("canfire")) {
               this.tx = (this.lastShot + 100L < world.getTotalWorldTime()) + "";
               this.tx = this.tx.toUpperCase(Locale.US);
            } else if (cmd[0].equals("setentitytarget") && cmd.length == 2) {
               this.targetedEntity = IRORInteractive.parseInt(cmd[1]);
            }
         } else {
            if (this.targetedEntity != -1) {
               Entity e = world.getEntityByID(this.targetedEntity);
               this.targetedEntity = -1;
               if (e == null || e.isDead) {
                  return;
               }

               int x = (int)Math.floor(e.posX);
               int z = (int)Math.floor(e.posZ);
               double dX = x - this.targetX;
               double dZ = z - this.targetZ;
               if (dX * dX + dZ * dZ <= 1000000.0) {
                  double offX = world.rand.nextDouble() * 0.05 - 0.025;
                  double offY = world.rand.nextDouble() * 0.05 - 0.025;
                  double offZ = world.rand.nextDouble() * 0.05 - 0.025;
                  this.deathBlast(world, e.posX + offX, e.posY + offY, e.posZ + offZ);
                  return;
               }
            }

            this.deathBlast(world, this.targetX, this.targetZ);
         }
      }
   }

   @Override
   public void onCoordAction(World world, EntityPlayer player, int x, int y, int z) {
      this.setTarget(x, z);
      this.deathBlast(world, this.targetX, this.targetZ);
   }

   public void deathBlast(World world, int x, int z) {
      int y = world.getHeightValue(x, z);
      this.deathBlast(world, x + 0.5, y, z + 0.5);
   }

   public void deathBlast(World world, double x, double y, double z) {
      if (this.lastShot + 100L < world.getTotalWorldTime()) {
         this.lastShot = world.getTotalWorldTime();
         this.markDirty();
         EntityOrbitalLaser blast = new EntityOrbitalLaser(world);
         blast.posX = x;
         blast.posY = y;
         blast.posZ = z;
         blast.explode();
         world.spawnEntityInWorld(blast);
      }
   }
}
