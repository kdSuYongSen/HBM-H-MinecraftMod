// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/tekto/TTree.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.tekto;

import com.hbm.blocks.ModBlocks;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import com.hbm.hashup.space.content.SpacePlanetBlocks;

public class TTree extends WorldGenAbstractTree {
   int offset;
   int smallest;
   int tallest;
   int xz;
   int y;
   boolean vines;
   Block logBlock;
   Block leavBlock;

   public TTree(boolean notify, int offset, int smallest, int tallest, int xz, int y, boolean vines, Block log, Block leaf) {
      super(notify);
      this.offset = offset;
      this.smallest = smallest;
      this.tallest = tallest;
      this.xz = xz;
      this.y = y;
      this.vines = vines;
      this.logBlock = log;
      this.leavBlock = leaf;
   }

   public boolean generate(World world, Random rand, int x, int y, int z) {
      int height = rand.nextInt(this.smallest) + this.tallest;
      if (y >= 1 && y + height + 1 <= 256) {
         Block blockBelow = world.getBlock(x, y - 1, z);
         if (blockBelow != SpacePlanetBlocks.rubber_grass && blockBelow != SpacePlanetBlocks.rubber_silt) {
            return false;
         } else {
            for (int i = 0; i < height; i++) {
               world.setBlock(x, y + i, z, this.logBlock, 0, 2);
            }

            int bulbStartY = y + height - this.offset;
            int bulbRadiusXz = this.xz;
            int bulbRadiusY = this.y;

            for (int dy = -bulbRadiusY; dy <= bulbRadiusY; dy++) {
               for (int dx = -bulbRadiusXz; dx <= bulbRadiusXz; dx++) {
                  for (int dz = -bulbRadiusXz; dz <= bulbRadiusXz; dz++) {
                     if (Math.pow((double)dx / bulbRadiusXz, 2.0) + Math.pow((double)dy / bulbRadiusY, 2.0) + Math.pow((double)dz / bulbRadiusXz, 2.0) <= 1.0) {
                        Block block = world.getBlock(x + dx, bulbStartY + dy, z + dz);
                        if (block.isAir(world, x + dx, bulbStartY + dy, z + dz)) {
                           world.setBlock(x + dx, bulbStartY + dy, z + dz, this.leavBlock, 0, 2);
                           if (this.vines) {
                              for (int i = 0; i < 4; i++) {
                                 int vineX = x + dx + (i % 2 == 0 ? i - 1 : 0);
                                 int vineZ = z + dz + (i % 2 == 1 ? i - 2 : 0);
                                 if (rand.nextInt(12) == 0) {
                                    for (int j = 0; j < rand.nextInt(15); j++) {
                                       int vineY = bulbStartY + dy - j;
                                       if (!world.isAirBlock(vineX, vineY, vineZ)) {
                                          break;
                                       }

                                       world.setBlock(vineX, vineY, vineZ, SpacePlanetBlocks.vinyl_vines, 0, 2);
                                       if (vineX > x + dx) {
                                          world.setBlockMetadataWithNotify(vineX, vineY, vineZ, 2, 2);
                                       } else if (vineX < x + dx) {
                                          world.setBlockMetadataWithNotify(vineX, vineY, vineZ, 1, 2);
                                       } else if (vineZ > z + dz) {
                                          world.setBlockMetadataWithNotify(vineX, vineY, vineZ, 4, 2);
                                       } else if (vineZ < z + dz) {
                                          world.setBlockMetadataWithNotify(vineX, vineY, vineZ, 3, 2);
                                       }
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }

            return true;
         }
      } else {
         return false;
      }
   }
}
