// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/saveddata/SatelliteSavedData.java（1:1，仅重写包名）
package com.hbm.hashup.space.saveddata;

import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.orbit.OrbitalStation;
import com.hbm.hashup.space.saveddata.satellites.Satellite;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.HashMap;
import java.util.Map.Entry;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraftforge.common.DimensionManager;

public class SpaceSatelliteSavedData extends WorldSavedData {
   public final HashMap<Integer, Satellite> sats = new HashMap<>();
   public static HashMap<Integer, Satellite> clientSats = new HashMap<>();

   public SpaceSatelliteSavedData(String name) {
      super(name);
   }

   public SpaceSatelliteSavedData() {
      super("satellites");
      this.markDirty();
   }

   public boolean isFreqTaken(int freq) {
      return this.getSatFromFreq(freq) != null;
   }

   public Satellite getSatFromFreq(int freq) {
      return this.sats.get(freq);
   }

   public void readFromNBT(NBTTagCompound nbt) {
      int satCount = nbt.getInteger("satCount");

      for (int i = 0; i < satCount; i++) {
         Satellite sat = Satellite.create(nbt.getInteger("sat_id_" + i));
         sat.readFromNBT((NBTTagCompound)nbt.getTag("sat_data_" + i));
         int freq = nbt.getInteger("sat_freq_" + i);
         this.sats.put(freq, sat);
      }
   }

   public void writeToNBT(NBTTagCompound nbt) {
      nbt.setInteger("satCount", this.sats.size());
      int i = 0;

      for (Entry<Integer, Satellite> struct : this.sats.entrySet()) {
         NBTTagCompound data = new NBTTagCompound();
         struct.getValue().writeToNBT(data);
         nbt.setInteger("sat_id_" + i, struct.getValue().getID());
         nbt.setTag("sat_data_" + i, data);
         nbt.setInteger("sat_freq_" + i, struct.getKey());
         i++;
      }
   }

   @Deprecated
   public static SpaceSatelliteSavedData getData(World worldObj) {
      SpaceSatelliteSavedData data = (SpaceSatelliteSavedData)worldObj.perWorldStorage.loadData(SpaceSatelliteSavedData.class, "satellites");
      if (data == null) {
         worldObj.perWorldStorage.setData("satellites", new SpaceSatelliteSavedData());
         data = (SpaceSatelliteSavedData)worldObj.perWorldStorage.loadData(SpaceSatelliteSavedData.class, "satellites");
      }

      return data;
   }

   public static SpaceSatelliteSavedData getData(World worldObj, int x, int z) {
      if (!worldObj.isRemote && CelestialBody.inOrbit(worldObj)) {
         int targetDimensionId = OrbitalStation.getStationFromPosition(x, z).orbiting.dimensionId;
         World orbitingWorld = DimensionManager.getWorld(targetDimensionId);
         if (orbitingWorld == null) {
            DimensionManager.initDimension(targetDimensionId);
            orbitingWorld = DimensionManager.getWorld(targetDimensionId);
         }

         if (orbitingWorld != null) {
            worldObj = orbitingWorld;
         }
      }

      return getData(worldObj);
   }

   @SideOnly(Side.CLIENT)
   public static void setClientSats(HashMap<Integer, Satellite> sats) {
      clientSats = sats;
   }

   @SideOnly(Side.CLIENT)
   public static HashMap<Integer, Satellite> getClientSats() {
      return clientSats;
   }
}
