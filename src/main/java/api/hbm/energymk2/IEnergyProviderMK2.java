package api.hbm.energymk2;

public interface IEnergyProviderMK2 extends IEnergyHandlerMK2 {
   default void usePower(long power) {
      this.setPower(this.getPower() - power);
   }

   default long getProviderSpeed() {
      return this.getMaxPower();
   }
}
