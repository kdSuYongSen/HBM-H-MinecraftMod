package com.hbm.inventory.recipes;

import com.hbm.blocks.ModBlocks;
import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon;
import com.hbm.items.ModItems;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.ItemStack;

public class MagicRecipes {
   private static List<MagicRecipes.MagicRecipe> recipes = new ArrayList<>();

   public static ItemStack getRecipe(InventoryCrafting matrix) {
      List<RecipesCommon.ComparableStack> comps = new ArrayList<>();

      for (int i = 0; i < 4; i++) {
         if (matrix.getStackInSlot(i) != null) {
            comps.add(new RecipesCommon.ComparableStack(matrix.getStackInSlot(i)).makeSingular());
         }
      }

      for (MagicRecipes.MagicRecipe recipe : recipes) {
         if (recipe.matches(comps)) {
            return recipe.getResult();
         }
      }

      return null;
   }

   public static void register() {
      recipes.add(
         new MagicRecipes.MagicRecipe(
            new ItemStack(ModItems.ingot_u238m2),
            new RecipesCommon.ComparableStack(ModItems.ingot_u238m2, 1, 1),
            new RecipesCommon.ComparableStack(ModItems.ingot_u238m2, 1, 2),
            new RecipesCommon.ComparableStack(ModItems.ingot_u238m2, 1, 3)
         )
      );
      recipes.add(
         new MagicRecipes.MagicRecipe(
            new ItemStack(ModItems.rod_of_discord),
            new RecipesCommon.ComparableStack(Items.ender_pearl),
            new RecipesCommon.ComparableStack(Items.blaze_rod),
            new RecipesCommon.ComparableStack(ModItems.nugget_euphemium)
         )
      );
      recipes.add(
         new MagicRecipes.MagicRecipe(
            new ItemStack(ModItems.balefire_and_steel),
            new RecipesCommon.OreDictStack(OreDictManager.STEEL.ingot()),
            new RecipesCommon.ComparableStack(ModItems.egg_balefire_shard)
         )
      );
      recipes.add(
         new MagicRecipes.MagicRecipe(
            new ItemStack(ModItems.mysteryshovel),
            new RecipesCommon.ComparableStack(Items.iron_shovel),
            new RecipesCommon.ComparableStack(Items.bone),
            new RecipesCommon.ComparableStack(ModItems.ingot_starmetal),
            new RecipesCommon.ComparableStack(ModItems.ducttape)
         )
      );
      recipes.add(
         new MagicRecipes.MagicRecipe(
            new ItemStack(ModItems.ingot_electronium),
            new RecipesCommon.ComparableStack(ModItems.pellet_charged),
            new RecipesCommon.ComparableStack(ModItems.pellet_charged),
            new RecipesCommon.ComparableStack(ModItems.ingot_dineutronium),
            new RecipesCommon.ComparableStack(ModItems.ingot_dineutronium)
         )
      );
      recipes.add(
         new MagicRecipes.MagicRecipe(
            new ItemStack(ModItems.diamond_gavel),
            new RecipesCommon.ComparableStack(ModBlocks.gravel_diamond),
            new RecipesCommon.ComparableStack(ModBlocks.gravel_diamond),
            new RecipesCommon.ComparableStack(ModBlocks.gravel_diamond),
            new RecipesCommon.ComparableStack(ModItems.lead_gavel)
         )
      );
      recipes.add(
         new MagicRecipes.MagicRecipe(
            new ItemStack(ModItems.mese_gavel),
            new RecipesCommon.ComparableStack(ModItems.shimmer_handle),
            new RecipesCommon.ComparableStack(ModItems.powder_dineutronium),
            new RecipesCommon.ComparableStack(ModItems.blades_desh),
            new RecipesCommon.ComparableStack(ModItems.diamond_gavel)
         )
      );
   }

   public static List<MagicRecipes.MagicRecipe> getRecipes() {
      return recipes;
   }

   public static class MagicRecipe {
      public List<RecipesCommon.AStack> in;
      public ItemStack out;

      public MagicRecipe(ItemStack out, RecipesCommon.AStack... in) {
         this.out = out;
         this.in = Arrays.asList(in);
      }

      public boolean matches(List<RecipesCommon.ComparableStack> comps) {
         if (comps.size() != this.in.size()) {
            return false;
         } else {
            for (int i = 0; i < this.in.size(); i++) {
               if (!this.in.get(i).matchesRecipe(comps.get(i).toStack(), false)) {
                  return false;
               }
            }

            return true;
         }
      }

      public ItemStack getResult() {
         return this.out.copy();
      }
   }
}
