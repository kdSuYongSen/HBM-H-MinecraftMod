package com.hbm.hashup.invtweaks;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import com.hbm.hashup.invtweaks.api.IItemTree;
import com.hbm.hashup.invtweaks.api.IItemTreeCategory;
import com.hbm.hashup.invtweaks.api.IItemTreeItem;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Vector;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraftforge.oredict.OreDictionary.OreRegisterEvent;
import org.apache.logging.log4j.Logger;

public class InvTweaksItemTree implements IItemTree {
   public static final int MAX_CATEGORY_RANGE = 1000;
   public static final String UNKNOWN_ITEM = "unknown";
   private static final Logger log = InvTweaks.log;
   private Map<String, IItemTreeCategory> categories = new HashMap<>();
   private Map<String, Vector<IItemTreeItem>> itemsById = new HashMap<>(500);
   private static Vector<IItemTreeItem> defaultItems = null;
   private Map<String, Vector<IItemTreeItem>> itemsByName = new HashMap<>(500);
   private String rootCategory;
   private List<InvTweaksItemTree.OreDictInfo> oresRegistered = new ArrayList<>();

   public InvTweaksItemTree() {
      super();
      this.reset();
   }

   public void reset() {
      if (defaultItems == null) {
         defaultItems = new Vector<>();
         defaultItems.add(new InvTweaksItemTreeItem("unknown", null, 32767, Integer.MAX_VALUE));
      }

      this.categories.clear();
      this.itemsByName.clear();
      this.itemsById.clear();
   }

   @Override
   public boolean matches(List<IItemTreeItem> items, String keyword) {
      if (items == null) {
         return false;
      } else {
         for (IItemTreeItem item : items) {
            if (item.getName() != null && item.getName().equals(keyword)) {
               return true;
            }
         }

         IItemTreeCategory category = this.getCategory(keyword);
         if (category != null) {
            for (IItemTreeItem itemx : items) {
               if (category.contains(itemx)) {
                  return true;
               }
            }
         }

         return keyword.equals(this.rootCategory);
      }
   }

   @Override
   public int getKeywordDepth(String keyword) {
      try {
         return this.getRootCategory().findKeywordDepth(keyword);
      } catch (NullPointerException var3) {
         log.error("The root category is missing: " + var3.getMessage());
         return 0;
      }
   }

   @Override
   public int getKeywordOrder(String keyword) {
      List<IItemTreeItem> items = this.getItems(keyword);
      if (items != null && items.size() != 0) {
         return items.get(0).getOrder();
      } else {
         try {
            return this.getRootCategory().findCategoryOrder(keyword);
         } catch (NullPointerException var4) {
            log.error("The root category is missing: " + var4.getMessage());
            return -1;
         }
      }
   }

   @Override
   public boolean isKeywordValid(String keyword) {
      if (this.containsItem(keyword)) {
         return true;
      } else {
         IItemTreeCategory category = this.getCategory(keyword);
         return category != null;
      }
   }

   @Override
   public Collection<IItemTreeCategory> getAllCategories() {
      return this.categories.values();
   }

   @Override
   public IItemTreeCategory getRootCategory() {
      return this.categories.get(this.rootCategory);
   }

   @Override
   public IItemTreeCategory getCategory(String keyword) {
      return this.categories.get(keyword);
   }

   @Override
   public boolean isItemUnknown(String id, int damage) {
      return this.itemsById.get(id) == null;
   }

   @Override
   public List<IItemTreeItem> getItems(String id, int damage) {
      if (id == null) {
         return new ArrayList<>();
      } else {
         List<IItemTreeItem> items = this.itemsById.get(id);
         List<IItemTreeItem> filteredItems = new ArrayList<>();
         if (items != null) {
            filteredItems.addAll(items);
         }

         if (items != null && !items.isEmpty()) {
            for (IItemTreeItem item : items) {
               if (item.getDamage() != 32767 && item.getDamage() != damage) {
                  filteredItems.remove(item);
               }
            }
         }

         if (filteredItems.isEmpty()) {
            IItemTreeItem newItemId = new InvTweaksItemTreeItem(String.format("%s-%d", id, damage), id, damage, 5000 + damage);
            IItemTreeItem newItemDamage = new InvTweaksItemTreeItem(id, id, 32767, 5000);
            this.addItem(this.getRootCategory().getName(), newItemId);
            this.addItem(this.getRootCategory().getName(), newItemDamage);
            filteredItems.add(newItemId);
            filteredItems.add(newItemDamage);
         }

         Iterator<IItemTreeItem> it = filteredItems.iterator();

         while (it.hasNext()) {
            if (it.next() == null) {
               it.remove();
            }
         }

         return filteredItems;
      }
   }

   @Override
   public List<IItemTreeItem> getItems(String name) {
      return this.itemsByName.get(name);
   }

   @Override
   public IItemTreeItem getRandomItem(Random r) {
      return (IItemTreeItem)this.itemsByName.values().toArray()[r.nextInt(this.itemsByName.size())];
   }

   @Override
   public boolean containsItem(String name) {
      return this.itemsByName.containsKey(name);
   }

   @Override
   public boolean containsCategory(String name) {
      return this.categories.containsKey(name);
   }

   @Override
   public void setRootCategory(IItemTreeCategory category) {
      this.rootCategory = category.getName();
      this.categories.put(this.rootCategory, category);
   }

   @Override
   public IItemTreeCategory addCategory(String parentCategory, String newCategory) throws NullPointerException {
      IItemTreeCategory addedCategory = new InvTweaksItemTreeCategory(newCategory);
      this.addCategory(parentCategory, addedCategory);
      return addedCategory;
   }

   @Override
   public IItemTreeItem addItem(String parentCategory, String name, String id, int damage, int order) throws NullPointerException {
      InvTweaksItemTreeItem addedItem = new InvTweaksItemTreeItem(name, id, damage, order);
      this.addItem(parentCategory, addedItem);
      return addedItem;
   }

   @Override
   public void addCategory(String parentCategory, IItemTreeCategory newCategory) throws NullPointerException {
      this.categories.get(parentCategory.toLowerCase()).addCategory(newCategory);
      this.categories.put(newCategory.getName(), newCategory);
   }

   @Override
   public void addItem(String parentCategory, IItemTreeItem newItem) throws NullPointerException {
      this.categories.get(parentCategory.toLowerCase()).addItem(newItem);
      if (this.itemsByName.containsKey(newItem.getName())) {
         this.itemsByName.get(newItem.getName()).add(newItem);
      } else {
         Vector<IItemTreeItem> list = new Vector<>();
         list.add(newItem);
         this.itemsByName.put(newItem.getName(), list);
      }

      if (this.itemsById.containsKey(newItem.getId())) {
         this.itemsById.get(newItem.getId()).add(newItem);
      } else {
         Vector<IItemTreeItem> list = new Vector<>();
         list.add(newItem);
         this.itemsById.put(newItem.getId(), list);
      }
   }

   private void log(IItemTreeCategory category, int indentLevel) {
      String logIdent = "";

      for (int i = 0; i < indentLevel; i++) {
         logIdent = logIdent + "  ";
      }

      log.info(logIdent + category.getName());

      for (IItemTreeCategory subCategory : category.getSubCategories()) {
         this.log(subCategory, indentLevel + 1);
      }

      for (List<IItemTreeItem> itemList : category.getItems()) {
         for (IItemTreeItem item : itemList) {
            log.info(logIdent + "  " + item + " " + item.getId() + " " + item.getDamage());
         }
      }
   }

   @Override
   public void registerOre(String category, String name, String oreName, int order) {
      for (ItemStack i : OreDictionary.getOres(oreName)) {
         if (i != null) {
            this.addItem(category, new InvTweaksItemTreeItem(name, Item.itemRegistry.getNameForObject(i.getItem()), i.getItemDamage(), order));
         } else {
            log.warn(String.format("An OreDictionary entry for %s is null", oreName));
         }
      }

      this.oresRegistered.add(new InvTweaksItemTree.OreDictInfo(category, name, oreName, order));
   }

   @SubscribeEvent
   public void oreRegistered(OreRegisterEvent ev) {
      for (InvTweaksItemTree.OreDictInfo ore : this.oresRegistered) {
         if (ore.oreName.equals(ev.Name)) {
            if (ev.Ore.getItem() != null) {
               this.addItem(
                  ore.category, new InvTweaksItemTreeItem(ore.name, Item.itemRegistry.getNameForObject(ev.Ore.getItem()), ev.Ore.getItemDamage(), ore.order)
               );
            } else {
               log.warn(String.format("An OreDictionary entry for %s is null", ev.Name));
            }
         }
      }
   }

   private class OreDictInfo {
      String category;
      String name;
      String oreName;
      int order;

      OreDictInfo(String category, String name, String oreName, int order) {
         super();
         this.category = category;
         this.name = name;
         this.oreName = oreName;
         this.order = order;
      }
   }
}
