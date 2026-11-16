package com.hbm.world.dungeon;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.GeneralConfig;
import com.hbm.itempool.ItemPool;
import com.hbm.lib.Library;
import com.hbm.tileentity.bomb.TileEntitySellafield;
import com.hbm.tileentity.machine.storage.TileEntityCrateSteel;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemDoor;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraft.world.World;
import net.minecraft.world.gen.feature.WorldGenerator;

public class Barrel extends WorldGenerator {
   Block Block1 = ModBlocks.reinforced_brick;
   Block Block2 = ModBlocks.sellafield_slaked;
   Block Block3 = ModBlocks.brick_concrete;
   Block sellafield;
   Block Block10;
   Block Block11;
   Block Block12;

   public Barrel() {
      this.sellafield = ModBlocks.sellafield;
      this.Block10 = ModBlocks.deco_lead;
      this.Block11 = ModBlocks.reinforced_glass;
      this.Block12 = ModBlocks.toxic_block;
   }

   protected Block[] GetValidSpawnBlocks() {
      return new Block[]{Blocks.grass, Blocks.dirt, Blocks.sand, Blocks.stone, Blocks.sandstone};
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
      if (this.LocationIsValidSpawn(world, x, y, z)
         && this.LocationIsValidSpawn(world, x + 4, y, z)
         && this.LocationIsValidSpawn(world, x + 4, y, z + 6)
         && this.LocationIsValidSpawn(world, x, y, z + 6)) {
         world.setBlock(x + 1, y + -1, z + 0, this.Block1, 0, 3);
         world.setBlock(x + 2, y + -1, z + 0, this.Block1, 0, 3);
         world.setBlock(x + 3, y + -1, z + 0, this.Block1, 0, 3);
         world.setBlock(x + 0, y + -1, z + 1, this.Block1, 0, 3);
         world.setBlock(x + 1, y + -1, z + 1, this.Block1, 0, 3);
         world.setBlock(x + 2, y + -1, z + 1, this.Block1, 0, 3);
         world.setBlock(x + 3, y + -1, z + 1, this.Block1, 0, 3);
         world.setBlock(x + 4, y + -1, z + 1, this.Block1, 0, 3);
         world.setBlock(x + 0, y + -1, z + 2, this.Block1, 0, 3);
         world.setBlock(x + 1, y + -1, z + 2, this.Block1, 0, 3);
         world.setBlock(x + 2, y + -1, z + 2, this.Block1, 0, 3);
         world.setBlock(x + 3, y + -1, z + 2, this.Block1, 0, 3);
         world.setBlock(x + 4, y + -1, z + 2, this.Block1, 0, 3);
         world.setBlock(x + 0, y + -1, z + 3, this.Block1, 0, 3);
         world.setBlock(x + 1, y + -1, z + 3, this.Block1, 0, 3);
         world.setBlock(x + 2, y + -1, z + 3, this.Block1, 0, 3);
         world.setBlock(x + 3, y + -1, z + 3, this.Block1, 0, 3);
         world.setBlock(x + 4, y + -1, z + 3, this.Block1, 0, 3);
         world.setBlock(x + 1, y + -1, z + 4, this.Block1, 0, 3);
         world.setBlock(x + 2, y + -1, z + 4, this.Block1, 0, 3);
         world.setBlock(x + 3, y + -1, z + 4, this.Block1, 0, 3);
         world.setBlock(x + 1, y + -1, z + 5, this.Block1, 0, 3);
         world.setBlock(x + 2, y + -1, z + 5, this.Block1, 0, 3);
         world.setBlock(x + 3, y + -1, z + 5, this.Block1, 0, 3);
         world.setBlock(x + 1, y + -1, z + 6, this.Block1, 0, 3);
         world.setBlock(x + 2, y + -1, z + 6, this.Block1, 0, 3);
         world.setBlock(x + 3, y + -1, z + 6, this.Block1, 0, 3);
         world.setBlock(x + 1, y + 0, z + 0, this.Block2, 0, 3);
         world.setBlock(x + 2, y + 0, z + 0, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 3, y + 0, z + 0, this.Block2, 0, 3);
         world.setBlock(x + 0, y + 0, z + 1, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 0, z + 1, this.sellafield, 3, 3);
         world.setBlock(x + 2, y + 0, z + 1, this.sellafield, 4, 3);
         world.setBlock(x + 3, y + 0, z + 1, this.sellafield, 3, 3);
         world.setBlock(x + 4, y + 0, z + 1, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 0, y + 0, z + 2, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 0, z + 2, this.sellafield, 4, 3);
         world.setBlock(x + 2, y + 0, z + 2, this.sellafield, 5, 3);
         if (world.getTileEntity(x + 2, y + 0, z + 2) instanceof TileEntitySellafield) {
            ((TileEntitySellafield)world.getTileEntity(x + 2, y + 0, z + 2)).radius = 2.5;
         }

         world.setBlock(x + 3, y + 0, z + 2, this.sellafield, 4, 3);
         world.setBlock(x + 4, y + 0, z + 2, this.Block2, 0, 3);
         world.setBlock(x + 0, y + 0, z + 3, this.Block2, 0, 3);
         world.setBlock(x + 1, y + 0, z + 3, this.sellafield, 4, 3);
         world.setBlock(x + 2, y + 0, z + 3, this.sellafield, 3, 3);
         world.setBlock(x + 3, y + 0, z + 3, this.sellafield, 4, 3);
         world.setBlock(x + 4, y + 0, z + 3, this.Block2, 0, 3);
         world.setBlock(x + 1, y + 0, z + 4, this.Block2, 0, 3);
         world.setBlock(x + 2, y + 0, z + 4, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 3, y + 0, z + 4, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 1, z + 0, this.Block2, 0, 3);
         world.setBlock(x + 2, y + 1, z + 0, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 3, y + 1, z + 0, this.Block2, 0, 3);
         world.setBlock(x + 0, y + 1, z + 1, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 1, z + 1, this.sellafield, 2, 3);
         world.setBlock(x + 2, y + 1, z + 1, this.sellafield, 3, 3);
         world.setBlock(x + 3, y + 1, z + 1, this.sellafield, 3, 3);
         world.setBlock(x + 4, y + 1, z + 1, this.Block2, 0, 3);
         world.setBlock(x + 0, y + 1, z + 2, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 1, z + 2, this.sellafield, 3, 3);
         world.setBlock(x + 2, y + 1, z + 2, ModBlocks.crate_steel, 0, 3);
         if (world.getBlock(x + 2, y + 1, z + 2) == ModBlocks.crate_steel) {
            WeightedRandomChestContent.generateChestContents(
               rand, ItemPool.getPool("POOL_EXPENSIVE"), (TileEntityCrateSteel)world.getTileEntity(x + 2, y + 1, z + 2), 16
            );
         }

         world.setBlock(x + 3, y + 1, z + 2, this.sellafield, 3, 3);
         world.setBlock(x + 4, y + 1, z + 2, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 0, y + 1, z + 3, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 1, z + 3, this.sellafield, 3, 3);
         world.setBlock(x + 2, y + 1, z + 3, this.sellafield, 2, 3);
         world.setBlock(x + 3, y + 1, z + 3, this.sellafield, 3, 3);
         world.setBlock(x + 4, y + 1, z + 3, this.Block2, 0, 3);
         world.setBlock(x + 1, y + 1, z + 4, this.Block2, 0, 3);
         world.setBlock(x + 2, y + 1, z + 4, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 3, y + 1, z + 4, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 2, z + 0, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 2, y + 2, z + 0, this.Block2, 0, 3);
         world.setBlock(x + 3, y + 2, z + 0, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 0, y + 2, z + 1, this.Block2, 0, 3);
         world.setBlock(x + 1, y + 2, z + 1, this.sellafield, 1, 3);
         world.setBlock(x + 2, y + 2, z + 1, this.sellafield, 2, 3);
         world.setBlock(x + 3, y + 2, z + 1, this.sellafield, 2, 3);
         world.setBlock(x + 4, y + 2, z + 1, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 0, y + 2, z + 2, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 2, z + 2, this.sellafield, 2, 3);
         world.setBlock(x + 2, y + 2, z + 2, this.sellafield, 4, 3);
         world.setBlock(x + 3, y + 2, z + 2, this.sellafield, 2, 3);
         world.setBlock(x + 4, y + 2, z + 2, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 0, y + 2, z + 3, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 2, z + 3, this.sellafield, 2, 3);
         world.setBlock(x + 2, y + 2, z + 3, this.sellafield, 1, 3);
         world.setBlock(x + 3, y + 2, z + 3, this.sellafield, 2, 3);
         world.setBlock(x + 4, y + 2, z + 3, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 2, z + 4, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 2, y + 2, z + 4, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 3, y + 2, z + 4, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 3, z + 0, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 2, y + 3, z + 0, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 3, y + 3, z + 0, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 0, y + 3, z + 1, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 3, z + 1, this.sellafield, 1, 3);
         world.setBlock(x + 2, y + 3, z + 1, this.sellafield, 1, 3);
         world.setBlock(x + 3, y + 3, z + 1, this.sellafield, 1, 3);
         world.setBlock(x + 4, y + 3, z + 1, this.Block2, 0, 3);
         world.setBlock(x + 0, y + 3, z + 2, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 3, z + 2, this.sellafield, 1, 3);
         world.setBlock(x + 2, y + 3, z + 2, this.sellafield, 3, 3);
         world.setBlock(x + 3, y + 3, z + 2, this.sellafield, 1, 3);
         world.setBlock(x + 4, y + 3, z + 2, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 0, y + 3, z + 3, this.Block2, 0, 3);
         world.setBlock(x + 1, y + 3, z + 3, this.sellafield, 1, 3);
         world.setBlock(x + 2, y + 3, z + 3, this.sellafield, 0, 3);
         world.setBlock(x + 3, y + 3, z + 3, this.sellafield, 1, 3);
         world.setBlock(x + 4, y + 3, z + 3, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 3, z + 4, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 2, y + 3, z + 4, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 3, y + 3, z + 4, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 4, z + 0, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 2, y + 4, z + 0, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 3, y + 4, z + 0, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 0, y + 4, z + 1, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 4, z + 1, this.sellafield, 0, 3);
         world.setBlock(x + 2, y + 4, z + 1, this.sellafield, 1, 3);
         world.setBlock(x + 3, y + 4, z + 1, this.sellafield, 0, 3);
         world.setBlock(x + 4, y + 4, z + 1, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 0, y + 4, z + 2, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 4, z + 2, this.sellafield, 0, 3);
         world.setBlock(x + 2, y + 4, z + 2, this.sellafield, 2, 3);
         world.setBlock(x + 3, y + 4, z + 2, this.sellafield, 1, 3);
         world.setBlock(x + 4, y + 4, z + 2, this.Block2, 0, 3);
         world.setBlock(x + 0, y + 4, z + 3, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 4, z + 3, this.sellafield, 1, 3);
         world.setBlock(x + 2, y + 4, z + 3, this.sellafield, 0, 3);
         world.setBlock(x + 3, y + 4, z + 3, this.sellafield, 0, 3);
         world.setBlock(x + 4, y + 4, z + 3, this.Block2, 0, 3);
         world.setBlock(x + 1, y + 4, z + 4, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 2, y + 4, z + 4, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 3, y + 4, z + 4, this.Block2, 0, 3);
         world.setBlock(x + 1, y + 5, z + 0, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 2, y + 5, z + 0, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 3, y + 5, z + 0, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 0, y + 5, z + 1, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 5, z + 1, this.sellafield, 0, 3);
         world.setBlock(x + 2, y + 5, z + 1, this.sellafield, 0, 3);
         world.setBlock(x + 3, y + 5, z + 1, this.sellafield, 0, 3);
         world.setBlock(x + 4, y + 5, z + 1, this.Block2, 0, 3);
         world.setBlock(x + 0, y + 5, z + 2, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 5, z + 2, this.Block12, 0, 3);
         world.setBlock(x + 2, y + 5, z + 2, this.sellafield, 1, 3);
         world.setBlock(x + 3, y + 5, z + 2, this.Block12, 0, 3);
         world.setBlock(x + 4, y + 5, z + 2, Blocks.air, 0, 3);
         world.setBlock(x + 0, y + 5, z + 3, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 5, z + 3, this.sellafield, 0, 3);
         world.setBlock(x + 2, y + 5, z + 3, this.sellafield, 0, 3);
         world.setBlock(x + 3, y + 5, z + 3, this.Block12, 0, 3);
         world.setBlock(x + 4, y + 5, z + 3, this.Block2, 0, 3);
         world.setBlock(x + 1, y + 5, z + 4, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 2, y + 5, z + 4, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 3, y + 5, z + 4, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 6, z + 0, this.Block10, 0, 3);
         world.setBlock(x + 2, y + 6, z + 0, this.Block10, 0, 3);
         world.setBlock(x + 3, y + 6, z + 0, this.Block10, 0, 3);
         world.setBlock(x + 0, y + 6, z + 1, this.Block10, 0, 3);
         world.setBlock(x + 1, y + 6, z + 1, this.Block12, 0, 3);
         world.setBlock(x + 2, y + 6, z + 1, this.Block12, 0, 3);
         world.setBlock(x + 3, y + 6, z + 1, this.Block12, 0, 3);
         world.setBlock(x + 4, y + 6, z + 1, this.Block10, 0, 3);
         world.setBlock(x + 0, y + 6, z + 2, this.Block10, 0, 3);
         world.setBlock(x + 1, y + 6, z + 2, this.Block12, 0, 3);
         world.setBlock(x + 2, y + 6, z + 2, this.sellafield, 0, 3);
         world.setBlock(x + 3, y + 6, z + 2, this.Block12, 0, 3);
         world.setBlock(x + 4, y + 6, z + 2, this.Block10, 0, 3);
         world.setBlock(x + 0, y + 6, z + 3, this.Block10, 0, 3);
         world.setBlock(x + 1, y + 6, z + 3, this.Block12, 0, 3);
         world.setBlock(x + 2, y + 6, z + 3, this.Block12, 0, 3);
         world.setBlock(x + 3, y + 6, z + 3, this.Block12, 0, 3);
         world.setBlock(x + 4, y + 6, z + 3, this.Block10, 0, 3);
         world.setBlock(x + 1, y + 6, z + 4, this.Block10, 0, 3);
         world.setBlock(x + 2, y + 6, z + 4, this.Block10, 0, 3);
         world.setBlock(x + 3, y + 6, z + 4, this.Block10, 0, 3);
         world.setBlock(x + 1, y + 7, z + 0, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 2, y + 7, z + 0, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 3, y + 7, z + 0, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 0, y + 7, z + 1, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 7, z + 1, this.Block12, 0, 3);
         world.setBlock(x + 2, y + 7, z + 1, this.Block12, 0, 3);
         world.setBlock(x + 3, y + 7, z + 1, this.Block12, 0, 3);
         world.setBlock(x + 4, y + 7, z + 1, this.Block2, 0, 3);
         world.setBlock(x + 0, y + 7, z + 2, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 7, z + 2, this.Block12, 0, 3);
         world.setBlock(x + 2, y + 7, z + 2, this.Block12, 0, 3);
         world.setBlock(x + 3, y + 7, z + 2, this.Block12, 0, 3);
         world.setBlock(x + 4, y + 7, z + 2, this.Block2, 0, 3);
         world.setBlock(x + 0, y + 7, z + 3, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 7, z + 3, this.Block12, 0, 3);
         world.setBlock(x + 2, y + 7, z + 3, this.Block12, 0, 3);
         world.setBlock(x + 3, y + 7, z + 3, this.Block12, 0, 3);
         world.setBlock(x + 4, y + 7, z + 3, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 7, z + 4, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 2, y + 7, z + 4, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 3, y + 7, z + 4, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 8, z + 0, this.Block10, 0, 3);
         world.setBlock(x + 2, y + 8, z + 0, this.Block10, 0, 3);
         world.setBlock(x + 3, y + 8, z + 0, this.Block10, 0, 3);
         world.setBlock(x + 0, y + 8, z + 1, this.Block10, 0, 3);
         world.setBlock(x + 1, y + 8, z + 1, this.Block12, 0, 3);
         world.setBlock(x + 2, y + 8, z + 1, this.Block12, 0, 3);
         world.setBlock(x + 3, y + 8, z + 1, this.Block12, 0, 3);
         world.setBlock(x + 4, y + 8, z + 1, this.Block10, 0, 3);
         world.setBlock(x + 0, y + 8, z + 2, this.Block10, 0, 3);
         world.setBlock(x + 1, y + 8, z + 2, this.Block12, 0, 3);
         world.setBlock(x + 2, y + 8, z + 2, this.Block12, 0, 3);
         world.setBlock(x + 3, y + 8, z + 2, this.Block12, 0, 3);
         world.setBlock(x + 4, y + 8, z + 2, this.Block10, 0, 3);
         world.setBlock(x + 0, y + 8, z + 3, this.Block10, 0, 3);
         world.setBlock(x + 1, y + 8, z + 3, this.Block12, 0, 3);
         world.setBlock(x + 2, y + 8, z + 3, this.Block12, 0, 3);
         world.setBlock(x + 3, y + 8, z + 3, this.Block12, 0, 3);
         world.setBlock(x + 4, y + 8, z + 3, this.Block10, 0, 3);
         world.setBlock(x + 1, y + 8, z + 4, this.Block10, 0, 3);
         world.setBlock(x + 2, y + 8, z + 4, this.Block10, 0, 3);
         world.setBlock(x + 3, y + 8, z + 4, this.Block10, 0, 3);
         world.setBlock(x + 1, y + 9, z + 0, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 2, y + 9, z + 0, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 3, y + 9, z + 0, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 0, y + 9, z + 1, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 4, y + 9, z + 1, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 0, y + 9, z + 2, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 4, y + 9, z + 2, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 0, y + 9, z + 3, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 4, y + 9, z + 3, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 9, z + 4, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 2, y + 9, z + 4, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 3, y + 9, z + 4, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 10, z + 0, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 2, y + 10, z + 0, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 3, y + 10, z + 0, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 0, y + 10, z + 1, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 4, y + 10, z + 1, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 0, y + 10, z + 2, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 4, y + 10, z + 2, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 0, y + 10, z + 3, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 4, y + 10, z + 3, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 10, z + 4, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 3, y + 10, z + 4, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 11, z + 0, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 2, y + 11, z + 0, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 3, y + 11, z + 0, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 0, y + 11, z + 1, this.Block11, 0, 3);
         world.setBlock(x + 0, y + 11, z + 2, this.Block11, 0, 3);
         world.setBlock(x + 4, y + 11, z + 2, this.Block11, 0, 3);
         world.setBlock(x + 0, y + 11, z + 3, this.Block11, 0, 3);
         world.setBlock(x + 4, y + 11, z + 3, this.Block11, 0, 3);
         world.setBlock(x + 1, y + 11, z + 4, Library.getRandomConcrete(), 0, 3);
         ItemDoor.placeDoorBlock(world, x + 2, y + 10, z + 4, 2, Blocks.iron_door);
         world.setBlock(x + 3, y + 11, z + 4, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 12, z + 0, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 2, y + 12, z + 0, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 3, y + 12, z + 0, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 0, y + 12, z + 1, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 4, y + 12, z + 1, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 0, y + 12, z + 2, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 4, y + 12, z + 2, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 0, y + 12, z + 3, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 4, y + 12, z + 3, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 12, z + 4, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 2, y + 12, z + 4, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 3, y + 12, z + 4, Library.getRandomConcrete(), 0, 3);
         world.setBlock(x + 1, y + 13, z + 0, this.Block1, 0, 3);
         world.setBlock(x + 2, y + 13, z + 0, this.Block1, 0, 3);
         world.setBlock(x + 3, y + 13, z + 0, this.Block1, 0, 3);
         world.setBlock(x + 0, y + 13, z + 1, this.Block1, 0, 3);
         world.setBlock(x + 1, y + 13, z + 1, this.Block10, 0, 3);
         world.setBlock(x + 2, y + 13, z + 1, this.Block10, 0, 3);
         world.setBlock(x + 3, y + 13, z + 1, this.Block10, 0, 3);
         world.setBlock(x + 4, y + 13, z + 1, this.Block1, 0, 3);
         world.setBlock(x + 0, y + 13, z + 2, this.Block1, 0, 3);
         world.setBlock(x + 1, y + 13, z + 2, this.Block10, 0, 3);
         world.setBlock(x + 2, y + 13, z + 2, this.Block10, 0, 3);
         world.setBlock(x + 4, y + 13, z + 2, this.Block1, 0, 3);
         world.setBlock(x + 0, y + 13, z + 3, this.Block1, 0, 3);
         world.setBlock(x + 1, y + 13, z + 3, this.Block10, 0, 3);
         world.setBlock(x + 2, y + 13, z + 3, this.Block10, 0, 3);
         world.setBlock(x + 1, y + 13, z + 4, this.Block1, 0, 3);
         world.setBlock(x + 2, y + 13, z + 4, this.Block1, 0, 3);
         world.setBlock(x + 3, y + 13, z + 4, this.Block1, 0, 3);
         this.generate_r02_last(world, rand, x, y, z);
         return true;
      } else {
         return false;
      }
   }

   public boolean generate_r02_last(World world, Random rand, int x, int y, int z) {
      world.setBlock(x + 2, y + 0, z + 5, Blocks.ladder, 3, 3);
      world.setBlock(x + 2, y + 1, z + 5, Blocks.ladder, 3, 3);
      world.setBlock(x + 2, y + 2, z + 5, Blocks.ladder, 3, 3);
      world.setBlock(x + 2, y + 3, z + 5, Blocks.ladder, 3, 3);
      world.setBlock(x + 2, y + 4, z + 5, Blocks.ladder, 3, 3);
      world.setBlock(x + 2, y + 5, z + 5, Blocks.ladder, 3, 3);
      world.setBlock(x + 2, y + 6, z + 5, Blocks.ladder, 3, 3);
      world.setBlock(x + 2, y + 7, z + 5, Blocks.ladder, 3, 3);
      world.setBlock(x + 2, y + 8, z + 5, Blocks.ladder, 3, 3);
      world.setBlock(x + 2, y + 9, z + 5, Blocks.ladder, 3, 3);
      if (GeneralConfig.enableDebugMode) {
         System.out.print("[Debug] Successfully spawned waste tank at " + x + " " + y + " " + z + "\n");
      }

      return true;
   }
}
