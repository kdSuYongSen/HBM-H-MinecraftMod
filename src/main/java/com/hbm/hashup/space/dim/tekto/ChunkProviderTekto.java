// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/tekto/ChunkProviderTekto.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.tekto;

import com.hbm.blocks.ModBlocks;
import com.hbm.config.WorldConfig;
import com.hbm.hashup.space.dim.CelestialBody;
import com.hbm.hashup.space.dim.ChunkProviderCelestial;
import com.hbm.hashup.space.dim.SolarSystem;
import com.hbm.hashup.space.dim.mapgen.MapGenGreg;
import com.hbm.hashup.space.dim.mapgen.MapGenVolcano;
import com.hbm.hashup.space.dim.tekto.biome.BiomeGenBaseTekto;
import com.hbm.hashup.space.world.gen.terrain.SpaceMapGenBedrockOil;
import com.hbm.hashup.space.world.gen.terrain.SpaceMapGenBubble;
import net.minecraft.world.World;
import com.hbm.hashup.space.content.SpacePlanetBlocks;
import com.hbm.hashup.space.content.SpaceWorldOptions;

public class ChunkProviderTekto extends ChunkProviderCelestial {
   private MapGenGreg caveGenV3 = new MapGenGreg();
   private MapGenVolcano volcano = new MapGenVolcano(12);
   private SpaceMapGenBubble tektonic = new SpaceMapGenBubble(SpaceWorldOptions.tektoOilSpawn);
   private SpaceMapGenBedrockOil bedtonic = new SpaceMapGenBedrockOil(SpaceWorldOptions.tektoBedrockOilSpawn);

   public ChunkProviderTekto(World world, long seed, boolean hasMapFeatures) {
      super(world, seed, hasMapFeatures);
      this.reclamp = false;
      this.caveGenV3.stoneBlock = ModBlocks.basalt;
      this.volcano.setSize(8, 16);
      this.volcano.setMaterial(SpacePlanetBlocks.geysir_chloric, SpacePlanetBlocks.vinyl_sand);
      this.tektonic.block = SpacePlanetBlocks.ore_tekto;
      this.tektonic.meta = (byte)CelestialBody.getMeta(world);
      this.tektonic.replace = ModBlocks.basalt;
      this.tektonic.setSize(8, 16);
      this.bedtonic.replace = ModBlocks.basalt;
      this.bedtonic.meta = (byte)SolarSystem.Body.TEKTO.ordinal();
      this.stoneBlock = ModBlocks.basalt;
      this.seaBlock = SpacePlanetBlocks.ccl_block;
   }

   @Override
   public ChunkProviderCelestial.BlockMetaBuffer getChunkPrimer(int x, int z) {
      ChunkProviderCelestial.BlockMetaBuffer buffer = super.getChunkPrimer(x, z);
      this.tektonic.setMetas(buffer.metas);
      this.bedtonic.setMetas(buffer.metas);
      if (this.biomesForGeneration[0] == BiomeGenBaseTekto.vinylsands) {
         this.volcano.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      }

      this.caveGenV3.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      this.tektonic.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      this.bedtonic.func_151539_a(this, this.worldObj, x, z, buffer.blocks);
      return buffer;
   }
}
