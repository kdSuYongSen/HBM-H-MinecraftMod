// 移植自 HBM: Space 1.0.27_X5645_H261: com/hbm/dim/BiomeGenBaseCelestial.java（1:1，仅重写包名）
package com.hbm.hashup.space.dim;

import com.hbm.hashup.space.config.SpaceConfig;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.biome.BiomeGenBase.SpawnListEntry;

public abstract class BiomeGenBaseCelestial extends BiomeGenBase {
   protected ArrayList<SpawnListEntry> creatures = new ArrayList<>();
   protected ArrayList<SpawnListEntry> monsters = new ArrayList<>();
   protected ArrayList<SpawnListEntry> waterCreatures = new ArrayList<>();
   protected ArrayList<SpawnListEntry> caveCreatures = new ArrayList<>();

   public BiomeGenBaseCelestial(int id) {
      super(checkId(id));
   }

   private static int checkId(int id) {
      if (!SpaceConfig.crashOnBiomeConflict) {
         return id;
      } else {
         BiomeGenBase[] biomeList = BiomeGenBase.getBiomeGenArray();
         if (id < biomeList.length && biomeList[id] != null && !(biomeList[id] instanceof BiomeGenBaseCelestial)) {
            throw new BiomeCollisionException(biomeList[id]);
         } else {
            return id;
         }
      }
   }

   public List getSpawnableList(EnumCreatureType type) {
      if (type == EnumCreatureType.monster) {
         return (List)this.monsters.clone();
      } else if (type == EnumCreatureType.creature) {
         return (List)this.creatures.clone();
      } else if (type == EnumCreatureType.waterCreature) {
         return (List)this.waterCreatures.clone();
      } else {
         return (List)(type == EnumCreatureType.ambient ? (List)this.caveCreatures.clone() : new ArrayList());
      }
   }
}
