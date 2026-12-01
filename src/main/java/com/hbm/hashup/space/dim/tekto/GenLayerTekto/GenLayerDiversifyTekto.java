// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/tekto/GenLayerTekto/GenLayerDiversifyTekto.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.tekto.GenLayerTekto;

import com.hbm.hashup.space.dim.tekto.biome.BiomeGenBaseTekto;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.IntCache;

public class GenLayerDiversifyTekto extends GenLayer {
   private static final BiomeGenBase[] biomes = new BiomeGenBase[]{
      BiomeGenBaseTekto.polyvinylPlains, BiomeGenBaseTekto.halogenHills, BiomeGenBaseTekto.tetrachloricRiver, BiomeGenBaseTekto.vinylsands
   };

   public GenLayerDiversifyTekto(long l, GenLayer parent) {
      super(l);
      this.parent = parent;
   }

   public int[] getInts(int x, int z, int width, int depth) {
      return this.diversify(x, z, width, depth);
   }

   private int[] diversify(int x, int z, int width, int height) {
      int[] input = this.parent.getInts(x, z, width, height);
      int[] output = IntCache.getIntCache(width * height);

      for (int zOut = 0; zOut < height; zOut++) {
         for (int xOut = 0; xOut < width; xOut++) {
            int i = xOut + zOut * width;
            int center = input[i];
            this.initChunkSeed(xOut + x, zOut + z);
            if (this.nextInt(2) == 0) {
               output[i] = biomes[this.nextInt(biomes.length)].biomeID;
            } else {
               output[i] = center;
            }
         }
      }

      return output;
   }
}
