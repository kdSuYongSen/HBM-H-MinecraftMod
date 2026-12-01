// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/saveddata/satellites/SatelliteMiner.java（1:1，仅重写包名）
package com.hbm.hashup.space.saveddata.satellites;

import java.util.HashMap;
import net.minecraft.item.Item;
import net.minecraft.nbt.NBTTagCompound;

public class SatelliteMiner extends Satellite {
   private static final HashMap<Class<? extends SatelliteMiner>, String> CARGO = new HashMap<>();
   public long lastOp;

   public SatelliteMiner() {
      this.satIface = Satellite.Interfaces.NONE;
   }

   @Override
   public void writeToNBT(NBTTagCompound nbt) {
      nbt.setLong("lastOp", this.lastOp);
   }

   @Override
   public void readFromNBT(NBTTagCompound nbt) {
      this.lastOp = nbt.getLong("lastOp");
   }

   public static void registerCargo(Class<? extends SatelliteMiner> minerSatelliteClass, String cargo) {
      CARGO.put(minerSatelliteClass, cargo);
   }

   public String getCargo() {
      return CARGO.get(this.getClass());
   }

   public static String getCargoForItem(Item satelliteItem) {
      Class<? extends Satellite> satelliteClass = itemToClass.getOrDefault(satelliteItem, null);
      return satelliteClass != null ? CARGO.getOrDefault(satelliteClass, null) : null;
   }

   @Override
   protected float[] getColor() {
      return new float[]{0.0F, 0.0F, 0.0F, 0.0F};
   }

   static {
      registerCargo(SatelliteMiner.class, "POOL_SAT_MINER");
   }
}
