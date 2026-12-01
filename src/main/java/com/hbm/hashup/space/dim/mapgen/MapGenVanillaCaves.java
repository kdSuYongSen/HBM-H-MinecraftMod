// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/mapgen/MapGenVanillaCaves.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.mapgen;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.MapGenCaves;

public class MapGenVanillaCaves extends MapGenCaves {
   private final Block stoneBlock;
   private Block lavaBlock = Blocks.lava;

   public MapGenVanillaCaves(Block stoneBlock) {
      this.stoneBlock = stoneBlock;
   }

   public MapGenVanillaCaves withLava(Block lavaBlock) {
      this.lavaBlock = lavaBlock;
      return this;
   }

   protected void digBlock(Block[] data, int index, int x, int y, int z, int chunkX, int chunkZ, boolean foundTop) {
      BiomeGenBase biome = this.worldObj.getBiomeGenForCoords(x + chunkX * 16, z + chunkZ * 16);
      Block block = data[index];
      if (block == this.stoneBlock || block == biome.fillerBlock || block == biome.topBlock) {
         if (y < 10) {
            data[index] = this.lavaBlock;
         } else {
            data[index] = null;
            if (foundTop && data[index - 1] == biome.fillerBlock) {
               data[index - 1] = biome.topBlock;
            }
         }
      }
   }
}
