package com.hbm.util;

import com.hbm.interfaces.NotableComments;
import cpw.mods.fml.relauncher.ReflectionHelper;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatCrafting;
import net.minecraft.stats.StatList;
import net.minecraft.util.ChatComponentTranslation;

@NotableComments
public class StatHelper {
   public static Map publicReferenceToOneshotStatListPleaseAllPointAndLaugh;

   public static void resetStatShitFuck() {
      publicReferenceToOneshotStatListPleaseAllPointAndLaugh = (Map)ReflectionHelper.getPrivateValue(
         StatList.class, null, new String[]{"field_75942_a", "oneShotStats"}
      );

      for (int i = 0; i < StatList.objectCraftStats.length; i++) {
         StatList.objectCraftStats[i] = null;
      }

      for (int i = 0; i < StatList.mineBlockStatArray.length; i++) {
         StatList.mineBlockStatArray[i] = null;
      }

      for (int i = 0; i < StatList.objectUseStats.length; i++) {
         StatList.objectUseStats[i] = null;
      }

      for (int i = 0; i < StatList.objectBreakStats.length; i++) {
         StatList.objectBreakStats[i] = null;
      }

      StatList.objectMineStats.clear();
      StatList.itemStats.clear();

      try {
         initCraftItemStats();
         initBlockMineStats();
         initItemUseStats();
         initItemBreakStats();
      } catch (Throwable var1) {
      }
   }

   private static void initCraftItemStats() {
      for (Item item : (Iterable<Item>)(Iterable<?>) Item.itemRegistry) {
         if (item != null) {
            int i = Item.getIdFromItem(item);

            try {
               StatList.objectCraftStats[i] = registerStat(
                  new StatCrafting(
                     "stat.craftItem." + i, new ChatComponentTranslation("stat.craftItem", new Object[]{new ItemStack(item).func_151000_E()}), item
                  )
               );
            } catch (Throwable var4) {
            }
         }
      }

      replaceAllSimilarBlocks(StatList.objectCraftStats);
   }

   private static void initBlockMineStats() {
      for (Block block : (Iterable<Block>)(Iterable<?>) Block.blockRegistry) {
         if (Item.getItemFromBlock(block) != null) {
            int i = Block.getIdFromBlock(block);

            try {
               if (block.getEnableStats()) {
                  StatList.mineBlockStatArray[i] = registerStat(
                     new StatCrafting(
                        "stat.mineBlock." + i,
                        new ChatComponentTranslation("stat.mineBlock", new Object[]{new ItemStack(block).func_151000_E()}),
                        Item.getItemFromBlock(block)
                     )
                  );
                  StatList.objectMineStats.add((StatCrafting)StatList.mineBlockStatArray[i]);
               }
            } catch (Throwable var4) {
            }
         }
      }

      replaceAllSimilarBlocks(StatList.mineBlockStatArray);
   }

   private static void initItemUseStats() {
      for (Item item : (Iterable<Item>)(Iterable<?>) Item.itemRegistry) {
         if (item != null) {
            int i = Item.getIdFromItem(item);

            try {
               StatList.objectUseStats[i] = registerStat(
                  new StatCrafting("stat.useItem." + i, new ChatComponentTranslation("stat.useItem", new Object[]{new ItemStack(item).func_151000_E()}), item)
               );
               if (!(item instanceof ItemBlock)) {
                  StatList.itemStats.add((StatCrafting)StatList.objectUseStats[i]);
               }
            } catch (Throwable var4) {
            }
         }
      }

      replaceAllSimilarBlocks(StatList.objectUseStats);
   }

   private static void initItemBreakStats() {
      for (Item item : (Iterable<Item>)(Iterable<?>) Item.itemRegistry) {
         if (item != null) {
            int i = Item.getIdFromItem(item);

            try {
               if (item.isDamageable()) {
                  StatList.objectBreakStats[i] = registerStat(
                     new StatCrafting(
                        "stat.breakItem." + i, new ChatComponentTranslation("stat.breakItem", new Object[]{new ItemStack(item).func_151000_E()}), item
                     )
                  );
               }
            } catch (Throwable var4) {
            }
         }
      }

      replaceAllSimilarBlocks(StatList.objectBreakStats);
   }

   private static void replaceAllSimilarBlocks(StatBase[] stats) {
      func_151180_a(stats, Blocks.water, Blocks.flowing_water);
      func_151180_a(stats, Blocks.lava, Blocks.flowing_lava);
      func_151180_a(stats, Blocks.lit_pumpkin, Blocks.pumpkin);
      func_151180_a(stats, Blocks.lit_furnace, Blocks.furnace);
      func_151180_a(stats, Blocks.lit_redstone_ore, Blocks.redstone_ore);
      func_151180_a(stats, Blocks.powered_repeater, Blocks.unpowered_repeater);
      func_151180_a(stats, Blocks.powered_comparator, Blocks.unpowered_comparator);
      func_151180_a(stats, Blocks.redstone_torch, Blocks.unlit_redstone_torch);
      func_151180_a(stats, Blocks.lit_redstone_lamp, Blocks.redstone_lamp);
      func_151180_a(stats, Blocks.red_mushroom, Blocks.brown_mushroom);
      func_151180_a(stats, Blocks.double_stone_slab, Blocks.stone_slab);
      func_151180_a(stats, Blocks.double_wooden_slab, Blocks.wooden_slab);
      func_151180_a(stats, Blocks.grass, Blocks.dirt);
      func_151180_a(stats, Blocks.farmland, Blocks.dirt);
   }

   private static void func_151180_a(StatBase[] stats, Block block, Block similarBlock) {
      int i = Block.getIdFromBlock(block);
      int j = Block.getIdFromBlock(similarBlock);
      if (stats[i] != null && stats[j] == null) {
         stats[j] = stats[i];
      } else {
         StatList.allStats.remove(stats[i]);
         StatList.objectMineStats.remove(stats[i]);
         StatList.generalStats.remove(stats[i]);
         stats[i] = stats[j];
      }
   }

   private static StatBase registerStat(StatBase stat) {
      if (publicReferenceToOneshotStatListPleaseAllPointAndLaugh.containsKey(stat.statId)) {
         publicReferenceToOneshotStatListPleaseAllPointAndLaugh.remove(stat.statId);
      }

      StatList.allStats.add(stat);
      publicReferenceToOneshotStatListPleaseAllPointAndLaugh.put(stat.statId, stat);
      return stat;
   }
}
