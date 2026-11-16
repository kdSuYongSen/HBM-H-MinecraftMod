package com.hbm.world.biome;

import com.hbm.entity.mob.EntityUndeadSoldier;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenBase.SpawnListEntry;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.BiomeManager;
import net.minecraftforge.common.BiomeDictionary.Type;
import net.minecraftforge.common.BiomeManager.BiomeEntry;
import net.minecraftforge.common.BiomeManager.BiomeType;

public class BiomeGenNoMansLand extends BiomeGenBase {
   public static final List EMPTY_LIST = new ArrayList(0);
   public static final List HOSTILE_LIST = new ArrayList(1);
   public static final BiomeGenBase noMansLand = new BiomeGenNoMansLand(99).setBiomeName("No Man's Land");

   public static void initDictionary() {
      BiomeDictionary.registerBiomeType(noMansLand, new Type[]{Type.DEAD, Type.PLAINS, Type.WASTELAND});
      BiomeManager.addBiome(BiomeType.WARM, new BiomeEntry(noMansLand, 5));
   }

   public BiomeGenNoMansLand(int id) {
      super(id);
      this.theBiomeDecorator = new BiomeDecoratorNoMansLand();
      this.waterColorMultiplier = 7302930;
      this.spawnableCreatureList.clear();
      this.spawnableWaterCreatureList.clear();
      this.spawnableCaveCreatureList.clear();
      this.setHeight(height_LowPlains);
      this.theBiomeDecorator.treesPerChunk = -999;
      this.theBiomeDecorator.flowersPerChunk = 0;
      this.theBiomeDecorator.grassPerChunk = 0;
      this.flowers.clear();
      HOSTILE_LIST.add(new SpawnListEntry(EntityUndeadSoldier.class, 1, 4, 6));
   }

   public List getSpawnableList(EnumCreatureType type) {
      if (type == EnumCreatureType.monster) {
         if (HOSTILE_LIST.size() != 1) {
            HOSTILE_LIST.clear();
            HOSTILE_LIST.add(new SpawnListEntry(EntityUndeadSoldier.class, 1, 4, 6));
         }

         return HOSTILE_LIST;
      } else {
         if (!EMPTY_LIST.isEmpty()) {
            EMPTY_LIST.clear();
         }

         return EMPTY_LIST;
      }
   }

   @SideOnly(Side.CLIENT)
   public int getBiomeGrassColor(int x, int y, int z) {
      return 6909785;
   }

   @SideOnly(Side.CLIENT)
   public int getBiomeFoliageColor(int x, int y, int z) {
      return 7765095;
   }

   @SideOnly(Side.CLIENT)
   public int getSkyColorByTemp(float temp) {
      return 9737364;
   }
}
