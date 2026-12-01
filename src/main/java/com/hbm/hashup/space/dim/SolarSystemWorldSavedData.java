// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/SolarSystemWorldSavedData.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim;

import com.hbm.hashup.space.config.SpaceConfig;
import com.hbm.hashup.space.dim.orbit.OrbitalStation;
import com.hbm.hashup.space.dim.trait.CelestialBodyTrait;
import java.util.HashMap;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraftforge.common.DimensionManager;

public class SolarSystemWorldSavedData extends WorldSavedData {
   private static final String DATA_NAME = "SolarSystemData";
   private Random rand = new Random();
   private HashMap<String, HashMap<Class<? extends CelestialBodyTrait>, CelestialBodyTrait>> traitMap = new HashMap<>();
   private HashMap<ChunkCoordIntPair, OrbitalStation> stations = new HashMap<>();
   public static HashMap<String, HashMap<Class<? extends CelestialBodyTrait>, CelestialBodyTrait>> clientTraits = new HashMap<>();

   public SolarSystemWorldSavedData(String name) {
      super(name);
   }

   public static SolarSystemWorldSavedData get() {
      return get(DimensionManager.getWorlds()[0]);
   }

   public static SolarSystemWorldSavedData get(World world) {
      SolarSystemWorldSavedData result = (SolarSystemWorldSavedData)world.mapStorage.loadData(SolarSystemWorldSavedData.class, "SolarSystemData");
      if (result == null) {
         world.mapStorage.setData("SolarSystemData", new SolarSystemWorldSavedData("SolarSystemData"));
         result = (SolarSystemWorldSavedData)world.mapStorage.loadData(SolarSystemWorldSavedData.class, "SolarSystemData");
      }

      return result;
   }

   public void readFromNBT(NBTTagCompound nbt) {
      for (CelestialBody body : CelestialBody.getAllBodies()) {
         if (nbt.hasKey("b_" + body.name)) {
            NBTTagCompound data = nbt.getCompoundTag("b_" + body.name);
            HashMap<Class<? extends CelestialBodyTrait>, CelestialBodyTrait> traits = new HashMap<>();

            for (Entry<String, Class<? extends CelestialBodyTrait>> entry : CelestialBodyTrait.traitMap.entrySet()) {
               if (data.hasKey(entry.getKey())) {
                  try {
                     CelestialBodyTrait trait = entry.getValue().newInstance();
                     trait.readFromNBT(data.getCompoundTag(entry.getKey()));
                     traits.put((Class<? extends CelestialBodyTrait>)trait.getClass(), trait);
                  } catch (Exception var17) {
                  }
               }
            }

            this.traitMap.put(body.name, traits);
         }
      }

      NBTTagList stationList = nbt.getTagList("stations", 10);

      for (int i = 0; i < stationList.tagCount(); i++) {
         NBTTagCompound stationTag = stationList.getCompoundTagAt(i);
         int x = stationTag.getInteger("x");
         int z = stationTag.getInteger("z");
         CelestialBody orbiting = CelestialBody.getBody(stationTag.getString("orbiting"));
         CelestialBody target = CelestialBody.getBody(stationTag.getString("target"));
         OrbitalStation.StationState state = OrbitalStation.StationState.values()[stationTag.getInteger("state")];
         int stateTimer = stationTag.getInteger("stateTimer");
         int maxStateTimer = stationTag.getInteger("maxStateTimer");
         boolean hasStation = stationTag.getBoolean("hasStation");
         String name = stationTag.getString("name");
         float gravityMultiplier = stationTag.hasKey("gravity") ? stationTag.getFloat("gravity") : 1.0F;
         ChunkCoordIntPair pos = new ChunkCoordIntPair(x, z);
         OrbitalStation station = new OrbitalStation(orbiting, x, z);
         station.target = target;
         station.state = state;
         station.stateTimer = stateTimer;
         station.maxStateTimer = maxStateTimer;
         station.hasStation = hasStation;
         station.name = name;
         station.gravityMultiplier = gravityMultiplier;
         this.stations.put(pos, station);
      }
   }

   public void writeToNBT(NBTTagCompound nbt) {
      for (Entry<String, HashMap<Class<? extends CelestialBodyTrait>, CelestialBodyTrait>> entry : this.traitMap.entrySet()) {
         NBTTagCompound data = new NBTTagCompound();

         for (CelestialBodyTrait trait : entry.getValue().values()) {
            String name = (String)CelestialBodyTrait.traitMap.inverse().get(trait.getClass());
            NBTTagCompound traitData = new NBTTagCompound();
            trait.writeToNBT(traitData);
            data.setTag(name, traitData);
         }

         nbt.setTag("b_" + entry.getKey(), data);
      }

      NBTTagList stationList = new NBTTagList();

      for (OrbitalStation station : this.stations.values()) {
         NBTTagCompound stationTag = new NBTTagCompound();
         stationTag.setInteger("x", station.dX);
         stationTag.setInteger("z", station.dZ);
         stationTag.setString("orbiting", station.orbiting.name);
         stationTag.setString("target", station.target.name);
         stationTag.setInteger("state", station.state.ordinal());
         stationTag.setInteger("stateTimer", station.stateTimer);
         stationTag.setInteger("maxStateTimer", station.maxStateTimer);
         stationTag.setBoolean("hasStation", station.hasStation);
         stationTag.setString("name", station.name);
         stationTag.setFloat("gravity", station.gravityMultiplier);
         stationList.appendTag(stationTag);
      }

      nbt.setTag("stations", stationList);
   }

   public void setTraits(String bodyName, CelestialBodyTrait... traits) {
      if (traits.length == 0) {
         this.clearTraits(bodyName);
      } else {
         HashMap<Class<? extends CelestialBodyTrait>, CelestialBodyTrait> newTraits = new HashMap<>();

         for (CelestialBodyTrait trait : traits) {
            newTraits.put((Class<? extends CelestialBodyTrait>)trait.getClass(), trait);
         }

         this.traitMap.put(bodyName, newTraits);
         this.markDirty();
      }
   }

   public void clearTraits(String bodyName) {
      this.traitMap.remove(bodyName);
      this.markDirty();
   }

   public HashMap<Class<? extends CelestialBodyTrait>, CelestialBodyTrait> getTraits(String bodyName) {
      return this.traitMap.get(bodyName);
   }

   public HashMap<ChunkCoordIntPair, OrbitalStation> getStations() {
      return this.stations;
   }

   public OrbitalStation getStationFromPosition(int x, int z) {
      ChunkCoordIntPair pos = new ChunkCoordIntPair(MathHelper.floor_float(x / 1024.0F), MathHelper.floor_float(z / 1024.0F));
      return this.stations.get(pos);
   }

   public ChunkCoordIntPair findFreeSpace() {
      int size = SpaceConfig.maxStationDistance / 1024;
      ChunkCoordIntPair pos = null;

      for (int i = 0; i < 512; i++) {
         pos = new ChunkCoordIntPair(this.rand.nextInt(size * 2) - size, this.rand.nextInt(size * 2) - size);
         if (!this.stations.containsKey(pos)) {
            return pos;
         }

         if (i > 256 && !this.stations.get(pos).hasStation) {
            return pos;
         }
      }

      return pos;
   }

   public OrbitalStation addStation(CelestialBody orbiting) {
      ChunkCoordIntPair pos = this.findFreeSpace();
      return this.addStation(pos.chunkXPos, pos.chunkZPos, orbiting);
   }

   public OrbitalStation addStation(int x, int z, CelestialBody orbiting) {
      ChunkCoordIntPair pos = new ChunkCoordIntPair(x, z);
      OrbitalStation station = this.stations.get(pos);
      if (station == null) {
         station = new OrbitalStation(orbiting, x, z);
         this.stations.put(pos, station);
      }

      this.markDirty();
      return station;
   }

   public void removeStation(OrbitalStation station) {
      this.removeStation(station.dX, station.dZ);
   }

   public void removeStation(int x, int z) {
      ChunkCoordIntPair pos = new ChunkCoordIntPair(x, z);
      OrbitalStation station = this.stations.get(pos);
      if (station != null && !station.hasStation) {
         this.stations.remove(pos);
      }
   }

   public static void updateClientTraits(HashMap<String, HashMap<Class<? extends CelestialBodyTrait>, CelestialBodyTrait>> traits) {
      clientTraits = traits;
      if (clientTraits == null) {
         clientTraits = new HashMap<>();
      }
   }

   public static HashMap<Class<? extends CelestialBodyTrait>, CelestialBodyTrait> getClientTraits(String bodyName) {
      return clientTraits.get(bodyName);
   }
}
