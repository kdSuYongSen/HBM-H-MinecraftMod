package com.hbm.inventory.recipes;

import com.hbm.inventory.OreDictManager;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.recipes.loader.GenericRecipe;
import com.hbm.inventory.recipes.loader.GenericRecipes;
import com.hbm.items.ModItems;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

public class BlastFurnaceRecipesNT extends GenericRecipes<GenericRecipeNoPower> {
   public static final BlastFurnaceRecipesNT INSTANCE = new BlastFurnaceRecipesNT();

   @Override
   public int inputItemLimit() {
      return 2;
   }

   @Override
   public int inputFluidLimit() {
      return 0;
   }

   @Override
   public int outputItemLimit() {
      return 2;
   }

   @Override
   public int outputFluidLimit() {
      return 0;
   }

   public GenericRecipeNoPower instantiateRecipe(String name) {
      return new GenericRecipeNoPower(name);
   }

   @Override
   public void registerDefaults() {
      this.register(
         (GenericRecipeNoPower)new GenericRecipeNoPower("blast.steelFromIngot")
            .setDuration(800)
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.IRON.ingot(), 2), new RecipesCommon.OreDictStack("sand"))
            .outputItems(new ItemStack(ModItems.ingot_steel, 2), new ItemStack(ModItems.ingot_raw, 1, Mats.MAT_SLAG.id))
      );
      this.register(
         (GenericRecipeNoPower)new GenericRecipeNoPower("blast.steelFromDust")
            .setDuration(800)
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.IRON.dust(), 2), new RecipesCommon.OreDictStack("sand"))
            .outputItems(new ItemStack(ModItems.ingot_steel, 2), new ItemStack(ModItems.ingot_raw, 1, Mats.MAT_SLAG.id))
      );
      this.register(
         (GenericRecipeNoPower)new GenericRecipeNoPower("blast.steelFromOre")
            .setDuration(800)
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.IRON.ore()), new RecipesCommon.OreDictStack("sand"))
            .outputItems(new ItemStack(ModItems.ingot_steel, 2), new ItemStack(ModItems.ingot_raw, 2, Mats.MAT_SLAG.id))
      );
      this.register(
         (GenericRecipeNoPower)new GenericRecipeNoPower("blast.steelWithFlux")
            .setDuration(1200)
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.IRON.ore()), new RecipesCommon.ComparableStack(ModItems.powder_flux))
            .outputItems(new ItemStack(ModItems.ingot_steel, 3), new ItemStack(ModItems.ingot_raw, 2, Mats.MAT_SLAG.id))
      );
      this.register(
         (GenericRecipeNoPower)new GenericRecipeNoPower("blast.mingrade")
            .setDuration(400)
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.CU.ingot()), new RecipesCommon.OreDictStack(OreDictManager.REDSTONE.dust()))
            .outputItems(new ItemStack(ModItems.ingot_red_copper, 2))
      );
      this.register(
         (GenericRecipeNoPower)new GenericRecipeNoPower("blast.mingradeDust")
            .setDuration(400)
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.CU.dust()), new RecipesCommon.OreDictStack(OreDictManager.REDSTONE.dust()))
            .outputItems(new ItemStack(ModItems.ingot_red_copper, 2))
      );
      this.register(
         (GenericRecipeNoPower)new GenericRecipeNoPower("blast.mingradeIngot")
            .setDuration(400)
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.CU.ingot()), new RecipesCommon.OreDictStack(OreDictManager.REDSTONE.ingot()))
            .outputItems(new ItemStack(ModItems.ingot_red_copper, 2))
      );
      this.register(
         (GenericRecipeNoPower)new GenericRecipeNoPower("blast.mingradeCursed")
            .setDuration(400)
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.CU.dust()), new RecipesCommon.OreDictStack(OreDictManager.REDSTONE.ingot()))
            .outputItems(new ItemStack(ModItems.ingot_red_copper, 2))
      );
      this.register(
         (GenericRecipeNoPower)new GenericRecipeNoPower("blast.mingradeOre")
            .setDuration(1200)
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.CU.ore()), new RecipesCommon.OreDictStack(OreDictManager.REDSTONE.dust(), 6))
            .outputItems(new ItemStack(ModItems.ingot_red_copper, 6), new ItemStack(ModItems.ingot_raw, 1, Mats.MAT_SLAG.id))
      );
      this.register(
         (GenericRecipeNoPower)new GenericRecipeNoPower("blast.meteorSword")
            .setDuration(1200)
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.CO.ingot()), new RecipesCommon.ComparableStack(ModItems.meteorite_sword_hardened, 1))
            .outputItems(new ItemStack(ModItems.meteorite_sword_alloyed, 1))
      );
      this.register(
         (GenericRecipeNoPower)new GenericRecipeNoPower("blast.meteor")
            .setDuration(600)
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.CO.ingot()), new RecipesCommon.ComparableStack(ModItems.powder_meteorite, 1))
            .outputItems(new ItemStack(ModItems.ingot_meteorite, 1))
      );
      this.register(
         (GenericRecipeNoPower)new GenericRecipeNoPower("blast.starmetal")
            .setDuration(600)
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.BIGMT.ingot()), new RecipesCommon.ComparableStack(ModItems.ingot_meteorite, 1))
            .outputItems(new ItemStack(ModItems.ingot_starmetal, 1))
      );
      this.register(
         (GenericRecipeNoPower)new GenericRecipeNoPower("blast.paa")
            .setDuration(600)
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.GOLD.ingot()), new RecipesCommon.ComparableStack(ModItems.plate_mixed, 1))
            .outputItems(new ItemStack(ModItems.plate_paa, 1))
      );
      this.register(
         (GenericRecipeNoPower)new GenericRecipeNoPower("blast.firebrick")
            .setDuration(800)
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.AL.dust()), new RecipesCommon.ComparableStack(Items.clay_ball, 7))
            .outputItems(new ItemStack(ModItems.ingot_firebrick, 8))
      );
      this.register(
         (GenericRecipeNoPower)new GenericRecipeNoPower("blast.firebrickLimestone")
            .setDuration(800)
            .inputItems(new RecipesCommon.OreDictStack(OreDictManager.LIMESTONE.dust()), new RecipesCommon.ComparableStack(Items.clay_ball, 6))
            .outputItems(new ItemStack(ModItems.ingot_firebrick, 8))
      );
   }

   @Override
   public String getFileName() {
      return "hbmBlastFurnace.json";
   }

   public GenericRecipe getRecipe(ItemStack s0, ItemStack s1) {
      for (GenericRecipe recipe : this.recipeOrderedList) {
         if (recipe.inputItem.length == 1) {
            if (s0 != null && s1 == null && recipe.inputItem[0].matchesRecipe(s0, false)) {
               return recipe;
            }

            if (s0 == null && s1 != null && recipe.inputItem[0].matchesRecipe(s1, false)) {
               return recipe;
            }
         }

         if (recipe.inputItem.length == 2 && s0 != null && s1 != null) {
            if (recipe.inputItem[0].matchesRecipe(s0, true) && recipe.inputItem[1].matchesRecipe(s1, false)) {
               return recipe;
            }

            if (recipe.inputItem[1].matchesRecipe(s0, true) && recipe.inputItem[0].matchesRecipe(s1, false)) {
               return recipe;
            }
         }
      }

      return null;
   }
}
