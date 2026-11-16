package com.hbm.render.block;

import cpw.mods.fml.client.registry.RenderingRegistry;
import net.minecraft.block.Block;
import net.minecraft.world.IBlockAccess;

public interface ISBRHUniversal {
   int renderID = RenderingRegistry.getNextAvailableRenderId();

   void renderInventoryBlock(Block var1, int var2, int var3, Object var4);

   boolean renderWorldBlock(IBlockAccess var1, int var2, int var3, int var4, Block var5, int var6, Object var7);
}
