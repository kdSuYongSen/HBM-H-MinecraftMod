package com.hbm.world.biome;

import com.hbm.blocks.ModBlocks;
import com.hbm.world.feature.WorldGenSurfaceSpot;
import net.minecraft.init.Blocks;
import net.minecraft.world.biome.BiomeDecorator;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.feature.WorldGenAbstractTree;
import net.minecraft.world.gen.feature.WorldGenDeadBush;
import net.minecraft.world.gen.feature.WorldGenLiquids;
import net.minecraft.world.gen.feature.WorldGenerator;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.terraingen.TerrainGen;
import net.minecraftforge.event.terraingen.DecorateBiomeEvent.Post;
import net.minecraftforge.event.terraingen.DecorateBiomeEvent.Pre;
import net.minecraftforge.event.terraingen.DecorateBiomeEvent.Decorate.EventType;

public class BiomeDecoratorNoMansLand extends BiomeDecorator {
   public WorldGenerator sellafiteGen = new WorldGenSurfaceSpot(ModBlocks.sellafield_slaked, 6, 0.15F);
   public WorldGenerator gravelGen = new WorldGenSurfaceSpot(ModBlocks.sellafield_slaked, 6, 0.15F);
   public int sellafitePerChunk = 2;
   public int gravelPerChunk = 2;

   protected void genDecorations(BiomeGenBase biome) {
      MinecraftForge.EVENT_BUS.post(new Pre(this.currentWorld, this.randomGenerator, this.chunk_X, this.chunk_Z));
      this.generateOres();
      boolean doGen = TerrainGen.decorate(this.currentWorld, this.randomGenerator, this.chunk_X, this.chunk_Z, EventType.SAND);

      for (int i = 0; doGen && i < this.sandPerChunk2; i++) {
         int x = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
         int z = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
         this.sandGen.generate(this.currentWorld, this.randomGenerator, x, this.currentWorld.getTopSolidOrLiquidBlock(x, z), z);
      }

      doGen = TerrainGen.decorate(this.currentWorld, this.randomGenerator, this.chunk_X, this.chunk_Z, EventType.SAND_PASS2);

      for (int i = 0; doGen && i < this.sandPerChunk; i++) {
         int x = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
         int z = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
         this.gravelAsSandGen.generate(this.currentWorld, this.randomGenerator, x, this.currentWorld.getTopSolidOrLiquidBlock(x, z), z);
      }

      for (int i = 0; i < this.sellafitePerChunk; i++) {
         int x = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
         int z = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
         this.sellafiteGen.generate(this.currentWorld, this.randomGenerator, x, this.currentWorld.getTopSolidOrLiquidBlock(x, z), z);
      }

      for (int i = 0; i < this.gravelPerChunk; i++) {
         int x = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
         int z = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
         this.gravelGen.generate(this.currentWorld, this.randomGenerator, x, this.currentWorld.getTopSolidOrLiquidBlock(x, z), z);
      }

      int trees = this.treesPerChunk;
      if (this.randomGenerator.nextInt(10) == 0) {
         trees++;
      }

      doGen = TerrainGen.decorate(this.currentWorld, this.randomGenerator, this.chunk_X, this.chunk_Z, EventType.TREE);

      for (int i = 0; doGen && i < trees; i++) {
         int x = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
         int z = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
         int y = this.currentWorld.getHeightValue(x, z);
         WorldGenAbstractTree worldgenabstracttree = biome.func_150567_a(this.randomGenerator);
         worldgenabstracttree.setScale(1.0, 1.0, 1.0);
         if (worldgenabstracttree.generate(this.currentWorld, this.randomGenerator, x, y, z)) {
            worldgenabstracttree.func_150524_b(this.currentWorld, this.randomGenerator, x, y, z);
         }
      }

      doGen = TerrainGen.decorate(this.currentWorld, this.randomGenerator, this.chunk_X, this.chunk_Z, EventType.GRASS);

      for (int ix = 0; doGen && ix < this.grassPerChunk; ix++) {
         int x = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
         int z = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
         int y = this.nextInt(this.currentWorld.getHeightValue(x, z) * 2);
         WorldGenerator worldgenerator = biome.getRandomWorldGenForGrass(this.randomGenerator);
         worldgenerator.generate(this.currentWorld, this.randomGenerator, x, y, z);
      }

      doGen = TerrainGen.decorate(this.currentWorld, this.randomGenerator, this.chunk_X, this.chunk_Z, EventType.DEAD_BUSH);

      for (int ix = 0; doGen && ix < this.deadBushPerChunk; ix++) {
         int x = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
         int z = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
         int y = this.nextInt(this.currentWorld.getHeightValue(x, z) * 2);
         new WorldGenDeadBush(Blocks.deadbush).generate(this.currentWorld, this.randomGenerator, x, y, z);
      }

      doGen = TerrainGen.decorate(this.currentWorld, this.randomGenerator, this.chunk_X, this.chunk_Z, EventType.LAKE);
      if (doGen && this.generateLakes) {
         for (int ix = 0; ix < 50; ix++) {
            int x = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
            int y = this.randomGenerator.nextInt(this.randomGenerator.nextInt(248) + 8);
            int z = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
            new WorldGenLiquids(Blocks.flowing_water).generate(this.currentWorld, this.randomGenerator, x, y, z);
         }
      }

      MinecraftForge.EVENT_BUS.post(new Post(this.currentWorld, this.randomGenerator, this.chunk_X, this.chunk_Z));
   }

   private int nextInt(int i) {
      return i <= 1 ? 0 : this.randomGenerator.nextInt(i);
   }
}
