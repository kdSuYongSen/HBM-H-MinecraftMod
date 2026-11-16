package api.hbm.block;

import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public interface IBlowable {
   void applyFan(World var1, int var2, int var3, int var4, ForgeDirection var5, int var6);
}
