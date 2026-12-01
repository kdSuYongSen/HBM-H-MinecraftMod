// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/mapgen/MapGenTiltedSpires.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.mapgen;

import com.hbm.hashup.space.dim.noise.DoublePerlinNoiseSampler;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.MapGenBase;

public class MapGenTiltedSpires extends MapGenBase {
   private final int chanceHigh;
   private final int chanceLow;
   private final float threshold;
   public int minSize = 6;
   public int maxSize = 16;
   public float minPoint = 0.5F;
   public float maxPoint = 4.0F;
   public float minTilt = 0.2F;
   public float maxTilt = 2.5F;
   public boolean curve = false;
   public int mid = 64;
   public Block regolith;
   public Block rock;
   private DoublePerlinNoiseSampler perlin;

   public MapGenTiltedSpires(int chanceHigh, int chanceLow, float threshold) {
      this.chanceHigh = chanceHigh;
      this.chanceLow = chanceLow;
      this.threshold = threshold * 2.0F - 1.0F;
      this.range = 4;
   }

   public void setRange(int range) {
      this.range = range;
   }

   public void func_151539_a(IChunkProvider chunk, World world, int chunkX, int chunkZ, Block[] blocks) {
      if (this.worldObj != world) {
         this.rand.setSeed(world.getSeed() + 69L);
         this.perlin = DoublePerlinNoiseSampler.create(new Random(this.rand.nextLong()), -8, 1.0, 2.0);
      }

      super.func_151539_a(chunk, world, chunkX, chunkZ, blocks);
   }

   protected void func_151538_a(World world, int offsetX, int offsetZ, int chunkX, int chunkZ, Block[] blocks) {
      int chance = this.perlin.sample(offsetX * 16, 0.0, offsetZ * 16) > this.threshold ? this.chanceHigh : this.chanceLow;
      if (this.rand.nextInt(chance) == Math.abs(offsetX) % chance && this.rand.nextInt(chance) == Math.abs(offsetZ) % chance) {
         float coneRadius = this.rand.nextInt(this.maxSize - this.minSize) + this.minSize;
         float stretch = 1.0F / (this.rand.nextFloat() * this.rand.nextFloat() * (this.maxPoint - this.minPoint) + this.minPoint);
         float direction = this.rand.nextFloat() * (float) Math.PI * 2.0F;
         float tilt = this.rand.nextFloat() * (this.maxTilt - this.minTilt) + this.minTilt;
         if (this.curve) {
            tilt = (float)(tilt * 0.01);
         }

         int xCoord = -offsetX + chunkX;
         int zCoord = -offsetZ + chunkZ;
         float tx = (float)Math.cos(direction) * tilt;
         float tz = (float)Math.sin(direction) * tilt;
         int ox = (int)(tx * (this.curve ? 800 : 8));
         int oz = (int)(tz * (this.curve ? 800 : 8));

         for (int bx = 15; bx >= 0; bx--) {
            for (int bz = 15; bz >= 0; bz--) {
               int d = 0;

               for (int y = this.mid + 63; y >= 0; y--) {
                  int index = (bx * 16 + bz) * 256 + y;
                  if (blocks[index] != null && blocks[index].isOpaqueCube()) {
                     break;
                  }

                  int x = xCoord * 16 + bx - ox;
                  int z = zCoord * 16 + bz - oz;
                  int oy = y - this.mid;
                  float factor = oy;
                  if (this.curve) {
                     factor *= factor;
                  }

                  x = (int)(x + tx * factor);
                  z = (int)(z + tz * factor);
                  float rs = x * x + z * z;
                  float radiusSqr = coneRadius - oy * stretch;
                  if (radiusSqr > 0.0F) {
                     radiusSqr *= radiusSqr;
                  }

                  if (rs < radiusSqr) {
                     blocks[index] = this.rock;
                     if (d == 1) {
                        blocks[index + 1] = this.regolith;
                     }

                     d++;
                  } else if (d > 0) {
                     break;
                  }
               }
            }
         }
      }
   }
}
