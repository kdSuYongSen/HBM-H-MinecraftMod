// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/moon/ChunkProviderMoon.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.moon;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.WorldConfig;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.ChunkProviderCelestial;
import com.hbm.hashup.space.dim.mapgen.MapGenCrater;
import com.hbm.hashup.space.dim.mapgen.MapGenGreg;
import com.hbm.hashup.space.dim.mapgen.MapgenRavineButBased;
import com.hbm.hashup.space.world.gen.terrain.SpaceMapGenBubble;
import net.minecraft.world.World;
import com.hbm.hashup.space.content.SpacePlanetBlocks;
import com.hbm.hashup.space.content.SpaceWorldOptions;

public class ChunkProviderMoon extends ChunkProviderCelestial {
   private MapGenGreg caveGenV3 = new MapGenGreg();
   private MapgenRavineButBased rgen = new MapgenRavineButBased();
   private MapGenCrater smallCrater = new MapGenCrater(6);
   private MapGenCrater largeCrater = new MapGenCrater(64);
   private SpaceMapGenBubble brine = new SpaceMapGenBubble(SpaceWorldOptions.munBrineSpawn);

   public ChunkProviderMoon(World world, long seed, boolean hasMapFeatures) {
      super(world, seed, hasMapFeatures);
      this.caveGenV3.stoneBlock = SpacePlanetBlocks.moon_rock;
      this.rgen.stoneBlock = SpacePlanetBlocks.moon_rock;
      this.smallCrater.setSize(8, 32);
      this.largeCrater.setSize(96, 128);
      this.smallCrater.regolith = this.largeCrater.regolith = ModBlocks.basalt;
      this.smallCrater.rock = this.largeCrater.rock = SpacePlanetBlocks.moon_rock;
      this.brine.block = SpacePlanetBlocks.ore_brine;
      this.brine.meta = (byte)CelestialBody.getMeta(world);
      this.brine.replace = SpacePlanetBlocks.moon_rock;
      this.brine.setSize(8, 16);
      this.stoneBlock = SpacePlanetBlocks.moon_rock;
      this.seaBlock = ModBlocks.basalt;
      this.seaLevel = 64;
   }

   @Override
   public ChunkProviderCelestial.BlockMetaBuffer getChunkPrimer(int x, int z) {
      ChunkProviderCelestial.BlockMetaBuffer buffer = super.getChunkPrimer(x, z);
      this.brine.setMetas(buffer.metas);
      this.caveGenV3.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      this.rgen.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      this.smallCrater.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      this.largeCrater.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      this.brine.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      return buffer;
   }
}
