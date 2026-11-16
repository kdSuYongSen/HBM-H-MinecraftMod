package com.hbm.world.gen;

import com.hbm.config.GeneralConfig;
import com.hbm.config.StructureConfig;
import com.hbm.world.gen.component.BunkerComponents;
import com.hbm.world.gen.component.CivilianFeatures;
import com.hbm.world.gen.component.OfficeFeatures;
import com.hbm.world.gen.component.SiloComponent;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenMesa;
import net.minecraft.world.gen.structure.MapGenStructure;
import net.minecraft.world.gen.structure.MapGenStructureIO;
import net.minecraft.world.gen.structure.StructureComponent;
import net.minecraft.world.gen.structure.StructureStart;

public class MapGenNTMFeatures extends MapGenStructure {
   private static List biomelist;
   private int maxDistanceBetweenScatteredFeatures = StructureConfig.structureMaxChunks;
   private int minDistanceBetweenScatteredFeatures = StructureConfig.structureMinChunks;

   public String func_143025_a() {
      return "NTMFeatures";
   }

   protected boolean canSpawnStructureAtCoords(int chunkX, int chunkZ) {
      int k = chunkX;
      int l = chunkZ;
      if (chunkX < 0) {
         chunkX -= this.maxDistanceBetweenScatteredFeatures - 1;
      }

      if (chunkZ < 0) {
         chunkZ -= this.maxDistanceBetweenScatteredFeatures - 1;
      }

      int i1 = chunkX / this.maxDistanceBetweenScatteredFeatures;
      int j1 = chunkZ / this.maxDistanceBetweenScatteredFeatures;
      Random random = this.worldObj.setRandomSeed(i1, j1, 14357617);
      i1 *= this.maxDistanceBetweenScatteredFeatures;
      j1 *= this.maxDistanceBetweenScatteredFeatures;
      i1 += random.nextInt(this.maxDistanceBetweenScatteredFeatures - this.minDistanceBetweenScatteredFeatures);
      j1 += random.nextInt(this.maxDistanceBetweenScatteredFeatures - this.minDistanceBetweenScatteredFeatures);
      if (k == i1 && l == j1) {
         BiomeGenBase biomegenbase = this.worldObj.getWorldChunkManager().getBiomeGenAt(k * 16 + 8, l * 16 + 8);
         if (biomelist == null) {
            biomelist = Arrays.asList(BiomeGenBase.ocean, BiomeGenBase.river, BiomeGenBase.frozenOcean, BiomeGenBase.frozenRiver, BiomeGenBase.deepOcean);
         }

         for (BiomeGenBase biomegenbase1 : (List<BiomeGenBase>) biomelist) {
            if (biomegenbase == biomegenbase1) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   protected StructureStart getStructureStart(int chunkX, int chunkZ) {
      return (StructureStart)(this.rand.nextInt(15) == 0
         ? new BunkerComponents.BunkerStart(this.worldObj, this.rand, chunkX, chunkZ)
         : new MapGenNTMFeatures.Start(this.worldObj, this.rand, chunkX, chunkZ));
   }

   public static class Start extends StructureStart {
      public Start() {
      }

      public Start(World world, Random rand, int chunkX, int chunkZ) {
         super(chunkX, chunkZ);
         int i = (chunkX << 4) + 8;
         int j = (chunkZ << 4) + 8;
         BiomeGenBase biome = world.getBiomeGenForCoords(i, j);
         if (biome.heightVariation <= 0.25F && rand.nextInt(10) == 0) {
            SiloComponent silo = new SiloComponent(rand, i, j);
            this.components.add(silo);
         } else if (!(biome.temperature >= 1.0) || biome.rainfall != 0.0F || biome instanceof BiomeGenMesa) {
            switch (rand.nextInt(6)) {
               case 0:
                  CivilianFeatures.NTMLab2 lab2 = new CivilianFeatures.NTMLab2(rand, i, j);
                  this.components.add(lab2);
                  break;
               case 1:
                  CivilianFeatures.NTMLab1 lab1 = new CivilianFeatures.NTMLab1(rand, i, j);
                  this.components.add(lab1);
                  break;
               case 2:
                  OfficeFeatures.LargeOffice office = new OfficeFeatures.LargeOffice(rand, i, j);
                  this.components.add(office);
                  break;
               case 3:
                  OfficeFeatures.LargeOfficeCorner officeCorner = new OfficeFeatures.LargeOfficeCorner(rand, i, j);
                  this.components.add(officeCorner);
                  break;
               case 4:
               case 5:
                  CivilianFeatures.RuralHouse1 ruralHouse = new CivilianFeatures.RuralHouse1(rand, i, j);
                  this.components.add(ruralHouse);
            }
         } else if (rand.nextBoolean()) {
            CivilianFeatures.NTMHouse1 house1 = new CivilianFeatures.NTMHouse1(rand, i, j);
            this.components.add(house1);
         } else {
            CivilianFeatures.NTMHouse2 house2 = new CivilianFeatures.NTMHouse2(rand, i, j);
            this.components.add(house2);
         }

         if (GeneralConfig.enableDebugMode) {
            System.out.print("[Debug] StructureStart at " + i + ", 64, " + j + "\n[Debug] Components: ");
            this.components.forEach(component -> System.out.print(MapGenStructureIO.func_143036_a((StructureComponent)component) + " "));
            System.out.print("\n");
         }

         this.updateBoundingBox();
      }
   }
}
