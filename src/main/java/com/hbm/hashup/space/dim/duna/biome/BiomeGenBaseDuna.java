// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/duna/biome/BiomeGenBaseDuna.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.duna.biome;

import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.config.SpaceConfig;
import com.hbm.hashup.space.dim.BiomeDecoratorCelestial;
import com.hbm.hashup.space.dim.BiomeGenBaseCelestial;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;
import com.hbm.hashup.space.content.SpacePlanetBlocks;

public abstract class BiomeGenBaseDuna extends BiomeGenBaseCelestial {
   public static final BiomeGenBase dunaPlains = new BiomeGenDunaPlains(SpaceConfig.dunaBiome);
   public static final BiomeGenBase dunaLowlands = new BiomeGenDunaLowlands(SpaceConfig.dunaLowlandsBiome);
   public static final BiomeGenBase dunaPolar = new BiomeGenDunaPolar(SpaceConfig.dunaPolarBiome);
   public static final BiomeGenBase dunaHills = new BiomeGenDunaHills(SpaceConfig.dunaHillsBiome);
   public static final BiomeGenBase dunaPolarHills = new BiomeGenDunaPolarHills(SpaceConfig.dunaPolarHillsBiome);

   public BiomeGenBaseDuna(int id) {
      super(id);
      this.setDisableRain();
      this.setTemperatureRainfall(-1.0F, 0.0F);
      this.theBiomeDecorator = new BiomeDecoratorCelestial(SpacePlanetBlocks.duna_rock);
      this.theBiomeDecorator.generateLakes = false;
      this.topBlock = SpacePlanetBlocks.duna_sands;
      this.fillerBlock = SpacePlanetBlocks.duna_rock;
      BiomeDictionary.registerBiomeType(this, new Type[]{Type.COLD, Type.DRY, Type.DEAD});
   }
}
