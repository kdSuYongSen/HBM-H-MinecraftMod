package api.hbm.ntl;

import net.minecraftforge.common.util.ForgeDirection;

public interface IPneumaticConnector {
   default boolean canConnectPneumatic(ForgeDirection dir) {
      return dir != ForgeDirection.UNKNOWN;
   }
}
