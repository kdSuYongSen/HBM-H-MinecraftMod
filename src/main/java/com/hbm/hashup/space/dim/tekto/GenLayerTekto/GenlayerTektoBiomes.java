// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/tekto/GenLayerTekto/GenlayerTektoBiomes.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.tekto.GenLayerTekto;

import com.hbm.hashup.space.dim.tekto.biome.BiomeGenBaseTekto;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.IntCache;

public class GenlayerTektoBiomes extends GenLayer {
   private static final BiomeGenBase[] biomes = new BiomeGenBase[]{
      BiomeGenBaseTekto.polyvinylPlains, BiomeGenBaseTekto.halogenHills, BiomeGenBaseTekto.forest, BiomeGenBaseTekto.vinylsands
   };

   public GenlayerTektoBiomes(long l) {
      super(l);
   }

   public int[] getInts(int x, int z, int width, int depth) {
      int[] dest = IntCache.getIntCache(width * depth);

      for (int dz = 0; dz < depth; dz++) {
         for (int dx = 0; dx < width; dx++) {
            this.initChunkSeed(dx + x, dz + z);
            dest[dx + dz * width] = biomes[this.nextInt(biomes.length)].biomeID;
         }
      }

      return dest;
   }
}
