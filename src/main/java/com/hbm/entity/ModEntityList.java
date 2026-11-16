package com.hbm.entity;

import cpw.mods.fml.common.registry.EntityRegistry;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityList.EntityEggInfo;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ModEntityList {
   private static ModEntityList.EntityData[] array = new ModEntityList.EntityData[0];
   private static final Map<Integer, Class<? extends Entity>> map = new HashMap<>();
   public static List<Integer> eggIdList = new ArrayList<>();
   public static Map<Class<? extends Entity>, Integer> eggIdMap = new HashMap<>();
   public static int eggIDCounter = 499;

   public static void registerEntity(Class<? extends Entity> entityClass, String entityName, int id, Object mod) {
      registerEntity(entityClass, entityName, id, mod, 80, 3, true, -1, -1, false);
   }

   public static void registerEntity(Class<? extends Entity> entityClass, String entityName, int id, Object mod, int eggColor1, int eggColor2) {
      registerEntity(entityClass, entityName, id, mod, 80, 3, true, eggColor1, eggColor2, true);
   }

   public static void registerEntity(
      Class<? extends Entity> entityClass, String entityName, int id, Object mod, int trackingRange, int updateFrequency, boolean sendsVelocityUpdates
   ) {
      registerEntity(entityClass, entityName, id, mod, trackingRange, updateFrequency, sendsVelocityUpdates, -1, -1, false);
   }

   public static void registerEntity(
      Class<? extends Entity> entityClass,
      String entityName,
      int id,
      Object mod,
      int trackingRange,
      int updateFrequency,
      boolean sendsVelocityUpdates,
      int eggColor1,
      int eggColor2
   ) {
      registerEntity(entityClass, entityName, id, mod, trackingRange, updateFrequency, sendsVelocityUpdates, eggColor1, eggColor2, true);
   }

   private static void registerEntity(
      Class<? extends Entity> entityClass,
      String entityName,
      int id,
      Object mod,
      int trackingRange,
      int updateFrequency,
      boolean sendsVelocityUpdates,
      int eggColor1,
      int eggColor2,
      boolean hasEgg
   ) {
      EntityRegistry.registerModEntity(entityClass, entityName, id, mod, trackingRange, updateFrequency, sendsVelocityUpdates);
      if (id >= array.length) {
         ModEntityList.EntityData[] newArray = new ModEntityList.EntityData[id + 5];
         System.arraycopy(array, 0, newArray, 0, array.length);
         array = newArray;
      }

      if (array[id] != null) {
         throw new IllegalArgumentException("ID " + id + " is already being used! Please report this error!");
      } else {
         array[id] = new ModEntityList.EntityData(entityName, id, eggColor1, eggColor2, hasEgg);
         map.put(id, entityClass);
         if (eggColor1 != -1) {
            registerEntityEgg(entityClass, eggColor1, eggColor2);
         }
      }
   }

   public static String getName(int id) {
      ModEntityList.EntityData data = getData(id);
      return data == null ? null : "hbm." + data.name;
   }

   public static ModEntityList.EntityData getData(int id) {
      return id >= array.length ? null : array[id];
   }

   public static boolean hasEntitiesWithEggs() {
      for (ModEntityList.EntityData data : array) {
         if (data != null && data.hasEgg) {
            return true;
         }
      }

      return false;
   }

   public static Entity createEntityByID(int id, World world) {
      ModEntityList.EntityData data = getData(id);
      if (data != null && data.hasEgg) {
         try {
            Class<? extends Entity> cls = map.get(id);
            if (cls != null) {
               return cls.getConstructor(World.class).newInstance(world);
            }
         } catch (Exception var4) {
            var4.printStackTrace();
         }

         return null;
      } else {
         return null;
      }
   }

   public static ModEntityList.EntityData[] getDatasWithEggs() {
      List<ModEntityList.EntityData> list = new LinkedList<>();

      for (Integer id : map.keySet()) {
         ModEntityList.EntityData data = getData(id);
         if (data != null && data.hasEgg) {
            list.add(data);
         }
      }

      return list.toArray(new ModEntityList.EntityData[list.size()]);
   }

   public static void registerEntityEgg(Class<? extends Entity> entity, int primaryColor, int secondaryColor) {
      int id = getUniqueEntityEggId();
      EntityList.IDtoClassMapping.put(id, entity);
      EntityList.entityEggs.put(id, new EntityEggInfo(id, primaryColor, secondaryColor));
      eggIdMap.put(entity, id);
   }

   public static ItemStack getEggFromEntity(Entity entity) {
      return new ItemStack(Items.spawn_egg, 1, eggIdMap.get(entity.getClass()));
   }

   public static int getUniqueEntityEggId() {
      while (EntityList.getClassFromID(++eggIDCounter) != null) {
      }

      eggIdList.add(eggIDCounter);
      return eggIDCounter;
   }

   public static class EntityData {
      public final String name;
      public final int id;
      public final int eggColor1;
      public final int eggColor2;
      public final boolean hasEgg;

      EntityData(String name, int id, int eggColor1, int eggColor2, boolean hasEgg) {
         this.name = name;
         this.id = id;
         this.eggColor1 = eggColor1;
         this.eggColor2 = eggColor2;
         this.hasEgg = hasEgg;
      }
   }
}
