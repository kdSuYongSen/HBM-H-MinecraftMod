package com.hbm.handler.radiation;

import com.hbm.blocks.IRadResistantBlock;
import com.hbm.util.fauxpointtwelve.BlockPos;
import cpw.mods.fml.common.gameevent.TickEvent.ServerTickEvent;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import net.minecraft.block.Block;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import net.minecraftforge.common.util.ForgeDirection;
import net.minecraftforge.event.world.ChunkDataEvent.Load;
import net.minecraftforge.event.world.ChunkDataEvent.Save;
import net.minecraftforge.event.world.ChunkEvent.Unload;

public class ChunkRadiationHandlerNT extends ChunkRadiationHandler {
   private static Map<World, ChunkRadiationHandlerNT.WorldRadiationData> worldMap = new HashMap<>();
   private static ChunkRadiationHandlerNT.RadPocket[] pocketsByBlock = null;
   private static Queue<BlockPos> stack = new ArrayDeque<>(1024);

   @Override
   public void clearSystem(World world) {
      ChunkRadiationHandlerNT.WorldRadiationData radWorld = worldMap.get(world);
      if (radWorld != null) {
         radWorld.data.clear();
         radWorld.activePockets.clear();
         radWorld.dirtyChunks.clear();
         radWorld.dirtyChunks2.clear();
      }
   }

   @Override
   public void incrementRad(World world, int x, int y, int z, float rad) {
      if (world.blockExists(x, y, z)) {
         ChunkRadiationHandlerNT.RadPocket p = getPocket(world, x, y, z);
         p.radiation += rad;
         if (rad > 0.0F) {
            ChunkRadiationHandlerNT.WorldRadiationData data = getWorldRadData(world);
            data.activePockets.add(p);
         }
      }
   }

   @Override
   public void decrementRad(World world, int x, int y, int z, float rad) {
      if (y >= 0 && y <= 255 && isSubChunkLoaded(world, x, y, z)) {
         ChunkRadiationHandlerNT.RadPocket p = getPocket(world, x, y, z);
         p.radiation = p.radiation - Math.max(rad, 0.0F);
         if (p.radiation < 0.0F) {
            p.radiation = 0.0F;
         }
      }
   }

   @Override
   public void setRadiation(World world, int x, int y, int z, float rad) {
      ChunkRadiationHandlerNT.RadPocket p = getPocket(world, x, y, z);
      p.radiation = Math.max(rad, 0.0F);
      if (rad > 0.0F) {
         ChunkRadiationHandlerNT.WorldRadiationData data = getWorldRadData(world);
         data.activePockets.add(p);
      }
   }

   @Override
   public float getRadiation(World world, int x, int y, int z) {
      return !isSubChunkLoaded(world, x, y, z) ? 0.0F : getPocket(world, x, y, z).radiation;
   }

   public static void jettisonData(World world) {
      ChunkRadiationHandlerNT.WorldRadiationData data = getWorldRadData(world);
      data.data.clear();
      data.activePockets.clear();
   }

   public static ChunkRadiationHandlerNT.RadPocket getPocket(World world, int x, int y, int z) {
      return getSubChunkStorage(world, x, y, z).getPocket(x, y, z);
   }

   public static Collection<ChunkRadiationHandlerNT.RadPocket> getActiveCollection(World world) {
      return getWorldRadData(world).activePockets;
   }

   public static boolean isSubChunkLoaded(World world, int x, int y, int z) {
      if (y >= 0 && y <= 255) {
         ChunkRadiationHandlerNT.WorldRadiationData worldRadData = worldMap.get(world);
         if (worldRadData == null) {
            return false;
         } else {
            ChunkRadiationHandlerNT.ChunkRadiationStorage st = worldRadData.data.get(new ChunkCoordIntPair(x >> 4, z >> 4));
            if (st == null) {
               return false;
            } else {
               ChunkRadiationHandlerNT.SubChunkRadiationStorage sc = st.getForYLevel(y);
               return sc != null;
            }
         }
      } else {
         return false;
      }
   }

   public static ChunkRadiationHandlerNT.SubChunkRadiationStorage getSubChunkStorage(World world, int x, int y, int z) {
      ChunkRadiationHandlerNT.ChunkRadiationStorage st = getChunkStorage(world, x, y, z);
      ChunkRadiationHandlerNT.SubChunkRadiationStorage sc = st.getForYLevel(y);
      if (sc == null) {
         rebuildChunkPockets(world.getChunkFromBlockCoords(x, z), y >> 4);
      }

      return st.getForYLevel(y);
   }

   public static ChunkRadiationHandlerNT.ChunkRadiationStorage getChunkStorage(World world, int x, int y, int z) {
      ChunkRadiationHandlerNT.WorldRadiationData worldRadData = getWorldRadData(world);
      ChunkRadiationHandlerNT.ChunkRadiationStorage st = worldRadData.data.get(new ChunkCoordIntPair(x >> 4, z >> 4));
      if (st == null) {
         st = new ChunkRadiationHandlerNT.ChunkRadiationStorage(worldRadData, world.getChunkFromBlockCoords(x, z));
         worldRadData.data.put(new ChunkCoordIntPair(x >> 4, z >> 4), st);
      }

      return st;
   }

   private static ChunkRadiationHandlerNT.WorldRadiationData getWorldRadData(World world) {
      ChunkRadiationHandlerNT.WorldRadiationData worldRadData = worldMap.get(world);
      if (worldRadData == null) {
         worldRadData = new ChunkRadiationHandlerNT.WorldRadiationData(world);
         worldMap.put(world, worldRadData);
      }

      return worldRadData;
   }

   @Override
   public void updateSystem() {
      updateRadiation();
   }

   @Override
   public void receiveWorldTick(ServerTickEvent event) {
      rebuildDirty();
   }

   @Override
   public void receiveChunkUnload(Unload event) {
      if (!event.world.isRemote) {
         ChunkRadiationHandlerNT.WorldRadiationData data = getWorldRadData(event.world);
         if (data.data.containsKey(event.getChunk().getChunkCoordIntPair())) {
            data.data.get(event.getChunk().getChunkCoordIntPair()).unload();
            data.data.remove(event.getChunk().getChunkCoordIntPair());
         }
      }
   }

   @Override
   public void receiveChunkLoad(Load event) {
      if (!event.world.isRemote && event.getData().hasKey("hbmRadDataNT")) {
         ChunkRadiationHandlerNT.WorldRadiationData data = getWorldRadData(event.world);
         ChunkRadiationHandlerNT.ChunkRadiationStorage cData = new ChunkRadiationHandlerNT.ChunkRadiationStorage(data, event.getChunk());
         cData.readFromNBT(event.getData().getCompoundTag("hbmRadDataNT"));
         data.data.put(event.getChunk().getChunkCoordIntPair(), cData);
      }
   }

   @Override
   public void receiveChunkSave(Save event) {
      if (!event.world.isRemote) {
         ChunkRadiationHandlerNT.WorldRadiationData data = getWorldRadData(event.world);
         if (data.data.containsKey(event.getChunk().getChunkCoordIntPair())) {
            NBTTagCompound tag = new NBTTagCompound();
            data.data.get(event.getChunk().getChunkCoordIntPair()).writeToNBT(tag);
            event.getData().setTag("hbmRadDataNT", tag);
         }
      }
   }

   @Override
   public void receiveWorldLoad(net.minecraftforge.event.world.WorldEvent.Load event) {
      if (!event.world.isRemote) {
         worldMap.put(event.world, new ChunkRadiationHandlerNT.WorldRadiationData(event.world));
      }
   }

   @Override
   public void receiveWorldUnload(net.minecraftforge.event.world.WorldEvent.Unload event) {
      if (!event.world.isRemote) {
         worldMap.remove(event.world);
      }
   }

   public static void updateRadiation() {
      long time = System.currentTimeMillis();

      for (ChunkRadiationHandlerNT.WorldRadiationData w : worldMap.values()) {
         List<ChunkRadiationHandlerNT.RadPocket> itrActive = new ArrayList<>(w.activePockets);
         Iterator<ChunkRadiationHandlerNT.RadPocket> itr = itrActive.iterator();

         while (itr.hasNext()) {
            ChunkRadiationHandlerNT.RadPocket p = itr.next();
            BlockPos pos = p.parent.parent.getWorldPos(p.parent.yLevel);
            p.radiation *= 0.999F;
            p.radiation -= 0.05F;
            p.parent.parent.chunk.isModified = true;
            if (p.radiation <= 0.0F) {
               p.radiation = 0.0F;
               p.accumulatedRads = 0.0F;
               itr.remove();
               p.parent.parent.chunk.isModified = true;
            } else {
               float count = 0.0F;

               for (ForgeDirection e : ForgeDirection.VALID_DIRECTIONS) {
                  count += p.connectionIndices[e.ordinal()].size();
               }

               float amountPer = 0.7F / count;
               if (count == 0.0F || p.radiation < 1.0F) {
                  amountPer = 0.0F;
               }

               if (p.radiation > 0.0F && amountPer > 0.0F) {
                  for (ForgeDirection e : ForgeDirection.VALID_DIRECTIONS) {
                     BlockPos nPos = pos.offset(e, 16);
                     if (p.parent.parent.chunk.worldObj.blockExists(nPos.getX(), nPos.getY(), nPos.getZ()) && nPos.getY() >= 0 && nPos.getY() <= 255) {
                        if (p.connectionIndices[e.ordinal()].size() == 1 && p.connectionIndices[e.ordinal()].get(0) == -1) {
                           rebuildChunkPockets(p.parent.parent.chunk.worldObj.getChunkFromBlockCoords(nPos.getX(), nPos.getZ()), nPos.getY() >> 4);
                        } else {
                           ChunkRadiationHandlerNT.SubChunkRadiationStorage sc2 = getSubChunkStorage(
                              p.parent.parent.chunk.worldObj, nPos.getX(), nPos.getY(), nPos.getZ()
                           );

                           for (int idx : p.connectionIndices[e.ordinal()]) {
                              ChunkRadiationHandlerNT.RadPocket var18 = sc2.pockets[idx];
                              var18.accumulatedRads = var18.accumulatedRads + p.radiation * amountPer;
                              w.activePockets.add(sc2.pockets[idx]);
                           }
                        }
                     }
                  }
               }

               if (amountPer != 0.0F) {
                  p.accumulatedRads = p.accumulatedRads + p.radiation * 0.3F;
               }

               if (System.currentTimeMillis() - time > 20L) {
                  break;
               }
            }
         }

         itr = w.activePockets.iterator();

         while (itr.hasNext()) {
            ChunkRadiationHandlerNT.RadPocket p = itr.next();
            p.radiation = p.accumulatedRads;
            p.accumulatedRads = 0.0F;
            if (p.radiation <= 0.0F) {
               itr.remove();
            }
         }
      }

      if (System.currentTimeMillis() - time > 50L) {
         System.out.println("Rads took too long: " + (System.currentTimeMillis() - time));
      }
   }

   public static void markChunkForRebuild(World world, int x, int y, int z) {
      BlockPos chunkPos = new BlockPos(x >> 4, y >> 4, z >> 4);
      ChunkRadiationHandlerNT.WorldRadiationData r = getWorldRadData(world);
      if (r.iteratingDirty) {
         r.dirtyChunks2.add(chunkPos);
      } else {
         r.dirtyChunks.add(chunkPos);
      }
   }

   private static void rebuildDirty() {
      for (ChunkRadiationHandlerNT.WorldRadiationData r : worldMap.values()) {
         r.iteratingDirty = true;

         for (BlockPos b : r.dirtyChunks) {
            rebuildChunkPockets(r.world.getChunkFromChunkCoords(b.getX(), b.getZ()), b.getY());
         }

         r.iteratingDirty = false;
         r.dirtyChunks.clear();
         r.dirtyChunks.addAll(r.dirtyChunks2);
         r.dirtyChunks2.clear();
      }
   }

   private static void rebuildChunkPockets(Chunk chunk, int yIndex) {
      BlockPos subChunkPos = new BlockPos(chunk.getChunkCoordIntPair().chunkXPos << 4, yIndex << 4, chunk.getChunkCoordIntPair().chunkZPos << 4);
      List<ChunkRadiationHandlerNT.RadPocket> pockets = new ArrayList<>();
      ExtendedBlockStorage blocks = chunk.getBlockStorageArray()[yIndex];
      if (pocketsByBlock == null) {
         pocketsByBlock = new ChunkRadiationHandlerNT.RadPocket[4096];
      } else {
         Arrays.fill(pocketsByBlock, null);
      }

      ChunkRadiationHandlerNT.ChunkRadiationStorage st = getChunkStorage(chunk.worldObj, subChunkPos.getX(), subChunkPos.getY(), subChunkPos.getZ());
      ChunkRadiationHandlerNT.SubChunkRadiationStorage subChunk = new ChunkRadiationHandlerNT.SubChunkRadiationStorage(st, subChunkPos.getY(), null, null);
      if (blocks != null) {
         for (int x = 0; x < 16; x++) {
            for (int y = 0; y < 16; y++) {
               for (int z = 0; z < 16; z++) {
                  if (pocketsByBlock[x * 16 * 16 + y * 16 + z] == null) {
                     Block block = blocks.getBlockByExtId(x, y, z);
                     if (!(block instanceof IRadResistantBlock) || ((IRadResistantBlock)block).getResistance() != 1) {
                        pockets.add(buildPocket(subChunk, chunk.worldObj, new BlockPos(x, y, z), subChunkPos, blocks, pocketsByBlock, pockets.size()));
                     }
                  }
               }
            }
         }
      } else {
         ChunkRadiationHandlerNT.RadPocket pocket = new ChunkRadiationHandlerNT.RadPocket(subChunk, 0);

         for (int x = 0; x < 16; x++) {
            for (int y = 0; y < 16; y++) {
               doEmptyChunk(chunk, subChunkPos, new BlockPos(x, 0, y), pocket, ForgeDirection.DOWN);
               doEmptyChunk(chunk, subChunkPos, new BlockPos(x, 15, y), pocket, ForgeDirection.UP);
               doEmptyChunk(chunk, subChunkPos, new BlockPos(x, y, 0), pocket, ForgeDirection.NORTH);
               doEmptyChunk(chunk, subChunkPos, new BlockPos(x, y, 15), pocket, ForgeDirection.SOUTH);
               doEmptyChunk(chunk, subChunkPos, new BlockPos(0, y, x), pocket, ForgeDirection.WEST);
               doEmptyChunk(chunk, subChunkPos, new BlockPos(15, y, x), pocket, ForgeDirection.EAST);
            }
         }

         pockets.add(pocket);
      }

      subChunk.pocketsByBlock = pockets.size() == 1 ? null : pocketsByBlock;
      if (subChunk.pocketsByBlock != null) {
         pocketsByBlock = null;
      }

      subChunk.pockets = pockets.toArray(new ChunkRadiationHandlerNT.RadPocket[pockets.size()]);
      st.setForYLevel(yIndex << 4, subChunk);
   }

   private static void doEmptyChunk(Chunk chunk, BlockPos subChunkPos, BlockPos pos, ChunkRadiationHandlerNT.RadPocket pocket, ForgeDirection facing) {
      BlockPos newPos = pos.offset(facing);
      BlockPos outPos = newPos.add(subChunkPos);
      Block block = chunk.worldObj.getBlock(outPos.getX(), outPos.getY(), outPos.getZ());
      if (!(block instanceof IRadResistantBlock) || ((IRadResistantBlock)block).getResistance() != 1) {
         if (!isSubChunkLoaded(chunk.worldObj, outPos.getX(), outPos.getY(), outPos.getZ())) {
            if (!pocket.connectionIndices[facing.ordinal()].contains(-1)) {
               pocket.connectionIndices[facing.ordinal()].add(-1);
            }
         } else {
            ChunkRadiationHandlerNT.RadPocket outPocket = getPocket(chunk.worldObj, outPos.getX(), outPos.getY(), outPos.getZ());
            if (!pocket.connectionIndices[facing.ordinal()].contains(outPocket.index)) {
               pocket.connectionIndices[facing.ordinal()].add(outPocket.index);
            }
         }
      }
   }

   private static ChunkRadiationHandlerNT.RadPocket buildPocket(
      ChunkRadiationHandlerNT.SubChunkRadiationStorage subChunk,
      World world,
      BlockPos start,
      BlockPos subChunkWorldPos,
      ExtendedBlockStorage chunk,
      ChunkRadiationHandlerNT.RadPocket[] pocketsByBlock,
      int index
   ) {
      ChunkRadiationHandlerNT.RadPocket pocket = new ChunkRadiationHandlerNT.RadPocket(subChunk, index);
      stack.clear();
      stack.add(start);

      while (!stack.isEmpty()) {
         BlockPos pos = stack.poll();
         Block block = chunk.getBlockByExtId(pos.getX(), pos.getY(), pos.getZ());
         if (pocketsByBlock[pos.getX() * 16 * 16 + pos.getY() * 16 + pos.getZ()] == null
            && (!(block instanceof IRadResistantBlock) || ((IRadResistantBlock)block).getResistance() != 1)) {
            pocketsByBlock[pos.getX() * 16 * 16 + pos.getY() * 16 + pos.getZ()] = pocket;

            for (ForgeDirection facing : ForgeDirection.VALID_DIRECTIONS) {
               BlockPos newPos = pos.offset(facing);
               if (Math.max(Math.max(newPos.getX(), newPos.getY()), newPos.getZ()) <= 15
                  && Math.min(Math.min(newPos.getX(), newPos.getY()), newPos.getZ()) >= 0) {
                  stack.add(newPos);
               } else {
                  BlockPos outPos = newPos.add(subChunkWorldPos);
                  if (outPos.getY() >= 0 && outPos.getY() <= 255) {
                     block = world.getBlock(outPos.getX(), outPos.getY(), outPos.getZ());
                     if (!(block instanceof IRadResistantBlock) || ((IRadResistantBlock)block).getResistance() != 1) {
                        if (!isSubChunkLoaded(world, outPos.getX(), outPos.getY(), outPos.getZ())) {
                           if (!pocket.connectionIndices[facing.ordinal()].contains(-1)) {
                              pocket.connectionIndices[facing.ordinal()].add(-1);
                           }
                        } else {
                           ChunkRadiationHandlerNT.RadPocket outPocket = getPocket(world, outPos.getX(), outPos.getY(), outPos.getZ());
                           if (!pocket.connectionIndices[facing.ordinal()].contains(outPocket.index)) {
                              pocket.connectionIndices[facing.ordinal()].add(outPocket.index);
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return pocket;
   }

   public static class ChunkRadiationStorage {
      private static ByteBuffer buf = ByteBuffer.allocate(524288);
      public ChunkRadiationHandlerNT.WorldRadiationData parent;
      private Chunk chunk;
      private ChunkRadiationHandlerNT.SubChunkRadiationStorage[] chunks = new ChunkRadiationHandlerNT.SubChunkRadiationStorage[16];

      public ChunkRadiationStorage(ChunkRadiationHandlerNT.WorldRadiationData parent, Chunk chunk) {
         this.parent = parent;
         this.chunk = chunk;
      }

      public ChunkRadiationHandlerNT.SubChunkRadiationStorage getForYLevel(int y) {
         int idx = y >> 4;
         return idx >= 0 && idx <= this.chunks.length ? this.chunks[y >> 4] : null;
      }

      public BlockPos getWorldPos(int y) {
         return new BlockPos(this.chunk.getChunkCoordIntPair().chunkXPos << 4, y, this.chunk.getChunkCoordIntPair().chunkZPos << 4);
      }

      public void setForYLevel(int y, ChunkRadiationHandlerNT.SubChunkRadiationStorage sc) {
         if (this.chunks[y >> 4] != null) {
            this.chunks[y >> 4].remove(this.chunk.worldObj, this.getWorldPos(y));
            if (sc != null) {
               sc.setRad(this.chunks[y >> 4]);
            }
         }

         if (sc != null) {
            sc.add(this.chunk.worldObj, this.getWorldPos(y));
         }

         this.chunks[y >> 4] = sc;
      }

      public void unload() {
         for (int y = 0; y < this.chunks.length; y++) {
            if (this.chunks[y] != null) {
               for (ChunkRadiationHandlerNT.RadPocket p : this.chunks[y].pockets) {
                  this.parent.activePockets.remove(p);
               }

               this.chunks[y] = null;
            }
         }
      }

      public NBTTagCompound writeToNBT(NBTTagCompound tag) {
         for (ChunkRadiationHandlerNT.SubChunkRadiationStorage st : this.chunks) {
            if (st == null) {
               buf.put((byte)0);
            } else {
               buf.put((byte)1);
               buf.putShort((short)st.yLevel);
               buf.putShort((short)st.pockets.length);

               for (ChunkRadiationHandlerNT.RadPocket p : st.pockets) {
                  this.writePocket(buf, p);
               }

               if (st.pocketsByBlock == null) {
                  buf.put((byte)0);
               } else {
                  buf.put((byte)1);

                  for (ChunkRadiationHandlerNT.RadPocket p : st.pocketsByBlock) {
                     buf.putShort(this.arrayIndex(p, st.pockets));
                  }
               }
            }
         }

         ((Buffer)buf).flip();
         byte[] data = new byte[buf.limit()];
         buf.get(data);
         tag.setByteArray("chunkRadData", data);
         ((Buffer)buf).clear();
         return tag;
      }

      public short arrayIndex(ChunkRadiationHandlerNT.RadPocket p, ChunkRadiationHandlerNT.RadPocket[] pockets) {
         for (short i = 0; i < pockets.length; i++) {
            if (p == pockets[i]) {
               return i;
            }
         }

         return -1;
      }

      public void writePocket(ByteBuffer buf, ChunkRadiationHandlerNT.RadPocket p) {
         buf.putInt(p.index);
         buf.putFloat(p.radiation);

         for (ForgeDirection e : ForgeDirection.VALID_DIRECTIONS) {
            List<Integer> indc = p.connectionIndices[e.ordinal()];
            buf.putShort((short)indc.size());

            for (int idx : indc) {
               buf.putShort((short)idx);
            }
         }
      }

      public void readFromNBT(NBTTagCompound tag) {
         ByteBuffer data = ByteBuffer.wrap(tag.getByteArray("chunkRadData"));

         for (int i = 0; i < this.chunks.length; i++) {
            boolean subChunkExists = data.get() == 1;
            if (!subChunkExists) {
               this.chunks[i] = null;
            } else {
               int yLevel = data.getShort();
               ChunkRadiationHandlerNT.SubChunkRadiationStorage st = new ChunkRadiationHandlerNT.SubChunkRadiationStorage(this, yLevel, null, null);
               int pocketsLength = data.getShort();
               st.pockets = new ChunkRadiationHandlerNT.RadPocket[pocketsLength];

               for (int j = 0; j < pocketsLength; j++) {
                  st.pockets[j] = this.readPocket(data, st);
                  if (st.pockets[j].radiation > 0.0F) {
                     this.parent.activePockets.add(st.pockets[j]);
                  }
               }

               boolean perBlockDataExists = data.get() == 1;
               if (perBlockDataExists) {
                  st.pocketsByBlock = new ChunkRadiationHandlerNT.RadPocket[4096];

                  for (int jx = 0; jx < 4096; jx++) {
                     int idx = data.getShort();
                     if (idx >= 0) {
                        st.pocketsByBlock[jx] = st.pockets[idx];
                     }
                  }
               }

               this.chunks[i] = st;
            }
         }
      }

      public ChunkRadiationHandlerNT.RadPocket readPocket(ByteBuffer buf, ChunkRadiationHandlerNT.SubChunkRadiationStorage parent) {
         int index = buf.getInt();
         ChunkRadiationHandlerNT.RadPocket p = new ChunkRadiationHandlerNT.RadPocket(parent, index);
         p.radiation = buf.getFloat();

         for (ForgeDirection e : ForgeDirection.VALID_DIRECTIONS) {
            List<Integer> indc = p.connectionIndices[e.ordinal()];
            int size = buf.getShort();

            for (int i = 0; i < size; i++) {
               indc.add(Integer.valueOf(buf.getShort()));
            }
         }

         return p;
      }
   }

   public static class RadPocket {
      public ChunkRadiationHandlerNT.SubChunkRadiationStorage parent;
      public int index;
      public float radiation;
      private float accumulatedRads = 0.0F;
      public List<Integer>[] connectionIndices = new List[ForgeDirection.VALID_DIRECTIONS.length];

      public RadPocket(ChunkRadiationHandlerNT.SubChunkRadiationStorage parent, int index) {
         this.parent = parent;
         this.index = index;

         for (int i = 0; i < ForgeDirection.VALID_DIRECTIONS.length; i++) {
            this.connectionIndices[i] = new ArrayList<>(1);
         }
      }

      protected void remove(World world, BlockPos pos) {
         for (ForgeDirection e : ForgeDirection.VALID_DIRECTIONS) {
            this.connectionIndices[e.ordinal()].clear();
         }

         this.parent.parent.parent.activePockets.remove(this);
      }

      public BlockPos getSubChunkPos() {
         return this.parent.parent.getWorldPos(this.parent.yLevel);
      }
   }

   public static class SubChunkRadiationStorage {
      public ChunkRadiationHandlerNT.ChunkRadiationStorage parent;
      public int yLevel;
      public ChunkRadiationHandlerNT.RadPocket[] pocketsByBlock;
      public ChunkRadiationHandlerNT.RadPocket[] pockets;

      public SubChunkRadiationStorage(
         ChunkRadiationHandlerNT.ChunkRadiationStorage parent,
         int yLevel,
         ChunkRadiationHandlerNT.RadPocket[] pocketsByBlock,
         ChunkRadiationHandlerNT.RadPocket[] pockets
      ) {
         this.parent = parent;
         this.yLevel = yLevel;
         this.pocketsByBlock = pocketsByBlock;
         this.pockets = pockets;
      }

      public ChunkRadiationHandlerNT.RadPocket getPocket(int x, int y, int z) {
         if (this.pocketsByBlock == null) {
            return this.pockets[0];
         } else {
            x &= 15;
            y &= 15;
            z &= 15;
            ChunkRadiationHandlerNT.RadPocket p = this.pocketsByBlock[x * 16 * 16 + y * 16 + z];
            return p == null ? this.pockets[0] : p;
         }
      }

      public void setRad(ChunkRadiationHandlerNT.SubChunkRadiationStorage other) {
         float total = 0.0F;

         for (ChunkRadiationHandlerNT.RadPocket p : other.pockets) {
            total += p.radiation;
         }

         float radPer = total / this.pockets.length;

         for (ChunkRadiationHandlerNT.RadPocket p : this.pockets) {
            p.radiation = radPer;
            if (radPer > 0.0F) {
               p.parent.parent.parent.activePockets.add(p);
            }
         }
      }

      public void remove(World world, BlockPos pos) {
         for (ChunkRadiationHandlerNT.RadPocket p : this.pockets) {
            p.remove(world, pos);
         }

         for (ForgeDirection e : ForgeDirection.VALID_DIRECTIONS) {
            IChunkProvider provider = world.getChunkProvider();
            provider.loadChunk(pos.getX() + 16 >> 4, pos.getZ() + 16 >> 4);
            BlockPos offPos = pos.offset(e, 16);
            if (ChunkRadiationHandlerNT.isSubChunkLoaded(world, offPos.getX(), offPos.getY(), offPos.getZ())) {
               ChunkRadiationHandlerNT.SubChunkRadiationStorage sc = ChunkRadiationHandlerNT.getSubChunkStorage(
                  world, offPos.getX(), offPos.getY(), offPos.getZ()
               );

               for (ChunkRadiationHandlerNT.RadPocket p : sc.pockets) {
                  p.connectionIndices[e.getOpposite().ordinal()].clear();
               }
            }
         }
      }

      public void add(World world, BlockPos pos) {
         for (ForgeDirection e : ForgeDirection.VALID_DIRECTIONS) {
            IChunkProvider provider = world.getChunkProvider();
            provider.loadChunk(pos.getX() + 16 >> 4, pos.getZ() + 16 >> 4);
            BlockPos offPos = pos.offset(e, 16);
            if (ChunkRadiationHandlerNT.isSubChunkLoaded(world, offPos.getX(), offPos.getY(), offPos.getZ())) {
               ChunkRadiationHandlerNT.SubChunkRadiationStorage sc = ChunkRadiationHandlerNT.getSubChunkStorage(
                  world, offPos.getX(), offPos.getY(), offPos.getZ()
               );

               for (ChunkRadiationHandlerNT.RadPocket p : sc.pockets) {
                  p.connectionIndices[e.getOpposite().ordinal()].clear();
               }

               for (ChunkRadiationHandlerNT.RadPocket p : this.pockets) {
                  for (int idx : p.connectionIndices[e.ordinal()]) {
                     sc.pockets[idx].connectionIndices[e.getOpposite().ordinal()].add(p.index);
                  }
               }
            }
         }
      }
   }

   public static class WorldRadiationData {
      public World world;
      private Set<BlockPos> dirtyChunks = new HashSet<>();
      private Set<BlockPos> dirtyChunks2 = new HashSet<>();
      private boolean iteratingDirty = false;
      public Set<ChunkRadiationHandlerNT.RadPocket> activePockets = new HashSet<>();
      public Map<ChunkCoordIntPair, ChunkRadiationHandlerNT.ChunkRadiationStorage> data = new HashMap<>();

      public WorldRadiationData(World world) {
         this.world = world;
      }
   }
}
