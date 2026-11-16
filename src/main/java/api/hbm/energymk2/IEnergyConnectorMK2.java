package api.hbm.energymk2;

import net.minecraftforge.common.util.ForgeDirection;

public interface IEnergyConnectorMK2 {
   default boolean canConnect(ForgeDirection dir) {
      return dir != ForgeDirection.UNKNOWN;
   }
}
