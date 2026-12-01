package com.hbm.hashup.invtweaks;

import com.hbm.hashup.invtweaks.api.IItemTreeItem;
import org.apache.commons.lang3.ObjectUtils;

public class InvTweaksItemTreeItem implements IItemTreeItem {
   private String name;
   private String id;
   private int damage;
   private int order;

   public InvTweaksItemTreeItem(String name, String id, int damage, int order) {
      super();
      this.name = name;
      this.id = InvTweaksObfuscation.getNamespacedID(id);
      this.damage = damage;
      this.order = order;
   }

   @Override
   public String getName() {
      return this.name;
   }

   @Override
   public String getId() {
      return this.id;
   }

   @Override
   public int getDamage() {
      return this.damage;
   }

   @Override
   public int getOrder() {
      return this.order;
   }

   @Override
   public boolean equals(Object o) {
      if (o != null && o instanceof IItemTreeItem) {
         IItemTreeItem item = (IItemTreeItem)o;
         return ObjectUtils.equals(this.id, item.getId()) && (this.damage == 32767 || this.damage == item.getDamage());
      } else {
         return false;
      }
   }

   @Override
   public String toString() {
      return this.name;
   }

   public int compareTo(IItemTreeItem item) {
      return item.getOrder() - this.getOrder();
   }
}
