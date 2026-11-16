package api.hbm.fluidmk2;

import com.hbm.inventory.fluid.FluidType;
import com.hbm.inventory.fluid.tank.FluidTank;

public interface IFluidStandardSenderMK2 extends IFluidProviderMK2 {
   FluidTank[] getSendingTanks();

   @Override
   default long getFluidAvailable(FluidType type, int pressure) {
      long amount = 0L;

      for (FluidTank tank : this.getSendingTanks()) {
         if (tank.getTankType() == type && tank.getPressure() == pressure) {
            amount += tank.getFill();
         }
      }

      return amount;
   }

   @Override
   default void useUpFluid(FluidType type, int pressure, long amount) {
      int tanks = 0;

      for (FluidTank tank : this.getSendingTanks()) {
         if (tank.getTankType() == type && tank.getPressure() == pressure) {
            tanks++;
         }
      }

      if (tanks > 1) {
         int firstRound = (int)Math.floor((double)amount / tanks);

         for (FluidTank tankx : this.getSendingTanks()) {
            if (tankx.getTankType() == type && tankx.getPressure() == pressure) {
               int toRem = Math.min(firstRound, tankx.getFill());
               tankx.setFill(tankx.getFill() - toRem);
               amount -= toRem;
            }
         }
      }

      if (amount > 0L) {
         for (FluidTank tankxx : this.getSendingTanks()) {
            if (tankxx.getTankType() == type && tankxx.getPressure() == pressure) {
               int toRem = (int)Math.min(amount, (long)tankxx.getFill());
               tankxx.setFill(tankxx.getFill() - toRem);
               amount -= toRem;
            }
         }
      }
   }

   @Override
   default int[] getProvidingPressureRange(FluidType type) {
      int lowest = 5;
      int highest = 0;

      for (FluidTank tank : this.getSendingTanks()) {
         if (tank.getTankType() == type) {
            if (tank.getPressure() < lowest) {
               lowest = tank.getPressure();
            }

            if (tank.getPressure() > highest) {
               highest = tank.getPressure();
            }
         }
      }

      return lowest <= highest ? new int[]{lowest, highest} : DEFAULT_PRESSURE_RANGE;
   }

   @Override
   default long getProviderSpeed(FluidType type, int pressure) {
      return 1000000000L;
   }
}
