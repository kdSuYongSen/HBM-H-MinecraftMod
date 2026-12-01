// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/saveddata/satellites/SatelliteMapper.java（1:1，仅重写包名）
package com.hbm.hashup.space.saveddata.satellites;

public class SatelliteMapper extends Satellite {
   public SatelliteMapper() {
      this.ifaceAcs.add(Satellite.InterfaceActions.HAS_MAP);
      this.satIface = Satellite.Interfaces.SAT_PANEL;
   }

   @Override
   protected float[] getColor() {
      return new float[]{0.538F, 1.0F, 0.523F, 1.0F};
   }
}
