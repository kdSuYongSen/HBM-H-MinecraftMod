// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/world/gen/terrain/MapGenBedrockOil.java（1:1，仅重写包名）
package com.hbm.hashup.space.world.gen.terrain;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockDeadPlant;
import com.hbm.blocks.generic.BlockNTMFlower;
import com.hbm.world.gen.MapGenBaseMeta;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import com.hbm.hashup.space.content.SpacePlanetBlocks;

public class SpaceMapGenBedrockOil extends MapGenBaseMeta {
   private final int frequency;
   public Block block = ModBlocks.ore_bedrock_oil;
   public Block replace = Blocks.stone;
   public byte meta = 0;
   public int spotWidth = 5;
   public int spotCount = 50;
   public boolean addWillows = true;

   public SpaceMapGenBedrockOil(int frequency) {
      this.frequency = frequency;
      this.range = 4;
   }

   protected void func_151538_a(World world, int offsetX, int offsetZ, int chunkX, int chunkZ, Block[] blocks) {
      if (this.rand.nextInt(this.frequency) == this.frequency - 2) {
         int xCoord = (chunkX - offsetX) * 16 + this.rand.nextInt(16);
         int zCoord = (chunkZ - offsetZ) * 16 + this.rand.nextInt(16);

         for (int bx = 15; bx >= 0; bx--) {
            for (int bz = 15; bz >= 0; bz--) {
               for (int y = 0; y < 5; y++) {
                  int index = (bx * 16 + bz) * 256 + y;
                  if (blocks[index] == this.replace || blocks[index] == Blocks.bedrock) {
                     int x = xCoord + bx;
                     int z = zCoord + bz;
                     if (Math.abs(x) < 5 && Math.abs(z) < 5 && Math.abs(x) + Math.abs(y) + Math.abs(z) <= 6) {
                        blocks[index] = this.block;
                        this.metas[index] = this.meta;
                     }
                  }
               }
            }
         }

         int deadMetaCount = BlockDeadPlant.EnumDeadPlantType.values().length;

         for (int i = 0; i < this.spotCount; i++) {
            int rx = (int)(this.rand.nextGaussian() * this.spotWidth) - xCoord;
            int rz = (int)(this.rand.nextGaussian() * this.spotWidth) - zCoord;
            if (rx >= 0 && rx < 16 && rz >= 0 && rz < 16) {
               for (int yx = 127; yx >= 0; yx--) {
                  int index = (rx * 16 + rz) * 256 + yx;
                  if (blocks[index] != null && blocks[index].isOpaqueCube()) {
                     int oy = 1;

                     while (oy > -3) {
                        int subIndex = index + oy;
                        if (blocks[subIndex] != Blocks.grass && blocks[subIndex] != Blocks.dirt) {
                           if (blocks[subIndex] != Blocks.sand && blocks[subIndex] != ModBlocks.ore_oil_sand) {
                              if (blocks[subIndex] == Blocks.stone) {
                                 blocks[subIndex] = ModBlocks.stone_cracked;
                                 break;
                              }

                              if (blocks[subIndex] != SpacePlanetBlocks.rubber_silt
                                 && blocks[subIndex] != SpacePlanetBlocks.rubber_grass
                                 && blocks[subIndex] != SpacePlanetBlocks.vinyl_sand) {
                                 oy--;
                                 continue;
                              }

                              blocks[subIndex] = ModBlocks.sellafield_slaked;
                              break;
                           }

                           if (this.metas[subIndex] == 1) {
                              blocks[subIndex] = ModBlocks.sand_dirty_red;
                           } else {
                              blocks[subIndex] = ModBlocks.sand_dirty;
                           }
                           break;
                        }

                        blocks[subIndex] = this.rand.nextInt(10) == 0 ? ModBlocks.dirt_oily : ModBlocks.dirt_dead;
                        if (this.addWillows && oy == 0 && this.rand.nextInt(50) == 0) {
                           blocks[subIndex + 1] = ModBlocks.plant_flower;
                           this.metas[subIndex + 1] = (byte)BlockNTMFlower.EnumFlowerType.CD0.ordinal();
                        }

                        if (oy == 0 && this.rand.nextInt(20) == 0) {
                           blocks[subIndex + 1] = ModBlocks.plant_dead;
                           this.metas[subIndex + 1] = (byte)this.rand.nextInt(deadMetaCount);
                        }
                        break;
                     }
                     break;
                  }
               }
            }
         }
      }
   }
}
