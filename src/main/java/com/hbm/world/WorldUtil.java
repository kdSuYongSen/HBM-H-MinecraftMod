package com.hbm.world;

import com.hbm.packet.PacketDispatcher;
import com.hbm.packet.toclient.BiomeSyncPacket;
import cpw.mods.fml.common.Loader;
import cpw.mods.fml.common.network.NetworkRegistry.TargetPoint;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandles.Lookup;
import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.AnvilChunkLoader;
import net.minecraft.world.gen.ChunkProviderServer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.chunkio.ChunkIOExecutor;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;

public class WorldUtil {
   private static final MethodHandle getBiomeShortHandle;

   public static void setBiome(World world, int x, int z, BiomeGenBase biome) {
      Chunk chunk = world.getChunkFromBlockCoords(x, z);
      if (Loader.isModLoaded("endlessids")) {
         short[] array = getBiomeShortArray(chunk);
         array[(z & 15) << 4 | x & 15] = (short)biome.biomeID;
      } else {
         chunk.getBiomeArray()[(z & 15) << 4 | x & 15] = (byte)(biome.biomeID & 0xFF);
      }

      chunk.isModified = true;
   }

   public static void syncBiomeChange(World world, int x, int z) {
      Chunk chunk = world.getChunkFromBlockCoords(x, z);
      if (Loader.isModLoaded("endlessids")) {
         PacketDispatcher.wrapper
            .sendToAllAround(new BiomeSyncPacket(x >> 4, z >> 4, getBiomeShortArray(chunk)), new TargetPoint(world.provider.dimensionId, x, 128.0, z, 1024.0));
      } else {
         PacketDispatcher.wrapper
            .sendToAllAround(new BiomeSyncPacket(x >> 4, z >> 4, chunk.getBiomeArray()), new TargetPoint(world.provider.dimensionId, x, 128.0, z, 1024.0));
      }
   }

   public static void syncBiomeChangeBlock(World world, int x, int z) {
      Chunk chunk = world.getChunkFromBlockCoords(x, z);
      if (Loader.isModLoaded("endlessids")) {
         short biome = getBiomeShortArray(chunk)[(z & 15) << 4 | x & 15];
         PacketDispatcher.wrapper.sendToAllAround(new BiomeSyncPacket(x, z, biome), new TargetPoint(world.provider.dimensionId, x, 128.0, z, 1024.0));
      } else {
         byte biome = chunk.getBiomeArray()[(z & 15) << 4 | x & 15];
         PacketDispatcher.wrapper.sendToAllAround(new BiomeSyncPacket(x, z, biome), new TargetPoint(world.provider.dimensionId, x, 128.0, z, 1024.0));
      }
   }

   public static void syncBiomeChange(World world, Chunk chunk) {
      ChunkCoordIntPair coord = chunk.getChunkCoordIntPair();
      if (Loader.isModLoaded("endlessids")) {
         PacketDispatcher.wrapper
            .sendToAllAround(
               new BiomeSyncPacket(coord.chunkXPos, coord.chunkZPos, getBiomeShortArray(chunk)),
               new TargetPoint(world.provider.dimensionId, coord.getCenterXPos(), 128.0, coord.getCenterZPosition(), 1024.0)
            );
      } else {
         PacketDispatcher.wrapper
            .sendToAllAround(
               new BiomeSyncPacket(coord.chunkXPos, coord.chunkZPos, chunk.getBiomeArray()),
               new TargetPoint(world.provider.dimensionId, coord.getCenterXPos(), 128.0, coord.getCenterZPosition(), 1024.0)
            );
      }
   }

   public static short[] getBiomeShortArray(Chunk chunk) {
      try {
         return (short[])getBiomeShortHandle.invokeExact((Chunk)chunk);
      } catch (Throwable var2) {
         throw new AssertionError();
      }
   }

   public static void loadAndSpawnEntityInWorld(Entity entity) {
      World world = entity.worldObj;
      int chunkX = MathHelper.floor_double(entity.posX / 16.0);
      int chunkZ = MathHelper.floor_double(entity.posZ / 16.0);
      byte loadRadius = 2;

      for (int k = chunkX - loadRadius; k <= chunkX + loadRadius; k++) {
         for (int l = chunkZ - loadRadius; l <= chunkZ + loadRadius; l++) {
            world.getChunkFromChunkCoords(k, l);
         }
      }

      if (!world.loadedEntityList.contains(entity) && !MinecraftForge.EVENT_BUS.post(new EntityJoinWorldEvent(entity, world))) {
         world.getChunkFromChunkCoords(chunkX, chunkZ).addEntity(entity);
         world.loadedEntityList.add(entity);
         world.onEntityAdded(entity);
      }
   }

   public static Chunk provideChunk(WorldServer world, int chunkX, int chunkZ) {
      try {
         ChunkProviderServer provider = world.theChunkProviderServer;
         Chunk chunk = (Chunk)provider.loadedChunkHashMap.getValueByKey(ChunkCoordIntPair.chunkXZ2Int(chunkX, chunkZ));
         return chunk != null ? chunk : loadChunk(world, provider, chunkX, chunkZ);
      } catch (Throwable var5) {
         return null;
      }
   }

   private static Chunk loadChunk(WorldServer world, ChunkProviderServer provider, int chunkX, int chunkZ) {
      long chunkCoord = ChunkCoordIntPair.chunkXZ2Int(chunkX, chunkZ);
      provider.chunksToUnload.remove(chunkCoord);
      Chunk chunk = (Chunk)provider.loadedChunkHashMap.getValueByKey(chunkCoord);
      AnvilChunkLoader loader = null;
      if (provider.currentChunkLoader instanceof AnvilChunkLoader) {
         loader = (AnvilChunkLoader)provider.currentChunkLoader;
      }

      if (chunk == null && loader != null && loader.chunkExists(world, chunkX, chunkZ)) {
         chunk = ChunkIOExecutor.syncChunkLoad(world, loader, provider, chunkX, chunkZ);
      }

      return chunk;
   }

   static {
      if (Loader.isModLoaded("endlessids")) {
         try {
            Lookup lookup = MethodHandles.publicLookup();
            MethodType methodType = MethodType.methodType(short[].class);
            getBiomeShortHandle = lookup.findVirtual(Chunk.class, "getBiomeShortArray", methodType);
         } catch (Exception var2) {
            throw new AssertionError();
         }
      } else {
         getBiomeShortHandle = null;
      }
   }
}
