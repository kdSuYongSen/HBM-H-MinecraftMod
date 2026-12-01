// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/moho/WorldGeneratorMoho.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.moho;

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
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import com.hbm.hashup.space.content.SpacePlanetBlocks;
import com.hbm.hashup.space.content.SpaceStructures;
import com.hbm.hashup.space.content.SpaceWorldOptions;

public class WorldGeneratorMoho implements IWorldGenerator {
   public WorldGeneratorMoho() {
      NBTStructure.registerStructure(SpaceConfig.mohoDimension, new SpawnCondition("moho_base") {
         {
            this.spawnWeight = 4;
            this.minHeight = 52;
            this.maxHeight = 63;
            this.sizeLimit = 64;
            this.rangeLimit = 64;
            this.startPool = "start";
            this.pools = new HashMap<String, JigsawPool>() {
               {
                  this.put("start", new JigsawPool() {
                     {
                        this.add(new JigsawPiece("moho_core", SpaceStructures.moho_core) {
                           {
                              this.heightOffset = -11;
                           }
                        }, 1);
                     }
                  });
                  this.put("default", new JigsawPool() {
                     {
                        this.add(new JigsawPiece("moho_corner_lab", SpaceStructures.moho_corner_lab) {
                           {
                              this.heightOffset = -14;
                           }
                        }, 2);
                        this.add(new JigsawPiece("moho_corner_heffer", SpaceStructures.moho_corner_heffer) {
                           {
                              this.heightOffset = -17;
                           }
                        }, 2);
                        this.add(new JigsawPiece("moho_corner_extension", SpaceStructures.moho_corner_extension) {
                           {
                              this.heightOffset = -11;
                           }
                        }, 1);
                        this.add(new JigsawPiece("moho_corner_empty", SpaceStructures.moho_corner_empty) {
                           {
                              this.heightOffset = -11;
                           }
                        }, 1);
                        this.fallback = "fallback";
                     }
                  });
                  this.put("room", new JigsawPool() {
                     {
                        this.add(new JigsawPiece("moho_room_tape", SpaceStructures.moho_room_tape) {
                           {
                              this.heightOffset = -11;
                           }
                        }, 1);
                        this.add(new JigsawPiece("moho_room_reception", SpaceStructures.moho_room_reception) {
                           {
                              this.heightOffset = -11;
                           }
                        }, 1);
                        this.add(new JigsawPiece("moho_room_kitchen", SpaceStructures.moho_room_kitchen) {
                           {
                              this.heightOffset = -11;
                           }
                        }, 1);
                        this.fallback = "room";
                     }
                  });
                  this.put("fallback", new JigsawPool() {
                     {
                        this.add(new JigsawPiece("moho_fall", SpaceStructures.moho_corner_cap) {
                           {
                              this.heightOffset = -11;
                           }
                        }, 1);
                     }
                  });
                  this.put("snorkel", new JigsawPool() {
                     {
                        this.add(new JigsawPiece("moho_snorkel", SpaceStructures.moho_snorkel) {
                           {
                              this.heightOffset = -11;
                           }
                        }, 1);
                     }
                  });
               }
            };
         }
      });
      NBTStructure.registerNullWeight(SpaceConfig.mohoDimension, 20);
      SpaceBlockOre.addValidBody(SpacePlanetBlocks.ore_mineral, SolarSystem.Body.MOHO);
      SpaceBlockOre.addValidBody(SpacePlanetBlocks.ore_shale, SolarSystem.Body.MOHO);
      SpaceBlockOre.addValidBody(SpacePlanetBlocks.ore_glowstone, SolarSystem.Body.MOHO);
      SpaceBlockOre.addValidBody(SpacePlanetBlocks.ore_fire, SolarSystem.Body.MOHO);
      SpaceBlockOre.addValidBody(ModBlocks.ore_australium, SolarSystem.Body.MOHO);
   }

   public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
      if (world.provider.dimensionId == SpaceConfig.mohoDimension) {
         this.generateMoho(world, random, chunkX * 16, chunkZ * 16);
      }
   }

   private void generateMoho(World world, Random rand, int i, int j) {
      int meta = CelestialBody.getMeta(world);
      Block stone = ((WorldProviderCelestial)world.provider).getStone();
      DungeonToolbox.generateOre(world, rand, i, j, SpaceWorldOptions.mineralSpawn, 10, 12, 32, SpacePlanetBlocks.ore_mineral, meta, stone);
      DungeonToolbox.generateOre(world, rand, i, j, 14, 12, 5, 30, SpacePlanetBlocks.ore_glowstone, meta, stone);
      DungeonToolbox.generateOre(world, rand, i, j, WorldConfig.netherPhosphorusSpawn, 6, 8, 64, SpacePlanetBlocks.ore_fire, meta, stone);
      DungeonToolbox.generateOre(world, rand, i, j, 8, 4, 0, 24, ModBlocks.ore_australium, meta, stone);
      DungeonToolbox.generateOre(world, rand, i, j, 1, 12, 8, 32, SpacePlanetBlocks.ore_shale, meta, stone);
      DungeonToolbox.generateOre(world, rand, i, j, 10, 32, 0, 128, ModBlocks.basalt, 0, stone);
      DungeonToolbox.generateOre(world, rand, i, j, 16, 6, 16, 64, ModBlocks.ore_basalt, 0, ModBlocks.basalt);
      DungeonToolbox.generateOre(world, rand, i, j, 12, 8, 8, 32, ModBlocks.ore_basalt, 1, ModBlocks.basalt);
      DungeonToolbox.generateOre(world, rand, i, j, 8, 9, 8, 48, ModBlocks.ore_basalt, 2, ModBlocks.basalt);
      DungeonToolbox.generateOre(world, rand, i, j, 2, 4, 0, 24, ModBlocks.ore_basalt, 3, ModBlocks.basalt);
      DungeonToolbox.generateOre(world, rand, i, j, 8, 10, 16, 64, ModBlocks.ore_basalt, 4, ModBlocks.basalt);

      for (int k = 0; k < 2; k++) {
         int x = i + rand.nextInt(16) + 8;
         int z = j + rand.nextInt(16) + 8;
         int d = 16 + rand.nextInt(96);

         for (int y = d - 5; y <= d; y++) {
            Block b = world.getBlock(x, y, z);
            if (world.getBlock(x, y + 1, z) == Blocks.air && (b == SpacePlanetBlocks.moho_stone || b == SpacePlanetBlocks.moho_regolith)) {
               world.setBlock(x, y, z, ModBlocks.geysir_nether);
               world.setBlock(x + 1, y, z, Blocks.netherrack);
               world.setBlock(x - 1, y, z, Blocks.netherrack);
               world.setBlock(x, y, z + 1, Blocks.netherrack);
               world.setBlock(x, y, z - 1, Blocks.netherrack);
               world.setBlock(x + 1, y - 1, z, Blocks.netherrack);
               world.setBlock(x - 1, y - 1, z, Blocks.netherrack);
               world.setBlock(x, y - 1, z + 1, Blocks.netherrack);
               world.setBlock(x, y - 1, z - 1, Blocks.netherrack);
            }
         }
      }

      for (int x = 0; x < 16; x++) {
         for (int z = 0; z < 16; z++) {
            for (int yx = 32; yx < 128; yx++) {
               int ox = i + x + 8;
               int oz = j + z + 8;
               Block b = world.getBlock(ox, yx, oz);
               if (b == Blocks.lava && world.getBlock(ox, yx - 1, oz) == Blocks.air) {
                  world.setBlock(ox, yx - 1, oz, Blocks.flowing_lava, 0, 0);
                  world.markBlockForUpdate(ox, yx - 1, oz);
               } else if (b == ModBlocks.volcano_core) {
                  world.setBlock(ox, yx, oz, ModBlocks.volcano_core, 1, 0);
                  world.markBlockForUpdate(ox, yx, oz);
               }
            }
         }
      }
   }
}
