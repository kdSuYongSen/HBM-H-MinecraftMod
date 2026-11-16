package com.hbm.saveddata.satellites;

import api.hbm.redstoneoverradio.IRORInteractive;
import com.hbm.items.ModItems;
import com.hbm.items.special.ItemSatellite;
import com.hbm.util.fauxpointtwelve.DimPos;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;

public class SatelliteRayScan extends SatelliteBase {
   public List<SatelliteRayScan.RayEvent> cachedResults = new ArrayList<>();
   public static final int MAX_SCAN_RANGE = 250;
   public static final String CMD_SURVEY = "survey";
   public static final String CMD_COUNT = "count";
   public static final String CMD_GETINFO = "getinfo";
   public static final String CMD_GETPOSITION = "getposition";
   public static LinkedHashMap<DimPos, SatelliteRayScan.RayEvent> rayEvent = new LinkedHashMap<>();

   @Override
   public String getType() {
      return "NB_RAY_SCANNER";
   }

   @Override
   public IChatComponent[] getInfo(World world) {
      return new IChatComponent[]{
         new ChatComponentTranslation(
            ModItems.satellite.getUnlocalizedName(new ItemStack(ModItems.satellite, 1, ItemSatellite.EnumSatType.RAY_SCAN.ordinal())) + ".name", new Object[0]
         )
      };
   }

   @Override
   public void onCommandImpl(World world, String... cmd) {
      if (cmd.length > 0) {
         if (cmd[0].equals("survey")) {
            this.cachedResults.clear();

            for (Entry<DimPos, SatelliteRayScan.RayEvent> entry : rayEvent.entrySet()) {
               DimPos pos = entry.getKey();
               SatelliteRayScan.RayEvent event = entry.getValue();
               if (pos.getDim() == world.provider.dimensionId) {
                  int dX = pos.getX() - this.targetX;
                  int dZ = pos.getZ() - this.targetZ;
                  if (dX * dX + dZ * dZ <= 62500) {
                     this.cachedResults.add(event);
                  }
               }
            }
         } else if (cmd[0].equals("count")) {
            this.tx = "" + this.cachedResults.size();
         } else if (cmd[0].equals("getinfo") && cmd.length == 2) {
            SatelliteRayScan.RayEvent event = this.getEventFromIndex(cmd[1]);
            if (event == null) {
               this.tx = "";
            } else {
               this.tx = "" + event.info;
            }
         } else if (cmd[0].equals("getposition") && cmd.length == 2) {
            SatelliteRayScan.RayEvent event = this.getEventFromIndex(cmd[1]);
            if (event == null) {
               this.tx = "";
            } else {
               this.tx = event.x + ";" + event.z;
            }
         }
      }
   }

   public SatelliteRayScan.RayEvent getEventFromIndex(String cmd) {
      if (this.cachedResults.size() <= 0) {
         return null;
      } else {
         int index = IRORInteractive.parseInt(cmd, 1, this.cachedResults.size()) - 1;
         return this.cachedResults.get(index);
      }
   }

   public static void reportEvent(World world, int x, int y, int z, String info, int lifetime) {
      rayEvent.put(new DimPos(x, y, z, world.provider.dimensionId), new SatelliteRayScan.RayEvent(world, lifetime, x, z, info));
   }

   public static void updateSystem(World world) {
      rayEvent.entrySet().removeIf(entry -> world.provider.dimensionId == entry.getKey().getDim() && world.getTotalWorldTime() > entry.getValue().expiresOn);
   }

   public static class RayEvent {
      public static final String INFO_ARC_FLASH = "ARC_FLASH";
      public static final String INFO_NUCLEAR = "NEUTRON_EMISSION";
      public static final String INFO_PARTICLE = "HIGH_ENERGY_PARTICLES";
      public static final String INFO_RADAR = "RADAR_WAVES";
      public static final String INFO_RADIO = "RADIO_WAVES";
      public long expiresOn;
      public String info;
      public int x;
      public int z;

      public RayEvent(World world, int lifetime, int x, int z, String info) {
         this.expiresOn = world.getTotalWorldTime() + lifetime;
         this.x = x;
         this.z = z;
         this.info = info;
      }
   }
}
