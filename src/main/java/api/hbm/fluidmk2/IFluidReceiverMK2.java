package api.hbm.fluidmk2;

import api.hbm.energymk2.IEnergyReceiverMK2;
import com.hbm.inventory.fluid.FluidType;

public interface IFluidReceiverMK2 extends IFluidUserMK2 {
   long transferFluid(FluidType var1, int var2, long var3);

   default long getReceiverSpeed(FluidType type, int pressure) {
      return 1000000000L;
   }

   long getDemand(FluidType var1, int var2);

   default int[] getReceivingPressureRange(FluidType type) {
      return DEFAULT_PRESSURE_RANGE;
   }

   default IEnergyReceiverMK2.ConnectionPriority getFluidPriority() {
      return IEnergyReceiverMK2.ConnectionPriority.NORMAL;
   }
}
