// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/WorldGenWaterCoral.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim;

import com.hbm.hashup.space.blocks.BlockCoral;
import com.hbm.blocks.ModBlocks;
import java.util.Random;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;
import com.hbm.hashup.space.content.SpacePlanetBlocks;

public class WorldGenWaterCoral extends WorldGenerator {
   public int seaLevel = 64;

   public boolean generate(World world, Random rand, int x, int y, int z) {
      boolean flag = false;

      for (int l = 0; l < 16; l++) {
         int px = x + rand.nextInt(8) - rand.nextInt(8);
         int py = y + rand.nextInt(4) - rand.nextInt(4);
         int pz = z + rand.nextInt(8) - rand.nextInt(8);
         if (world.blockExists(px, py, pz)
            && py < this.seaLevel - 1
            && world.getBlock(px, py, pz).getMaterial() == Material.water
            && world.getBlock(px, py - 1, pz) == SpacePlanetBlocks.laythe_silt) {
            int meta = rand.nextInt(BlockCoral.EnumCoral.values().length) + 8;
            world.setBlock(px, py - 1, pz, SpacePlanetBlocks.laythe_coral_block, meta, 2);
            int oy = 0;
            int ox = 0;

            int oz;
            for (oz = 0; oy < 8 && py + oy <= this.seaLevel - 3 && !rand.nextBoolean(); oy++) {
               if (rand.nextBoolean()) {
                  if (rand.nextBoolean()) {
                     ox += rand.nextBoolean() ? 1 : -1;
                  } else {
                     oz += rand.nextBoolean() ? 1 : -1;
                  }
               }

               if (world.blockExists(px + ox, py + oy, pz + oz)) {
                  world.setBlock(px + ox, py + oy, pz + oz, SpacePlanetBlocks.laythe_coral_block, meta, 2);
               }

               if (rand.nextBoolean() && world.blockExists(px + ox + 1, py + oy, pz + oz)) {
                  world.setBlock(px + ox + 1, py + oy, pz + oz, SpacePlanetBlocks.laythe_coral, meta, 2);
               }

               if (rand.nextBoolean() && world.blockExists(px + ox - 1, py + oy, pz + oz)) {
                  world.setBlock(px + ox - 1, py + oy, pz + oz, SpacePlanetBlocks.laythe_coral, meta, 2);
               }

               if (rand.nextBoolean() && world.blockExists(px + ox, py + oy, pz + oz + 1)) {
                  world.setBlock(px + ox, py + oy, pz + oz + 1, SpacePlanetBlocks.laythe_coral, meta, 2);
               }

               if (rand.nextBoolean() && world.blockExists(px + ox, py + oy, pz + oz - 1)) {
                  world.setBlock(px + ox, py + oy, pz + oz - 1, SpacePlanetBlocks.laythe_coral, meta, 2);
               }
            }

            if (world.blockExists(px + ox, py + oy, pz + oz)) {
               world.setBlock(px + ox, py + oy, pz + oz, SpacePlanetBlocks.laythe_coral, meta, 2);
            }

            flag = true;
         }
      }

      return flag;
   }
}
