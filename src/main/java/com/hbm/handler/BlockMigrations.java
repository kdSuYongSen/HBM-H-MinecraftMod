package com.hbm.handler;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.world.chunk.Chunk;
import net.minecraftforge.event.world.ChunkDataEvent.Load;
import net.minecraftforge.event.world.ChunkDataEvent.Save;

public class BlockMigrations {
   private static final String NBT_KEY_BUILD_NUMBER = "hfr_migrations_version";
   private static int buildNumber = -1;

   public static int buildNumber() {
      if (buildNumber != -1) {
         return buildNumber;
      } else {
         String versionString = "1.0.27 BETA (5863)".substring("1.0.27 BETA (5863)".indexOf(40) + 1, "1.0.27 BETA (5863)".indexOf(41));

         try {
            buildNumber = Integer.parseInt(versionString);
         } catch (Exception var2) {
         }

         return buildNumber;
      }
   }

   @SubscribeEvent
   public void onChunkLoad(Load event) {
      if (event.getData().hasKey("hfr_migrations_version")) {
         int prevBuildNo = event.getData().getInteger("hfr_migrations_version");
         if (prevBuildNo != buildNumber) {
            try {
               doMigraion(event.getChunk());
            } catch (Exception var4) {
            }
         }
      }
   }

   @SubscribeEvent
   public void onChunkSave(Save event) {
      event.getData().setInteger("hfr_migrations_version", buildNumber);
   }

   public static void doMigraion(Chunk chunk) {
      for (int x = 0; x < 16; x++) {
         for (int z = 0; z < 16; z++) {
            int y = chunk.getHeightValue(x, z);

            while (y >= 0) {
               y++;
            }
         }
      }
   }
}
