package com.hbm.world.gen.terrain;

import net.minecraft.block.Block;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.MapGenBase;

public class MapGenCrater extends MapGenBase {
   private int frequency = 100;
   private int minSize = 8;
   private int maxSize = 64;
   public Block regolith;
   public Block rock;
   public BiomeGenBase targetBiome;

   public MapGenCrater(int frequency) {
      this.frequency = frequency;
   }

   public void setSize(int minSize, int maxSize) {
      this.minSize = minSize;
      this.maxSize = maxSize;
      this.range = maxSize / 8 + 1;
   }

   private double depthFunc(double x, double rad, double depth) {
      return -Math.pow(x, 2.0) / Math.pow(rad, 2.0) * depth + depth;
   }

   protected void func_151538_a(World world, int offsetX, int offsetZ, int chunkX, int chunkZ, Block[] blocks) {
      if (this.rand.nextInt(this.frequency) == 0 && (this.targetBiome == null || this.targetBiome == world.getBiomeGenForCoords(offsetX * 16, offsetZ * 16))) {
         int xCoord = -offsetX + chunkX;
         int zCoord = -offsetZ + chunkZ;
         double radius = this.rand.nextInt(this.maxSize - this.minSize) + this.minSize;
         double depth = radius * 0.35;

         for (int bx = 15; bx >= 0; bx--) {
            for (int bz = 15; bz >= 0; bz--) {
               for (int y = 127; y >= 0; y--) {
                  int index = (bx * 16 + bz) * 256 + y;
                  if (blocks[index] != null && (blocks[index].isOpaqueCube() || blocks[index].getMaterial().isLiquid())) {
                     int x = xCoord * 16 + bx;
                     int z = zCoord * 16 + bz;
                     double r = Math.sqrt(x * x + z * z);
                     if (r - this.rand.nextInt(3) <= radius) {
                        int dep = (int)MathHelper.clamp_double(this.depthFunc(r, radius, depth), 0.0, y - 1);

                        for (int i = 0; i < dep; i++) {
                           blocks[index - i] = null;
                        }

                        index -= dep;
                        y -= dep;
                        dep = Math.min(3, y - 1);
                        if (r + this.rand.nextInt(3) <= radius / 3.0) {
                           for (int i = 0; i < dep; i++) {
                              blocks[index - i] = this.regolith;
                           }
                        } else {
                           for (int i = 0; i < dep; i++) {
                              blocks[index - i] = this.rock;
                           }
                        }
                     }
                     break;
                  }
               }
            }
         }
      }
   }
}
