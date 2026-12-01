// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/minmus/WorldGeneratorMinmus.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.minmus;

import com.hbm.blocks.BlockEnums;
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
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.structure.StructureComponent.BlockSelector;
import com.hbm.hashup.space.content.SpacePlanetBlocks;
import com.hbm.hashup.space.content.SpaceStructures;
import com.hbm.hashup.space.content.SpaceWorldOptions;

public class WorldGeneratorMinmus implements IWorldGenerator {
   public WorldGeneratorMinmus() {
      final Map<Block, BlockSelector> concrete = new HashMap<Block, BlockSelector>() {
         {
            this.put(ModBlocks.concrete_colored, new WorldGeneratorMinmus.DesertConcrete());
         }
      };
      final JigsawPiece minmusBase = new JigsawPiece("minmus_base", SpaceStructures.mun_base) {
         {
            this.alignToTerrain = true;
            this.heightOffset = -1;
            this.blockTable = concrete;
         }
      };
      NBTStructure.registerStructure(SpaceConfig.minmusDimension, new SpawnCondition("minmus_base") {
         {
            this.spawnWeight = 6;
            this.sizeLimit = 32;
            this.startPool = "start";
            this.pools = new HashMap<String, JigsawPool>() {
               {
                  this.put("start", new JigsawPool() {
                     {
                        this.add(minmusBase, 1);
                     }
                  });
                  this.put("default", new JigsawPool() {
                     {
                        this.add(minmusBase, 1);
                        this.add(new JigsawPiece("minmus_flag", SpaceStructures.mun_flag_uk) {
                           {
                              this.alignToTerrain = true;
                              this.heightOffset = -1;
                           }
                        }, 2);
                        this.add(new JigsawPiece("minmus_panels", SpaceStructures.mun_panels) {
                           {
                              this.alignToTerrain = true;
                              this.heightOffset = -1;
                           }
                        }, 6);
                        this.add(new JigsawPiece("minmus_stardar", SpaceStructures.mun_stardar) {
                           {
                              this.alignToTerrain = true;
                              this.heightOffset = -1;
                           }
                        }, 1);
                        this.add(new JigsawPiece("minmus_tanks", SpaceStructures.mun_tanks) {
                           {
                              this.alignToTerrain = true;
                              this.heightOffset = -1;
                           }
                        }, 6);
                     }
                  });
                  this.put("connect", new JigsawPool() {
                     {
                        this.add(new JigsawPiece("minmus_connector_1", SpaceStructures.mun_connector_1), 1);
                        this.add(new JigsawPiece("minmus_connector_2", SpaceStructures.mun_connector_2), 1);
                        this.add(new JigsawPiece("minmus_connector_3", SpaceStructures.mun_connector_3), 1);
                        this.add(new JigsawPiece("minmus_connector_s", SpaceStructures.mun_connector_s), 1);
                        this.add(new JigsawPiece("minmus_connector_l", SpaceStructures.mun_connector_l), 1);
                        this.add(new JigsawPiece("minmus_connector_t", SpaceStructures.mun_connector_t), 1);
                     }
                  });
               }
            };
         }
      });
      NBTStructure.registerNullWeight(SpaceConfig.minmusDimension, 18);
      SpaceBlockOre.addValidBody(SpacePlanetBlocks.ore_brine, SolarSystem.Body.MINMUS);
   }

   public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
      if (world.provider.dimensionId == SpaceConfig.minmusDimension) {
         this.generateMinmus(world, random, chunkX * 16, chunkZ * 16);
      }
   }

   private void generateMinmus(World world, Random rand, int i, int j) {
      int meta = CelestialBody.getMeta(world);
      Block stone = ((WorldProviderCelestial)world.provider).getStone();
      DungeonToolbox.generateOre(world, rand, i, j, SpaceWorldOptions.nickelSpawn, 8, 1, 43, SpacePlanetBlocks.ore_nickel, meta, stone);
      DungeonToolbox.generateOre(world, rand, i, j, WorldConfig.titaniumSpawn, 12, 4, 27, ModBlocks.ore_titanium, meta, stone);
      DungeonToolbox.generateOre(world, rand, i, j, 1, 16, 6, 40, ModBlocks.stone_resource, BlockEnums.EnumStoneType.MALACHITE.ordinal(), stone);
      DungeonToolbox.generateOre(world, rand, i, j, WorldConfig.copperSpawn * 3, 12, 8, 56, ModBlocks.ore_copper, meta, stone);
   }

   private static class DesertConcrete extends BlockSelector {
      private DesertConcrete() {
      }

      public void selectBlocks(Random rand, int posX, int posY, int posZ, boolean notInterior) {
         this.field_151562_a = ModBlocks.concrete_colored_ext;
         this.selectedBlockMetaData = 6;
      }
   }
}
