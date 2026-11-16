package com.hbm.saveddata.satellites;

import api.hbm.entity.IRadarDetectableNT;
import api.hbm.redstoneoverradio.IRORInteractive;
import com.hbm.items.ModItems;
import com.hbm.items.special.ItemSatellite;
import com.hbm.tileentity.machine.TileEntityMachineRadarNT;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.world.World;

public class SatelliteRadar extends SatelliteBase {
   public static final int MAX_SCAN_RANGE = 1000;
   public static IRadarDetectableNT.RadarScanParams scanParams = new IRadarDetectableNT.RadarScanParams(true, true, true, false);
   public static final String CMD_SURVEY = "survey";
   public static final String CMD_FILTER = "filter";
   public static final String CMD_COUNT = "count";
   public static final String CMD_GETTARGETID = "gettargetid";
   public static final String CMD_GETPOSITION = "getposition";
   public static final String CMD_GETNAME = "getname";
   public List<Entity> cachedRadarResults = new ArrayList<>();
   public List<Entity> filteredRadarResults = new ArrayList<>();

   @Override
   public String getType() {
      return "LEO_RADAR";
   }

   @Override
   public IChatComponent[] getInfo(World world) {
      return new IChatComponent[]{
         new ChatComponentTranslation(
            ModItems.satellite.getUnlocalizedName(new ItemStack(ModItems.satellite, 1, ItemSatellite.EnumSatType.RADAR.ordinal())) + ".name", new Object[0]
         )
      };
   }

   @Override
   public void onCommandImpl(World world, String... cmd) {
      if (cmd.length > 0) {
         if (cmd[0].equals("survey")) {
            this.cachedRadarResults.clear();

            for (Entity entity : TileEntityMachineRadarNT.matchingEntities) {
               if (entity.dimension == world.provider.dimensionId) {
                  int x = (int)Math.floor(entity.posX);
                  int z = (int)Math.floor(entity.posZ);
                  double dX = x - this.targetX;
                  double dZ = z - this.targetZ;
                  if (dX * dX + dZ * dZ <= 1000000.0) {
                     this.cachedRadarResults.add(entity);
                  }
               }
            }

            this.filteredRadarResults = new ArrayList<>(this.cachedRadarResults);
         } else if (cmd[0].equals("filter") && cmd.length == 2) {
            this.filteredRadarResults.clear();
            String filter = cmd[1].toLowerCase(Locale.US);

            for (Entity entityx : this.cachedRadarResults) {
               if (!entityx.isDead) {
                  String classname = entityx.getClass().getSimpleName().toLowerCase(Locale.US);
                  if (classname.contains(filter)) {
                     this.filteredRadarResults.add(entityx);
                  }
               }
            }
         } else if (cmd[0].equals("count")) {
            this.tx = "" + this.filteredRadarResults.size();
         } else if (cmd[0].equals("gettargetid") && cmd.length == 2) {
            Entity target = this.getTargetFromIndex(cmd[1]);
            if (target == null) {
               this.tx = "";
            } else {
               this.tx = "" + target.getEntityId();
            }
         } else if (cmd[0].equals("getposition") && cmd.length == 2) {
            Entity target = this.getTargetFromIndex(cmd[1]);
            if (target == null) {
               this.tx = "";
            } else {
               this.tx = (int)Math.floor(target.posX) + ";" + (int)Math.floor(target.posY) + ";" + (int)Math.floor(target.posZ);
            }
         } else if (cmd[0].equals("getname") && cmd.length == 2) {
            Entity target = this.getTargetFromIndex(cmd[1]);
            if (target == null) {
               this.tx = "";
            } else {
               this.tx = target.getClass().getSimpleName().toLowerCase(Locale.US);
            }
         }
      }
   }

   public Entity getTargetFromIndex(String cmd) {
      if (this.filteredRadarResults.size() <= 0) {
         return null;
      } else {
         int index = IRORInteractive.parseInt(cmd, 1, this.filteredRadarResults.size()) - 1;
         Entity target = this.filteredRadarResults.get(index);
         return target.isDead ? null : target;
      }
   }
}
