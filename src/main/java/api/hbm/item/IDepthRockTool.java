package api.hbm.item;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public interface IDepthRockTool {
   boolean canBreakRock(World var1, EntityPlayer var2, ItemStack var3, Block var4, int var5, int var6, int var7);
}
