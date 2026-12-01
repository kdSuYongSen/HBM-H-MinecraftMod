// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/moon/WorldProviderMoon.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.moon;

import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.dim.WorldProviderCelestial;
import net.minecraft.block.Block;
import net.minecraft.world.biome.WorldChunkManagerHell;
import net.minecraft.world.chunk.IChunkProvider;
import com.hbm.hashup.space.content.SpacePlanetBlocks;

public class WorldProviderMoon extends WorldProviderCelestial {
   @Override
   public void registerWorldChunkManager() {
      this.worldChunkMgr = new WorldChunkManagerHell(BiomeGenMoon.biome, 0.0F);
   }

   public String getDimensionName() {
      return "Mun";
   }

   public IChunkProvider createChunkGenerator() {
      return new ChunkProviderMoon(this.worldObj, this.getSeed(), false);
   }

   @Override
   public Block getStone() {
      return SpacePlanetBlocks.moon_rock;
   }
}
