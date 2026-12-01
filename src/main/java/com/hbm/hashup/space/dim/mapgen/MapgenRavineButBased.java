// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/mapgen/MapgenRavineButBased.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.mapgen;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.MapGenRavine;

public class MapgenRavineButBased extends MapGenRavine {
   public Block stoneBlock = Blocks.stone;

   protected void digBlock(Block[] data, int index, int x, int y, int z, int chunkX, int chunkZ, boolean foundTop) {
      BiomeGenBase biome = this.worldObj.getBiomeGenForCoords(x + chunkX * 16, z + chunkZ * 16);
      Block top = biome.topBlock;
      Block filler = biome.fillerBlock;
      Block block = data[index];
      if (block == this.stoneBlock || block == filler || block == top) {
         if (y < 10) {
            data[index] = Blocks.flowing_lava;
         } else {
            data[index] = null;
            if (foundTop && data[index - 1] == filler) {
               data[index - 1] = top;
            }
         }
      }
   }
}
