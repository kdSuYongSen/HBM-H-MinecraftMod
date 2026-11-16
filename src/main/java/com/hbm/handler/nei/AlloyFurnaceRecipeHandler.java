package com.hbm.handler.nei;

import codechicken.nei.NEIServerUtils;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import codechicken.nei.recipe.TemplateRecipeHandler.CachedRecipe;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRect;
import com.hbm.blocks.ModBlocks;
import com.hbm.handler.imc.ICompatNHNEI;
import com.hbm.inventory.gui.GUIDiFurnace;
import com.hbm.inventory.recipes.BlastFurnaceRecipes;
import com.hbm.inventory.recipes.MachineRecipes;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;

public class AlloyFurnaceRecipeHandler extends TemplateRecipeHandler implements ICompatNHNEI {
   public static ArrayList<AlloyFurnaceRecipeHandler.Fuel> fuels;

   @Override
   public ItemStack[] getMachinesForRecipe() {
      return new ItemStack[]{new ItemStack(ModBlocks.machine_difurnace_off), new ItemStack(ModBlocks.machine_difurnace_rtg_off)};
   }

   @Override
   public String getRecipeID() {
      return "alloysmelting";
   }

   public String getRecipeName() {
      return "Blast Furnace";
   }

   public String getGuiTexture() {
      return GUIDiFurnace.texture.toString();
   }

   public void loadCraftingRecipes(String outputId, Object... results) {
      if (outputId.equals("alloysmelting") && this.getClass() == AlloyFurnaceRecipeHandler.class) {
         Map<List<ItemStack>[], ItemStack> recipes = BlastFurnaceRecipes.getRecipesForNEI();

         for (Entry<List<ItemStack>[], ItemStack> recipe : recipes.entrySet()) {
            this.arecipes.add(new AlloyFurnaceRecipeHandler.SmeltingSet(recipe.getKey()[0], recipe.getKey()[1], recipe.getValue()));
         }
      } else {
         super.loadCraftingRecipes(outputId, results);
      }
   }

   public void loadCraftingRecipes(ItemStack result) {
      Map<List<ItemStack>[], ItemStack> recipes = BlastFurnaceRecipes.getRecipesForNEI();

      for (Entry<List<ItemStack>[], ItemStack> recipe : recipes.entrySet()) {
         if (NEIServerUtils.areStacksSameType(recipe.getValue(), result)) {
            this.arecipes.add(new AlloyFurnaceRecipeHandler.SmeltingSet(recipe.getKey()[0], recipe.getKey()[1], recipe.getValue()));
         }
      }
   }

   public void loadUsageRecipes(String inputId, Object... ingredients) {
      if (inputId.equals("alloysmelting") && this.getClass() == AlloyFurnaceRecipeHandler.class) {
         this.loadCraftingRecipes("alloysmelting");
      } else {
         super.loadUsageRecipes(inputId, ingredients);
      }
   }

   public void loadUsageRecipes(ItemStack ingredient) {
      Map<List<ItemStack>[], ItemStack> recipes = BlastFurnaceRecipes.getRecipesForNEI();

      for (Entry<List<ItemStack>[], ItemStack> recipe : recipes.entrySet()) {
         List<ItemStack> combined = new ArrayList<>();
         combined.addAll(recipe.getKey()[0]);
         combined.addAll(recipe.getKey()[1]);

         for (ItemStack combinedStack : combined) {
            if (NEIServerUtils.areStacksSameType(ingredient, combinedStack) || NEIServerUtils.areStacksSameType(ingredient, combinedStack)) {
               this.arecipes.add(new AlloyFurnaceRecipeHandler.SmeltingSet(recipe.getKey()[0], recipe.getKey()[1], recipe.getValue()));
            }
         }
      }
   }

   public Class<? extends GuiContainer> getGuiClass() {
      return GUIDiFurnace.class;
   }

   public void loadTransferRects() {
      this.transferRects.add(new RecipeTransferRect(new Rectangle(96, 25, 24, 18), "alloysmelting", new Object[0]));
   }

   public void drawExtras(int recipe) {
      this.drawProgressBar(57, 26, 176, 0, 14, 14, 48, 7);
      this.drawProgressBar(96, 24, 176, 14, 24, 16, 48, 0);
      this.drawProgressBar(39, 7, 201, 0, 16, 52, 480, 7);
   }

   public TemplateRecipeHandler newInstance() {
      if (fuels == null || fuels.isEmpty()) {
         fuels = new ArrayList<>();
      }

      for (ItemStack i : MachineRecipes.instance().getAlloyFuels()) {
         fuels.add(new AlloyFurnaceRecipeHandler.Fuel(i));
      }

      return super.newInstance();
   }

   public static class Fuel {
      public PositionedStack stack;

      public Fuel(ItemStack ingred) {
         this.stack = new PositionedStack(ingred, 3, 25, false);
      }
   }

   public class SmeltingSet extends CachedRecipe {
      PositionedStack input1;
      PositionedStack input2;
      PositionedStack result;

      public SmeltingSet(List<ItemStack> list, List<ItemStack> list2, ItemStack result) {
         super();
         this.input1 = new PositionedStack(list, 75, 7);
         this.input2 = new PositionedStack(list2, 75, 43);
         this.result = new PositionedStack(result, 129, 25);
      }

      public List<PositionedStack> getIngredients() {
         return this.getCycledIngredients(AlloyFurnaceRecipeHandler.this.cycleticks / 20, Arrays.asList(this.input1, this.input2));
      }

      public PositionedStack getOtherStack() {
         return AlloyFurnaceRecipeHandler.fuels.get(AlloyFurnaceRecipeHandler.this.cycleticks / 20 % AlloyFurnaceRecipeHandler.fuels.size()).stack;
      }

      public PositionedStack getResult() {
         return this.result;
      }
   }
}
