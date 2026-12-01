// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/laythe/biome/BiomeGenLaytheOcean.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.laythe.biome;

import net.minecraft.world.biome.BiomeGenBase.Height;
import net.minecraft.world.biome.BiomeGenBase.SpawnListEntry;
import com.hbm.hashup.space.entity.mob.EntityScrapFish;
import com.hbm.hashup.space.entity.mob.EntitySifterEel;
import com.hbm.hashup.space.entity.mob.EntityDepthSquid;

public class BiomeGenLaytheOcean extends BiomeGenBaseLaythe {
   public BiomeGenLaytheOcean(int id) {
      super(id);
      this.setBiomeName("Sagan Sea");
      this.waterCreatures.add(new SpawnListEntry(EntityScrapFish.class, 2, 1, 4));
      this.waterCreatures.add(new SpawnListEntry(EntitySifterEel.class, 1, 1, 4));
      this.waterCreatures.add(new SpawnListEntry(EntityDepthSquid.class, 1, 1, 4));
      this.setHeight(new Height(-1.8F, 0.24F));
      this.setTemperatureRainfall(0.2F, 0.2F);
   }
}
