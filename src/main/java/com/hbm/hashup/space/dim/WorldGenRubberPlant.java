// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/WorldGenRubberPlant.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim;

import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.blocks.generic.BlockRubberCacti;
import com.hbm.hashup.space.blocks.generic.BlockRubberPlant;
import com.hbm.hashup.space.dim.tekto.biome.BiomeGenBaseTekto;
import java.util.Random;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.feature.WorldGenerator;
import com.hbm.hashup.space.content.SpacePlanetBlocks;

public class WorldGenRubberPlant extends WorldGenerator {
   public boolean generate(World world, Random rand, int x, int y, int z) {
      boolean flag = false;
      BiomeGenBase currentBiome = world.getBiomeGenForCoords(x, z);

      for (int l = 0; l < 64; l++) {
         int px = x + rand.nextInt(8) - rand.nextInt(8);
         int py = y + rand.nextInt(4) - rand.nextInt(4);
         int pz = z + rand.nextInt(8) - rand.nextInt(8);
         if ((!world.provider.hasNoSky || py < 254) && world.getBlock(px, py - 1, pz) == SpacePlanetBlocks.rubber_grass) {
            int plantType = rand.nextInt(3);
            switch (plantType) {
               case 0:
                  plantType = BlockRubberPlant.EnumRubberPlantType.GRASS.ordinal();
                  break;
               case 1:
                  plantType = BlockRubberPlant.EnumRubberPlantType.FERN.ordinal();
                  break;
               case 2:
                  plantType = BlockRubberPlant.EnumRubberPlantType.SHRUB.ordinal();
            }

            world.setBlock(px, py, pz, SpacePlanetBlocks.rubber_plant, plantType, 2);
            flag = true;
         } else if ((!world.provider.hasNoSky || py < 254) && world.getBlock(px, py - 1, pz) == SpacePlanetBlocks.vinyl_sand && rand.nextInt(64) == 0) {
            world.setBlock(px, world.getTopSolidOrLiquidBlock(px, pz), pz, SpacePlanetBlocks.spike_cacti, BlockRubberCacti.EnumBushType.CACT.ordinal(), 2);
         }

         if (currentBiome == BiomeGenBaseTekto.forest && (!world.provider.hasNoSky || py < 254) && world.getBlock(px, py - 1, pz) == SpacePlanetBlocks.rubber_grass) {
            int plantType = rand.nextInt(2);
            switch (plantType) {
               case 0:
                  plantType = BlockRubberCacti.EnumBushType.BUSH.ordinal();
                  break;
               case 1:
                  plantType = BlockRubberCacti.EnumBushType.FLOWER.ordinal();
            }

            int OtherplantType = rand.nextInt(3);
            switch (OtherplantType) {
               case 0:
                  OtherplantType = BlockRubberPlant.EnumRubberPlantType.GRASS.ordinal();
                  break;
               case 1:
                  OtherplantType = BlockRubberPlant.EnumRubberPlantType.FERN.ordinal();
                  break;
               case 2:
                  OtherplantType = BlockRubberPlant.EnumRubberPlantType.SHRUB.ordinal();
            }

            if (rand.nextInt(4) == 0) {
               world.setBlock(px, py, pz, SpacePlanetBlocks.spike_cacti, plantType, 2);
            } else {
               world.setBlock(px, py, pz, SpacePlanetBlocks.rubber_plant, OtherplantType, 2);
            }

            if (rand.nextInt(10) == 0) {
               world.setBlock(px, py, pz, SpacePlanetBlocks.spike_cacti, BlockRubberCacti.EnumBushType.CACT.ordinal(), 2);
            }

            flag = true;
         }
      }

      return flag;
   }
}
