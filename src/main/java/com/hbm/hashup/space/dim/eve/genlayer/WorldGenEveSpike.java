// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/eve/genlayer/WorldGenEveSpike.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.eve.genlayer;

import com.hbm.blocks.ModBlocks;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;
import com.hbm.hashup.space.content.SpacePlanetBlocks;

public class WorldGenEveSpike extends WorldGenerator {
   public boolean generate(World p_76484_1_, Random p_76484_2_, int p_76484_3_, int p_76484_4_, int p_76484_5_) {
      while (p_76484_1_.isAirBlock(p_76484_3_, p_76484_4_, p_76484_5_) && p_76484_4_ > 2) {
         p_76484_4_--;
      }

      if (p_76484_1_.getBlock(p_76484_3_, p_76484_4_, p_76484_5_) != SpacePlanetBlocks.eve_silt) {
         return false;
      } else {
         p_76484_4_ += p_76484_2_.nextInt(4);
         int l = p_76484_2_.nextInt(4) + 10;
         int i1 = l / 4 + p_76484_2_.nextInt(2);
         if (i1 > 1 && p_76484_2_.nextInt(2) == 0) {
            p_76484_4_ += 10 + p_76484_2_.nextInt(30);
         }

         for (int j1 = 0; j1 < l; j1++) {
            float f = (1.0F - (float)j1 / l) * i1;
            int k1 = MathHelper.ceiling_float_int(f);

            for (int l1 = -k1; l1 <= k1; l1++) {
               float f1 = MathHelper.abs_int(l1) - 0.25F;

               for (int i2 = -k1; i2 <= k1; i2++) {
                  float f2 = MathHelper.abs_int(i2) - 0.25F;
                  if ((l1 == 0 && i2 == 0 || f1 * f1 + f2 * f2 <= f * f) && (l1 != -k1 && l1 != k1 && i2 != -k1 && i2 != k1 || p_76484_2_.nextFloat() <= 0.75F)
                     )
                   {
                     Block block = p_76484_1_.getBlock(p_76484_3_ + l1, p_76484_4_ + j1, p_76484_5_ + i2);
                     if (block.getMaterial() == Material.air || block == SpacePlanetBlocks.eve_silt || block == SpacePlanetBlocks.eve_rock) {
                        this.func_150515_a(p_76484_1_, p_76484_3_ + l1, p_76484_4_ + j1, p_76484_5_ + i2, SpacePlanetBlocks.eve_rock);
                     }

                     if (j1 != 0 && k1 > 1) {
                        block = p_76484_1_.getBlock(p_76484_3_ + l1, p_76484_4_ - j1, p_76484_5_ + i2);
                        if (block.getMaterial() == Material.air || block == SpacePlanetBlocks.eve_silt || block == SpacePlanetBlocks.eve_rock) {
                           this.func_150515_a(p_76484_1_, p_76484_3_ + l1, p_76484_4_ - j1, p_76484_5_ + i2, SpacePlanetBlocks.eve_rock);
                        }
                     }
                  }
               }
            }
         }

         int var17 = i1 - 1;
         if (var17 < 0) {
            var17 = 0;
         } else if (var17 > 1) {
            var17 = 1;
         }

         for (int j2 = -var17; j2 <= var17; j2++) {
            for (int k1 = -var17; k1 <= var17; k1++) {
               int l1 = p_76484_4_ - 1;
               int k2 = 50;
               if (Math.abs(j2) == 1 && Math.abs(k1) == 1) {
                  k2 = p_76484_2_.nextInt(5);
               }

               while (l1 > 50) {
                  Block block1 = p_76484_1_.getBlock(p_76484_3_ + j2, l1, p_76484_5_ + k1);
                  if (block1.getMaterial() != Material.air
                     && block1 != SpacePlanetBlocks.eve_silt
                     && block1 != SpacePlanetBlocks.eve_silt
                     && block1 != SpacePlanetBlocks.eve_silt
                     && block1 != SpacePlanetBlocks.eve_rock) {
                     break;
                  }

                  this.func_150515_a(p_76484_1_, p_76484_3_ + j2, l1, p_76484_5_ + k1, SpacePlanetBlocks.eve_rock);
                  l1--;
                  if (--k2 <= 0) {
                     l1 -= p_76484_2_.nextInt(5) + 1;
                     k2 = p_76484_2_.nextInt(5);
                  }
               }
            }
         }

         return true;
      }
   }
}
