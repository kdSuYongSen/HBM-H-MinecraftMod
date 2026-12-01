// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/minmus/biome/BiomeGenMinmusBasin.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.minmus.biome;

import com.hbm.blocks.ModBlocks;
import net.minecraft.world.biome.BiomeGenBase.Height;
import com.hbm.hashup.space.content.SpacePlanetBlocks;

public class BiomeGenMinmusBasin extends BiomeGenBaseMinmus {
   public BiomeGenMinmusBasin(int id) {
      super(id);
      this.setBiomeName("Minmus Basins");
      this.setHeight(new Height(-1.0F, 0.02F));
      this.topBlock = SpacePlanetBlocks.minmus_smooth;
      this.fillerBlock = SpacePlanetBlocks.minmus_regolith;
   }
}
