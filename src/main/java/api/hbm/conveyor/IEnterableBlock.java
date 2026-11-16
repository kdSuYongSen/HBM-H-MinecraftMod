package api.hbm.conveyor;

import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public interface IEnterableBlock {
   boolean canItemEnter(World var1, int var2, int var3, int var4, ForgeDirection var5, IConveyorItem var6);

   void onItemEnter(World var1, int var2, int var3, int var4, ForgeDirection var5, IConveyorItem var6);

   boolean canPackageEnter(World var1, int var2, int var3, int var4, ForgeDirection var5, IConveyorPackage var6);

   void onPackageEnter(World var1, int var2, int var3, int var4, ForgeDirection var5, IConveyorPackage var6);
}
