// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/main/ChunkLoaderManager.java（1:1，仅重写包名）
package com.hbm.hashup.space.main;

import com.hbm.hashup.space.handler.SpaceThreeInts;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.WorldSavedData;
import net.minecraftforge.common.ForgeChunkManager;
import net.minecraftforge.common.ForgeChunkManager.Ticket;
import net.minecraftforge.common.ForgeChunkManager.Type;
import com.hbm.main.MainRegistry;

public class ChunkLoaderManager {
   private static final String DATA_NAME = "ChunkData";

   public static void loadTicket(World world, Ticket ticket) {
      ChunkLoaderManager.ChunkWorldSavedData savedData = getSavedData(world, ticket);

      for (ChunkCoordIntPair chunk : savedData.chunksForcedBy.values()) {
         ForgeChunkManager.forceChunk(ticket, chunk);
      }
   }

   private static ChunkLoaderManager.ChunkWorldSavedData getSavedData(World world) {
      return getSavedData(world, null);
   }

   private static ChunkLoaderManager.ChunkWorldSavedData getSavedData(World world, Ticket ticket) {
      ChunkLoaderManager.ChunkWorldSavedData savedData = (ChunkLoaderManager.ChunkWorldSavedData)world.perWorldStorage
         .loadData(ChunkLoaderManager.ChunkWorldSavedData.class, "ChunkData");
      if (savedData == null) {
         world.perWorldStorage.setData("ChunkData", new ChunkLoaderManager.ChunkWorldSavedData("ChunkData"));
         savedData = (ChunkLoaderManager.ChunkWorldSavedData)world.perWorldStorage.loadData(ChunkLoaderManager.ChunkWorldSavedData.class, "ChunkData");
      }

      if (savedData.ticket == null) {
         if (ticket == null) {
            ticket = ForgeChunkManager.requestTicket(com.hbm.hashup.HashUP.instance, world, Type.NORMAL);
         }

         savedData.ticket = ticket;
      }

      return savedData;
   }

   public static void forceChunk(World world, int x, int y, int z) {
      forceChunk(world, x, y, z, getChunkPosition(x, z));
   }

   public static void forceChunk(World world, int x, int y, int z, ChunkCoordIntPair chunk) {
      ChunkLoaderManager.ChunkWorldSavedData savedData = getSavedData(world);
      savedData.chunksForcedBy.put(new SpaceThreeInts(x, y, z), chunk);
      savedData.markDirty();
      ForgeChunkManager.forceChunk(savedData.ticket, chunk);
   }

   public static void unforceChunk(World world, int x, int y, int z) {
      unforceChunk(world, x, y, z, getChunkPosition(x, z));
   }

   public static void unforceChunk(World world, int x, int y, int z, ChunkCoordIntPair chunk) {
      ChunkLoaderManager.ChunkWorldSavedData savedData = getSavedData(world);
      savedData.chunksForcedBy.remove(new SpaceThreeInts(x, y, z));
      savedData.markDirty();
      if (!savedData.chunksForcedBy.containsValue(chunk)) {
         ForgeChunkManager.unforceChunk(savedData.ticket, chunk);
      }
   }

   private static ChunkCoordIntPair getChunkPosition(int x, int z) {
      return new ChunkCoordIntPair(x >> 4, z >> 4);
   }

   public static class ChunkWorldSavedData extends WorldSavedData {
      public Map<SpaceThreeInts, ChunkCoordIntPair> chunksForcedBy = new HashMap<>();
      public Ticket ticket;

      public ChunkWorldSavedData(String name) {
         super(name);
      }

      public void readFromNBT(NBTTagCompound nbt) {
         this.chunksForcedBy = new HashMap<>();
         NBTTagList list = nbt.getTagList("chunks", 10);

         for (int i = 0; i < list.tagCount(); i++) {
            NBTTagCompound tag = list.getCompoundTagAt(i);
            SpaceThreeInts coords = new SpaceThreeInts(tag.getInteger("x"), tag.getInteger("y"), tag.getInteger("z"));
            ChunkCoordIntPair chunk = new ChunkCoordIntPair(tag.getInteger("cx"), tag.getInteger("cz"));
            this.chunksForcedBy.put(coords, chunk);
         }
      }

      public void writeToNBT(NBTTagCompound nbt) {
         NBTTagList list = new NBTTagList();

         for (Entry<SpaceThreeInts, ChunkCoordIntPair> entry : this.chunksForcedBy.entrySet()) {
            SpaceThreeInts coords = entry.getKey();
            ChunkCoordIntPair chunk = entry.getValue();
            NBTTagCompound tag = new NBTTagCompound();
            tag.setInteger("x", coords.x);
            tag.setInteger("y", coords.y);
            tag.setInteger("z", coords.z);
            tag.setInteger("cx", chunk.chunkXPos);
            tag.setInteger("cz", chunk.chunkZPos);
            list.appendTag(tag);
         }

         nbt.setTag("chunks", list);
      }
   }
}
