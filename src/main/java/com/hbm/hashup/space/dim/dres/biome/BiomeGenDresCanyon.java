// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/dres/biome/BiomeGenDresCanyon.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.dres.biome;

import com.hbm.blocks.ModBlocks;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase.Height;
import com.hbm.hashup.space.content.SpacePlanetBlocks;

public class BiomeGenDresCanyon extends BiomeGenBaseDres {
   public BiomeGenDresCanyon(int id) {
      super(id);
      this.setBiomeName("Dres Large Basins");
      this.setHeight(new Height(-1.0F, 0.34F));
   }

   public void genTerrainBlocks(World world, Random rand, Block[] blocks, byte[] meta, int x, int z, double noise) {
      Block block = this.topBlock;
      byte b0 = (byte)(this.field_150604_aj & 0xFF);
      Block block1 = this.fillerBlock;
      int k = -1;
      int l = (int)(noise / 6.0 + 6.0 + rand.nextDouble() * 0.85);
      int i1 = x & 15;
      int j1 = z & 15;
      int k1 = blocks.length / 256;

      for (int l1 = 255; l1 >= 0; l1--) {
         int i2 = (j1 * 16 + i1) * k1 + l1;
         if (l1 <= 0 + rand.nextInt(5)) {
            blocks[i2] = Blocks.bedrock;
         } else {
            Block block2 = blocks[i2];
            if (block2 == null || block2.getMaterial() == Material.air) {
               k = -1;
            } else if (block2 == SpacePlanetBlocks.dres_rock) {
               if (k == -1) {
                  if (l <= 0) {
                     block = null;
                     b0 = 0;
                     block1 = ModBlocks.sellafield_slaked;
                  } else if (l1 >= 59 && l1 <= 64) {
                     block = this.topBlock;
                     b0 = (byte)(this.field_150604_aj & 0xFF);
                     block1 = this.fillerBlock;
                  }

                  if (l1 < 63 && (block == null || block.getMaterial() == Material.air)) {
                     if (this.getFloatTemperature(x, l1, z) < 0.15F) {
                        block = this.topBlock;
                        b0 = 0;
                     } else {
                        block = this.topBlock;
                        b0 = 0;
                     }
                  }

                  k = l;
                  if (l1 >= 62) {
                     blocks[i2] = block;
                     meta[i2] = b0;
                  } else if (l1 < 68) {
                     block = null;
                     block1 = ModBlocks.sellafield_slaked;
                     if (Math.random() > 0.4) {
                        blocks[i2] = ModBlocks.sellafield_slaked;
                        meta[i2] = 8;
                     } else {
                        blocks[i2] = ModBlocks.sellafield_slaked;
                        meta[i2] = 7;
                     }
                  } else {
                     blocks[i2] = block1;
                  }
               } else if (k > 0) {
                  k--;
                  blocks[i2] = block1;
                  if (k == 0 && block1 == Blocks.sand) {
                     k = rand.nextInt(4) + Math.max(0, l1 - 63);
                     block1 = Blocks.sandstone;
                  }
               }
            }
         }
      }
   }
}
