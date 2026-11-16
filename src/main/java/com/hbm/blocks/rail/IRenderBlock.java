package com.hbm.blocks.rail;

import cpw.mods.fml.client.registry.RenderingRegistry;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.IBlockAccess;

@Deprecated
public interface IRenderBlock {
   int renderID = RenderingRegistry.getNextAvailableRenderId();

   @SideOnly(Side.CLIENT)
   void renderInventory(Tessellator var1, Block var2, int var3);

   @SideOnly(Side.CLIENT)
   void renderWorld(Tessellator var1, Block var2, int var3, IBlockAccess var4, int var5, int var6, int var7);
}
