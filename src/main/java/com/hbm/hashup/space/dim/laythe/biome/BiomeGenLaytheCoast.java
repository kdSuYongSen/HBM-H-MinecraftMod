// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/laythe/biome/BiomeGenLaytheCoast.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.laythe.biome;

import com.hbm.hashup.space.dim.BiomeDecoratorCelestial;
import net.minecraft.world.biome.BiomeGenBase.Height;
import net.minecraft.world.biome.BiomeGenBase.SpawnListEntry;
import com.hbm.hashup.space.entity.mob.EntityScuttlecrab;

public class BiomeGenLaytheCoast extends BiomeGenBaseLaythe {
   public BiomeGenLaytheCoast(int id) {
      super(id);
      this.setBiomeName("Laythe Reef");
      this.waterCreatures.add(new SpawnListEntry(EntityScuttlecrab.class, 4, 1, 3));
      this.setHeight(new Height(-0.4F, 0.01F));
      this.setTemperatureRainfall(0.2F, 0.2F);
      ((BiomeDecoratorCelestial)this.theBiomeDecorator).waterPlantsPerChunk = 16;
      ((BiomeDecoratorCelestial)this.theBiomeDecorator).coralPerChunk = 32;
   }
}
