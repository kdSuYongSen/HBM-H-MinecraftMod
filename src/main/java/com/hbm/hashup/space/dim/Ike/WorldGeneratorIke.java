// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/Ike/WorldGeneratorIke.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.Ike;

import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.blocks.generic.SpaceBlockOre;
import com.hbm.blocks.generic.BlockPedestal;
import com.hbm.hashup.space.config.SpaceConfig;
import com.hbm.config.WorldConfig;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.SolarSystem;
import com.hbm.hashup.space.dim.WorldProviderCelestial;
import com.hbm.items.ModItems;
import com.hbm.main.StructureManager;
import com.hbm.world.dungeon.AncientTomb;
import com.hbm.world.gen.nbt.JigsawPiece;
import com.hbm.world.gen.nbt.NBTStructure;
import com.hbm.world.gen.nbt.SpawnCondition;
import com.hbm.world.generator.DungeonToolbox;
import cpw.mods.fml.common.IWorldGenerator;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import com.hbm.hashup.space.content.SpacePlanetBlocks;
import com.hbm.hashup.space.content.SpaceMiscItems;
import com.hbm.hashup.space.content.SpaceStructures;
import com.hbm.hashup.space.content.SpaceWorldOptions;

public class WorldGeneratorIke implements IWorldGenerator {
   public WorldGeneratorIke() {
      NBTStructure.registerStructure(SpaceConfig.ikeDimension, new SpawnCondition("ike_artifact") {
         {
            this.structure = new JigsawPiece("ike_artifact", SpaceStructures.ike_artifact, -5);
            this.spawnWeight = 4;
         }
      });
      NBTStructure.registerNullWeight(SpaceConfig.ikeDimension, 12);
      SpaceBlockOre.addValidBody(SpacePlanetBlocks.ore_mineral, SolarSystem.Body.IKE);
      SpaceBlockOre.addValidBody(SpacePlanetBlocks.ore_lithium, SolarSystem.Body.IKE);
      SpaceBlockOre.addValidBody(ModBlocks.ore_coltan, SolarSystem.Body.IKE);
      SpaceBlockOre.addValidBody(ModBlocks.ore_asbestos, SolarSystem.Body.IKE);
      SpaceBlockOre.addValidBody(SpacePlanetBlocks.ore_brine, SolarSystem.Body.IKE);
   }

   public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
      if (world.provider.dimensionId == SpaceConfig.ikeDimension) {
         this.generateIke(world, random, chunkX * 16, chunkZ * 16);
      }
   }

   private void generateIke(World world, Random rand, int i, int j) {
      int meta = CelestialBody.getMeta(world);
      Block stone = ((WorldProviderCelestial)world.provider).getStone();
      DungeonToolbox.generateOre(world, rand, i, j, WorldConfig.asbestosSpawn, 8, 3, 22, ModBlocks.ore_asbestos, meta, stone);
      DungeonToolbox.generateOre(world, rand, i, j, WorldConfig.copperSpawn, 9, 4, 27, ModBlocks.ore_copper, meta, stone);
      DungeonToolbox.generateOre(world, rand, i, j, SpaceWorldOptions.ironSpawn, 8, 1, 33, SpacePlanetBlocks.ore_iron, meta, stone);
      DungeonToolbox.generateOre(world, rand, i, j, WorldConfig.lithiumSpawn, 6, 4, 8, SpacePlanetBlocks.ore_lithium, meta, stone);
      DungeonToolbox.generateOre(world, rand, i, j, 2, 4, 15, 40, ModBlocks.ore_coltan, meta, stone);

      for (int x = 0; x < 16; x++) {
         for (int z = 0; z < 16; z++) {
            int ox = i + x;
            int oz = j + z;

            for (int y = 0; y < world.getHeight(); y++) {
               Block b = world.getBlock(ox, y, oz);
               if (b == ModBlocks.pedestal) {
                  TileEntity te = world.getTileEntity(ox, y, oz);
                  if (te instanceof BlockPedestal.TileEntityPedestal) {
                     BlockPedestal.TileEntityPedestal pedestal = (BlockPedestal.TileEntityPedestal)te;
                     pedestal.item = new ItemStack(SpaceMiscItems.divine_shard, 1);
                     world.markBlockForUpdate(ox, y, oz);
                  }
               }
            }
         }
      }

      DungeonToolbox.generateOre(world, rand, i, j, SpaceWorldOptions.mineralSpawn, 10, 12, 32, SpacePlanetBlocks.ore_mineral, meta, stone);
      if (WorldConfig.pyramidStructure > 0 && rand.nextInt(WorldConfig.pyramidStructure) == 0) {
         int x = i + rand.nextInt(16);
         int z = j + rand.nextInt(16);
         int yx = world.getHeightValue(x, z);
         new AncientTomb().build(world, rand, x, yx, z);
      }
   }
}
