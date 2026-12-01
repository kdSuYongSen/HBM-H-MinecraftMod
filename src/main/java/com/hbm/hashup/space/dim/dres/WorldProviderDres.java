// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/dres/WorldProviderDres.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.dres;

import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.dim.WorldChunkManagerCelestial;
import com.hbm.hashup.space.dim.WorldProviderCelestial;
import com.hbm.hashup.space.dim.dres.genlayer.GenLayerDiversifyDres;
import com.hbm.hashup.space.dim.dres.genlayer.GenLayerDresBasins;
import com.hbm.hashup.space.dim.dres.genlayer.GenLayerDresBiomes;
import com.hbm.hashup.space.dim.dres.genlayer.GenLayerDresPlains;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.fluid.Fluids;
import net.minecraft.block.Block;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.GenLayerFuzzyZoom;
import net.minecraft.world.gen.layer.GenLayerSmooth;
import net.minecraft.world.gen.layer.GenLayerVoronoiZoom;
import net.minecraft.world.gen.layer.GenLayerZoom;
import com.hbm.hashup.space.content.SpacePlanetBlocks;

public class WorldProviderDres extends WorldProviderCelestial {
   @Override
   public void registerWorldChunkManager() {
      this.worldChunkMgr = new WorldChunkManagerCelestial(createBiomeGenerators(this.worldObj.getSeed()));
   }

   public String getDimensionName() {
      return "Dres";
   }

   public IChunkProvider createChunkGenerator() {
      return new ChunkProviderDres(this.worldObj, this.getSeed(), false);
   }

   @Override
   public Block getStone() {
      return SpacePlanetBlocks.dres_rock;
   }

   @Override
   public FluidStack getBedrockAcid() {
      return new FluidStack(Fluids.NITRIC_ACID, 500);
   }

   private static WorldChunkManagerCelestial.BiomeGenLayers createBiomeGenerators(long seed) {
      GenLayer biomes = new GenLayerDresBiomes(seed);
      biomes = new GenLayerFuzzyZoom(2000L, biomes);
      biomes = new GenLayerZoom(2001L, biomes);
      biomes = new GenLayerDiversifyDres(1000L, biomes);
      biomes = new GenLayerZoom(1000L, biomes);
      biomes = new GenLayerDiversifyDres(1001L, biomes);
      biomes = new GenLayerZoom(1001L, biomes);
      biomes = new GenLayerDresBasins(3000L, biomes);
      biomes = new GenLayerZoom(1003L, biomes);
      biomes = new GenLayerSmooth(700L, biomes);
      biomes = new GenLayerDresPlains(200L, biomes);
      biomes = new GenLayerZoom(1006L, biomes);
      GenLayer genLayerVeronoiZoom = new GenLayerVoronoiZoom(10L, biomes);
      return new WorldChunkManagerCelestial.BiomeGenLayers(biomes, genLayerVeronoiZoom, seed);
   }
}
