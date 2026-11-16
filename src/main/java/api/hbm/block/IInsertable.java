package api.hbm.block;

import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.common.util.ForgeDirection;

public interface IInsertable {
   boolean insertItem(World var1, int var2, int var3, int var4, ForgeDirection var5, ItemStack var6);
}
