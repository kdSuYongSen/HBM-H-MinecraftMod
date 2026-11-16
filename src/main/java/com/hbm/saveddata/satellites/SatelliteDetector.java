package com.hbm.saveddata.satellites;

import api.hbm.redstoneoverradio.IRORInteractive;
import com.hbm.items.ModItems;
import com.hbm.items.special.ItemSatellite;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

public class SatelliteDetector extends SatelliteBase {
   public List<SatelliteDetector.RadiationBurst> cachedResults = new ArrayList<>();
   public static final String CMD_SURVEY = "survey";
   public static final String CMD_COUNT = "count";
   public static final String CMD_GETTYPE = "gettype";
   public static final String CMD_GETPOSITION = "getposition";
   public static List<SatelliteDetector.RadiationBurst> bursts = new ArrayList<>();
   public static final int DURATION_LOW = 300;
   public static final int DURATION_MEDIUM = 10;
   public static final int DURATION_HIGH = 1200;
   public static final double INACCURACY_LOW = 10000.0;
   public static final double INACCURACY_MEDIUM = 2500.0;
   public static final double INARRCURACY_HIGH = 500.0;

   @Override
   public String getType() {
      return "UWB_EMISSION_DETECTOR";
   }

   @Override
   public IChatComponent[] getInfo(World world) {
      return new IChatComponent[]{
         new ChatComponentTranslation(
            ModItems.satellite.getUnlocalizedName(new ItemStack(ModItems.satellite, 1, ItemSatellite.EnumSatType.DETECTOR.ordinal())) + ".name", new Object[0]
         )
      };
   }

   @Override
   public void onCommandImpl(World world, String... cmd) {
      if (cmd.length > 0) {
         if (cmd[0].equals("survey")) {
            this.cachedResults.clear();

            for (SatelliteDetector.RadiationBurst burst : bursts) {
               if (world.provider.dimensionId == burst.dimension) {
                  this.cachedResults.add(burst);
               }
            }
         }

         if (cmd[0].equals("count")) {
            this.tx = "" + this.cachedResults.size();
         } else if (cmd[0].equals("gettype") && cmd.length == 2) {
            SatelliteDetector.RadiationBurst burstx = this.getBurstFromIndex(cmd[1]);
            if (burstx == null) {
               this.tx = "";
            } else {
               this.tx = "" + burstx.intensity.name();
            }
         } else if (cmd[0].equals("getposition") && cmd.length == 2) {
            SatelliteDetector.RadiationBurst burstx = this.getBurstFromIndex(cmd[1]);
            if (burstx == null) {
               this.tx = "";
            } else {
               this.tx = burstx.x + ";" + burstx.z;
            }
         }
      }
   }

   public SatelliteDetector.RadiationBurst getBurstFromIndex(String cmd) {
      if (this.cachedResults.size() <= 0) {
         return null;
      } else {
         int index = IRORInteractive.parseInt(cmd, 1, this.cachedResults.size()) - 1;
         return this.cachedResults.get(index);
      }
   }

   public static void reportEvent(World world, int lifetime, SatelliteDetector.BurstIntensity intensity, double x, double z) {
      bursts.add(new SatelliteDetector.RadiationBurst(world, lifetime, intensity, (int)Math.floor(x), (int)Math.floor(z)));
   }

   public static void updateSystem(World world) {
      bursts.removeIf(b -> world.provider.dimensionId == b.dimension && world.getTotalWorldTime() > b.expiresOn);
   }

   public static enum BurstIntensity {
      LOW,
      MEDIUM,
      HIGH;
   }

   public static class RadiationBurst {
      public int dimension;
      public long expiresOn;
      public SatelliteDetector.BurstIntensity intensity;
      public int x;
      public int z;

      public RadiationBurst(World world, int lifetime, SatelliteDetector.BurstIntensity intensity, int x, int z) {
         this.dimension = world.provider.dimensionId;
         this.expiresOn = world.getTotalWorldTime() + lifetime;
         this.intensity = intensity;
         this.x = x;
         this.z = z;
         double inaccuracy = intensity == SatelliteDetector.BurstIntensity.LOW
            ? 10000.0
            : (intensity == SatelliteDetector.BurstIntensity.MEDIUM ? 2500.0 : 500.0);
         this.x = (int)(this.x + MathHelper.clamp_double(world.rand.nextGaussian(), -1.0, 1.0) * inaccuracy);
         this.z = (int)(this.z + MathHelper.clamp_double(world.rand.nextGaussian(), -1.0, 1.0) * inaccuracy);
      }
   }
}
