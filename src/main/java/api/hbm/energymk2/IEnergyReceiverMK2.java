package api.hbm.energymk2;

public interface IEnergyReceiverMK2 extends IEnergyHandlerMK2 {
   default long transferPower(long power) {
      if (power + this.getPower() <= this.getMaxPower()) {
         this.setPower(power + this.getPower());
         return 0L;
      } else {
         long capacity = this.getMaxPower() - this.getPower();
         long overshoot = power - capacity;
         this.setPower(this.getMaxPower());
         return overshoot;
      }
   }

   default long getReceiverSpeed() {
      return this.getMaxPower();
   }

   default IEnergyReceiverMK2.ConnectionPriority getPriority() {
      return IEnergyReceiverMK2.ConnectionPriority.NORMAL;
   }

   public static enum ConnectionPriority {
      LOWEST,
      LOW,
      NORMAL,
      HIGH,
      HIGHEST;
   }
}
