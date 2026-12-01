// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/saveddata/satellites/SatelliteDysonRelay.java（1:1，仅重写包名）
package com.hbm.hashup.space.saveddata.satellites;

public class SatelliteDysonRelay extends Satellite {
   @Override
   protected float[] getColor() {
      return new float[]{1.0F, 0.9F, 0.8F, 1.0F};
   }
}
