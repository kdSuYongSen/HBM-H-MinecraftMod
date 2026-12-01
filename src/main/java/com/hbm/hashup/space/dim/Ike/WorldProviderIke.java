// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/Ike/WorldProviderIke.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim.Ike;

import com.hbm.blocks.ModBlocks;
import com.hbm.hashup.space.dim.WorldProviderCelestial;
import java.util.ArrayList;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandomFishable;
import net.minecraft.world.biome.WorldChunkManagerHell;
import net.minecraft.world.chunk.IChunkProvider;
import com.hbm.hashup.space.content.SpacePlanetBlocks;

public class WorldProviderIke extends WorldProviderCelestial {
   private static ArrayList<WeightedRandomFishable> plushie;

   @Override
   public void registerWorldChunkManager() {
      this.worldChunkMgr = new WorldChunkManagerHell(BiomeGenIke.biome, 0.0F);
   }

   public String getDimensionName() {
      return "Ike";
   }

   public IChunkProvider createChunkGenerator() {
      return new ChunkProviderIke(this.worldObj, this.getSeed(), false);
   }

   @Override
   public Block getStone() {
      return SpacePlanetBlocks.ike_stone;
   }

   @Override
   public boolean updateLightmap(int[] lightmap) {
      float sun = this.getSunBrightness(1.0F) - 0.1F;

      for (int i = 0; i < 256; i++) {
         float sky = this.lightBrightnessTable[i / 16];
         float duna = Math.max(sky - sun, 0.0F);
         int[] color = this.unpackColor(lightmap[i]);
         color[0] = (int)(color[0] + duna * 20.0F);
         if (color[0] > 255) {
            color[0] = 255;
         }

         lightmap[i] = this.packColor(color);
      }

      return true;
   }

   private ArrayList<WeightedRandomFishable> getPlushie() {
      if (plushie == null) {
         plushie = new ArrayList<>();
         plushie.add(new WeightedRandomFishable(new ItemStack(ModBlocks.plushie, 1, 1), 100));
      }

      return plushie;
   }

   @Override
   public ArrayList<WeightedRandomFishable> getFish() {
      return this.getPlushie();
   }

   @Override
   public ArrayList<WeightedRandomFishable> getJunk() {
      return this.getPlushie();
   }

   @Override
   public ArrayList<WeightedRandomFishable> getTreasure() {
      return this.getPlushie();
   }
}
