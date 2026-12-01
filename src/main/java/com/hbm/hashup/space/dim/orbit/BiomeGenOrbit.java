// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/orbit/BiomeGenOrbit.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.orbit;

import com.hbm.hashup.space.config.SpaceConfig;
import com.hbm.hashup.space.dim.BiomeGenBaseCelestial;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

public class BiomeGenOrbit extends BiomeGenBaseCelestial {
   public static final BiomeGenBase biome = new BiomeGenOrbit(SpaceConfig.orbitBiome);

   public BiomeGenOrbit(int id) {
      super(id);
      this.setBiomeName("Space");
      this.setDisableRain();
   }

   public void genTerrainBlocks(World world, Random rand, Block[] blocks, byte[] meta, int x, int z, double noise) {
   }

   public void decorate(World world, Random rand, int x, int z) {
   }
}
