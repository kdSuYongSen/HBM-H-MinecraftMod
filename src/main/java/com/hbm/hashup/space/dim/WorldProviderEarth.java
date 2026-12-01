// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/WorldProviderEarth.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim;

public class WorldProviderEarth extends WorldProviderCelestial {
   @Override
   public void registerWorldChunkManager() {
      this.worldChunkMgr = this.terrainType.getChunkManager(this.worldObj);
   }

   public String getDimensionName() {
      return "Overworld";
   }

   @Override
   public boolean hasLife() {
      return true;
   }

   @Override
   public boolean canRespawnHere() {
      return true;
   }

   @Override
   public void updateWeather() {
      super.updateWeather();
   }
}
