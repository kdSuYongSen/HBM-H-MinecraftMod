// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/orbit/ChunkProviderOrbit.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.orbit;

import com.hbm.hashup.space.config.SpaceConfig;
import com.hbm.world.WorldUtil;
import cpw.mods.fml.common.Loader;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.util.IProgressUpdate;
import net.minecraft.world.ChunkPosition;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.IChunkProvider;

public class ChunkProviderOrbit implements IChunkProvider {
   protected World worldObj;

   public ChunkProviderOrbit(World world) {
      this.worldObj = world;
   }

   public boolean chunkExists(int x, int z) {
      return true;
   }

   public Chunk provideChunk(int x, int z) {
      Chunk chunk = new Chunk(this.worldObj, new Block[65536], new byte[65536], x, z);
      if (Loader.isModLoaded("endlessids")) {
         short[] biomes = WorldUtil.getBiomeShortArray(chunk);

         for (int k = 0; k < biomes.length; k++) {
            biomes[k] = (short)SpaceConfig.orbitBiome;
         }
      } else {
         byte[] biomes = chunk.getBiomeArray();

         for (int k = 0; k < biomes.length; k++) {
            biomes[k] = (byte)SpaceConfig.orbitBiome;
         }
      }

      chunk.generateSkylightMap();
      return chunk;
   }

   public Chunk loadChunk(int x, int z) {
      return this.provideChunk(x, z);
   }

   public void populate(IChunkProvider provider, int x, int z) {
   }

   public boolean saveChunks(boolean combined, IProgressUpdate progress) {
      return true;
   }

   public boolean unloadQueuedChunks() {
      return false;
   }

   public boolean canSave() {
      return true;
   }

   public String makeString() {
      return "RandomLevelSource";
   }

   public List getPossibleCreatures(EnumCreatureType creatureType, int x, int y, int z) {
      return null;
   }

   public ChunkPosition func_147416_a(World world, String shitfuck, int x, int y, int z) {
      return null;
   }

   public int getLoadedChunkCount() {
      return 0;
   }

   public void recreateStructures(int x, int z) {
   }

   public void saveExtraData() {
   }
}
