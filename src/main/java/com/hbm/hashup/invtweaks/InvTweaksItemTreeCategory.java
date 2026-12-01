package com.hbm.hashup.invtweaks;

import com.hbm.hashup.invtweaks.api.IItemTreeCategory;
import com.hbm.hashup.invtweaks.api.IItemTreeItem;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Vector;
import org.apache.logging.log4j.Logger;

public class InvTweaksItemTreeCategory implements IItemTreeCategory {
   private static final Logger log = InvTweaks.log;
   private final Map<String, List<IItemTreeItem>> items = new HashMap<>();
   private final Vector<String> matchingItems = new Vector<>();
   private final Vector<IItemTreeCategory> subCategories = new Vector<>();
   private String name;
   private int order = -1;

   public InvTweaksItemTreeCategory(String name) {
      super();
      this.name = name != null ? name.toLowerCase() : null;
   }

   @Override
   public boolean contains(IItemTreeItem item) {
      List<IItemTreeItem> storedItems = this.items.get(item.getId());
      if (storedItems != null) {
         for (IItemTreeItem storedItem : storedItems) {
            if (storedItem.equals(item)) {
               return true;
            }
         }
      }

      for (IItemTreeCategory category : this.subCategories) {
         if (category.contains(item)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void addCategory(IItemTreeCategory category) {
      this.subCategories.add(category);
   }

   @Override
   public void addItem(IItemTreeItem item) {
      if (this.items.get(item.getId()) == null) {
         List<IItemTreeItem> itemList = new ArrayList<>();
         itemList.add(item);
         this.items.put(item.getId(), itemList);
      } else {
         this.items.get(item.getId()).add(item);
      }

      this.matchingItems.add(item.getName());
      if (this.order == -1 || this.order > item.getOrder()) {
         this.order = item.getOrder();
      }
   }

   @Override
   public int getCategoryOrder() {
      if (this.order != -1) {
         return this.order;
      } else {
         for (IItemTreeCategory category : this.subCategories) {
            int order = category.getCategoryOrder();
            if (order != -1) {
               return order;
            }
         }

         return -1;
      }
   }

   @Override
   public int findCategoryOrder(String keyword) {
      if (keyword.equals(this.name)) {
         return this.getCategoryOrder();
      } else {
         for (IItemTreeCategory category : this.subCategories) {
            int result = category.findCategoryOrder(keyword);
            if (result != -1) {
               return result;
            }
         }

         return -1;
      }
   }

   @Override
   public int findKeywordDepth(String keyword) {
      if (this.name.equals(keyword)) {
         return 0;
      } else if (this.matchingItems.contains(keyword)) {
         return 1;
      } else {
         for (IItemTreeCategory category : this.subCategories) {
            int result = category.findKeywordDepth(keyword);
            if (result != -1) {
               return result + 1;
            }
         }

         return -1;
      }
   }

   @Override
   public Collection<IItemTreeCategory> getSubCategories() {
      return this.subCategories;
   }

   @Override
   public Collection<List<IItemTreeItem>> getItems() {
      return this.items.values();
   }

   @Override
   public String getName() {
      return this.name;
   }

   @Override
   public String toString() {
      return this.name + " (" + this.subCategories.size() + " cats, " + this.items.size() + " items)";
   }
}
