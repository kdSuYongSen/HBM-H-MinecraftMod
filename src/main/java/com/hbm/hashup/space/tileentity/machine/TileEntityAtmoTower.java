// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/tileentity/machine/TileEntityAtmoTower.java（1:1，仅重写包名）
package com.hbm.hashup.space.tileentity.machine;

import com.hbm.inventory.fluid.Fluids;
import com.hbm.inventory.fluid.tank.FluidTank;
import com.hbm.tileentity.machine.TileEntityDeuteriumTower;
import com.hbm.hashup.space.content.SpaceFluids;

public class TileEntityAtmoTower extends TileEntityDeuteriumTower {
   public TileEntityAtmoTower() {
      this.tanks[0] = new FluidTank(SpaceFluids.EARTHAIR, 50000);
      this.tanks[1] = new FluidTank(SpaceFluids.NITROGEN, 5000);
   }

   @Override
   public long getMaxPower() {
      return 1000000L;
   }
}
