package api.hbm.fluidmk2;

import com.hbm.inventory.fluid.FluidType;

public interface IFluidProviderMK2 extends IFluidUserMK2 {
   void useUpFluid(FluidType var1, int var2, long var3);

   default long getProviderSpeed(FluidType type, int pressure) {
      return 1000000000L;
   }

   long getFluidAvailable(FluidType var1, int var2);

   default int[] getProvidingPressureRange(FluidType type) {
      return DEFAULT_PRESSURE_RANGE;
   }
}
