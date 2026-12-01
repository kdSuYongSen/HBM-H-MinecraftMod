// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/laythe/genlayer/GenLayerLaytheBiomes.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.laythe.genlayer;

import com.hbm.hashup.space.dim.laythe.biome.BiomeGenBaseLaythe;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.IntCache;

public class GenLayerLaytheBiomes extends GenLayer {
   private static final BiomeGenBase[] biomes = new BiomeGenBase[]{
      BiomeGenBaseLaythe.laytheIsland, BiomeGenBaseLaythe.laytheOcean, BiomeGenBaseLaythe.laytheCoast
   };

   public GenLayerLaytheBiomes(long l) {
      super(l);
   }

   public int[] getInts(int x, int z, int width, int depth) {
      int[] dest = IntCache.getIntCache(width * depth);

      for (int k = 0; k < depth; k++) {
         for (int i = 0; i < width; i++) {
            this.initChunkSeed(x + i, z + k);
            dest[i + k * width] = biomes[this.nextInt(biomes.length)].biomeID;
         }
      }

      return dest;
   }
}
