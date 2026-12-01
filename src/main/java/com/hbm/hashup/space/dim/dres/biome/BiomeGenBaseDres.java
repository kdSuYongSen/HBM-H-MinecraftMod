// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/dres/biome/BiomeGenBaseDres.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.dres.biome;

import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.config.SpaceConfig;
import com.hbm.hashup.space.dim.BiomeDecoratorCelestial;
import com.hbm.hashup.space.dim.BiomeGenBaseCelestial;
import net.minecraft.world.biome.BiomeGenBase;
import com.hbm.hashup.space.content.SpacePlanetBlocks;

public abstract class BiomeGenBaseDres extends BiomeGenBaseCelestial {
   public static final BiomeGenBase dresPlains = new BiomeGenDresPlains(SpaceConfig.dresBiome);
   public static final BiomeGenBase dresCanyon = new BiomeGenDresCanyon(SpaceConfig.dresBasinBiome);

   public BiomeGenBaseDres(int id) {
      super(id);
      this.setDisableRain();
      this.setTemperatureRainfall(-1.0F, 0.0F);
      this.theBiomeDecorator = new BiomeDecoratorCelestial(SpacePlanetBlocks.dres_rock);
      this.theBiomeDecorator.generateLakes = false;
      this.topBlock = ModBlocks.sellafield_slaked;
      this.fillerBlock = ModBlocks.sellafield_slaked;
   }
}
