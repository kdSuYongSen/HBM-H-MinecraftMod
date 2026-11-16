package api.hbm.block;

import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

@Deprecated
public interface IDrillInteraction {
   boolean canBreak(World var1, int var2, int var3, int var4, int var5, IMiningDrill var6);

   ItemStack extractResource(World var1, int var2, int var3, int var4, int var5, IMiningDrill var6);

   float getRelativeHardness(World var1, int var2, int var3, int var4, int var5, IMiningDrill var6);
}
