// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/saveddata/satellites/SatelliteRadar.java（1:1，仅重写包名）
package com.hbm.hashup.space.saveddata.satellites;

public class SatelliteRadar extends Satellite {
   public SatelliteRadar() {
      this.ifaceAcs.add(Satellite.InterfaceActions.HAS_MAP);
      this.ifaceAcs.add(Satellite.InterfaceActions.HAS_RADAR);
      this.satIface = Satellite.Interfaces.SAT_PANEL;
   }

   @Override
   protected float[] getColor() {
      return new float[]{0.134F, 1.0F, 0.134F, 1.0F};
   }
}
