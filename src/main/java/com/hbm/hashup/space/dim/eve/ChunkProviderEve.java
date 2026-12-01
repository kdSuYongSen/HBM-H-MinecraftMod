// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/eve/ChunkProviderEve.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.eve;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.WorldConfig;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.ChunkProviderCelestial;
import com.hbm.hashup.space.dim.eve.biome.BiomeGenBaseEve;
import com.hbm.hashup.space.dim.noise.MapGenVNoise;
import com.hbm.hashup.space.world.gen.terrain.SpaceMapGenBubble;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.gen.NoiseGeneratorPerlin;
import com.hbm.hashup.space.content.SpacePlanetBlocks;
import com.hbm.hashup.space.content.SpaceWorldOptions;

public class ChunkProviderEve extends ChunkProviderCelestial {
   private final NoiseGeneratorPerlin crackNoise;
   private final MapGenVNoise noise = new MapGenVNoise();
   private SpaceMapGenBubble oil = new SpaceMapGenBubble(SpaceWorldOptions.eveGasSpawn);

   public ChunkProviderEve(World world, long seed, boolean hasMapFeatures) {
      super(world, seed, hasMapFeatures);
      this.reclamp = false;
      this.stoneBlock = SpacePlanetBlocks.eve_rock;
      this.seaBlock = SpacePlanetBlocks.mercury_block;
      this.crackNoise = new NoiseGeneratorPerlin(world.rand, 4);
      this.noise.fluidBlock = SpacePlanetBlocks.mercury_block;
      this.noise.rockBlock = SpacePlanetBlocks.eve_rock;
      this.noise.surfBlock = SpacePlanetBlocks.eve_silt;
      this.noise.cellSize = 72;
      this.noise.crackSize = 2.0;
      this.noise.plateThickness = 35;
      this.noise.shapeExponent = 2.0;
      this.noise.plateStartY = 57;
      this.noise.applyToBiome = BiomeGenBaseEve.eveOcean;
      this.oil.block = SpacePlanetBlocks.ore_gas;
      this.oil.meta = (byte)CelestialBody.getMeta(world);
      this.oil.replace = SpacePlanetBlocks.eve_rock;
      this.oil.setSize(8, 16);
   }

   @Override
   public ChunkProviderCelestial.BlockMetaBuffer getChunkPrimer(int x, int z) {
      ChunkProviderCelestial.BlockMetaBuffer buffer = super.getChunkPrimer(x, z);
      this.oil.setMetas(buffer.metas);
      boolean hasOcean = false;
      boolean hasSeismic = false;

      for (int i = 0; i < this.biomesForGeneration.length; i++) {
         if (this.biomesForGeneration[i] == BiomeGenBaseEve.eveOcean) {
            hasOcean = true;
         }

         if (this.biomesForGeneration[i] == BiomeGenBaseEve.eveSeismicPlains) {
            hasSeismic = true;
         }

         if (hasOcean && hasSeismic) {
            break;
         }
      }

      if (hasSeismic) {
         this.generateCracks(x, z, buffer);
      }

      if (hasOcean) {
         this.noise.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      }

      this.oil.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      return buffer;
   }

   private void generateCracks(int chunkX, int chunkZ, ChunkProviderCelestial.BlockMetaBuffer buffer) {
      for (int x = 0; x < 16; x++) {
         for (int z = 0; z < 16; z++) {
            if (this.biomesForGeneration[x + z * 16] == BiomeGenBaseEve.eveSeismicPlains) {
               double crackValue = this.crackNoise.func_151601_a((chunkX * 16 + x) * 0.3, (chunkZ * 16 + z) * 0.3);
               if (crackValue > 0.9) {
                  int bedrockY = -1;

                  for (int y = 0; y < 256; y++) {
                     int index = (x * 16 + z) * 256 + y;
                     if (buffer.blocks[index] == Blocks.bedrock) {
                        if (bedrockY == -1) {
                           bedrockY = y;
                        }
                     } else {
                        buffer.blocks[index] = Blocks.air;
                     }
                  }

                  if (bedrockY != -1) {
                     for (int yx = bedrockY + 1; yx < Math.min(bedrockY + 10, 256); yx++) {
                        int index = (x * 16 + z) * 256 + yx;
                        buffer.blocks[index] = Blocks.lava;
                     }
                  }
               }
            }
         }
      }
   }
}
