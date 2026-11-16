package com.hbm.blocks.generic;

import net.minecraft.block.Block;
import net.minecraft.block.BlockStone;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class BlockPorous extends BlockStone {
   public BlockPorous() {
      this.setHardness(1.5F);
      this.setResistance(30.0F);
   }

   protected ItemStack createStackedBlock(int meta) {
      return new ItemStack(Blocks.stone);
   }

   public boolean isReplaceableOreGen(World world, int x, int y, int z, Block target) {
      return target == this || target == Blocks.stone;
   }
}
