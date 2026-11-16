package com.hbm.util;

import api.hbm.item.IGasMask;
import com.hbm.handler.ArmorModHandler;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ArmorRegistry {
   public static HashMap<Item, ArrayList<ArmorRegistry.HazardClass>> hazardClasses = new HashMap<>();

   public static void registerHazard(Item item, ArmorRegistry.HazardClass... hazards) {
      hazardClasses.put(item, new ArrayList<>(Arrays.asList(hazards)));
   }

   public static boolean hasAllProtection(EntityLivingBase entity, int slot, ArmorRegistry.HazardClass... clazz) {
      if (ArmorUtil.checkArmorNull(entity, slot)) {
         return false;
      } else {
         List<ArmorRegistry.HazardClass> list = getProtectionFromItem(entity.getEquipmentInSlot(slot + 1), entity);
         return list.containsAll(Arrays.asList(clazz));
      }
   }

   public static boolean hasAnyProtection(EntityLivingBase entity, int slot, ArmorRegistry.HazardClass... clazz) {
      if (ArmorUtil.checkArmorNull(entity, slot)) {
         return false;
      } else {
         List<ArmorRegistry.HazardClass> list = getProtectionFromItem(entity.getEquipmentInSlot(slot + 1), entity);
         if (list == null) {
            return false;
         } else {
            for (ArmorRegistry.HazardClass haz : clazz) {
               if (list.contains(haz)) {
                  return true;
               }
            }

            return false;
         }
      }
   }

   public static boolean hasProtection(EntityLivingBase entity, int slot, ArmorRegistry.HazardClass clazz) {
      if (ArmorUtil.checkArmorNull(entity, slot)) {
         return false;
      } else {
         List<ArmorRegistry.HazardClass> list = getProtectionFromItem(entity.getEquipmentInSlot(slot + 1), entity);
         return list == null ? false : list.contains(clazz);
      }
   }

   public static List<ArmorRegistry.HazardClass> getProtectionFromItem(ItemStack stack, EntityLivingBase entity) {
      List<ArmorRegistry.HazardClass> prot = new ArrayList<>();
      Item item = stack.getItem();
      if (hazardClasses.containsKey(item)) {
         prot.addAll(hazardClasses.get(item));
      }

      if (item instanceof IGasMask) {
         IGasMask mask = (IGasMask)item;
         ItemStack filter = mask.getFilter(stack, entity);
         if (filter != null && hazardClasses.containsKey(filter.getItem())) {
            List<ArmorRegistry.HazardClass> filProt = (List<ArmorRegistry.HazardClass>)hazardClasses.get(filter.getItem()).clone();

            for (ArmorRegistry.HazardClass c : mask.getBlacklist(stack, entity)) {
               filProt.remove(c);
            }

            prot.addAll(filProt);
         }
      }

      if (ArmorModHandler.hasMods(stack)) {
         ItemStack[] mods = ArmorModHandler.pryMods(stack);

         for (ItemStack mod : mods) {
            if (mod != null) {
               prot.addAll(getProtectionFromItem(mod, entity));
            }
         }
      }

      return prot;
   }

   public static enum HazardClass {
      GAS_LUNG("hazard.gasChlorine"),
      GAS_MONOXIDE("hazard.gasMonoxide"),
      GAS_INERT("hazard.gasInert"),
      PARTICLE_COARSE("hazard.particleCoarse"),
      PARTICLE_FINE("hazard.particleFine"),
      BACTERIA("hazard.bacteria"),
      GAS_BLISTERING("hazard.corrosive"),
      SAND("hazard.sand"),
      LIGHT("hazard.light");

      public final String lang;

      private HazardClass(String lang) {
         this.lang = lang;
      }
   }
}
