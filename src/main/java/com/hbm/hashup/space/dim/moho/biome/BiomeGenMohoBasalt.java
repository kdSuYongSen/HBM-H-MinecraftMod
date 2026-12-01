// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/moho/biome/BiomeGenMohoBasalt.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.moho.biome;

import com.hbm.blocks.ModBlocks;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase.Height;
import com.hbm.hashup.space.content.SpacePlanetBlocks;

public class BiomeGenMohoBasalt extends BiomeGenBaseMoho {
   public BiomeGenMohoBasalt(int id) {
      super(id);
      this.setBiomeName("Moho Basalt Deltas");
      this.setHeight(new Height(0.0F, 0.224F));
      this.topBlock = ModBlocks.basalt;
      this.fillerBlock = ModBlocks.basalt;
   }

   @Override
   public void genTerrainBlocks(World world, Random rand, Block[] blocks, byte[] meta, int x, int z, double noise) {
      Block block = this.topBlock;
      byte b0 = (byte)(this.field_150604_aj & 0xFF);
      Block block1 = this.fillerBlock;
      int k = -1;
      int l = (int)(noise / 8.0 + 8.0 + rand.nextDouble() * 0.5);
      int bx = x & 15;
      int bz = z & 15;
      int s = blocks.length / 256;

      for (int by = 255; by >= 0; by--) {
         int i = (bz * 16 + bx) * s + by;
         boolean contour = noise > -0.25 && noise < 1.0 || noise > 1.5 && noise < 2.0 || noise > 2.5 && noise < 3.0;
         double offset = contour ? 0.0 : Math.pow(rand.nextDouble(), 4.0) * 8.0;
         if (by <= 0 + rand.nextInt(5)) {
            blocks[i] = Blocks.bedrock;
         } else {
            Block block2 = blocks[i];
            if (block2 != null && block2.getMaterial() != Material.air) {
               if (block2 == SpacePlanetBlocks.moho_stone) {
                  if (k == -1) {
                     if (l <= 0) {
                        block = null;
                        b0 = 0;
                        block1 = SpacePlanetBlocks.moho_stone;
                     } else if (by >= 59 && by <= 64) {
                        block = this.topBlock;
                        b0 = (byte)(this.field_150604_aj & 0xFF);
                        block1 = this.fillerBlock;
                     }

                     if (by < 63 && (block == null || block.getMaterial() == Material.air)) {
                        if (this.getFloatTemperature(x, by, z) < 0.15F) {
                           block = this.topBlock;
                           b0 = 0;
                        } else {
                           block = this.topBlock;
                           b0 = 0;
                        }
                     }

                     k = l;
                     if (by >= 62) {
                        blocks[i] = block;
                        meta[i] = b0;
                     } else if (by < 56 - l) {
                        block = null;
                        block1 = SpacePlanetBlocks.moho_stone;
                        blocks[i] = ModBlocks.basalt;
                     } else {
                        blocks[i] = block1;
                     }

                     for (int oy = 0; oy < offset; oy++) {
                        blocks[i + oy] = this.topBlock;
                     }
                  } else if (k > 0) {
                     k--;
                     blocks[i] = block1;
                  }
               }
            } else {
               k = -1;
            }
         }
      }
   }
}
