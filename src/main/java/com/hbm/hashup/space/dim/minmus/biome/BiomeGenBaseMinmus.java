// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/minmus/biome/BiomeGenBaseMinmus.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.minmus.biome;

import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.config.SpaceConfig;
import com.hbm.hashup.space.dim.BiomeDecoratorCelestial;
import com.hbm.hashup.space.dim.BiomeGenBaseCelestial;
import net.minecraft.world.biome.BiomeGenBase;
import com.hbm.hashup.space.content.SpacePlanetBlocks;

public abstract class BiomeGenBaseMinmus extends BiomeGenBaseCelestial {
   public static final BiomeGenBase minmusPlains = new BiomeGenMinmusHills(SpaceConfig.minmusBiome);
   public static final BiomeGenBase minmusCanyon = new BiomeGenMinmusBasin(SpaceConfig.minmusBasinBiome);

   public BiomeGenBaseMinmus(int id) {
      super(id);
      this.setDisableRain();
      this.setTemperatureRainfall(-1.0F, 0.0F);
      this.theBiomeDecorator = new BiomeDecoratorCelestial(SpacePlanetBlocks.minmus_regolith);
      this.theBiomeDecorator.generateLakes = false;
      this.topBlock = SpacePlanetBlocks.minmus_regolith;
      this.fillerBlock = SpacePlanetBlocks.minmus_regolith;
   }
}
