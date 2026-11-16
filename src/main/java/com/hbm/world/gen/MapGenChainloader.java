package com.hbm.world.gen;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.MapGenBase;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.terraingen.InitMapGenEvent;
import net.minecraftforge.event.terraingen.ChunkProviderEvent.ReplaceBiomeBlocks;
import net.minecraftforge.event.terraingen.InitMapGenEvent.EventType;

public class MapGenChainloader extends MapGenBase {
   private MapGenBase parent;
   private List<MapGenBase> generators = new ArrayList<>();
   private static List<MapGenBase> overworldGenerators = new ArrayList<>();
   private static List<MapGenBase> netherGenerators = new ArrayList<>();
   private static byte[] blockMetas;
   private static HashMap<ChunkCoordIntPair, byte[]> blockMetaMap = new HashMap<>();

   public void func_151539_a(IChunkProvider chunk, World world, int chunkX, int chunkZ, Block[] blocks) {
      this.parent.func_151539_a(chunk, world, chunkX, chunkZ, blocks);
      if (world.provider.dimensionId == 0 || world.provider.dimensionId == -1) {
         for (MapGenBase generator : this.generators) {
            if (generator instanceof MapGenBaseMeta) {
               ((MapGenBaseMeta)generator).setMetas(blockMetas);
            }

            generator.func_151539_a(chunk, world, chunkX, chunkZ, blocks);
         }
      }
   }

   public static void register() {
      MapGenChainloader.MapGenEventHandler handler = new MapGenChainloader.MapGenEventHandler();
      MinecraftForge.TERRAIN_GEN_BUS.register(handler);
      MinecraftForge.EVENT_BUS.register(handler);
   }

   public static void addOverworldGenerator(MapGenBase generator) {
      if (!overworldGenerators.contains(generator)) {
         overworldGenerators.add(generator);
      }
   }

   public static void addNetherGenerator(MapGenBase generator) {
      if (!netherGenerators.contains(generator)) {
         netherGenerators.add(generator);
      }
   }

   public static void repairBadGeneration(World world, int chunkX, int chunkZ) {
      ChunkCoordIntPair coords = new ChunkCoordIntPair(chunkX, chunkZ);
      if (blockMetaMap.containsKey(coords)) {
         byte[] metas = blockMetaMap.get(coords);

         for (int i = 0; i < metas.length; i++) {
            if (metas[i] != 0) {
               int y = i % 256;
               int xz = (i - y) / 256;
               int z = xz % 16;
               int x = (xz - z) / 16;
               world.setBlockMetadataWithNotify(chunkX * 16 + x, y, chunkZ * 16 + z, metas[i], 3);
            }
         }

         blockMetaMap.remove(coords);
      }
   }

   public static class MapGenEventHandler {
      @SubscribeEvent(
         priority = EventPriority.LOWEST
      )
      public void addMapGenChainloader(InitMapGenEvent event) {
         if (!(event.newGen instanceof MapGenChainloader)) {
            if (event.type == EventType.CAVE) {
               MapGenChainloader loader = new MapGenChainloader();
               loader.parent = event.newGen;
               loader.generators = MapGenChainloader.overworldGenerators;
               event.newGen = loader;
            } else if (event.type == EventType.NETHER_CAVE) {
               MapGenChainloader loader = new MapGenChainloader();
               loader.parent = event.newGen;
               loader.generators = MapGenChainloader.netherGenerators;
               event.newGen = loader;
            }
         }
      }

      @SubscribeEvent
      public void storeLatestBlockMeta(ReplaceBiomeBlocks event) {
         if (event.metaArray.length == 256) {
            MapGenChainloader.blockMetas = new byte[65536];
            MapGenChainloader.blockMetaMap.put(new ChunkCoordIntPair(event.chunkX, event.chunkZ), MapGenChainloader.blockMetas);
         } else {
            MapGenChainloader.blockMetas = event.metaArray;
         }
      }
   }
}
