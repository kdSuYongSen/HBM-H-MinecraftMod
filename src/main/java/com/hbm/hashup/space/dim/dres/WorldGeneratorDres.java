// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/dres/WorldGeneratorDres.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.dres;

import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.blocks.generic.SpaceBlockOre;
import com.hbm.config.GeneralConfig;
import com.hbm.hashup.space.config.SpaceConfig;
import com.hbm.config.WorldConfig;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.SolarSystem;
import com.hbm.hashup.space.dim.WorldProviderCelestial;
import com.hbm.hashup.space.dim.dres.biome.BiomeGenBaseDres;
import com.hbm.main.StructureManager;
import com.hbm.world.gen.component.Component;
import com.hbm.world.gen.nbt.JigsawPiece;
import com.hbm.world.gen.nbt.JigsawPool;
import com.hbm.world.gen.nbt.NBTStructure;
import com.hbm.world.gen.nbt.SpawnCondition;
import com.hbm.world.generator.DungeonToolbox;
import cpw.mods.fml.common.IWorldGenerator;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.structure.StructureComponent.BlockSelector;
import com.hbm.hashup.space.content.SpacePlanetBlocks;
import com.hbm.hashup.space.content.SpaceStructures;

public class WorldGeneratorDres implements IWorldGenerator {
   public WorldGeneratorDres() {
      final Map<Block, BlockSelector> tiles = new HashMap<Block, BlockSelector>() {
         {
            this.put(ModBlocks.tile_lab, new com.hbm.hashup.space.world.gen.component.SpaceBlockSelectors.LabTiles());
         }
      };
      NBTStructure.registerStructure(SpaceConfig.dresDimension, new SpawnCondition("dres_rbmk") {
         {
            this.spawnWeight = 8;
            this.minHeight = 40;
            this.maxHeight = 40;
            this.sizeLimit = 128;
            this.rangeLimit = 64;
            this.canSpawn = biome -> biome == BiomeGenBaseDres.dresPlains;
            this.startPool = "start";
            this.pools = new HashMap<String, JigsawPool>() {
               {
                  this.put("start", new JigsawPool() {
                     {
                        this.add(new JigsawPiece("dres_core", SpaceStructures.dres_core) {
                           {
                              this.blockTable = tiles;
                           }
                        }, 1);
                     }
                  });
                  this.put("default", new JigsawPool() {
                     {
                        this.add(new JigsawPiece("dres_t", SpaceStructures.dres_t) {
                           {
                              this.blockTable = tiles;
                           }
                        }, 1);
                        this.add(new JigsawPiece("dres_airlock", SpaceStructures.dres_airlock) {
                           {
                              this.blockTable = tiles;
                           }
                        }, 1);
                        this.add(new JigsawPiece("dres_dome", SpaceStructures.dres_dome) {
                           {
                              this.blockTable = tiles;
                           }
                        }, 1);
                        this.add(new JigsawPiece("dres_pool", SpaceStructures.dres_pool) {
                           {
                              this.blockTable = tiles;
                           }
                        }, 1);
                        this.fallback = "inback";
                     }
                  });
                  this.put("outside", new JigsawPool() {
                     {
                        this.add(new JigsawPiece("dres_balcony", SpaceStructures.dres_balcony) {
                           {
                              this.blockTable = tiles;
                           }
                        }, 1);
                        this.add(new JigsawPiece("dres_pad", SpaceStructures.dres_pad) {
                           {
                              this.blockTable = tiles;
                           }
                        }, 1);
                        this.fallback = "outback";
                     }
                  });
                  this.put("reactor", new JigsawPool() {
                     {
                        this.add(new JigsawPiece("dres_hall_starbmk", SpaceStructures.dres_hall_starbmk) {
                           {
                              this.blockTable = tiles;
                           }
                        }, 5);
                        this.add(new JigsawPiece("dres_hall_breeder", SpaceStructures.dres_hall_breeder) {
                           {
                              this.blockTable = tiles;
                           }
                        }, 1);
                     }
                  });
                  this.put("inback", new JigsawPool() {
                     {
                        this.add(new JigsawPiece("dres_incap", SpaceStructures.dres_incap) {
                           {
                              this.blockTable = tiles;
                           }
                        }, 1);
                     }
                  });
                  this.put("outback", new JigsawPool() {
                     {
                        this.add(new JigsawPiece("dres_outcap", SpaceStructures.dres_outcap) {
                           {
                              this.blockTable = tiles;
                           }
                        }, 1);
                     }
                  });
               }
            };
         }
      });
      NBTStructure.registerNullWeight(SpaceConfig.dresDimension, 16);
      SpaceBlockOre.addValidBody(SpacePlanetBlocks.ore_shale, SolarSystem.Body.DRES);
      SpaceBlockOre.addValidBody(SpacePlanetBlocks.ore_lanthanium, SolarSystem.Body.DRES);
      SpaceBlockOre.addValidBody(SpacePlanetBlocks.ore_niobium, SolarSystem.Body.DRES);
      SpaceBlockOre.addValidBody(ModBlocks.ore_coltan, SolarSystem.Body.DRES);
      SpaceBlockOre.addValidBody(SpacePlanetBlocks.ore_lanthanium, SolarSystem.Body.DRES);
   }

   public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
      if (world.provider.dimensionId == SpaceConfig.dresDimension) {
         this.generateDres(world, random, chunkX * 16, chunkZ * 16);
      }
   }

   private void generateDres(World world, Random rand, int i, int j) {
      int meta = CelestialBody.getMeta(world);
      Block stone = ((WorldProviderCelestial)world.provider).getStone();
      DungeonToolbox.generateOre(world, rand, i, j, WorldConfig.cobaltSpawn, 4, 3, 22, ModBlocks.ore_cobalt, meta, stone);
      DungeonToolbox.generateOre(world, rand, i, j, WorldConfig.copperSpawn, 9, 4, 27, SpacePlanetBlocks.ore_iron, meta, stone);
      DungeonToolbox.generateOre(world, rand, i, j, 12, 8, 1, 33, SpacePlanetBlocks.ore_niobium, meta, stone);
      DungeonToolbox.generateOre(world, rand, i, j, GeneralConfig.coltanRate, 4, 15, 40, ModBlocks.ore_coltan, meta, stone);
      DungeonToolbox.generateOre(world, rand, i, j, 1, 6, 4, 64, SpacePlanetBlocks.ore_lanthanium, meta, stone);
      DungeonToolbox.generateOre(world, rand, i, j, 1, 12, 8, 32, SpacePlanetBlocks.ore_shale, meta, stone);
   }
}
