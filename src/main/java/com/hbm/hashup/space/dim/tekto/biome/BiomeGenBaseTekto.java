// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/tekto/biome/BiomeGenBaseTekto.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.tekto.biome;

import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.config.SpaceConfig;
import com.hbm.hashup.space.dim.BiomeDecoratorCelestial;
import com.hbm.hashup.space.dim.BiomeGenBaseCelestial;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;
import com.hbm.hashup.space.content.SpacePlanetBlocks;

public abstract class BiomeGenBaseTekto extends BiomeGenBaseCelestial {
   public static final BiomeGenBase polyvinylPlains = new BiomeGenPolyvinylPlains(SpaceConfig.tektoPolyvinylBiome);
   public static final BiomeGenBase halogenHills = new BiomeGenHalogenHills(SpaceConfig.tektoHalogenHillBiome);
   public static final BiomeGenBase tetrachloricRiver = new BiomeGenTetrachloricRiver(SpaceConfig.tektoRiverBiome);
   public static final BiomeGenBase forest = new BiomeGenForest(SpaceConfig.tektoForestBiome);
   public static final BiomeGenBase vinylsands = new BiomeGenVinylSands(SpaceConfig.tektoVinylIslandBiome);

   public BiomeGenBaseTekto(int id) {
      super(id);
      this.waterColorMultiplier = 5963930;
      this.setTemperatureRainfall(1.0F, 0.5F);
      BiomeDecoratorCelestial decorator = new BiomeDecoratorCelestial(ModBlocks.basalt);
      decorator.rubberPlantsPerChunk = 64;
      this.theBiomeDecorator = decorator;
      this.theBiomeDecorator.generateLakes = false;
      this.topBlock = SpacePlanetBlocks.vinyl_sand;
      this.fillerBlock = SpacePlanetBlocks.vinyl_sand;
      BiomeDictionary.registerBiomeType(this, new Type[]{Type.HOT, Type.DRY, Type.DEAD, Type.SPOOKY});
   }
}
