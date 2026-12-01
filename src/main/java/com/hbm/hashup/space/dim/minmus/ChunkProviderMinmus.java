// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/minmus/ChunkProviderMinmus.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.minmus;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.WorldConfig;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.ChunkProviderCelestial;
import com.hbm.hashup.space.dim.mapgen.MapGenCrater;
import com.hbm.hashup.space.dim.mapgen.MapGenVanillaCaves;
import com.hbm.hashup.space.world.gen.terrain.SpaceMapGenBubble;
import net.minecraft.world.World;
import net.minecraft.world.gen.MapGenBase;
import com.hbm.hashup.space.content.SpacePlanetBlocks;
import com.hbm.hashup.space.content.SpaceWorldOptions;

public class ChunkProviderMinmus extends ChunkProviderCelestial {
   private MapGenBase caveGenerator = new MapGenVanillaCaves(SpacePlanetBlocks.minmus_stone).withLava(SpacePlanetBlocks.minmus_smooth);
   private MapGenCrater smallCrater = new MapGenCrater(5);
   private MapGenCrater largeCrater = new MapGenCrater(96);
   private SpaceMapGenBubble brine = new SpaceMapGenBubble(SpaceWorldOptions.minmusBrineSpawn);

   public ChunkProviderMinmus(World world, long seed, boolean hasMapFeatures) {
      super(world, seed, hasMapFeatures);
      this.smallCrater.setSize(6, 24);
      this.largeCrater.setSize(64, 128);
      this.smallCrater.regolith = this.largeCrater.regolith = SpacePlanetBlocks.minmus_regolith;
      this.smallCrater.rock = this.largeCrater.rock = SpacePlanetBlocks.minmus_stone;
      this.brine.block = SpacePlanetBlocks.ore_brine;
      this.brine.meta = (byte)CelestialBody.getMeta(world);
      this.brine.replace = SpacePlanetBlocks.minmus_stone;
      this.brine.setSize(8, 16);
      this.stoneBlock = SpacePlanetBlocks.minmus_stone;
      this.seaBlock = SpacePlanetBlocks.minmus_smooth;
      this.seaLevel = 63;
   }

   @Override
   public ChunkProviderCelestial.BlockMetaBuffer getChunkPrimer(int x, int z) {
      ChunkProviderCelestial.BlockMetaBuffer buffer = super.getChunkPrimer(x, z);
      this.brine.setMetas(buffer.metas);
      this.caveGenerator.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      this.smallCrater.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      this.largeCrater.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      this.brine.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      return buffer;
   }
}
