package com.hbm.world.gen;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.StructureConfig;
import com.hbm.main.StructureManager;
import com.hbm.world.gen.component.BunkerComponents;
import com.hbm.world.gen.component.Component;
import com.hbm.world.gen.nbt.JigsawPiece;
import com.hbm.world.gen.nbt.JigsawPool;
import com.hbm.world.gen.nbt.NBTStructure;
import com.hbm.world.gen.nbt.SpawnCondition;
import cpw.mods.fml.common.IWorldGenerator;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.structure.StructureComponent.BlockSelector;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;
import net.minecraftforge.event.terraingen.TerrainGen;
import net.minecraftforge.event.terraingen.InitMapGenEvent.EventType;
import net.minecraftforge.event.terraingen.PopulateChunkEvent.Pre;
import net.minecraftforge.event.world.WorldEvent.Load;

public class NTMWorldGenerator implements IWorldGenerator {
   boolean regTest = false;
   private NBTStructure.GenStructure nbtGen = new NBTStructure.GenStructure();
   private final Random rand = new Random();
   private boolean hasPopulationEvent = false;

   public static boolean isWaterBiome(BiomeGenBase biome) {
      return BiomeDictionary.isBiomeOfType(biome, Type.WATER);
   }

   public static boolean isFlatBiome(BiomeGenBase biome) {
      return biome.heightVariation <= 0.2F && !isWaterBiome(biome) && BiomeDictionary.isBiomeOfType(biome, Type.SPARSE);
   }

   public NTMWorldGenerator() {
      NBTStructure.registerStructure(0, new SpawnCondition("spire") {
         {
            this.canSpawn = biome -> biome.heightVariation <= 0.05F && !NTMWorldGenerator.isWaterBiome(biome);
            this.structure = new JigsawPiece("spire", StructureManager.spire, -1);
            this.spawnWeight = StructureConfig.spireSpawnWeight;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("features") {
         {
            this.canSpawn = biome -> !NTMWorldGenerator.isWaterBiome(biome);
            this.start = d -> new MapGenNTMFeatures.Start(d.getW(), d.getX(), d.getY(), d.getZ());
            this.spawnWeight = StructureConfig.featuresSpawnWeight;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("bunker") {
         {
            this.canSpawn = biome -> !NTMWorldGenerator.isWaterBiome(biome);
            this.start = d -> new BunkerComponents.BunkerStart(d.getW(), d.getX(), d.getY(), d.getZ());
            this.spawnWeight = StructureConfig.bunkerSpawnWeight;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("vertibird") {
         {
            this.canSpawn = biome -> !NTMWorldGenerator.isWaterBiome(biome) && BiomeDictionary.isBiomeOfType(biome, Type.SANDY);
            this.structure = new JigsawPiece("vertibird", StructureManager.vertibird, -3);
            this.spawnWeight = StructureConfig.vertibirdSpawnWeight;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("crashed_vertibird") {
         {
            this.canSpawn = biome -> !NTMWorldGenerator.isWaterBiome(biome) && BiomeDictionary.isBiomeOfType(biome, Type.SANDY);
            this.structure = new JigsawPiece("crashed_vertibird", StructureManager.crashed_vertibird, -10);
            this.spawnWeight = StructureConfig.vertibirdCrashedSpawnWeight;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("beached_patrol") {
         {
            this.canSpawn = biome -> BiomeDictionary.isBiomeOfType(biome, Type.BEACH);
            this.structure = new JigsawPiece("beached_patrol", StructureManager.beached_patrol, -5);
            this.minHeight = 58;
            this.maxHeight = 67;
            this.spawnWeight = StructureConfig.beachedPatrolSpawnWeight;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("aircraft_carrier") {
         {
            this.canSpawn = biome -> BiomeDictionary.isBiomeOfType(biome, Type.OCEAN);
            this.structure = new JigsawPiece("aircraft_carrier", StructureManager.aircraft_carrier, -6);
            this.maxHeight = 42;
            this.spawnWeight = StructureConfig.enableOceanStructures ? StructureConfig.aircraftCarrierSpawnWeight : 0;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("oil_rig") {
         {
            this.canSpawn = biome -> BiomeDictionary.isBiomeOfType(biome, Type.OCEAN) && biome.rootHeight >= -1.5F;
            this.structure = new JigsawPiece("oil_rig", StructureManager.oil_rig, -20);
            this.maxHeight = 12;
            this.minHeight = 11;
            this.spawnWeight = StructureConfig.enableOceanStructures ? StructureConfig.oilRigSpawnWeight : 0;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("lighthouse") {
         {
            this.canSpawn = biome -> BiomeDictionary.isBiomeOfType(biome, Type.OCEAN) || BiomeDictionary.isBiomeOfType(biome, Type.BEACH);
            this.structure = new JigsawPiece("lighthouse", StructureManager.lighthouse, -40);
            this.maxHeight = 29;
            this.minHeight = 28;
            this.spawnWeight = StructureConfig.enableOceanStructures ? StructureConfig.lighthouseSpawnWeight : 0;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("dish") {
         {
            this.canSpawn = biome -> BiomeDictionary.isBiomeOfType(biome, Type.PLAINS);
            this.structure = new JigsawPiece("dish", StructureManager.dish, -10);
            this.minHeight = 53;
            this.maxHeight = 65;
            this.spawnWeight = StructureConfig.dishSpawnWeight;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("water_pump") {
         {
            this.canSpawn = biome -> BiomeDictionary.isBiomeOfType(biome, Type.PLAINS) || BiomeDictionary.isBiomeOfType(biome, Type.SWAMP);
            this.structure = new JigsawPiece("water_pump", StructureManager.water_pump, -10);
            this.spawnWeight = StructureConfig.waterPumpSpawnWeight;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("forestchem") {
         {
            this.canSpawn = biome -> biome.heightVariation <= 0.3F && !NTMWorldGenerator.isWaterBiome(biome);
            this.structure = new JigsawPiece("forest_chem", StructureManager.forest_chem, -9);
            this.spawnWeight = StructureConfig.forestChemSpawnWeight;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("labolatory") {
         {
            this.canSpawn = biome -> NTMWorldGenerator.isFlatBiome(biome);
            this.structure = new JigsawPiece("laboratory", StructureManager.laboratory, -10);
            this.minHeight = 53;
            this.maxHeight = 65;
            this.spawnWeight = StructureConfig.laboratorySpawnWeight;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("forest_post") {
         {
            this.canSpawn = biome -> biome.heightVariation <= 0.3F && !NTMWorldGenerator.isWaterBiome(biome);
            this.structure = new JigsawPiece("forest_post", StructureManager.forest_post, -10);
            this.spawnWeight = StructureConfig.forestPostSpawnWeight;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("radio") {
         {
            this.canSpawn = biome -> NTMWorldGenerator.isFlatBiome(biome);
            this.structure = new JigsawPiece("radio_house", StructureManager.radio_house, -6);
            this.spawnWeight = StructureConfig.radioSpawnWeight;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("factory") {
         {
            this.canSpawn = biome -> biome.heightVariation <= 0.2F && !NTMWorldGenerator.isWaterBiome(biome);
            this.structure = new JigsawPiece("factory", StructureManager.factory, -10);
            this.spawnWeight = StructureConfig.factorySpawnWeight;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("crane") {
         {
            this.canSpawn = biome -> biome.heightVariation <= 0.2F && !NTMWorldGenerator.isWaterBiome(biome);
            this.structure = new JigsawPiece("crane", StructureManager.crane, -13);
            this.spawnWeight = StructureConfig.craneSpawnWeight;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("broadcaster_tower") {
         {
            this.canSpawn = biome -> NTMWorldGenerator.isFlatBiome(biome);
            this.structure = new JigsawPiece("broadcaster_tower", StructureManager.broadcasting_tower, -9);
            this.spawnWeight = StructureConfig.broadcastingTowerSpawnWeight;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("plane1") {
         {
            this.canSpawn = biome -> biome.heightVariation <= 0.3F && !NTMWorldGenerator.isWaterBiome(biome);
            this.structure = new JigsawPiece("crashed_plane_1", StructureManager.plane1, -5);
            this.spawnWeight = StructureConfig.plane1SpawnWeight;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("plane2") {
         {
            this.canSpawn = biome -> biome.heightVariation <= 0.3F && !NTMWorldGenerator.isWaterBiome(biome);
            this.structure = new JigsawPiece("crashed_plane_2", StructureManager.plane2, -8);
            this.spawnWeight = StructureConfig.plane2SpawnWeight;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("desert_shack_1") {
         {
            this.canSpawn = biome -> BiomeDictionary.isBiomeOfType(biome, Type.SANDY);
            this.structure = new JigsawPiece("desert_shack_1", StructureManager.desert_shack_1, -7);
            this.spawnWeight = StructureConfig.desertShack1SpawnWeight;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("desert_shack_2") {
         {
            this.canSpawn = biome -> BiomeDictionary.isBiomeOfType(biome, Type.SANDY);
            this.structure = new JigsawPiece("desert_shack_2", StructureManager.desert_shack_2, -7);
            this.spawnWeight = StructureConfig.desertShack2SpawnWeight;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("desert_shack_3") {
         {
            this.canSpawn = biome -> BiomeDictionary.isBiomeOfType(biome, Type.SANDY);
            this.structure = new JigsawPiece("desert_shack_3", StructureManager.desert_shack_3, -5);
            this.spawnWeight = StructureConfig.desertShack3SpawnWeight;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("dead_dish_small") {
         {
            this.canSpawn = biome -> BiomeDictionary.isBiomeOfType(biome, Type.SANDY);
            this.structure = new JigsawPiece("dead_dish_small", StructureManager.dead_dish_small, -5);
            this.spawnWeight = StructureConfig.deadDishSmallSpawnWeight;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("ruinA") {
         {
            this.canSpawn = biome -> !NTMWorldGenerator.isWaterBiome(biome) && biome.canSpawnLightningBolt();
            this.structure = new JigsawPiece("NTMRuinsA", StructureManager.ntmruinsA, -1) {
               {
                  this.conformToTerrain = true;
               }
            };
            this.spawnWeight = StructureConfig.enableRuins ? StructureConfig.ruinsASpawnWeight : 0;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("ruinB") {
         {
            this.canSpawn = biome -> !NTMWorldGenerator.isWaterBiome(biome) && biome.canSpawnLightningBolt();
            this.structure = new JigsawPiece("NTMRuinsB", StructureManager.ntmruinsB, -1) {
               {
                  this.conformToTerrain = true;
               }
            };
            this.spawnWeight = StructureConfig.enableRuins ? StructureConfig.ruinsBSpawnWeight : 0;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("ruinC") {
         {
            this.canSpawn = biome -> !NTMWorldGenerator.isWaterBiome(biome) && biome.canSpawnLightningBolt();
            this.structure = new JigsawPiece("NTMRuinsC", StructureManager.ntmruinsC, -1) {
               {
                  this.conformToTerrain = true;
               }
            };
            this.spawnWeight = StructureConfig.enableRuins ? StructureConfig.ruinsCSpawnWeight : 0;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("ruinD") {
         {
            this.canSpawn = biome -> !NTMWorldGenerator.isWaterBiome(biome) && biome.canSpawnLightningBolt();
            this.structure = new JigsawPiece("NTMRuinsD", StructureManager.ntmruinsD, -1) {
               {
                  this.conformToTerrain = true;
               }
            };
            this.spawnWeight = StructureConfig.enableRuins ? StructureConfig.ruinsDSpawnWeight : 0;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("ruinE") {
         {
            this.canSpawn = biome -> !NTMWorldGenerator.isWaterBiome(biome) && biome.canSpawnLightningBolt();
            this.structure = new JigsawPiece("NTMRuinsE", StructureManager.ntmruinsE, -1) {
               {
                  this.conformToTerrain = true;
               }
            };
            this.spawnWeight = StructureConfig.enableRuins ? StructureConfig.ruinsESpawnWeight : 0;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("ruinF") {
         {
            this.canSpawn = biome -> !NTMWorldGenerator.isWaterBiome(biome) && biome.canSpawnLightningBolt();
            this.structure = new JigsawPiece("NTMRuinsF", StructureManager.ntmruinsF, -1) {
               {
                  this.conformToTerrain = true;
               }
            };
            this.spawnWeight = StructureConfig.enableRuins ? StructureConfig.ruinsFSpawnWeight : 0;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("ruinG") {
         {
            this.canSpawn = biome -> !NTMWorldGenerator.isWaterBiome(biome) && biome.canSpawnLightningBolt();
            this.structure = new JigsawPiece("NTMRuinsG", StructureManager.ntmruinsG, -1) {
               {
                  this.conformToTerrain = true;
               }
            };
            this.spawnWeight = StructureConfig.enableRuins ? StructureConfig.ruinsGSpawnWeight : 0;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("ruinH") {
         {
            this.canSpawn = biome -> !NTMWorldGenerator.isWaterBiome(biome) && biome.canSpawnLightningBolt();
            this.structure = new JigsawPiece("NTMRuinsH", StructureManager.ntmruinsH, -1) {
               {
                  this.conformToTerrain = true;
               }
            };
            this.spawnWeight = StructureConfig.enableRuins ? StructureConfig.ruinsHSpawnWeight : 0;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("ruinI") {
         {
            this.canSpawn = biome -> !NTMWorldGenerator.isWaterBiome(biome) && biome.canSpawnLightningBolt();
            this.structure = new JigsawPiece("NTMRuinsI", StructureManager.ntmruinsI, -1) {
               {
                  this.conformToTerrain = true;
               }
            };
            this.spawnWeight = StructureConfig.enableRuins ? StructureConfig.ruinsISpawnWeight : 0;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("ruinJ") {
         {
            this.canSpawn = biome -> !NTMWorldGenerator.isWaterBiome(biome) && biome.canSpawnLightningBolt();
            this.structure = new JigsawPiece("NTMRuinsJ", StructureManager.ntmruinsJ, -1) {
               {
                  this.conformToTerrain = true;
               }
            };
            this.spawnWeight = StructureConfig.enableRuins ? StructureConfig.ruinsJSpawnWeight : 0;
         }
      });
      NBTStructure.registerStructure(
         0,
         new SpawnCondition("tower_base") {
            {
               this.canSpawn = biome -> biome.heightVariation <= 0.3F
                  && !NTMWorldGenerator.isWaterBiome(biome)
                  && !BiomeDictionary.isBiomeOfType(biome, Type.SANDY);
               this.structure = new JigsawPiece("tower_base", StructureManager.tower_base, -6);
               this.spawnWeight = StructureConfig.towerBaseSpawnWeight;
            }
         }
      );
      NBTStructure.registerStructure(0, new SpawnCondition("falloutshelter_house") {
         {
            this.canSpawn = biome -> BiomeDictionary.isBiomeOfType(biome, Type.PLAINS);
            this.structure = new JigsawPiece("falloutshelter_house", StructureManager.falloutshelter_house, -8);
            this.spawnWeight = StructureConfig.falloutShelterHouseSpawnWeight;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("abandoned_arcticstation") {
         {
            this.canSpawn = biome -> BiomeDictionary.isBiomeOfType(biome, Type.SNOWY);
            this.structure = new JigsawPiece("abandoned_arcticstation", StructureManager.abandoned_arcticstation, 0);
            this.spawnWeight = StructureConfig.abandonedArcticStationSpawnWeight;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("military_base") {
         {
            this.canSpawn = biome -> BiomeDictionary.isBiomeOfType(biome, Type.SNOWY);
            this.structure = new JigsawPiece("military_base", StructureManager.military_base, -5);
            this.spawnWeight = StructureConfig.militaryBaseSpawnWeight;
         }
      });
      NBTStructure.registerStructure(0, new SpawnCondition("submarine") {
         {
            this.canSpawn = biome -> biome == BiomeGenBase.ocean || biome == BiomeGenBase.deepOcean;
            this.structure = new JigsawPiece("submarine", StructureManager.submarine, -10);
            this.spawnWeight = StructureConfig.submarineSpawnWeight;
         }
      });
      NBTStructure.registerNullWeight(0, StructureConfig.plainsNullWeight, biome -> biome == BiomeGenBase.plains);
      NBTStructure.registerNullWeight(0, StructureConfig.oceanNullWeight, biome -> BiomeDictionary.isBiomeOfType(biome, Type.OCEAN));
      final Map<Block, BlockSelector> bricks = new HashMap<Block, BlockSelector>() {
         {
            this.put(ModBlocks.meteor_brick, new Component.MeteorBricks());
         }
      };
      final Map<Block, BlockSelector> crates = new HashMap<Block, BlockSelector>() {
         {
            this.put(ModBlocks.meteor_brick, new Component.MeteorBricks());
            this.put(ModBlocks.crate, new Component.SupplyCrates());
            this.put(ModBlocks.meteor_spawner, new Component.CrabSpawners());
         }
      };
      final Map<Block, BlockSelector> ooze = new HashMap<Block, BlockSelector>() {
         {
            this.put(ModBlocks.meteor_brick, new Component.MeteorBricks());
            this.put(ModBlocks.concrete_colored, new Component.GreenOoze());
         }
      };
      NBTStructure.registerStructure(0, new SpawnCondition("meteor_dungeon") {
         {
            this.minHeight = 32;
            this.maxHeight = 32;
            this.sizeLimit = 128;
            this.canSpawn = biome -> biome.rootHeight >= 0.0F;
            this.startPool = "start";
            this.pools = new HashMap<String, JigsawPool>() {
               {
                  this.put("start", new JigsawPool() {
                     {
                        this.add(new JigsawPiece("meteor_core", StructureManager.meteor_core) {
                           {
                              this.blockTable = bricks;
                           }
                        }, 1);
                     }
                  });
                  this.put("spike", new JigsawPool() {
                     {
                        this.add(new JigsawPiece("meteor_spike", StructureManager.meteor_spike) {
                           {
                              this.heightOffset = -3;
                              this.conformToTerrain = true;
                           }
                        }, 1);
                     }
                  });
                  this.put("default", new JigsawPool() {
                     {
                        this.add(new JigsawPiece("meteor_corner", StructureManager.meteor_corner) {
                           {
                              this.blockTable = bricks;
                           }
                        }, 2);
                        this.add(new JigsawPiece("meteor_t", StructureManager.meteor_t) {
                           {
                              this.blockTable = bricks;
                           }
                        }, 3);
                        this.add(new JigsawPiece("meteor_stairs", StructureManager.meteor_stairs) {
                           {
                              this.blockTable = bricks;
                           }
                        }, 1);
                        this.add(new JigsawPiece("meteor_room_base_thru", StructureManager.meteor_room_base_thru) {
                           {
                              this.blockTable = bricks;
                           }
                        }, 3);
                        this.add(new JigsawPiece("meteor_room_base_end", StructureManager.meteor_room_base_end) {
                           {
                              this.blockTable = bricks;
                           }
                        }, 4);
                        this.fallback = "fallback";
                     }
                  });
                  this.put("10room", new JigsawPool() {
                     {
                        this.add(new JigsawPiece("meteor_room_basic", StructureManager.meteor_room_basic) {
                           {
                              this.blockTable = bricks;
                           }
                        }, 1);
                        this.add(new JigsawPiece("meteor_room_balcony", StructureManager.meteor_room_balcony) {
                           {
                              this.blockTable = bricks;
                           }
                        }, 1);
                        this.add(new JigsawPiece("meteor_room_dragon", StructureManager.meteor_room_dragon) {
                           {
                              this.blockTable = bricks;
                           }
                        }, 1);
                        this.add(new JigsawPiece("meteor_room_ladder", StructureManager.meteor_room_ladder) {
                           {
                              this.blockTable = bricks;
                           }
                        }, 1);
                        this.add(new JigsawPiece("meteor_room_ooze", StructureManager.meteor_room_ooze) {
                           {
                              this.blockTable = ooze;
                           }
                        }, 1);
                        this.add(new JigsawPiece("meteor_room_split", StructureManager.meteor_room_split) {
                           {
                              this.blockTable = bricks;
                           }
                        }, 1);
                        this.add(new JigsawPiece("meteor_room_stairs", StructureManager.meteor_room_stairs) {
                           {
                              this.blockTable = bricks;
                           }
                        }, 1);
                        this.add(new JigsawPiece("meteor_room_triple", StructureManager.meteor_room_triple) {
                           {
                              this.blockTable = bricks;
                           }
                        }, 1);
                        this.fallback = "roomback";
                     }
                  });
                  this.put("3x3loot", new JigsawPool() {
                     {
                        this.add(new JigsawPiece("meteor_3_bale", StructureManager.meteor_3_bale), 1);
                        this.add(new JigsawPiece("meteor_3_blank", StructureManager.meteor_3_blank), 1);
                        this.add(new JigsawPiece("meteor_3_block", StructureManager.meteor_3_block), 1);
                        this.add(new JigsawPiece("meteor_3_crab", StructureManager.meteor_3_crab), 1);
                        this.add(new JigsawPiece("meteor_3_crab_tesla", StructureManager.meteor_3_crab_tesla), 1);
                        this.add(new JigsawPiece("meteor_3_crate", StructureManager.meteor_3_crate), 1);
                        this.add(new JigsawPiece("meteor_3_dirt", StructureManager.meteor_3_dirt), 1);
                        this.add(new JigsawPiece("meteor_3_lead", StructureManager.meteor_3_lead), 1);
                        this.add(new JigsawPiece("meteor_3_ooze", StructureManager.meteor_3_ooze), 1);
                        this.add(new JigsawPiece("meteor_3_pillar", StructureManager.meteor_3_pillar), 1);
                        this.add(new JigsawPiece("meteor_3_star", StructureManager.meteor_3_star), 1);
                        this.add(new JigsawPiece("meteor_3_tesla", StructureManager.meteor_3_tesla), 1);
                        this.add(new JigsawPiece("meteor_3_book", StructureManager.meteor_3_book), 1);
                        this.add(new JigsawPiece("meteor_3_mku", StructureManager.meteor_3_mku), 1);
                        this.add(new JigsawPiece("meteor_3_statue", StructureManager.meteor_3_statue), 1);
                        this.add(new JigsawPiece("meteor_3_glow", StructureManager.meteor_3_glow), 1);
                        this.fallback = "3x3loot";
                     }
                  });
                  this.put("headloot", new JigsawPool() {
                     {
                        this.add(new JigsawPiece("meteor_dragon_chest", StructureManager.meteor_dragon_chest) {
                           {
                              this.blockTable = crates;
                           }
                        }, 1);
                        this.add(new JigsawPiece("meteor_dragon_tesla", StructureManager.meteor_dragon_tesla) {
                           {
                              this.blockTable = crates;
                           }
                        }, 1);
                        this.add(new JigsawPiece("meteor_dragon_trap", StructureManager.meteor_dragon_trap) {
                           {
                              this.blockTable = crates;
                           }
                        }, 1);
                        this.add(new JigsawPiece("meteor_dragon_crate_crab", StructureManager.meteor_dragon_crate_crab) {
                           {
                              this.blockTable = crates;
                           }
                        }, 1);
                        this.fallback = "headback";
                     }
                  });
                  this.put("fallback", new JigsawPool() {
                     {
                        this.add(new JigsawPiece("meteor_fallback", StructureManager.meteor_fallback) {
                           {
                              this.blockTable = bricks;
                           }
                        }, 1);
                     }
                  });
                  this.put("roomback", new JigsawPool() {
                     {
                        this.add(new JigsawPiece("meteor_room_fallback", StructureManager.meteor_room_fallback) {
                           {
                              this.blockTable = bricks;
                           }
                        }, 1);
                     }
                  });
                  this.put("headback", new JigsawPool() {
                     {
                        this.add(new JigsawPiece("meteor_loot_fallback", StructureManager.meteor_dragon_fallback) {
                           {
                              this.blockTable = crates;
                           }
                        }, 1);
                     }
                  });
               }
            };
         }
      });
   }

   @SubscribeEvent
   public void onLoad(Load event) {
      this.nbtGen = (NBTStructure.GenStructure)TerrainGen.getModdedMapGen(new NBTStructure.GenStructure(), EventType.CUSTOM);
      this.hasPopulationEvent = false;
   }

   private void setRandomSeed(World world, int chunkX, int chunkZ) {
      this.rand.setSeed(world.getSeed() + world.provider.dimensionId);
      long i = this.rand.nextLong() / 2L * 2L + 1L;
      long j = this.rand.nextLong() / 2L * 2L + 1L;
      this.rand.setSeed(chunkX * i + chunkZ * j ^ world.getSeed());
   }

   @SubscribeEvent
   public void generateStructures(Pre event) {
      this.hasPopulationEvent = true;
      if (StructureConfig.enableStructures != 0) {
         if (StructureConfig.enableStructures != 2 || event.world.getWorldInfo().isMapFeaturesEnabled()) {
            this.setRandomSeed(event.world, event.chunkX, event.chunkZ);
            this.nbtGen.generateStructures(event.world, this.rand, event.chunkProvider, event.chunkX, event.chunkZ);
         }
      }
   }

   public void generate(Random unusedRandom, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
      if (!this.hasPopulationEvent) {
         if (StructureConfig.enableStructures != 0) {
            if (StructureConfig.enableStructures != 2 || world.getWorldInfo().isMapFeaturesEnabled()) {
               this.setRandomSeed(world, chunkX, chunkZ);
               this.nbtGen.generateStructures(world, this.rand, chunkProvider, chunkX, chunkZ);
            }
         }
      }
   }

   public SpawnCondition getStructureAt(World world, int chunkX, int chunkZ) {
      if (StructureConfig.enableStructures == 0) {
         return null;
      } else if (StructureConfig.enableStructures == 2 && !world.getWorldInfo().isMapFeaturesEnabled()) {
         return null;
      } else {
         this.setRandomSeed(world, chunkX, chunkZ);
         return this.nbtGen.getStructureAt(world, chunkX, chunkZ);
      }
   }
}
