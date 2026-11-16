package com.hbm.util;

import net.minecraft.util.WeightedRandom.Item;

public class WeightedRandomGeneric<T> extends Item {
   T item;

   public WeightedRandomGeneric(T o, int weight) {
      super(weight);
      this.item = o;
   }

   public T get() {
      return this.item;
   }
}
