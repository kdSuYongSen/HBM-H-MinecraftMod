// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/Ike/ChunkProviderIke.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.Ike;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.WorldConfig;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.ChunkProviderCelestial;
import com.hbm.hashup.space.dim.mapgen.MapGenTiltedSpires;
import com.hbm.hashup.space.world.gen.terrain.SpaceMapGenBubble;
import com.hbm.world.gen.terrain.MapGenCrater;
import java.util.List;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.World;
import net.minecraft.world.gen.MapGenBase;
import net.minecraft.world.gen.MapGenCaves;
import com.hbm.hashup.space.content.SpacePlanetBlocks;
import com.hbm.hashup.space.content.SpaceWorldOptions;

public class ChunkProviderIke extends ChunkProviderCelestial {
   private MapGenBase caveGenerator = new MapGenCaves();
   private MapGenTiltedSpires spires = new MapGenTiltedSpires(6, 6, 0.0F);
   private SpaceMapGenBubble brine = new SpaceMapGenBubble(SpaceWorldOptions.ikeBrineSpawn);
   private MapGenCrater sellafield = new MapGenCrater(WorldConfig.radfreq / 10);

   public ChunkProviderIke(World world, long seed, boolean hasMapFeatures) {
      super(world, seed, hasMapFeatures);
      this.spires.rock = SpacePlanetBlocks.ike_stone;
      this.spires.regolith = SpacePlanetBlocks.ike_regolith;
      this.spires.mid = 86;
      this.brine.block = SpacePlanetBlocks.ore_brine;
      this.brine.meta = (byte)CelestialBody.getMeta(world);
      this.brine.replace = SpacePlanetBlocks.ike_stone;
      this.brine.setSize(8, 16);
      this.sellafield.regolith = ModBlocks.sellafield;
      this.sellafield.rock = ModBlocks.sellafield_slaked;
      this.stoneBlock = SpacePlanetBlocks.ike_stone;
   }

   @Override
   public ChunkProviderCelestial.BlockMetaBuffer getChunkPrimer(int x, int z) {
      ChunkProviderCelestial.BlockMetaBuffer buffer = super.getChunkPrimer(x, z);
      this.brine.setMetas(buffer.metas);
      this.spires.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      this.caveGenerator.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      this.brine.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      this.sellafield.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      return buffer;
   }

   @Override
   public List getPossibleCreatures(EnumCreatureType creatureType, int x, int y, int z) {
      return null;
   }
}
