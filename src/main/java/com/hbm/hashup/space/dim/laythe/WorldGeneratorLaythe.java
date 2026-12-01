// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/laythe/WorldGeneratorLaythe.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.laythe;

import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.blocks.generic.SpaceBlockOre;
import com.hbm.hashup.space.config.SpaceConfig;
import com.hbm.config.WorldConfig;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.SolarSystem;
import com.hbm.hashup.space.dim.WorldProviderCelestial;
import com.hbm.hashup.space.dim.laythe.biome.BiomeGenBaseLaythe;
import com.hbm.main.StructureManager;
import com.hbm.world.gen.nbt.JigsawPiece;
import com.hbm.world.gen.nbt.NBTStructure;
import com.hbm.world.gen.nbt.SpawnCondition;
import com.hbm.world.generator.DungeonToolbox;
import cpw.mods.fml.common.IWorldGenerator;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import com.hbm.hashup.space.content.SpacePlanetBlocks;
import com.hbm.hashup.space.content.SpaceStructures;

public class WorldGeneratorLaythe implements IWorldGenerator {
   public WorldGeneratorLaythe() {
      NBTStructure.registerStructure(SpaceConfig.laytheDimension, new SpawnCondition("laythe_nuke_sub") {
         {
            this.structure = new JigsawPiece("laythe_nuke_sub", SpaceStructures.nuke_sub);
            this.canSpawn = biome -> biome == BiomeGenBaseLaythe.laytheOcean;
            this.maxHeight = 54;
            this.spawnWeight = 6;
         }
      });
      NBTStructure.registerStructure(SpaceConfig.laytheDimension, new SpawnCondition("laythe_vertibird") {
         {
            this.structure = new JigsawPiece("laythe_vertibird", StructureManager.vertibird, -3);
            this.canSpawn = biome -> biome.rootHeight >= 0.0F;
            this.spawnWeight = 6;
         }
      });
      NBTStructure.registerStructure(SpaceConfig.laytheDimension, new SpawnCondition("laythe_crashed_vertibird") {
         {
            this.structure = new JigsawPiece("laythe_crashed_vertibird", StructureManager.crashed_vertibird, -10);
            this.canSpawn = biome -> biome.rootHeight >= 0.0F;
            this.spawnWeight = 6;
         }
      });
      SpaceBlockOre.addValidBody(SpacePlanetBlocks.ore_emerald, SolarSystem.Body.LAYTHE);
      SpaceBlockOre.addValidBody(SpacePlanetBlocks.ore_lapis, SolarSystem.Body.LAYTHE);
      SpaceBlockOre.addValidBody(ModBlocks.ore_asbestos, SolarSystem.Body.LAYTHE);
      SpaceBlockOre.addValidBody(ModBlocks.ore_oil, SolarSystem.Body.LAYTHE);
   }

   public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
      if (world.provider.dimensionId == SpaceConfig.laytheDimension) {
         this.generateLaythe(world, random, chunkX * 16, chunkZ * 16);
      }
   }

   private void generateLaythe(World world, Random rand, int i, int j) {
      int meta = CelestialBody.getMeta(world);
      Block stone = ((WorldProviderCelestial)world.provider).getStone();
      DungeonToolbox.generateOre(world, rand, i, j, WorldConfig.asbestosSpawn, 4, 16, 16, ModBlocks.ore_asbestos, meta, stone);
      DungeonToolbox.generateOre(world, rand, i, j, WorldConfig.berylliumSpawn, 4, 5, 30, ModBlocks.ore_beryllium, meta, stone);
      DungeonToolbox.generateOre(world, rand, i, j, WorldConfig.rareSpawn, 5, 5, 20, ModBlocks.ore_rare, meta, stone);
   }
}
