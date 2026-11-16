package api.hbm.fluidmk2;

import com.hbm.inventory.fluid.FluidType;
import net.minecraft.world.IBlockAccess;
import net.minecraftforge.common.util.ForgeDirection;

public interface IFluidConnectorBlockMK2 {
   boolean canConnect(FluidType var1, IBlockAccess var2, int var3, int var4, int var5, ForgeDirection var6);
}
