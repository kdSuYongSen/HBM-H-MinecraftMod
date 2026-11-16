package com.hbm.blocks.generic;

import com.hbm.itempool.ItemPool;
import java.util.ArrayList;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;

public class BlockMeteoriteTreasure extends Block {
   public BlockMeteoriteTreasure(Material mat) {
      super(mat);
   }

   public ArrayList<ItemStack> getDrops(World world, int x, int y, int z, int metadata, int fortune) {
      ArrayList<ItemStack> ret = new ArrayList<>();
      int count = 1 + world.rand.nextInt(3);
      WeightedRandomChestContent[] pool = ItemPool.getPool("POOL_METEORITE_TREASURE");

      for (int i = 0; i < count; i++) {
         ret.add(ItemPool.getStack(pool, world.rand));
      }

      return ret;
   }
}
