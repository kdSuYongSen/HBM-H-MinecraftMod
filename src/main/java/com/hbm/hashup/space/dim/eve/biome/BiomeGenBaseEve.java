// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/eve/biome/BiomeGenBaseEve.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.eve.biome;

import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.config.SpaceConfig;
import com.hbm.hashup.space.dim.BiomeDecoratorCelestial;
import com.hbm.hashup.space.dim.BiomeGenBaseCelestial;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;
import com.hbm.hashup.space.content.SpacePlanetBlocks;

public abstract class BiomeGenBaseEve extends BiomeGenBaseCelestial {
   public static final BiomeGenBase evePlains = new BiomeGenEvePlains(SpaceConfig.eveBiome);
   public static final BiomeGenBase eveOcean = new BiomeGenEveOcean(SpaceConfig.eveOceanBiome);
   public static final BiomeGenBase eveMountains = new BiomeGenEveMountains(SpaceConfig.eveMountainsBiome);
   public static final BiomeGenBase eveSeismicPlains = new BiomeGenEveSeismicPlains(SpaceConfig.eveSeismicBiome);
   public static final BiomeGenBase eveRiver = new BiomeGenEveRiver(SpaceConfig.eveRiverBiome);

   public BiomeGenBaseEve(int id) {
      super(id);
      this.waterColorMultiplier = 5963930;
      this.setTemperatureRainfall(1.0F, 0.5F);
      this.theBiomeDecorator = new BiomeDecoratorCelestial(SpacePlanetBlocks.eve_rock);
      this.topBlock = SpacePlanetBlocks.eve_silt;
      this.fillerBlock = SpacePlanetBlocks.eve_rock;
      BiomeDictionary.registerBiomeType(this, new Type[]{Type.HOT, Type.DRY, Type.DEAD, Type.SPOOKY});
   }
}
