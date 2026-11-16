package com.hbm.itempool;

import com.hbm.items.ModItems;
import com.hbm.lib.HbmChestContents;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandom;
import net.minecraft.util.WeightedRandomChestContent;

public class ItemPool {
   public static HashMap<String, ItemPool> pools = new HashMap<>();
   public String name;
   public WeightedRandomChestContent[] pool = new WeightedRandomChestContent[0];
   private List<WeightedRandomChestContent> buildingList = new ArrayList<>();
   private static WeightedRandomChestContent[] backupPool = new WeightedRandomChestContent[]{
      HbmChestContents.weighted(Items.bread, 0, 1, 3, 10),
      HbmChestContents.weighted(Items.stick, 0, 2, 5, 10),
      HbmChestContents.weighted(ModItems.scrap, 0, 1, 3, 10),
      HbmChestContents.weighted(ModItems.dust, 0, 2, 5, 5)
   };

   public static void initialize() {
      ItemPoolsLegacy.init();
      ItemPoolsComponent.init();
      ItemPoolsSingle.init();
      ItemPoolsRedRoom.init();
      ItemPoolsSatellite.init();
      ItemPoolsPile.init();
      ItemPoolsC130.init();
      ItemPoolsVendingMachine.init();
   }

   public ItemPool() {
   }

   public ItemPool(String name) {
      this.name = name;
      pools.put(name, this);
   }

   public ItemPool add(Item item, int meta, int min, int max, int weight) {
      this.buildingList.add(new WeightedRandomChestContent(item, meta, min, max, weight));
      return this;
   }

   public ItemPool add(Block block, int meta, int min, int max, int weight) {
      this.buildingList.add(new WeightedRandomChestContent(Item.getItemFromBlock(block), meta, min, max, weight));
      return this;
   }

   public ItemPool add(ItemStack item, int min, int max, int weight) {
      this.buildingList.add(new WeightedRandomChestContent(item, min, max, weight));
      return this;
   }

   public ItemPool build() {
      this.pool = new WeightedRandomChestContent[this.buildingList.size()];

      for (int i = 0; i < this.pool.length; i++) {
         this.pool[i] = this.buildingList.get(i);
      }

      this.buildingList.clear();
      return this;
   }

   public static WeightedRandomChestContent[] getPool(String name) {
      ItemPool pool = pools.get(name);
      return pool == null ? backupPool : pool.pool;
   }

   public static ItemStack getStack(String pool, Random rand) {
      return getStack(getPool(pool), rand);
   }

   public static ItemStack getStack(WeightedRandomChestContent[] pool, Random rand) {
      WeightedRandomChestContent weighted = (WeightedRandomChestContent)WeightedRandom.getRandomItem(rand, pool);
      ItemStack stack = weighted.theItemId.copy();
      stack.stackSize = weighted.theMinimumChanceToGenerateItem
         + rand.nextInt(weighted.theMaximumChanceToGenerateItem - weighted.theMinimumChanceToGenerateItem + 1);
      return stack;
   }
}
