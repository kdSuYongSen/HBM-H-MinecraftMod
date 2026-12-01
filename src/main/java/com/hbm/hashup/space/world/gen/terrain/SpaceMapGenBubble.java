// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/world/gen/terrain/MapGenBubble.java（1:1，仅重写包名）
package com.hbm.hashup.space.world.gen.terrain;

import com.hbm.world.gen.MapGenBaseMeta;
import java.util.function.Predicate;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;

public class SpaceMapGenBubble extends MapGenBaseMeta {
   private final int frequency;
   private int minSize = 8;
   private int maxSize = 64;
   public int minY = 0;
   public int rangeY = 25;
   public boolean fuzzy;
   public Block block;
   public byte meta = 0;
   public Block replace = Blocks.stone;
   public Predicate<BiomeGenBase> canSpawn;

   public SpaceMapGenBubble(int frequency) {
      this.frequency = frequency;
   }

   public void setSize(int minSize, int maxSize) {
      this.minSize = minSize;
      this.maxSize = maxSize;
      this.range = maxSize / 8 + 1;
   }

   protected void func_151538_a(World world, int offsetX, int offsetZ, int chunkX, int chunkZ, Block[] blocks) {
      if (this.rand.nextInt(this.frequency) == this.frequency - 1
         && (this.canSpawn == null || this.canSpawn.test(world.getBiomeGenForCoords(offsetX * 16, offsetZ * 16)))) {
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
                        this.metas[index] = this.meta;
                     }
                  }
               }
            }
         }
      }
   }
}
