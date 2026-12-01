// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/duna/ChunkProviderDuna.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.duna;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.WorldConfig;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.ChunkProviderCelestial;
import com.hbm.hashup.space.dim.duna.biome.BiomeGenBaseDuna;
import com.hbm.hashup.space.dim.mapgen.ExperimentalCaveGenerator;
import com.hbm.hashup.space.dim.mapgen.MapGenPlateau;
import com.hbm.hashup.space.world.gen.terrain.SpaceMapGenBubble;
import net.minecraft.world.World;
import com.hbm.hashup.space.content.SpacePlanetBlocks;
import com.hbm.hashup.space.content.SpaceWorldOptions;

public class ChunkProviderDuna extends ChunkProviderCelestial {
   private ExperimentalCaveGenerator caveGenSmall = new ExperimentalCaveGenerator(2.0F, 12, 0.12F);
   private ExperimentalCaveGenerator caveGenV2 = new ExperimentalCaveGenerator(2.0F, 40, 3.0F);
   private MapGenPlateau genPlateau = new MapGenPlateau(this.worldObj);
   private SpaceMapGenBubble oil = new SpaceMapGenBubble(SpaceWorldOptions.dunaOilSpawn);

   public ChunkProviderDuna(World world, long seed, boolean hasMapFeatures) {
      super(world, seed, hasMapFeatures);
      this.stoneBlock = SpacePlanetBlocks.duna_rock;
      this.caveGenV2.lavaBlock = ModBlocks.basalt;
      this.caveGenV2.stoneBlock = SpacePlanetBlocks.duna_cobble;
      this.caveGenSmall.lavaBlock = SpacePlanetBlocks.duna_sands;
      this.caveGenSmall.stoneBlock = SpacePlanetBlocks.duna_rock;
      this.caveGenSmall.smallCaveSize = 0.1F;
      this.caveGenV2.onlyBiome = BiomeGenBaseDuna.dunaLowlands;
      this.caveGenSmall.ignoreBiome = BiomeGenBaseDuna.dunaLowlands;
      this.genPlateau.surfrock = SpacePlanetBlocks.duna_sands;
      this.genPlateau.stoneBlock = SpacePlanetBlocks.duna_rock;
      this.genPlateau.fillblock = SpacePlanetBlocks.duna_sands;
      this.genPlateau.applyToBiome = BiomeGenBaseDuna.dunaHills;
      this.oil.block = ModBlocks.ore_oil;
      this.oil.meta = (byte)CelestialBody.getMeta(world);
      this.oil.replace = SpacePlanetBlocks.duna_rock;
      this.oil.setSize(8, 16);
   }

   @Override
   public ChunkProviderCelestial.BlockMetaBuffer getChunkPrimer(int x, int z) {
      ChunkProviderCelestial.BlockMetaBuffer buffer = new ChunkProviderCelestial.BlockMetaBuffer();
      this.generateBlocks(x, z, buffer.blocks);
      this.biomesForGeneration = this.worldObj.getWorldChunkManager().loadBlockGeneratorData(this.biomesForGeneration, x * 16, z * 16, 16, 16);
      boolean hasLowlands = false;
      boolean hasNotLowlands = false;
      boolean hasPlateau = false;

      for (int i = 0; i < this.biomesForGeneration.length; i++) {
         if (this.biomesForGeneration[i] == BiomeGenBaseDuna.dunaLowlands) {
            hasLowlands = true;
         } else {
            hasNotLowlands = true;
         }

         if (this.biomesForGeneration[i] == BiomeGenBaseDuna.dunaHills) {
            hasPlateau = true;
         }

         if (hasLowlands && hasNotLowlands && hasPlateau) {
            break;
         }
      }

      if (hasPlateau) {
         this.genPlateau.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      }

      this.replaceBlocksForBiome(x, z, buffer.blocks, buffer.metas, this.biomesForGeneration);
      if (hasLowlands) {
         this.caveGenV2.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      }

      if (hasNotLowlands) {
         this.caveGenSmall.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      }

      this.oil.setMetas(buffer.metas);
      this.oil.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      return buffer;
   }
}
