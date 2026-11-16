package com.hbm.blocks.network;

import com.hbm.inventory.fluid.FluidType;
import net.minecraft.world.World;

public interface IBlockFluidDuct {
   void changeTypeRecursively(World var1, int var2, int var3, int var4, FluidType var5, FluidType var6, int var7);
}
