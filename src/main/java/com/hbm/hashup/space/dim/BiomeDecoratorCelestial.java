// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/BiomeDecoratorCelestial.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.biome.BiomeDecorator;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.gen.feature.WorldGenLakes;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.terraingen.TerrainGen;
import net.minecraftforge.event.terraingen.DecorateBiomeEvent.Post;
import net.minecraftforge.event.terraingen.DecorateBiomeEvent.Pre;
import net.minecraftforge.event.terraingen.DecorateBiomeEvent.Decorate.EventType;

public class BiomeDecoratorCelestial extends BiomeDecorator {
   public int lavaCount = 20;
   public int waterPlantsPerChunk = 0;
   public int rubberPlantsPerChunk = 0;
   public int coralPerChunk = 0;
   public int seaLevel = 63;
   public WorldGenWaterPlant genPlants;
   public WorldGenRubberPlant genRPlants;
   public WorldGenWaterCoral genCoral;
   public int lakeChancePerChunk = 0;
   public Block lakeBlock = Blocks.water;
   private final Block stoneBlock;

   public BiomeDecoratorCelestial(Block stoneBlock) {
      this.stoneBlock = stoneBlock;
      this.genPlants = new WorldGenWaterPlant();
      this.genRPlants = new WorldGenRubberPlant();
      this.genCoral = new WorldGenWaterCoral();
   }

   protected void genDecorations(BiomeGenBase biome) {
      MinecraftForge.EVENT_BUS.post(new Pre(this.currentWorld, this.randomGenerator, this.chunk_X, this.chunk_Z));
      this.generateOres();
      boolean doGen = TerrainGen.decorate(this.currentWorld, this.randomGenerator, this.chunk_X, this.chunk_Z, EventType.LAKE);
      if (doGen && this.generateLakes) {
         for (int i = 0; i < this.lavaCount; i++) {
            int x = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
            int y = this.randomGenerator.nextInt(this.randomGenerator.nextInt(this.randomGenerator.nextInt(240) + 8) + 8);
            int z = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
            new WorldGenLiquidsCelestial(Blocks.flowing_lava, this.stoneBlock).generate(this.currentWorld, this.randomGenerator, x, y, z);
         }
      }

      if (doGen && this.lakeChancePerChunk > 0 && this.randomGenerator.nextInt(this.lakeChancePerChunk) == 0) {
         int x = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
         int y = this.randomGenerator.nextInt(256);
         int z = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
         new WorldGenLakes(this.lakeBlock).generate(this.currentWorld, this.randomGenerator, x, y, z);
      }

      doGen = TerrainGen.decorate(this.currentWorld, this.randomGenerator, this.chunk_X, this.chunk_Z, EventType.REED);
      if (doGen && this.waterPlantsPerChunk > 0) {
         for (int i = 0; i < this.waterPlantsPerChunk; i++) {
            int x = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
            int z = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
            int y = this.randomGenerator.nextInt(this.seaLevel);
            this.genPlants.seaLevel = this.seaLevel;
            this.genPlants.generate(this.currentWorld, this.randomGenerator, x, y, z);
         }
      }

      doGen = TerrainGen.decorate(this.currentWorld, this.randomGenerator, this.chunk_X, this.chunk_Z, EventType.REED);
      if (doGen && this.rubberPlantsPerChunk > 0) {
         for (int i = 0; i < this.rubberPlantsPerChunk; i++) {
            int x = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
            int z = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
            int y = this.randomGenerator.nextInt(80);
            this.genRPlants.generate(this.currentWorld, this.randomGenerator, x, y, z);
         }
      }

      doGen = TerrainGen.decorate(this.currentWorld, this.randomGenerator, this.chunk_X, this.chunk_Z, EventType.REED);
      if (doGen && this.coralPerChunk > 0) {
         for (int i = 0; i < this.coralPerChunk; i++) {
            int x = this.chunk_X + this.randomGenerator.nextInt(16) + 8;
            int z = this.chunk_Z + this.randomGenerator.nextInt(16) + 8;
            int y = this.randomGenerator.nextInt(this.seaLevel);
            this.genCoral.seaLevel = this.seaLevel;
            this.genCoral.generate(this.currentWorld, this.randomGenerator, x, y, z);
         }
      }

      MinecraftForge.EVENT_BUS.post(new Post(this.currentWorld, this.randomGenerator, this.chunk_X, this.chunk_Z));
   }
}
