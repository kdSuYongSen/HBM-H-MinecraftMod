// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/noise/MapGenVNoise.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.noise;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.MapGenBase;

public class MapGenVNoise extends MapGenBase {
   public Block fluidBlock;
   public Block surfBlock;
   public Block rockBlock;
   public int cellSize = 32;
   public double crackSize = 2.0;
   public int plateStartY = 55;
   public int plateThickness = 35;
   public double shapeExponent = 2.0;
   public BiomeGenBase applyToBiome;

   public void func_151539_a(IChunkProvider provider, World world, int chunkX, int chunkZ, Block[] blocks) {
      long seed = world.getSeed();
      int startX = chunkX * 16;
      int startZ = chunkZ * 16;

      for (int lx = 0; lx < 16; lx++) {
         for (int lz = 0; lz < 16; lz++) {
            if (this.applyToBiome != null) {
               BiomeGenBase biome = world.getBiomeGenForCoords(lx + chunkX * 16, lz + chunkZ * 16);
               if (biome != this.applyToBiome) {
                  continue;
               }
            }

            int gx = startX + lx;
            int gz = startZ + lz;
            double d0 = Double.MAX_VALUE;
            double d1 = Double.MAX_VALUE;
            int cellX = gx / this.cellSize;
            int cellZ = gz / this.cellSize;

            for (int dx = -2; dx <= 2; dx++) {
               for (int dz = -2; dz <= 2; dz++) {
                  double[] center = this.getCellCenter(cellX + dx, cellZ + dz, seed);
                  double dist = this.distance(gx, gz, center[0], center[1]);
                  if (dist < d0) {
                     d1 = d0;
                     d0 = dist;
                  } else if (dist < d1) {
                     d1 = dist;
                  }
               }
            }

            double edge = d1 - d0;
            if (edge > this.crackSize) {
               double alpha = (edge - this.crackSize) / (this.cellSize - this.crackSize);
               alpha = Math.max(0.0, Math.min(1.0, alpha));
               alpha = Math.pow(alpha, this.shapeExponent);
               int topY = this.plateStartY + (int)(this.plateThickness * alpha);

               for (int y = this.plateStartY; y < topY && y < 256; y++) {
                  int index = (lx * 16 + lz) * 256 + y;
                  if (blocks[index] == Blocks.air || blocks[index] == this.fluidBlock) {
                     blocks[index] = this.rockBlock;
                  }
               }

               if (topY > this.plateStartY) {
                  int topIndex = (lx * 16 + lz) * 256 + (topY - 1);
                  blocks[topIndex] = this.surfBlock;
               }
            }
         }
      }
   }

   private double[] getCellCenter(int cellX, int cellZ, long worldSeed) {
      long hash = cellX * 341873128712L + cellZ * 132897987541L + worldSeed;
      Random rand = new Random(hash);
      double offsetX = (rand.nextDouble() - 0.5) * this.cellSize;
      double offsetZ = (rand.nextDouble() - 0.5) * this.cellSize;
      double centerX = (double)cellX * this.cellSize + this.cellSize / 2.0 + offsetX;
      double centerZ = (double)cellZ * this.cellSize + this.cellSize / 2.0 + offsetZ;
      return new double[]{centerX, centerZ};
   }

   private double distance(double x1, double z1, double x2, double z2) {
      double dx = x1 - x2;
      double dz = z1 - z2;
      return Math.sqrt(dx * dx + dz * dz);
   }
}
