// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/blocks/BlockVinylVine.java（1:1，仅重写包名）
package com.hbm.hashup.space.blocks;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.BlockVine;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class BlockVinylVine extends BlockVine {
   public void onNeighborBlockChange(World world, int x, int y, int z, Block neighborBlockId) {
      super.onNeighborBlockChange(world, x, y, z, neighborBlockId);
   }

   public boolean canPlaceBlockAt(World world, int x, int y, int z) {
      return super.canPlaceBlockAt(world, x, y, z) && this.canBlockStay(world, x, y, z);
   }

   protected boolean canPlaceBlockOn(Block block) {
      return !block.isOpaqueCube() || block instanceof BlockRubberLeaves;
   }

   public boolean canBlockStay(World world, int x, int y, int z) {
      Block blockBelow = world.getBlock(x, y - 1, z);
      return !blockBelow.isOpaqueCube() || blockBelow instanceof BlockRubberLeaves || super.canBlockStay(world, x, y, z);
   }

   @SideOnly(Side.CLIENT)
   public int getBlockColor() {
      return 16777215;
   }

   @SideOnly(Side.CLIENT)
   public int getRenderColor(int p_149741_1_) {
      return 16777215;
   }

   @SideOnly(Side.CLIENT)
   public int colorMultiplier(IBlockAccess p_149720_1_, int p_149720_2_, int p_149720_3_, int p_149720_4_) {
      return 16777215;
   }
}
