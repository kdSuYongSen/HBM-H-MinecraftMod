package com.hbm.hazard;

import com.hbm.hazard.modifier.HazardModifier;
import com.hbm.hazard.transformer.HazardTransformerBase;
import com.hbm.hazard.type.HazardTypeBase;
import com.hbm.interfaces.Untested;
import com.hbm.inventory.RecipesCommon;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

@Untested
public class HazardSystem {
   public static final HashMap<String, HazardData> oreMap = new HashMap<>();
   public static final HashMap<Item, HazardData> itemMap = new HashMap<>();
   public static final HashMap<RecipesCommon.ComparableStack, HazardData> stackMap = new HashMap<>();
   public static final HashSet<RecipesCommon.ComparableStack> stackBlacklist = new HashSet<>();
   public static final HashSet<String> dictBlacklist = new HashSet<>();
   public static final List<HazardTransformerBase> trafos = new ArrayList<>();

   public static void register(Object o, HazardData data) {
      if (o instanceof String) {
         oreMap.put((String)o, data);
      }

      if (o instanceof Item) {
         itemMap.put((Item)o, data);
      }

      if (o instanceof Block) {
         itemMap.put(Item.getItemFromBlock((Block)o), data);
      }

      if (o instanceof ItemStack) {
         stackMap.put(new RecipesCommon.ComparableStack((ItemStack)o), data);
      }

      if (o instanceof RecipesCommon.ComparableStack) {
         stackMap.put((RecipesCommon.ComparableStack)o, data);
      }
   }

   public static void blacklist(Object o) {
      if (o instanceof ItemStack) {
         stackBlacklist.add(new RecipesCommon.ComparableStack((ItemStack)o).makeSingular());
      } else if (o instanceof String) {
         dictBlacklist.add((String)o);
      }
   }

   public static boolean isItemBlacklisted(ItemStack stack) {
      RecipesCommon.ComparableStack comp = new RecipesCommon.ComparableStack(stack).makeSingular();
      if (stackBlacklist.contains(comp)) {
         return true;
      } else {
         int[] ids = OreDictionary.getOreIDs(stack);

         for (int id : ids) {
            String name = OreDictionary.getOreName(id);
            if (dictBlacklist.contains(name)) {
               stackBlacklist.add(comp);
               return true;
            }
         }

         return false;
      }
   }

   public static List<HazardEntry> getHazardsFromStack(ItemStack stack) {
      if (isItemBlacklisted(stack)) {
         return new ArrayList<>();
      } else {
         List<HazardData> chronological = new ArrayList<>();
         int[] ids = OreDictionary.getOreIDs(stack);

         for (int id : ids) {
            String name = OreDictionary.getOreName(id);
            if (oreMap.containsKey(name)) {
               chronological.add(oreMap.get(name));
            }
         }

         if (itemMap.containsKey(stack.getItem())) {
            chronological.add(itemMap.get(stack.getItem()));
         }

         RecipesCommon.ComparableStack comp = new RecipesCommon.ComparableStack(stack).makeSingular();
         if (stackMap.containsKey(comp)) {
            chronological.add(stackMap.get(comp));
         }

         List<HazardEntry> entries = new ArrayList<>();

         for (HazardTransformerBase trafo : trafos) {
            trafo.transformPre(stack, entries);
         }

         int mutex = 0;

         for (HazardData data : chronological) {
            if (data.doesOverride) {
               entries.clear();
            }

            if ((data.getMutex() & mutex) == 0) {
               entries.addAll(data.entries);
               mutex |= data.getMutex();
            }
         }

         for (HazardTransformerBase trafo : trafos) {
            trafo.transformPost(stack, entries);
         }

         return entries;
      }
   }

   public static float getHazardLevelFromStack(ItemStack stack, HazardTypeBase hazard) {
      for (HazardEntry entry : getHazardsFromStack(stack)) {
         if (entry.type == hazard) {
            return HazardModifier.evalAllModifiers(stack, null, entry.baseLevel, entry.mods);
         }
      }

      return 0.0F;
   }

   public static void applyHazards(ItemStack stack, EntityLivingBase entity) {
      for (HazardEntry hazard : getHazardsFromStack(stack)) {
         hazard.applyHazard(stack, entity);
      }
   }

   public static void updatePlayerInventory(EntityPlayer player) {
      for (int i = 0; i < player.inventory.mainInventory.length; i++) {
         ItemStack stack = player.inventory.mainInventory[i];
         if (stack != null) {
            applyHazards(stack, player);
            if (stack.stackSize == 0) {
               player.inventory.mainInventory[i] = null;
            }
         }
      }

      for (ItemStack stack : player.inventory.armorInventory) {
         if (stack != null) {
            applyHazards(stack, player);
         }
      }
   }

   public static void updateLivingInventory(EntityLivingBase entity) {
      for (int i = 0; i < 5; i++) {
         ItemStack stack = entity.getEquipmentInSlot(i);
         if (stack != null) {
            applyHazards(stack, entity);
         }
      }
   }

   public static void updateDroppedItem(EntityItem entity) {
      ItemStack stack = entity.getEntityItem();
      if (!entity.isDead && stack != null && stack.getItem() != null && stack.stackSize > 0) {
         for (HazardEntry entry : getHazardsFromStack(stack)) {
            entry.type.updateEntity(entity, HazardModifier.evalAllModifiers(stack, null, entry.baseLevel, entry.mods));
         }
      }
   }

   @SideOnly(Side.CLIENT)
   public static void addFullTooltip(ItemStack stack, EntityPlayer player, List list) {
      for (HazardEntry hazard : getHazardsFromStack(stack)) {
         hazard.type.addHazardInformation(player, list, hazard.baseLevel, stack, hazard.mods);
      }
   }
}
