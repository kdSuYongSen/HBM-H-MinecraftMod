// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/laythe/WorldProviderLaythe.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.laythe;

import com.hbm.hashup.space.dim.WorldChunkManagerCelestial;
import com.hbm.hashup.space.dim.WorldProviderCelestial;
import com.hbm.hashup.space.dim.laythe.biome.BiomeGenBaseLaythe;
import com.hbm.hashup.space.dim.laythe.genlayer.GenLayerDiversifyLaythe;
import com.hbm.hashup.space.dim.laythe.genlayer.GenLayerLaytheBiomes;
import com.hbm.hashup.space.dim.laythe.genlayer.GenLayerLaytheIslands;
import com.hbm.hashup.space.dim.laythe.genlayer.GenLayerLaytheOceans;
import com.hbm.hashup.space.dim.laythe.genlayer.GenLayerLaythePolar;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.material.Material;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.layer.GenLayer;
import net.minecraft.world.gen.layer.GenLayerSmooth;
import net.minecraft.world.gen.layer.GenLayerVoronoiZoom;
import net.minecraft.world.gen.layer.GenLayerZoom;
import net.minecraftforge.client.IRenderHandler;
import net.minecraftforge.client.event.EntityViewRenderEvent.FogDensity;

public class WorldProviderLaythe extends WorldProviderCelestial {
   @Override
   public void registerWorldChunkManager() {
      this.worldChunkMgr = new WorldChunkManagerCelestial(createBiomeGenerators(this.worldObj.getSeed()));
   }

   public String getDimensionName() {
      return "Laythe";
   }

   public IChunkProvider createChunkGenerator() {
      return new ChunkProviderLaythe(this.worldObj, this.getSeed(), false);
   }

   @SideOnly(Side.CLIENT)
   @Override
   public IRenderHandler getSkyRenderer() {
      return new SkyProviderLaytheSunset();
   }

   @Override
   public boolean hasLife() {
      return true;
   }

   @Override
   public int getWaterOpacity() {
      return 1;
   }

   @Override
   public float fogDensity(FogDensity event) {
      return event.block.getMaterial() == Material.water ? 0.03F : super.fogDensity(event);
   }

   @Override
   public boolean updateLightmap(int[] lightmap) {
      float sun = this.getSunBrightness(1.0F);

      for (int i = 0; i < 256; i++) {
         float sky = this.lightBrightnessTable[i / 16];
         float jool = Math.max(sky - sun, 0.0F);
         int[] color = this.unpackColor(lightmap[i]);
         color[1] = (int)(color[1] + jool * 60.0F);
         if (color[1] > 255) {
            color[1] = 255;
         }

         lightmap[i] = this.packColor(color);
      }

      return true;
   }

   private static WorldChunkManagerCelestial.BiomeGenLayers createBiomeGenerators(long seed) {
      GenLayer biomes = new GenLayerLaytheBiomes(seed);
      biomes = new GenLayerLaythePolar(1000L, biomes);
      biomes = new GenLayerZoom(1040L, biomes);
      biomes = GenLayerZoom.magnify(1000L, biomes, 1);
      biomes = new GenLayerLaythePolar(1300L, biomes);
      biomes = new GenLayerDiversifyLaythe(1000L, biomes);
      biomes = new GenLayerLaytheOceans(56000L, biomes);
      biomes = new GenLayerLaytheIslands(200L, biomes);
      biomes = new GenLayerZoom(1200L, biomes);
      biomes = new GenLayerZoom(1001L, biomes);
      biomes = new GenLayerLaytheOceans(4000L, biomes);
      biomes = new GenLayerLaytheOceans(4001L, biomes, BiomeGenBaseLaythe.laytheCoast.biomeID);
      biomes = new GenLayerZoom(1003L, biomes);
      biomes = new GenLayerLaytheOceans(4342L, biomes, BiomeGenBaseLaythe.laytheCoast.biomeID);
      biomes = new GenLayerSmooth(700L, biomes);
      biomes = new GenLayerZoom(1006L, biomes);
      GenLayer genLayerVoronoiZoom = new GenLayerVoronoiZoom(10L, biomes);
      return new WorldChunkManagerCelestial.BiomeGenLayers(biomes, genLayerVoronoiZoom, seed);
   }
}
