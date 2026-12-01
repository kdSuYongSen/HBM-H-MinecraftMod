// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/saveddata/satellites/SatelliteScanner.java（1:1，仅重写包名）
package com.hbm.hashup.space.saveddata.satellites;

public class SatelliteScanner extends Satellite {
   public SatelliteScanner() {
      this.ifaceAcs.add(Satellite.InterfaceActions.HAS_ORES);
      this.satIface = Satellite.Interfaces.SAT_PANEL;
   }

   @Override
   protected float[] getColor() {
      return new float[]{0.544F, 0.68F, 1.0F, 1.0F};
   }
}
