// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/thatmo/WorldGeneratorThatmo.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.thatmo;

import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.config.SpaceConfig;
import com.hbm.main.StructureManager;
import com.hbm.world.gen.component.Component;
import com.hbm.world.gen.nbt.JigsawPiece;
import com.hbm.world.gen.nbt.JigsawPool;
import com.hbm.world.gen.nbt.NBTStructure;
import com.hbm.world.gen.nbt.SpawnCondition;
import cpw.mods.fml.common.IWorldGenerator;
import java.util.HashMap;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.structure.StructureComponent.BlockSelector;
import com.hbm.hashup.space.content.SpaceStructures;

public class WorldGeneratorThatmo implements IWorldGenerator {
   public WorldGeneratorThatmo() {
      NBTStructure.registerStructure(SpaceConfig.thatmoDimension, new SpawnCondition("thatmotest") {
         {
            this.structure = new JigsawPiece("thatmotest", SpaceStructures.THATMOTESTMO, -1);
            this.canSpawn = biome -> biome.heightVariation < 0.1F;
         }
      });
      NBTStructure.registerStructure(SpaceConfig.thatmoDimension, new SpawnCondition("thatmo2") {
         {
            this.structure = new JigsawPiece("thatmotest2", SpaceStructures.thatmo2, 1);
            this.canSpawn = biome -> biome.heightVariation < 0.1F;
         }
      });
      NBTStructure.registerStructure(SpaceConfig.thatmoDimension, new SpawnCondition("trenches") {
         {
            JigsawPiece rupture = new JigsawPiece("trenches", SpaceStructures.trenches, -1);
            rupture.conformToTerrain = true;
            this.spawnWeight = 2;
            this.canSpawn = biome -> biome.heightVariation < 0.1F;
            rupture.blockTable = new HashMap<Block, BlockSelector>() {
               {
                  this.put(ModBlocks.brick_concrete_cracked, new com.hbm.hashup.space.world.gen.component.SpaceBlockSelectors.ConcreteBricks());
               }
            };
         }
      });
      NBTStructure.registerStructure(SpaceConfig.thatmoDimension, new SpawnCondition("city") {
         {
            this.sizeLimit = 128;
            this.canSpawn = biome -> biome.heightVariation < 0.1F;
            this.startPool = "default";
            this.pools = new HashMap<String, JigsawPool>() {
               {
                  this.put("default", new JigsawPool() {
                     {
                        this.add(new JigsawPiece("intersection", SpaceStructures.intersection, 0) {
                           {
                              this.alignToTerrain = true;
                           }
                        }, 1);
                        this.add(new JigsawPiece("road_1", SpaceStructures.road, 0) {
                           {
                              this.conformToTerrain = true;
                           }
                        }, 1);
                        this.add(new JigsawPiece("curve_1", SpaceStructures.curve, 0) {
                           {
                              this.conformToTerrain = true;
                           }
                        }, 1);
                        this.add(new JigsawPiece("tshape", SpaceStructures.tshape, 0) {
                           {
                              this.conformToTerrain = true;
                           }
                        }, 1);
                        this.add(new JigsawPiece("block1", SpaceStructures.block1, 0) {
                           {
                              this.alignToTerrain = true;
                           }
                        }, 1);
                        this.add(new JigsawPiece("block2", SpaceStructures.block2, 0) {
                           {
                              this.alignToTerrain = true;
                           }
                        }, 1);
                        this.add(new JigsawPiece("pfmfac", SpaceStructures.pfmfac, 0) {
                           {
                              this.alignToTerrain = true;
                           }
                        }, 1);
                     }
                  });
                  this.put("roadsonly", new JigsawPool() {
                     {
                        this.add(new JigsawPiece("road_2", SpaceStructures.road, 0) {
                           {
                              this.conformToTerrain = true;
                           }
                        }, 1);
                        this.add(new JigsawPiece("curve_2", SpaceStructures.curve, 0) {
                           {
                              this.conformToTerrain = true;
                           }
                        }, 1);
                     }
                  });
               }
            };
         }
      });
   }

   public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
      if (world.provider.dimensionId == SpaceConfig.thatmoDimension) {
         this.generateThatmo(world, random, chunkX * 16, chunkZ * 16);
      }
   }

   private void generateThatmo(World world, Random rand, int i, int j) {
   }
}
