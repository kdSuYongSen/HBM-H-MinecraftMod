package com.hbm.world.dungeon;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.RecipesCommon.MetaBlock;
import com.hbm.world.generator.DungeonToolbox;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

public class AncientTomb {
   public void build(World world, Random rand, int x, int y, int z) {
      List<MetaBlock> concrete = Arrays.asList(
         new MetaBlock(ModBlocks.brick_concrete), new MetaBlock(ModBlocks.brick_concrete_broken), new MetaBlock(ModBlocks.brick_concrete_cracked)
      );
      int var23 = 20;
      int yOff = Math.max(world.getHeightValue(x, z), 35) - 5;
      int pySize = 15;

      for (int iy = pySize; iy > 0; iy--) {
         int range = pySize - iy;

         for (int ix = -range; ix <= range; ix++) {
            for (int iz = -range; iz <= range; iz++) {
               if (ix > -range + 1 && ix < range - 1 || iz > -range + 1 && iz < range - 1) {
                  if (iy == 1) {
                     world.setBlock(x + ix, yOff + iy, z + iz, ModBlocks.concrete_smooth);
                  } else if (ix > -range + 1 && ix < range - 1 && iz > -range + 1 && iz < range - 1) {
                     world.setBlockToAir(x + ix, yOff + iy, z + iz);
                  } else {
                     world.setBlock(x + ix, yOff + iy, z + iz, ModBlocks.concrete_smooth);
                  }
               } else {
                  world.setBlock(x + ix, yOff + iy, z + iz, ModBlocks.reinforced_stone);
               }
            }
         }
      }

      DungeonToolbox.generateBox(world, x - 2, yOff + 2, z - 2, 5, 4, 5, concrete);
      world.setBlock(x + 2, yOff + 3, z, ModBlocks.brick_concrete_marked);
      world.setBlock(x - 2, yOff + 3, z, ModBlocks.brick_concrete_marked);
      world.setBlock(x, yOff + 3, z + 2, ModBlocks.brick_concrete_marked);
      world.setBlock(x, yOff + 3, z - 2, ModBlocks.brick_concrete_marked);
      DungeonToolbox.generateBox(world, x + 5, yOff + 2, z + 5, 1, 7, 1, ModBlocks.concrete_pillar);
      DungeonToolbox.generateBox(world, x + 5, yOff + 2, z - 5, 1, 7, 1, ModBlocks.concrete_pillar);
      DungeonToolbox.generateBox(world, x - 5, yOff + 2, z - 5, 1, 7, 1, ModBlocks.concrete_pillar);
      DungeonToolbox.generateBox(world, x - 5, yOff + 2, z + 5, 1, 7, 1, ModBlocks.concrete_pillar);
      int spikeCount = 36 + rand.nextInt(15);
      Vec3 vec = Vec3.createVectorHelper(20.0, 0.0, 0.0);
      float rot = (float)Math.toRadians(360.0F / spikeCount);

      for (int i = 0; i < spikeCount; i++) {
         vec.rotateAroundY(rot);
         double variance = 1.0 + rand.nextDouble() * 0.4;
         int ix = (int)(x + vec.xCoord * variance);
         int izx = (int)(z + vec.zCoord * variance);
         int iy = world.getHeightValue(ix, izx) - 3;

         for (int j = iy; j < iy + 7; j++) {
            world.setBlock(ix, j, izx, ModBlocks.deco_steel, 0, 2);
         }
      }

      Vec3 sVec = Vec3.createVectorHelper(10.0, 0.0, 0.0);
      float sRot = (float)Math.toRadians(11.25);

      for (int i = var23 - 1; i < yOff + 2; i++) {
         int ix = (int)Math.floor(sVec.xCoord);
         int izx = (int)Math.floor(sVec.zCoord);
         int h = i < yOff ? 3 : 2;
         if (i > 40) {
            DungeonToolbox.generateBox(world, x + ix - 1, i, z + izx - 1, 3, h, 3, Blocks.air);
         } else {
            DungeonToolbox.generateBox(world, x + ix - 1, i, z + izx - 1, 3, h, 3, ModBlocks.gas_radon_tomb);
         }

         for (int dx = x + ix - 2; dx < x + ix + 3; dx++) {
            for (int dy = i - 1; dy < i + 4; dy++) {
               for (int dz = z + izx - 2; dz < z + izx + 3; dz++) {
                  Block b = world.getBlock(dx, dy, dz);
                  if (b != Blocks.air
                     && b != ModBlocks.gas_radon_tomb
                     && b != ModBlocks.concrete
                     && b != ModBlocks.concrete_smooth
                     && b != ModBlocks.brick_concrete
                     && b != ModBlocks.brick_concrete_cracked
                     && b != ModBlocks.brick_concrete_broken) {
                     MetaBlock meta = (MetaBlock)DungeonToolbox.getRandom(concrete, rand);
                     world.setBlock(dx, dy, dz, meta.block, meta.meta, 3);
                  }
               }
            }
         }

         sVec.rotateAroundY(sRot);
      }

      for (int dx = x + 4; dx < x + 8; dx++) {
         for (int dy = var23 - 1; dy < var23 + 4; dy++) {
            for (int dzx = z - 2; dzx < z + 3; dzx++) {
               Block b = world.getBlock(dx, dy, dzx);
               if (b != Blocks.air
                  && b != ModBlocks.gas_radon_tomb
                  && b != ModBlocks.concrete
                  && b != ModBlocks.concrete_smooth
                  && b != ModBlocks.brick_concrete
                  && b != ModBlocks.brick_concrete_cracked
                  && b != ModBlocks.brick_concrete_broken) {
                  MetaBlock meta = (MetaBlock)DungeonToolbox.getRandom(concrete, rand);
                  world.setBlock(dx, dy, dzx, meta.block, meta.meta, 3);
               }
            }
         }
      }

      int size = 5;
      int cladding = size - 1;
      int core = size - 2;
      int dimOuter = size * 2 + 1;
      int dimInner = cladding * 2 + 1;
      int dimCore = core * 2 + 1;
      DungeonToolbox.generateBox(world, x - size, var23 - size, z - size, 1, dimOuter, dimOuter, concrete);
      DungeonToolbox.generateBox(world, x - size, var23 - size, z - size, dimOuter, 1, dimOuter, concrete);
      DungeonToolbox.generateBox(world, x - size, var23 - size, z - size, dimOuter, dimOuter, 1, concrete);
      DungeonToolbox.generateBox(world, x + size, var23 - size, z - size, 1, dimOuter, dimOuter, concrete);
      DungeonToolbox.generateBox(world, x - size, var23 + size, z - size, dimOuter, 1, dimOuter, concrete);
      DungeonToolbox.generateBox(world, x - size, var23 - size, z + size, dimOuter, dimOuter, 1, concrete);
      DungeonToolbox.generateBox(world, x - cladding, var23 - cladding, z - cladding, 1, dimInner, dimInner, ModBlocks.brick_obsidian);
      DungeonToolbox.generateBox(world, x - cladding, var23 - cladding, z - cladding, dimInner, 1, dimInner, ModBlocks.brick_obsidian);
      DungeonToolbox.generateBox(world, x - cladding, var23 - cladding, z - cladding, dimInner, dimInner, 1, ModBlocks.brick_obsidian);
      DungeonToolbox.generateBox(world, x + cladding, var23 - cladding, z - cladding, 1, dimInner, dimInner, ModBlocks.brick_obsidian);
      DungeonToolbox.generateBox(world, x - cladding, var23 + cladding, z - cladding, dimInner, 1, dimInner, ModBlocks.brick_obsidian);
      DungeonToolbox.generateBox(world, x - cladding, var23 - cladding, z + cladding, dimInner, dimInner, 1, ModBlocks.brick_obsidian);
      DungeonToolbox.generateBox(world, x - core, var23 - core, z - core, dimCore, dimCore, dimCore, ModBlocks.ancient_scrap);
      DungeonToolbox.generateBox(world, x + 6, var23 - 2, z - 1, 2, 1, 3, concrete);
      DungeonToolbox.generateBox(world, x + 4, var23 - 1, z - 1, 5, 3, 3, ModBlocks.gas_radon_tomb);
      DungeonToolbox.generateBox(world, x + 6, var23 + 2, z - 1, 2, 1, 3, concrete);
   }
}
