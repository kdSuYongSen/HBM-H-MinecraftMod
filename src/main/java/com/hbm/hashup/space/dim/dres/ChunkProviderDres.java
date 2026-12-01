// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/dres/ChunkProviderDres.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.dres;

import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.dim.ChunkProviderCelestial;
import com.hbm.hashup.space.dim.mapgen.MapGenCrater;
import com.hbm.hashup.space.dim.mapgen.MapGenVanillaCaves;
import net.minecraft.world.World;
import net.minecraft.world.gen.MapGenBase;
import com.hbm.hashup.space.content.SpacePlanetBlocks;

public class ChunkProviderDres extends ChunkProviderCelestial {
   private MapGenBase caveGenerator = new MapGenVanillaCaves(SpacePlanetBlocks.dres_rock);
   private MapGenCrater smallCrater = new MapGenCrater(6);
   private MapGenCrater largeCrater = new MapGenCrater(64);

   public ChunkProviderDres(World world, long seed, boolean hasMapFeatures) {
      super(world, seed, hasMapFeatures);
      this.smallCrater.setSize(8, 32);
      this.largeCrater.setSize(96, 128);
      this.smallCrater.regolith = this.largeCrater.regolith = SpacePlanetBlocks.dres_rock;
      this.smallCrater.rock = this.largeCrater.rock = SpacePlanetBlocks.dres_rock;
      this.stoneBlock = SpacePlanetBlocks.dres_rock;
   }

   @Override
   public ChunkProviderCelestial.BlockMetaBuffer getChunkPrimer(int x, int z) {
      ChunkProviderCelestial.BlockMetaBuffer buffer = super.getChunkPrimer(x, z);
      this.caveGenerator.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      this.smallCrater.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      this.largeCrater.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      return buffer;
   }
}
