// 移植自 HBM: Space 1.0.27_X5645_H261: api/hbm/tile/IPropulsion.java（1:1，仅重写包名）
package com.hbm.hashup.space.api.tile;

import com.hbm.hashup.space.dim.orbit.OrbitalStation;
import java.util.List;
import net.minecraft.tileentity.TileEntity;

public interface IPropulsion {
   default void registerPropulsion() {
      OrbitalStation.addPropulsion(this);
   }

   default void unregisterPropulsion() {
      OrbitalStation.removePropulsion(this);
   }

   TileEntity getTileEntity();

   boolean canPerformBurn(int var1, double var2);

   void addErrors(List<String> var1);

   float getThrust();

   int startBurn();

   int endBurn();
}
