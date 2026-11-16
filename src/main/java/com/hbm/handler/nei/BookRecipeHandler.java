package com.hbm.handler.nei;

import codechicken.nei.NEIServerUtils;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import codechicken.nei.recipe.TemplateRecipeHandler.CachedRecipe;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRect;
import com.hbm.handler.imc.ICompatNHNEI;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.gui.GUIBook;
import com.hbm.inventory.recipes.MagicRecipes;
import com.hbm.items.ModItems;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;

public class BookRecipeHandler extends TemplateRecipeHandler implements ICompatNHNEI {
   @Override
   public ItemStack[] getMachinesForRecipe() {
      return new ItemStack[]{new ItemStack(ModItems.book_of_)};
   }

   @Override
   public String getRecipeID() {
      return "book_of_boxcars";
   }

   public String getRecipeName() {
      return "Black Book";
   }

   public String getGuiTexture() {
      return GUIBook.texture.toString();
   }

   public void loadCraftingRecipes(String outputId, Object... results) {
      if (outputId.equals("book_of_boxcars") && this.getClass() == BookRecipeHandler.class) {
         for (MagicRecipes.MagicRecipe recipe : MagicRecipes.getRecipes()) {
            List<Object> input = new ArrayList<>();

            for (RecipesCommon.AStack stack : recipe.in) {
               if (stack instanceof RecipesCommon.ComparableStack) {
                  input.add(((RecipesCommon.ComparableStack)stack).toStack());
               }

               if (stack instanceof RecipesCommon.OreDictStack) {
                  input.add(((RecipesCommon.OreDictStack)stack).toStacks());
               }
            }

            this.arecipes.add(new BookRecipeHandler.RecipeSet(input, recipe.out));
         }
      } else {
         super.loadCraftingRecipes(outputId, results);
      }
   }

   public void loadCraftingRecipes(ItemStack result) {
      for (MagicRecipes.MagicRecipe recipe : MagicRecipes.getRecipes()) {
         if (NEIServerUtils.areStacksSameTypeCrafting(recipe.out, result)) {
            List<Object> input = new ArrayList<>();

            for (RecipesCommon.AStack stack : recipe.in) {
               if (stack instanceof RecipesCommon.ComparableStack) {
                  input.add(((RecipesCommon.ComparableStack)stack).toStack());
               }

               if (stack instanceof RecipesCommon.OreDictStack) {
                  input.add(((RecipesCommon.OreDictStack)stack).toStacks());
               }
            }

            this.arecipes.add(new BookRecipeHandler.RecipeSet(input, recipe.out));
         }
      }
   }

   public void loadUsageRecipes(String inputId, Object... ingredients) {
      if (inputId.equals("book_of_boxcars") && this.getClass() == BookRecipeHandler.class) {
         this.loadCraftingRecipes("book_of_boxcars");
      } else {
         super.loadUsageRecipes(inputId, ingredients);
      }
   }

   public void loadUsageRecipes(ItemStack ingredient) {
      for (MagicRecipes.MagicRecipe recipe : MagicRecipes.getRecipes()) {
         for (RecipesCommon.AStack astack : recipe.in) {
            if (astack.matchesRecipe(ingredient, true)) {
               List<Object> input = new ArrayList<>();

               for (RecipesCommon.AStack stack : recipe.in) {
                  if (stack instanceof RecipesCommon.ComparableStack) {
                     input.add(((RecipesCommon.ComparableStack)stack).toStack());
                  }

                  if (stack instanceof RecipesCommon.OreDictStack) {
                     input.add(((RecipesCommon.OreDictStack)stack).toStacks());
                  }
               }

               this.arecipes.add(new BookRecipeHandler.RecipeSet(input, recipe.out));
               break;
            }
         }
      }
   }

   public void loadTransferRects() {
      this.transferRects.add(new RecipeTransferRect(new Rectangle(84, 23, 24, 18), "book_of_boxcars", new Object[0]));
   }

   public Class<? extends GuiContainer> getGuiClass() {
      return GUIBook.class;
   }

   public class RecipeSet extends CachedRecipe {
      List<PositionedStack> input = new ArrayList<>();
      PositionedStack result;

      public RecipeSet(List<Object> in, ItemStack result) {
         super();

         for (int i = 0; i < Math.min(in.size(), 4); i++) {
            this.input.add(new PositionedStack(in.get(i), 25 + i % 2 * 36, 6 + i / 2 * 36));
         }

         this.result = new PositionedStack(result, 119, 24);
      }

      public List<PositionedStack> getIngredients() {
         return this.getCycledIngredients(BookRecipeHandler.this.cycleticks / 48, this.input);
      }

      public PositionedStack getResult() {
         return this.result;
      }
   }
}
