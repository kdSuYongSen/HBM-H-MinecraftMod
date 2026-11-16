package com.hbm.handler.indexing;

import com.hbm.inventory.RecipesCommon;
import com.hbm.util.Tuple;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import net.minecraft.item.ItemStack;

public class HbmMaterials {
   private static HashMap<RecipesCommon.AStack, List<Tuple.Pair<HbmMaterials.Mat, Double>>> map = new HashMap<>();

   public static void registerItem(RecipesCommon.AStack stack, Tuple.Pair<HbmMaterials.Mat, Double>... tuples) {
      List<Tuple.Pair<HbmMaterials.Mat, Double>> existing = map.get(stack);
      if (existing == null) {
         existing = new ArrayList<>();
      }

      existing.addAll(Arrays.asList(tuples));
      map.put(stack, existing);
   }

   public static void knockTuples(RecipesCommon.AStack stack) {
      map.remove(stack);
   }

   public static enum Mat {
      IRON,
      GOLD,
      STEEL;

      private ItemStack recyclesInto;

      public void setRecycling(ItemStack recyclesInto) {
         this.recyclesInto = recyclesInto;
      }

      public ItemStack getRecycling() {
         return this.recyclesInto.copy();
      }
   }
}
