package com.hbm.world.feature;

import com.hbm.blocks.ModBlocks;
import com.hbm.blocks.bomb.BlockCrashedBomb;
import com.hbm.config.GeneralConfig;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public class Dud extends WorldGenerator {
   protected Block[] GetValidSpawnBlocks() {
      return new Block[]{Blocks.grass, Blocks.dirt, Blocks.stone, Blocks.sand, Blocks.sandstone};
   }

   public boolean LocationIsValidSpawn(World world, int x, int y, int z) {
      Block checkBlock = world.getBlock(x, y - 1, z);
      Block blockAbove = world.getBlock(x, y, z);
      Block blockBelow = world.getBlock(x, y - 2, z);

      for (Block i : this.GetValidSpawnBlocks()) {
         if (blockAbove != Blocks.air) {
            return false;
         }

         if (checkBlock == i) {
            return true;
         }

         if (checkBlock == Blocks.snow_layer && blockBelow == i) {
            return true;
         }

         if (checkBlock.getMaterial() == Material.plants && blockBelow == i) {
            return true;
         }
      }

      return false;
   }

   public boolean generate(World world, Random rand, int x, int y, int z) {
      int i = rand.nextInt(1);
      if (i == 0) {
         this.generate_r0(world, rand, x, y, z);
      }

      return true;
   }

   public boolean generate_r0(World world, Random rand, int x, int y, int z) {
      if (!this.LocationIsValidSpawn(world, x, y, z)) {
         return false;
      } else {
         world.setBlock(x, y, z, ModBlocks.crashed_balefire, rand.nextInt(BlockCrashedBomb.EnumDudType.values().length), 3);
         if (GeneralConfig.enableDebugMode) {
            System.out.print("[Debug] Successfully spawned dud at " + x + " " + y + " " + z + "\n");
         }

         return true;
      }
   }
}
