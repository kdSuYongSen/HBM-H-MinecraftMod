// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/thatmo/ChunkProviderThatmo.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.thatmo;

import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.dim.ChunkProviderCelestial;
import com.hbm.hashup.space.dim.mapgen.MapGenCrater;
import com.hbm.hashup.space.dim.mapgen.MapGenGreg;
import com.hbm.hashup.space.dim.mapgen.MapgenRavineButBased;
import net.minecraft.world.World;

public class ChunkProviderThatmo extends ChunkProviderCelestial {
   private MapGenGreg caveGenV3 = new MapGenGreg();
   private MapgenRavineButBased rgen = new MapgenRavineButBased();
   private MapGenCrater smallCrater = new MapGenCrater(6);

   public ChunkProviderThatmo(World world, long seed, boolean hasMapFeatures) {
      super(world, seed, hasMapFeatures);
      this.caveGenV3.stoneBlock = ModBlocks.sellafield_slaked;
      this.rgen.stoneBlock = ModBlocks.sellafield_slaked;
      this.smallCrater.setSize(8, 32);
      this.smallCrater.regolith = ModBlocks.sellafield_slaked;
      this.smallCrater.rock = ModBlocks.sellafield_slaked;
      this.stoneBlock = ModBlocks.basalt;
      this.seaBlock = ModBlocks.basalt;
      this.seaLevel = 64;
   }

   @Override
   public ChunkProviderCelestial.BlockMetaBuffer getChunkPrimer(int x, int z) {
      ChunkProviderCelestial.BlockMetaBuffer buffer = super.getChunkPrimer(x, z);
      this.caveGenV3.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      this.rgen.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      this.smallCrater.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      return buffer;
   }
}
