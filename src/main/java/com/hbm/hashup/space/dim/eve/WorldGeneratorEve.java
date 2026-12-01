// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/eve/WorldGeneratorEve.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.eve;

import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.blocks.generic.SpaceBlockOre;
import com.hbm.hashup.space.config.SpaceConfig;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.SolarSystem;
import com.hbm.hashup.space.dim.WorldProviderCelestial;
import com.hbm.hashup.space.dim.eve.biome.BiomeGenBaseEve;
import com.hbm.hashup.space.dim.eve.genlayer.WorldGenElectricVolcano;
import com.hbm.hashup.space.dim.eve.genlayer.WorldGenEveSpike;
import com.hbm.world.gen.nbt.NBTStructure;
import com.hbm.world.generator.DungeonToolbox;
import cpw.mods.fml.common.IWorldGenerator;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;
import com.hbm.hashup.space.content.SpacePlanetBlocks;

public class WorldGeneratorEve implements IWorldGenerator {
   WorldGenElectricVolcano volcano = new WorldGenElectricVolcano(30, 22, SpacePlanetBlocks.eve_silt, SpacePlanetBlocks.eve_rock);

   public WorldGeneratorEve() {
      NBTStructure.registerNullWeight(SpaceConfig.eveDimension, 24);
      SpaceBlockOre.addValidBody(SpacePlanetBlocks.ore_niobium, SolarSystem.Body.EVE);
      SpaceBlockOre.addValidBody(SpacePlanetBlocks.ore_iodine, SolarSystem.Body.EVE);
      SpaceBlockOre.addValidBody(ModBlocks.ore_schrabidium, SolarSystem.Body.EVE);
      SpaceBlockOre.addValidBody(SpacePlanetBlocks.ore_gas, SolarSystem.Body.EVE);
   }

   public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
      if (world.provider.dimensionId == SpaceConfig.eveDimension) {
         this.generateEve(world, random, chunkX * 16, chunkZ * 16);
      }
   }

   private void generateEve(World world, Random rand, int i, int j) {
      int meta = CelestialBody.getMeta(world);
      Block stone = ((WorldProviderCelestial)world.provider).getStone();
      DungeonToolbox.generateOre(world, rand, i, j, 12, 8, 1, 33, SpacePlanetBlocks.ore_niobium, meta, stone);
      DungeonToolbox.generateOre(world, rand, i, j, 8, 4, 5, 48, SpacePlanetBlocks.ore_iodine, meta, stone);
      DungeonToolbox.generateOre(world, rand, i, j, 1, 4, 1, 16, ModBlocks.ore_schrabidium, meta, stone);
      int x = i + rand.nextInt(16) + 8;
      int z = j + rand.nextInt(16) + 8;
      int y = world.getHeightValue(x, z);
      BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
      if (biome == BiomeGenBaseEve.eveSeismicPlains) {
         new WorldGenEveSpike().generate(world, rand, x, y, z);
      }

      if (rand.nextInt(100) == 0) {
         this.volcano.generate(world, rand, x, y, z);
      }
   }
}
