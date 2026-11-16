package com.hbm.items.machine;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public class ItemStamp extends Item {
   protected ItemStamp.StampType type;
   public static final HashMap<ItemStamp.StampType, List<ItemStack>> stamps = new HashMap<>();

   public ItemStamp(int dura, ItemStamp.StampType type) {
      this.setMaxDamage(dura);
      this.type = type;
      if (type != null) {
         this.addStampToList(this, 0, type);
      }
   }

   protected void addStampToList(Item item, int meta, ItemStamp.StampType type) {
      List<ItemStack> list = stamps.get(type);
      if (list == null) {
         list = new ArrayList<>();
      }

      ItemStack stack = new ItemStack(item, 1, meta);
      list.add(stack);
      stamps.put(type, list);
   }

   public ItemStamp.StampType getStampType(Item item, int meta) {
      return this.type;
   }

   public static enum StampType {
      FLAT,
      PLATE,
      WIRE,
      CIRCUIT,
      C357,
      C44,
      C50,
      C9,
      PRINTING1,
      PRINTING2,
      PRINTING3,
      PRINTING4,
      PRINTING5,
      PRINTING6,
      PRINTING7,
      PRINTING8;
   }
}
