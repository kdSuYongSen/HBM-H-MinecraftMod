package com.hbm.saveddata.satellites;

import com.hbm.entity.logic.EntityDeathBlast;
import com.hbm.items.ModItems;
import com.hbm.items.special.ItemSatellite;
import java.util.Locale;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;

public class SatelliteDeathRay extends SatelliteBase {
   public static final String CMD_FIRE = "fire";
   public static final String CMD_CANFIRE = "canfire";
   public static final int CHARGE_TIME = 6000;
   public long lastShot;

   @Override
   public String getType() {
      return "ORBITAL_FUN_PLATFORM_:)";
   }

   @Override
   public IChatComponent[] getInfo(World world) {
      boolean canFire = this.lastShot + 6000L < world.getTotalWorldTime();
      int cooldown = (int)(this.lastShot + 6000L - world.getTotalWorldTime());
      return new IChatComponent[]{
         new ChatComponentTranslation(
            ModItems.satellite.getUnlocalizedName(new ItemStack(ModItems.satellite, 1, ItemSatellite.EnumSatType.DEATH_RAY.ordinal())) + ".name", new Object[0]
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
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      super.readFromNBT(nbt);
      this.lastShot = nbt.getLong("lastShot");
   }

   @Override
   public void onCommandImpl(World world, String... cmd) {
      if (cmd.length > 0) {
         if (cmd[0].equals("fire")) {
            this.deathBlast(world, this.targetX, this.targetZ);
         } else if (cmd[0].equals("canfire")) {
            this.tx = (this.lastShot + 6000L < world.getTotalWorldTime()) + "";
            this.tx = this.tx.toUpperCase(Locale.US);
         }
      }
   }

   @Override
   public void onCoordAction(World world, EntityPlayer player, int x, int y, int z) {
      this.setTarget(x, z);
      this.deathBlast(world, this.targetX, this.targetZ);
   }

   public void deathBlast(World world, int x, int z) {
      if (this.lastShot + 6000L < world.getTotalWorldTime()) {
         this.lastShot = world.getTotalWorldTime();
         this.markDirty();
         int y = world.getHeightValue(x, z);
         EntityDeathBlast blast = new EntityDeathBlast(world);
         blast.posX = x;
         blast.posY = y;
         blast.posZ = z;
         world.spawnEntityInWorld(blast);
      }
   }
}
