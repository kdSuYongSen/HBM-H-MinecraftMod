package com.hbm.saveddata.satellites;

import com.hbm.handler.pollution.PollutionHandler;
import com.hbm.items.ModItems;
import com.hbm.items.special.ItemSatellite;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;

public class SatelliteMapper extends SatelliteBase {
   public static final String CMD_TARGET_LOADED = "targetloaded";
   public static final String CMD_GETSMOG = "getsmog";
   public static final String CMD_SPOT_PLAYER = "spotplayers";
   public static final String CMD_FIND_PLAYER = "findplayer";
   public static final int SPOT_PLAYER_MAX_RANGE = 250;

   @Override
   public String getType() {
      return "NOT_A_SPY_SATELLITE_:)";
   }

   @Override
   public IChatComponent[] getInfo(World world) {
      return new IChatComponent[]{
         new ChatComponentTranslation(
            ModItems.satellite.getUnlocalizedName(new ItemStack(ModItems.satellite, 1, ItemSatellite.EnumSatType.SPY.ordinal())) + ".name", new Object[0]
         )
      };
   }

   @Override
   public void onCommandImpl(World world, String... cmd) {
      if (cmd.length > 0) {
         if (cmd[0].equals("targetloaded")) {
            this.tx = "" + world.getChunkProvider().chunkExists(this.targetX >> 4, this.targetZ >> 4);
            this.tx = this.tx.toUpperCase(Locale.US);
         } else if (cmd[0].equals("getsmog")) {
            PollutionHandler.PollutionData data = PollutionHandler.getPollutionData(world, this.targetX, 255, this.targetZ);
            if (data != null) {
               float soot = data.pollution[PollutionHandler.PollutionType.SOOT.ordinal()];
               this.tx = "" + (int)Math.ceil(soot);
            }
         } else if (cmd[0].equals("spotplayers")) {
            List<String> names = new ArrayList<>();

            for (Object o : world.playerEntities) {
               EntityPlayer player = (EntityPlayer)o;
               int x = (int)Math.floor(player.posX);
               int z = (int)Math.floor(player.posZ);
               double dX = x - this.targetX;
               double dZ = z - this.targetZ;
               if (dX * dX + dZ * dZ <= 62500.0) {
                  int height = world.getHeightValue(x, z);
                  if (height < player.posY + 2.0) {
                     names.add(player.getCommandSenderName());
                  }
               }
            }

            if (names.isEmpty()) {
               this.tx = "NONE";
            } else {
               this.tx = String.join(";", names);
            }
         } else if (cmd[0].equals("findplayer") && cmd.length == 2) {
            String lookingFor = cmd[1].toLowerCase(Locale.US);

            for (Object ox : world.playerEntities) {
               EntityPlayer player = (EntityPlayer)ox;
               int x = (int)Math.floor(player.posX);
               int z = (int)Math.floor(player.posZ);
               double dX = x - this.targetX;
               double dZ = z - this.targetZ;
               if (dX * dX + dZ * dZ <= 62500.0 && player.getCommandSenderName().toLowerCase(Locale.US).equals(lookingFor)) {
                  int height = world.getHeightValue(x, z);
                  if (height < player.posY + 2.0) {
                     this.tx = x + ";" + z;
                     return;
                  }
               }
            }

            this.tx = "NOT FOUND";
         }
      }
   }
}
