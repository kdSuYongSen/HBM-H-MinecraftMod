package api.hbm.energymk2;

import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

public interface IEnergyConnectorBlock {
   boolean canConnect(IBlockAccess var1, int var2, int var3, int var4, ForgeDirection var5);
}
