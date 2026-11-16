package com.hbm.lib;

import com.hbm.items.special.ItemBookLore;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.WeightedRandomChestContent;

public class HbmChestContents {
   public static WeightedRandomChestContent weighted(Item item, int meta, int min, int max, int weight) {
      return new WeightedRandomChestContent(item, meta, Math.min(min, max), Math.max(min, max), weight);
   }

   public static WeightedRandomChestContent weighted(Block block, int meta, int min, int max, int weight) {
      return new WeightedRandomChestContent(Item.getItemFromBlock(block), meta, Math.min(min, max), Math.max(min, max), weight);
   }

   public static WeightedRandomChestContent weighted(ItemStack item, int min, int max, int weight) {
      return new WeightedRandomChestContent(item, Math.min(min, max), Math.max(min, max), weight);
   }

   public static ItemStack generateOfficeBook(Random rand) {
      String key;
      int pages;
      switch (rand.nextInt(5)) {
         case 0:
            key = "resignation_note";
            pages = 3;
            break;
         case 1:
            key = "memo_stocks";
            pages = 1;
            break;
         case 2:
            key = "memo_schrab_gsa";
            pages = 2;
            break;
         case 3:
            key = "memo_schrab_rd";
            pages = 4;
            break;
         case 4:
            key = "memo_schrab_nuke";
            pages = 3;
            break;
         default:
            return null;
      }

      return ItemBookLore.createBook(key, pages, 7063807, 657930);
   }

   public static ItemStack generateLabBook(Random rand) {
      String key;
      int pages;
      switch (rand.nextInt(5)) {
         case 0:
            key = "bf_bomb_1";
            pages = 4;
            break;
         case 1:
            key = "bf_bomb_2";
            pages = 6;
            break;
         case 2:
            key = "bf_bomb_3";
            pages = 6;
            break;
         case 3:
            key = "bf_bomb_4";
            pages = 5;
            break;
         case 4:
            key = "bf_bomb_5";
            pages = 9;
            break;
         default:
            return null;
      }

      return ItemBookLore.createBook(key, pages, 1973790, 4647492);
   }
}
