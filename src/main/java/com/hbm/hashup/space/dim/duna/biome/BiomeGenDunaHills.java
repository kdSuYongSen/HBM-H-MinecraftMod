// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/duna/biome/BiomeGenDunaHills.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.duna.biome;

import com.hbm.blocks.BlockEnums;
import com.hbm.blocks.ModBlocks;
import java.util.Arrays;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase.Height;
import net.minecraft.world.gen.NoiseGeneratorPerlin;
import com.hbm.hashup.space.content.SpacePlanetBlocks;

public class BiomeGenDunaHills extends BiomeGenBaseDuna {
   public static final Height height = new Height(0.525F, 0.51F);
   private byte[] field_150621_aC;
   private long seed;
   private NoiseGeneratorPerlin perlin1;
   private NoiseGeneratorPerlin perlin2;
   private NoiseGeneratorPerlin perlin3;
   private boolean field_150626_aH;
   private boolean field_150620_aI;

   public BiomeGenDunaHills(int id) {
      super(id);
      this.setBiomeName("Weathered Dunaian Hills");
      this.setHeight(height);
   }

   public void genTerrainBlocks(World world, Random rand, Block[] blocks, byte[] metas, int x, int z, double noise) {
      if (this.field_150621_aC == null || this.seed != world.getSeed()) {
         this.generateBuffers(world.getSeed());
      }

      if (this.perlin1 == null || this.perlin2 == null || this.seed != world.getSeed()) {
         Random random1 = new Random(this.seed);
         this.perlin1 = new NoiseGeneratorPerlin(random1, 4);
         this.perlin2 = new NoiseGeneratorPerlin(random1, 1);
      }

      this.seed = world.getSeed();
      double d5 = 0.0;
      if (this.field_150626_aH) {
         int k = (x & -16) + (z & 15);
         int l = (z & -16) + (x & 15);
         double d1 = Math.min(Math.abs(noise), this.perlin1.func_151601_a(k * 0.25, l * 0.25));
         if (d1 > 0.0) {
            double d2 = 0.001953125;
            double d3 = Math.abs(this.perlin2.func_151601_a(k * d2, l * d2));
            d5 = d1 * d1 * 2.5;
            double d4 = Math.ceil(d3 * 50.0) + 14.0;
            if (d5 > d4) {
               d5 = d4;
            }

            d5 += 64.0;
         }
      }

      int k = x & 15;
      int l = z & 15;
      Block block = SpacePlanetBlocks.ferric_clay;
      Block block2 = this.fillerBlock;
      int i1 = (int)(noise / 3.0 + 3.0 + rand.nextDouble() * 0.25);
      boolean flag1 = Math.cos(noise / 3.0 * Math.PI) > 0.0;
      int j1 = -1;
      boolean flag2 = false;
      int k1 = blocks.length / 256;

      for (int l1 = 255; l1 >= 0; l1--) {
         int i2 = (l * 16 + k) * k1 + l1;
         if ((blocks[i2] == null || blocks[i2].getMaterial() == Material.air) && l1 < (int)d5) {
            blocks[i2] = SpacePlanetBlocks.duna_rock;
         }

         if (l1 <= 0 + rand.nextInt(5)) {
            blocks[i2] = Blocks.bedrock;
         } else {
            Block block1 = blocks[i2];
            if (block1 == null || block1.getMaterial() == Material.air) {
               j1 = -1;
            } else if (block1 == SpacePlanetBlocks.duna_rock) {
               if (j1 == -1) {
                  flag2 = false;
                  if (i1 <= 0) {
                     block = null;
                     block2 = SpacePlanetBlocks.duna_rock;
                  } else if (l1 >= 59 && l1 <= 64) {
                     block = SpacePlanetBlocks.ferric_clay;
                     block2 = this.fillerBlock;
                  }

                  if (l1 < 63 && (block == null || block.getMaterial() == Material.air)) {
                     block = Blocks.water;
                  }

                  j1 = i1 + Math.max(0, l1 - 63);
                  if (l1 >= 62) {
                     if (this.field_150620_aI && l1 > 86 + i1 * 2) {
                        if (flag1) {
                           blocks[i2] = SpacePlanetBlocks.duna_sands;
                        } else {
                           blocks[i2] = SpacePlanetBlocks.duna_sands;
                        }
                     } else if (l1 > 66 + i1) {
                        byte b0 = 16;
                        if (l1 < 64 || l1 > 127) {
                           b0 = 1;
                        } else if (!flag1) {
                           b0 = this.func_150618_d(x, l1, z);
                        }

                        if (b0 < 16) {
                           blocks[i2] = Blocks.stained_hardened_clay;
                           metas[i2] = 14;
                        } else {
                           blocks[i2] = SpacePlanetBlocks.duna_rock;
                        }
                     } else {
                        blocks[i2] = this.topBlock;
                        flag2 = true;
                     }
                  } else {
                     blocks[i2] = block2;
                  }
               } else if (j1 > 0) {
                  j1--;
                  if (flag2) {
                     blocks[i2] = SpacePlanetBlocks.ferric_clay;
                  } else {
                     byte b0x = this.func_150618_d(x, l1, z);
                     if (b0x == 4) {
                        blocks[i2] = SpacePlanetBlocks.ferric_clay;
                     } else if (b0x == 0) {
                        blocks[i2] = ModBlocks.stone_resource;
                        metas[i2] = (byte)BlockEnums.EnumStoneType.LIMESTONE.ordinal();
                     } else if (b0x < 16) {
                        blocks[i2] = Blocks.stained_hardened_clay;
                        metas[i2] = b0x;
                     } else {
                        blocks[i2] = SpacePlanetBlocks.duna_rock;
                     }
                  }
               }
            }
         }
      }
   }

   public void generateBuffers(long seed) {
      this.field_150621_aC = new byte[64];
      Arrays.fill(this.field_150621_aC, (byte)16);
      Random random = new Random(seed);
      this.perlin3 = new NoiseGeneratorPerlin(random, 1);

      for (int j = 0; j < 64; j++) {
         j += random.nextInt(5) + 1;
         if (j < 64) {
            this.field_150621_aC[j] = 1;
         }
      }

      int var13 = random.nextInt(4) + 2;

      for (int k = 0; k < var13; k++) {
         int l = random.nextInt(3) + 1;
         int i1 = random.nextInt(64);

         for (int j1 = 0; i1 + j1 < 64 && j1 < l; j1++) {
            this.field_150621_aC[i1 + j1] = 4;
         }
      }

      int var14 = random.nextInt(4) + 2;

      for (int l = 0; l < var14; l++) {
         int i1 = random.nextInt(3) + 2;
         int j1 = random.nextInt(64);

         for (int k1 = 0; j1 + k1 < 64 && k1 < i1; k1++) {
            this.field_150621_aC[j1 + k1] = 12;
         }
      }

      int var16 = random.nextInt(4) + 2;

      for (int i1 = 0; i1 < var16; i1++) {
         int j1 = random.nextInt(3) + 1;
         int k1 = random.nextInt(64);

         for (int l1 = 0; k1 + l1 < 64 && l1 < j1; l1++) {
            this.field_150621_aC[k1 + l1] = 14;
         }
      }

      int var19 = random.nextInt(3) + 3;
      int j1 = 0;

      for (int k1 = 0; k1 < var19; k1++) {
         byte b0 = 1;
         j1 += random.nextInt(16) + 4;

         for (int i2 = 0; j1 + i2 < 64 && i2 < b0; i2++) {
            this.field_150621_aC[j1 + i2] = 0;
            if (j1 + i2 > 1 && random.nextBoolean()) {
               this.field_150621_aC[j1 + i2 - 1] = 8;
            }

            if (j1 + i2 < 63 && random.nextBoolean()) {
               this.field_150621_aC[j1 + i2 + 1] = 8;
            }
         }
      }
   }

   private byte func_150618_d(int p_150618_1_, int p_150618_2_, int p_150618_3_) {
      int l = (int)Math.round(this.perlin3.func_151601_a(p_150618_1_ * 1.0 / 512.0, p_150618_1_ * 1.0 / 512.0) * 2.0);
      return this.field_150621_aC[(p_150618_2_ + l + 64) % 64];
   }
}
