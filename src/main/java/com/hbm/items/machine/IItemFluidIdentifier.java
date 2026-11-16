package com.hbm.items.machine;

import com.hbm.inventory.fluid.FluidType;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public interface IItemFluidIdentifier {
   FluidType getType(World var1, int var2, int var3, int var4, ItemStack var5);
}
