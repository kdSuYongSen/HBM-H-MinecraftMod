package com.hbm.world.gen.terrain;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.generic.BlockDeadPlant;
import com.hbm.world.gen.MapGenBaseMeta;
import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.util.ForgeDirection;

public class MapGenBubble extends MapGenBaseMeta {
   private final int frequency;
   private int minSize = 8;
   private int maxSize = 64;
   public int minY = 15;
   public int rangeY = 25;
   public boolean fuzzy;
   public Block block;
   public Block replace = Blocks.stone;
   public Predicate<BiomeGenBase> canSpawn;

   public MapGenBubble(int frequency) {
      this.frequency = frequency;
   }

   public void setSize(int minSize, int maxSize) {
      this.minSize = minSize;
      this.maxSize = maxSize;
      this.range = maxSize / 8 + 1;
   }

   protected void func_151538_a(World world, int offsetX, int offsetZ, int chunkX, int chunkZ, Block[] blocks) {
      int effecFreq = this.frequency;
      BiomeGenBase biome = world.getBiomeGenForCoords(offsetX * 16, offsetZ * 16);
      if (biome.temperature >= 2.0F && biome.rainfall < 0.1) {
         effecFreq /= 3;
      }

      if (effecFreq <= 0) {
         effecFreq = 1;
      }

      if (this.rand.nextInt(effecFreq) == effecFreq - 1 && (this.canSpawn == null || this.canSpawn.test(biome))) {
         int xCoord = (chunkX - offsetX) * 16 + this.rand.nextInt(16);
         int zCoord = (chunkZ - offsetZ) * 16 + this.rand.nextInt(16);
         int yCoord = this.rand.nextInt(this.rangeY) + this.minY;
         double radius = this.rand.nextInt(this.maxSize - this.minSize) + this.minSize;
         double radiusSqr = radius * radius / 2.0;
         int yMin = Math.max(1, MathHelper.floor_double(yCoord - radius));
         int yMax = Math.min(127, MathHelper.ceiling_double_int(yCoord + radius));

         for (int bx = 15; bx >= 0; bx--) {
            for (int bz = 15; bz >= 0; bz--) {
               for (int by = yMin; by < yMax; by++) {
                  int index = (bx * 16 + bz) * 256 + by;
                  if (blocks[index] == this.replace) {
                     int x = xCoord + bx;
                     int z = zCoord + bz;
                     int y = yCoord - by;
                     double rSqr = x * x + z * z + y * y * 3;
                     if (this.fuzzy) {
                        rSqr -= this.rand.nextDouble() * radiusSqr / 3.0;
                     }

                     if (rSqr < radiusSqr) {
                        blocks[index] = this.block;
                     }
                  }
               }
            }
         }

         if (this.rand.nextInt(1) == 0) {
            this.addSurfaceSpot(xCoord, zCoord, blocks);
         }
      }
   }

   protected void addSurfaceSpot(int xCoord, int zCoord, Block[] blocks) {
      int deadMetaCount = BlockDeadPlant.EnumDeadPlantType.values().length;
      int spotCount = 150;
      int spotWidth = 7;

      for (int i = 0; i < spotCount; i++) {
         int offX = (int)(this.rand.nextGaussian() * spotWidth);
         int offZ = (int)(this.rand.nextGaussian() * spotWidth);
         int rx = offX - xCoord;
         int rz = offZ - zCoord;
         if (rx >= 0 && rx < 16 && rz >= 0 && rz < 16) {
            for (int y = 127; y >= 0; y--) {
               int index = (rx * 16 + rz) * 256 + y;
               if (blocks[index] != null && blocks[index].isOpaqueCube()) {
                  int oy = 1;

                  while (oy > -3) {
                     int subIndex = index + oy;
                     int distSq = offX * offX + offZ * offZ;
                     boolean inner = distSq < spotWidth / 2 * (spotWidth / 2);
                     if (blocks[subIndex] != Blocks.grass && blocks[subIndex] != Blocks.dirt) {
                        if (blocks[subIndex] != Blocks.sand && blocks[subIndex] != ModBlocks.ore_oil_sand) {
                           if (blocks[subIndex] == Blocks.stone) {
                              blocks[subIndex] = ModBlocks.stone_cracked;
                              break;
                           }

                           oy--;
                           continue;
                        }

                        if (this.metas[subIndex] == 1) {
                           blocks[subIndex] = ModBlocks.sand_dirty_red;
                        } else {
                           blocks[subIndex] = ModBlocks.sand_dirty;
                        }
                        break;
                     }

                     blocks[subIndex] = inner ? ModBlocks.dirt_oily : ModBlocks.dirt_dead;
                     if (!inner && oy == 0 && this.rand.nextInt(20) == 0) {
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

      for (int ix = 1; ix < 6; ix++) {
         ForgeDirection dir = ForgeDirection.getOrientation(ix);
         int x = dir.offsetX - xCoord;
         int z = dir.offsetZ - zCoord;
         if (x >= 0 && x < 16 && z >= 0 && z < 16) {
            int solids = 0;

            for (int yx = 127; yx >= 0; yx--) {
               int index = (x * 16 + z) * 256 + yx;
               if (blocks[index] != null) {
                  if (blocks[index].getMaterial().isLiquid()) {
                     break;
                  }

                  if (blocks[index].isOpaqueCube()) {
                     solids++;
                     if (ix > 1) {
                        blocks[index] = ModBlocks.stone_cracked;
                        if (solids >= 4) {
                           break;
                        }
                     } else {
                        if (solids < 3) {
                           blocks[index] = Blocks.air;
                        }

                        if (solids == 3) {
                           blocks[index] = ModBlocks.oil_spill;
                        }

                        if (solids > 3 && solids < 7) {
                           blocks[index] = ModBlocks.stone_cracked;
                        }

                        if (solids >= 7) {
                           break;
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
