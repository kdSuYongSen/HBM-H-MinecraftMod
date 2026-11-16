package com.hbm.util;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

public class SubChunkSnapshot {
   public static final SubChunkSnapshot EMPTY = new SubChunkSnapshot(new Block[]{Blocks.air}, null);
   private final Block[] palette;
   private final short[] data;

   private SubChunkSnapshot(Block[] p, short[] d) {
      this.palette = p;
      this.data = d;
   }

   public static SubChunkSnapshot getSnapshot(World world, SubChunkKey key, boolean allowGeneration) {
      if (!world.getChunkProvider().chunkExists(key.getChunkXPos(), key.getChunkZPos()) && !allowGeneration) {
         return EMPTY;
      } else {
         Chunk chunk = world.getChunkProvider().provideChunk(key.getChunkXPos(), key.getChunkZPos());
         ExtendedBlockStorage ebs = chunk.getBlockStorageArray()[key.getSubY()];
         if (ebs != null && !ebs.isEmpty()) {
            short[] data = new short[4096];
            List<Block> palette = new ArrayList<>();
            palette.add(Blocks.air);
            Map<Block, Short> idxMap = new HashMap<>();
            idxMap.put(Blocks.air, (short)0);
            boolean allAir = true;

            for (int ly = 0; ly < 16; ly++) {
               for (int lz = 0; lz < 16; lz++) {
                  for (int lx = 0; lx < 16; lx++) {
                     Block block = ebs.getBlockByExtId(lx, ly, lz);
                     int idx;
                     if (block == Blocks.air) {
                        idx = 0;
                     } else {
                        allAir = false;
                        Short e = idxMap.get(block);
                        if (e == null) {
                           idxMap.put(block, (short)palette.size());
                           palette.add(block);
                           idx = palette.size() - 1;
                        } else {
                           idx = e;
                        }
                     }

                     data[ly << 8 | lz << 4 | lx] = (short)idx;
                  }
               }
            }

            return allAir ? EMPTY : new SubChunkSnapshot(palette.toArray(new Block[0]), data);
         } else {
            return EMPTY;
         }
      }
   }

   public Block getBlock(int x, int y, int z) {
      if (this != EMPTY && this.data != null) {
         short idx = this.data[y << 8 | z << 4 | x];
         return idx >= 0 && idx < this.palette.length ? this.palette[idx] : Blocks.air;
      } else {
         return Blocks.air;
      }
   }
}
