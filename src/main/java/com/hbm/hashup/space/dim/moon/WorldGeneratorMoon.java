// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/moon/WorldGeneratorMoon.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.moon;

import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.blocks.generic.SpaceBlockOre;
import com.hbm.hashup.space.config.SpaceConfig;
import com.hbm.config.WorldConfig;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.SolarSystem;
import com.hbm.hashup.space.dim.WorldProviderCelestial;
import com.hbm.main.StructureManager;
import com.hbm.world.gen.nbt.JigsawPiece;
import com.hbm.world.gen.nbt.JigsawPool;
import com.hbm.world.gen.nbt.NBTStructure;
import com.hbm.world.gen.nbt.SpawnCondition;
import com.hbm.world.generator.DungeonToolbox;
import cpw.mods.fml.common.IWorldGenerator;
import java.util.HashMap;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import com.hbm.hashup.space.content.SpacePlanetBlocks;
import com.hbm.hashup.space.content.SpaceStructures;

public class WorldGeneratorMoon implements IWorldGenerator {
   public WorldGeneratorMoon() {
      final JigsawPiece munBase = new JigsawPiece("mun_base", SpaceStructures.mun_base) {
         {
            this.alignToTerrain = true;
            this.heightOffset = -1;
         }
      };
      NBTStructure.registerStructure(SpaceConfig.moonDimension, new SpawnCondition("mun_base") {
         {
            this.spawnWeight = 6;
            this.sizeLimit = 32;
            this.startPool = "start";
            this.pools = new HashMap<String, JigsawPool>() {
               {
                  this.put("start", new JigsawPool() {
                     {
                        this.add(munBase, 1);
                     }
                  });
                  this.put("default", new JigsawPool() {
                     {
                        this.add(munBase, 1);
                        this.add(new JigsawPiece("mun_flag", SpaceStructures.mun_flag) {
                           {
                              this.alignToTerrain = true;
                              this.heightOffset = -1;
                           }
                        }, 2);
                        this.add(new JigsawPiece("mun_panels", SpaceStructures.mun_panels) {
                           {
                              this.alignToTerrain = true;
                              this.heightOffset = -1;
                           }
                        }, 6);
                        this.add(new JigsawPiece("mun_stardar", SpaceStructures.mun_stardar) {
                           {
                              this.alignToTerrain = true;
                              this.heightOffset = -1;
                           }
                        }, 1);
                        this.add(new JigsawPiece("mun_tanks", SpaceStructures.mun_tanks) {
                           {
                              this.alignToTerrain = true;
                              this.heightOffset = -1;
                           }
                        }, 6);
                     }
                  });
                  this.put("connect", new JigsawPool() {
                     {
                        this.add(new JigsawPiece("mun_connector_1", SpaceStructures.mun_connector_1), 1);
                        this.add(new JigsawPiece("mun_connector_2", SpaceStructures.mun_connector_2), 1);
                        this.add(new JigsawPiece("mun_connector_3", SpaceStructures.mun_connector_3), 1);
                        this.add(new JigsawPiece("mun_connector_s", SpaceStructures.mun_connector_s), 1);
                        this.add(new JigsawPiece("mun_connector_l", SpaceStructures.mun_connector_l), 1);
                        this.add(new JigsawPiece("mun_connector_t", SpaceStructures.mun_connector_t), 1);
                     }
                  });
               }
            };
         }
      });
      NBTStructure.registerNullWeight(SpaceConfig.moonDimension, 18);
      SpaceBlockOre.addValidBody(SpacePlanetBlocks.ore_lithium, SolarSystem.Body.MUN);
      SpaceBlockOre.addValidBody(SpacePlanetBlocks.ore_quartz, SolarSystem.Body.MUN);
      SpaceBlockOre.addValidBody(SpacePlanetBlocks.ore_shale, SolarSystem.Body.MUN);
      SpaceBlockOre.addValidBody(SpacePlanetBlocks.ore_brine, SolarSystem.Body.MUN);
   }

   public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
      if (world.provider.dimensionId == SpaceConfig.moonDimension) {
         this.generateMoon(world, random, chunkX * 16, chunkZ * 16);
      }
   }

   private void generateMoon(World world, Random rand, int i, int j) {
      int meta = CelestialBody.getMeta(world);
      Block stone = ((WorldProviderCelestial)world.provider).getStone();
      DungeonToolbox.generateOre(world, rand, i, j, WorldConfig.lithiumSpawn, 6, 4, 8, SpacePlanetBlocks.ore_lithium, meta, stone);
      DungeonToolbox.generateOre(world, rand, i, j, WorldConfig.aluminiumSpawn, 6, 5, 40, ModBlocks.ore_aluminium, meta, stone);
      DungeonToolbox.generateOre(world, rand, i, j, WorldConfig.fluoriteSpawn, 4, 5, 45, ModBlocks.ore_fluorite, meta, stone);
      DungeonToolbox.generateOre(world, rand, i, j, 10, 13, 5, 64, SpacePlanetBlocks.ore_quartz, meta, stone);
      DungeonToolbox.generateOre(world, rand, i, j, 1, 12, 8, 32, SpacePlanetBlocks.ore_shale, meta, stone);
   }
}
