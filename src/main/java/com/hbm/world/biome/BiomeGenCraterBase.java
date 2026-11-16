package com.hbm.world.biome;

import com.hbm.config.WorldConfig;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeDictionary.Type;

public class BiomeGenCraterBase extends BiomeGenBase {
   public static final BiomeGenBase craterBiome = new BiomeGenCraterBase.BiomeGenCrater(WorldConfig.craterBiomeId).setDisableRain().setBiomeName("Crater");
   public static final BiomeGenBase craterInnerBiome = new BiomeGenCraterBase.BiomeGenCraterInner(WorldConfig.craterBiomeInnerId)
      .setDisableRain()
      .setBiomeName("Inner Crater");
   public static final BiomeGenBase craterOuterBiome = new BiomeGenCraterBase.BiomeGenCraterOuter(WorldConfig.craterBiomeOuterId)
      .setDisableRain()
      .setBiomeName("Outer Crater");

   public static void initDictionary() {
      BiomeDictionary.registerBiomeType(craterBiome, new Type[]{Type.DRY, Type.DEAD, Type.WASTELAND});
      BiomeDictionary.registerBiomeType(craterInnerBiome, new Type[]{Type.DRY, Type.DEAD, Type.WASTELAND});
      BiomeDictionary.registerBiomeType(craterOuterBiome, new Type[]{Type.DRY, Type.DEAD, Type.WASTELAND});
   }

   public int getWaterColorMultiplier() {
      return 5263392;
   }

   public BiomeGenCraterBase(int id) {
      super(id);
      this.waterColorMultiplier = 14745518;
      this.spawnableCreatureList.clear();
      this.spawnableWaterCreatureList.clear();
      this.spawnableCaveCreatureList.clear();
   }

   public static class BiomeGenCrater extends BiomeGenCraterBase {
      public BiomeGenCrater(int id) {
         super(id);
      }

      @SideOnly(Side.CLIENT)
      public int getBiomeGrassColor(int x, int y, int z) {
         double noise = plantNoise.func_151601_a(x * 0.225, z * 0.225);
         return noise < -0.1 ? 6316128 : 5263440;
      }

      @SideOnly(Side.CLIENT)
      public int getBiomeFoliageColor(int x, int y, int z) {
         return 6975545;
      }

      @SideOnly(Side.CLIENT)
      public int getSkyColorByTemp(float temp) {
         return 5397074;
      }
   }

   public static class BiomeGenCraterInner extends BiomeGenCraterBase {
      public BiomeGenCraterInner(int id) {
         super(id);
      }

      @SideOnly(Side.CLIENT)
      public int getBiomeGrassColor(int x, int y, int z) {
         double noise = plantNoise.func_151601_a(x * 0.225, z * 0.225);
         return noise < -0.1 ? 4210752 : 3158064;
      }

      @SideOnly(Side.CLIENT)
      public int getBiomeFoliageColor(int x, int y, int z) {
         return 6975545;
      }

      @SideOnly(Side.CLIENT)
      public int getSkyColorByTemp(float temp) {
         return 4344386;
      }
   }

   public static class BiomeGenCraterOuter extends BiomeGenCraterBase {
      public BiomeGenCraterOuter(int id) {
         super(id);
      }

      @SideOnly(Side.CLIENT)
      public int getBiomeGrassColor(int x, int y, int z) {
         double noise = plantNoise.func_151601_a(x * 0.225, z * 0.225);
         return noise < -0.1 ? 7827289 : 7300946;
      }

      @SideOnly(Side.CLIENT)
      public int getBiomeFoliageColor(int x, int y, int z) {
         return 6975545;
      }

      @SideOnly(Side.CLIENT)
      public int getSkyColorByTemp(float temp) {
         return 7049609;
      }
   }
}
