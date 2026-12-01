// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/laythe/ChunkProviderLaythe.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.laythe;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.WorldConfig;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.ChunkProviderCelestial;
import com.hbm.hashup.space.dim.laythe.biome.BiomeGenBaseLaythe;
import com.hbm.hashup.space.dim.mapgen.MapGenGreg;
import com.hbm.hashup.space.dim.mapgen.MapGenTiltedSpires;
import com.hbm.hashup.space.world.gen.terrain.SpaceMapGenBubble;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase.SpawnListEntry;
import com.hbm.hashup.space.content.SpacePlanetBlocks;
import com.hbm.hashup.space.content.SpaceWorldOptions;
import com.hbm.hashup.space.entity.mob.EntityCreeperFlesh;

public class ChunkProviderLaythe extends ChunkProviderCelestial {
   private MapGenGreg caveGenV3 = new MapGenGreg();
   private MapGenTiltedSpires spires = new MapGenTiltedSpires(2, 14, 0.75F);
   private MapGenTiltedSpires snowires = new MapGenTiltedSpires(2, 14, 0.75F);
   private SpaceMapGenBubble oil = new SpaceMapGenBubble(SpaceWorldOptions.laytheOilSpawn);
   private List<SpawnListEntry> spawnedOfFlesh = new ArrayList<>();

   public ChunkProviderLaythe(World world, long seed, boolean hasMapFeatures) {
      super(world, seed, hasMapFeatures);
      this.snowires.rock = Blocks.packed_ice;
      this.snowires.regolith = Blocks.snow;
      this.spires.rock = Blocks.stone;
      this.spires.regolith = SpacePlanetBlocks.laythe_silt;
      this.spires.curve = this.snowires.curve = true;
      this.spires.maxPoint = this.snowires.maxPoint = 6.0F;
      this.spires.maxTilt = this.snowires.maxTilt = 3.5F;
      this.oil.block = ModBlocks.ore_oil;
      this.oil.meta = (byte)CelestialBody.getMeta(world);
      this.oil.replace = Blocks.stone;
      this.oil.setSize(8, 16);
      this.seaBlock = Blocks.water;
      this.spawnedOfFlesh.add(new SpawnListEntry(EntityCreeperFlesh.class, 10, 4, 4));
   }

   @Override
   public ChunkProviderCelestial.BlockMetaBuffer getChunkPrimer(int x, int z) {
      ChunkProviderCelestial.BlockMetaBuffer buffer = super.getChunkPrimer(x, z);
      this.oil.setMetas(buffer.metas);
      if (this.biomesForGeneration[0] == BiomeGenBaseLaythe.laythePolar) {
         this.snowires.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      } else {
         this.spires.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      }

      this.caveGenV3.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      this.oil.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      return buffer;
   }

   @Override
   public List getPossibleCreatures(EnumCreatureType creatureType, int x, int y, int z) {
      return creatureType == EnumCreatureType.monster && this.worldObj.getBlock(x, y - 1, z) == SpacePlanetBlocks.tumor
         ? this.spawnedOfFlesh
         : super.getPossibleCreatures(creatureType, x, y, z);
   }
}
