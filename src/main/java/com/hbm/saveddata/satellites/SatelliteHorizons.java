package com.hbm.saveddata.satellites;

import com.hbm.entity.projectile.EntityTom;
import com.hbm.items.ModItems;
import com.hbm.main.MainRegistry;
import com.hbm.saveddata.SatelliteSavedData;
import com.hbm.world.WorldUtil;
import java.util.Locale;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;

public class SatelliteHorizons extends SatelliteBase {
   public static final String CMD_FIRE = "fire";
   public static final String CMD_CANFIRE = "settarget";
   boolean used = false;

   @Override
   public String getType() {
      return "PAYLOAD_UNKNOWN";
   }

   @Override
   public IChatComponent[] getInfo(World world) {
      return new IChatComponent[]{
         new ChatComponentTranslation(ModItems.sat_gerald.getUnlocalizedName() + ".name", new Object[0]),
         this.used ? new ChatComponentTranslation("satellite.spent", new Object[0]) : new ChatComponentTranslation("satellite.ready", new Object[0])
      };
   }

   @Override
   public void onOrbit(World world, double x, double y, double z) {
      super.onOrbit(world, x, y, z);

      for (Object p : world.playerEntities) {
         ((EntityPlayer)p).triggerAchievement(MainRegistry.horizonsStart);
      }
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      nbt.setBoolean("used", this.used);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      this.used = nbt.getBoolean("used");
   }

   @Override
   public void onCommandImpl(World world, String... cmd) {
      if (cmd.length > 0) {
         if (cmd[0].equals("fire")) {
            this.theHorizons(world, this.targetX, this.targetZ);
         } else if (cmd[0].equals("settarget")) {
            this.tx = !this.used + "";
            this.tx = this.tx.toUpperCase(Locale.US);
         }
      }
   }

   @Override
   public void onCoordAction(World world, EntityPlayer player, int x, int y, int z) {
      this.setTarget(x, z);
      this.theHorizons(world, x, z);
   }

   public void theHorizons(World world, int x, int z) {
      if (!this.used) {
         this.used = true;
         SatelliteSavedData.getData(world).markDirty();
         EntityTom tom = new EntityTom(world);
         tom.setPosition(x + 0.5, 600.0, z + 0.5);
         IChunkProvider provider = world.getChunkProvider();
         provider.loadChunk(x >> 4, z >> 4);
         WorldUtil.loadAndSpawnEntityInWorld(tom);

         for (Object p : world.playerEntities) {
            ((EntityPlayer)p).triggerAchievement(MainRegistry.horizonsEnd);
         }

         if (!world.isRemote) {
            MinecraftServer.getServer().getConfigurationManager().sendChatMsg(new ChatComponentText(EnumChatFormatting.RED + "Horizons has been activated."));
         }
      }
   }
}
