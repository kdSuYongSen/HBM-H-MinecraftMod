package api.hbm.block;

import com.hbm.inventory.material.Mats;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public interface ICrucibleAcceptor {
   boolean canAcceptPartialPour(World var1, int var2, int var3, int var4, double var5, double var7, double var9, ForgeDirection var11, Mats.MaterialStack var12);

   Mats.MaterialStack pour(World var1, int var2, int var3, int var4, double var5, double var7, double var9, ForgeDirection var11, Mats.MaterialStack var12);

   boolean canAcceptPartialFlow(World var1, int var2, int var3, int var4, ForgeDirection var5, Mats.MaterialStack var6);

   Mats.MaterialStack flow(World var1, int var2, int var3, int var4, ForgeDirection var5, Mats.MaterialStack var6);
}
