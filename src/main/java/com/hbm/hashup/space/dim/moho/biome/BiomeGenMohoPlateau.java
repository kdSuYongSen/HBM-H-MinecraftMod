// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/moho/biome/BiomeGenMohoPlateau.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.moho.biome;

import com.hbm.blocks.ModBlocks;
import net.minecraft.world.biome.BiomeGenBase.Height;
import com.hbm.hashup.space.content.SpacePlanetBlocks;

public class BiomeGenMohoPlateau extends BiomeGenBaseMoho {
   public BiomeGenMohoPlateau(int id) {
      super(id);
      this.setBiomeName("Moho Plateau");
      this.setHeight(new Height(0.255F, 0.432F));
      this.topBlock = SpacePlanetBlocks.moho_regolith;
      this.fillerBlock = SpacePlanetBlocks.moho_regolith;
   }
}
