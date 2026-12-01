// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/moho/ChunkProviderMoho.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.moho;

import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.dim.ChunkProviderCelestial;
import com.hbm.hashup.space.dim.mapgen.ExperimentalCaveGenerator;
import com.hbm.hashup.space.dim.mapgen.MapGenCrater;
import com.hbm.hashup.space.dim.mapgen.MapGenPlateau;
import com.hbm.hashup.space.dim.mapgen.MapGenVolcano;
import com.hbm.hashup.space.dim.mapgen.MapgenRavineButBased;
import com.hbm.hashup.space.dim.moho.biome.BiomeGenBaseMoho;
import com.hbm.hashup.space.dim.noise.MapGenVNoise;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import com.hbm.hashup.space.content.SpacePlanetBlocks;

public class ChunkProviderMoho extends ChunkProviderCelestial {
   private ExperimentalCaveGenerator caveGenV2 = new ExperimentalCaveGenerator(1.0F, 52, 5.0F);
   private MapgenRavineButBased rgen = new MapgenRavineButBased();
   private MapGenVNoise noise = new MapGenVNoise();
   private MapGenCrater smallCrater = new MapGenCrater(6);
   private MapGenCrater largeCrater = new MapGenCrater(64);
   private MapGenVolcano volcano = new MapGenVolcano(72);
   private MapGenPlateau plateau = new MapGenPlateau(this.worldObj);

   public ChunkProviderMoho(World world, long seed, boolean hasMapFeatures) {
      super(world, seed, hasMapFeatures);
      this.smallCrater.setSize(8, 32);
      this.largeCrater.setSize(96, 128);
      this.volcano.setSize(64, 128);
      this.volcano.setMaterial(ModBlocks.volcano_core, ModBlocks.basalt);
      this.smallCrater.regolith = this.largeCrater.regolith = SpacePlanetBlocks.moho_regolith;
      this.smallCrater.rock = this.largeCrater.rock = SpacePlanetBlocks.moho_stone;
      this.caveGenV2.stoneBlock = SpacePlanetBlocks.moho_stone;
      this.rgen.stoneBlock = SpacePlanetBlocks.moho_stone;
      this.stoneBlock = SpacePlanetBlocks.moho_stone;
      this.seaBlock = Blocks.lava;
      this.noise.surfBlock = SpacePlanetBlocks.moho_stone;
      this.noise.rockBlock = SpacePlanetBlocks.moho_stone;
      this.noise.fluidBlock = Blocks.lava;
      this.noise.crackSize = 0.5;
      this.noise.cellSize = 27;
      this.noise.plateStartY = 62;
      this.noise.plateThickness = 25;
      this.noise.applyToBiome = BiomeGenBaseMoho.mohoLavaSea;
      this.plateau.maxPlateauAddition = 6;
      this.plateau.surfrock = SpacePlanetBlocks.moho_regolith;
      this.plateau.stoneBlock = SpacePlanetBlocks.moho_stone;
      this.plateau.fillblock = Blocks.lava;
      this.plateau.maxPlateauAddition = 6;
      this.plateau.stepHeight = 2;
      this.plateau.noiseScale = 0.03;
      this.plateau.applyToBiome = BiomeGenBaseMoho.mohoPlateau;
   }

   @Override
   public ChunkProviderCelestial.BlockMetaBuffer getChunkPrimer(int x, int z) {
      ChunkProviderCelestial.BlockMetaBuffer buffer = super.getChunkPrimer(x, z);
      boolean hasLavaSea = false;
      boolean hasPlateau = false;

      for (int i = 0; i < this.biomesForGeneration.length; i++) {
         if (this.biomesForGeneration[i] == BiomeGenBaseMoho.mohoLavaSea) {
            hasLavaSea = true;
         }

         if (this.biomesForGeneration[i] == BiomeGenBaseMoho.mohoPlateau) {
            hasPlateau = true;
         }

         if (hasLavaSea && hasPlateau) {
            break;
         }
      }

      if (hasLavaSea) {
         this.noise.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      }

      if (hasPlateau) {
         this.plateau.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      }

      this.caveGenV2.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      this.rgen.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      this.smallCrater.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      this.largeCrater.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      this.volcano.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      return buffer;
   }
}
