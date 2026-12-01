// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/CelestialBodyWorldSavedData.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.WorldSavedData;

public class CelestialBodyWorldSavedData extends WorldSavedData {
   private static final String DATA_NAME = "CelestialBodyData";
   private WorldProviderCelestial provider;
   private long localTime;
   private boolean requiresLoad;
   private NBTTagCompound nbt;

   public CelestialBodyWorldSavedData(String name) {
      super(name);
   }

   public static CelestialBodyWorldSavedData get(WorldProviderCelestial provider) {
      CelestialBodyWorldSavedData result = (CelestialBodyWorldSavedData)provider.worldObj
         .perWorldStorage
         .loadData(CelestialBodyWorldSavedData.class, "CelestialBodyData");
      if (result == null) {
         provider.worldObj.perWorldStorage.setData("CelestialBodyData", new CelestialBodyWorldSavedData("CelestialBodyData"));
         result = (CelestialBodyWorldSavedData)provider.worldObj.perWorldStorage.loadData(CelestialBodyWorldSavedData.class, "CelestialBodyData");
      }

      if (result.requiresLoad) {
         result.requiresLoad = false;
         provider.readFromNBT(result.nbt);
      }

      result.provider = provider;
      return result;
   }

   public void readFromNBT(NBTTagCompound nbt) {
      this.localTime = nbt.getLong("time");
      this.nbt = nbt;
      this.requiresLoad = true;
   }

   public void writeToNBT(NBTTagCompound nbt) {
      nbt.setLong("time", this.localTime);
      this.provider.writeToNBT(nbt);
   }

   public long getLocalTime() {
      return this.localTime;
   }

   public void setLocalTime(long time) {
      this.localTime = time;
      this.markDirty();
   }
}
