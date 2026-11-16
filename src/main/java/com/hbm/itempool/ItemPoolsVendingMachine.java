package com.hbm.itempool;

import com.hbm.items.ModItems;
import com.hbm.items.food.ItemConserve;
import com.hbm.lib.HbmChestContents;
import net.minecraft.util.WeightedRandomChestContent;

public class ItemPoolsVendingMachine {
   public static final String POOL_SODA = "POOL_SODA";
   public static final String POOL_SNACKS = "POOL_SNACKS";

   public static void init() {
      new ItemPool("POOL_SODA") {
         {
            this.pool = new WeightedRandomChestContent[]{
               HbmChestContents.weighted(ModItems.bottle_nuka, 0, 1, 1, 10),
               HbmChestContents.weighted(ModItems.bottle_cherry, 0, 1, 1, 5),
               HbmChestContents.weighted(ModItems.bottle_quantum, 0, 1, 1, 1),
               HbmChestContents.weighted(ModItems.can_bepis, 0, 1, 1, 10),
               HbmChestContents.weighted(ModItems.can_luna, 0, 1, 1, 10),
               HbmChestContents.weighted(ModItems.can_mug, 0, 1, 1, 10),
               HbmChestContents.weighted(ModItems.can_breen, 0, 1, 1, 1)
            };
         }
      };
      new ItemPool("POOL_SNACKS") {
         {
            this.pool = new WeightedRandomChestContent[]{
               HbmChestContents.weighted(ModItems.definitelyfood, 0, 1, 1, 10),
               HbmChestContents.weighted(ModItems.canned_conserve, ItemConserve.EnumFoodType.BEEF.ordinal(), 1, 1, 5),
               HbmChestContents.weighted(ModItems.canned_conserve, ItemConserve.EnumFoodType.TUBE.ordinal(), 1, 1, 5),
               HbmChestContents.weighted(ModItems.twinkie, 0, 1, 1, 10),
               HbmChestContents.weighted(ModItems.chocolate, 0, 1, 1, 10)
            };
         }
      };
   }
}
