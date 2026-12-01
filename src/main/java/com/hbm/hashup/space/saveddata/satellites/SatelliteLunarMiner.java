// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/saveddata/satellites/SatelliteLunarMiner.java（1:1，仅重写包名）
package com.hbm.hashup.space.saveddata.satellites;

public class SatelliteLunarMiner extends SatelliteMiner {
   static {
      registerCargo(SatelliteLunarMiner.class, "POOL_SAT_LUNAR");
   }
}
