package api.hbm.item;

import net.minecraft.item.ItemStack;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public interface IDesignatorItem {
   boolean isReady(World var1, ItemStack var2, int var3, int var4, int var5);

   Vec3 getCoords(World var1, ItemStack var2, int var3, int var4, int var5);
}
