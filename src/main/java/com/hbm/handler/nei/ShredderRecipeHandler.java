package com.hbm.handler.nei;

import codechicken.nei.NEIServerUtils;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import codechicken.nei.recipe.TemplateRecipeHandler.CachedRecipe;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRect;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRectHandler;
import com.hbm.blocks.ModBlocks;
import com.hbm.handler.imc.ICompatNHNEI;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.gui.GUIMachineShredder;
import com.hbm.inventory.recipes.ShredderRecipes;
import com.hbm.items.ModItems;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;

public class ShredderRecipeHandler extends TemplateRecipeHandler implements ICompatNHNEI {
   public static ArrayList<ShredderRecipeHandler.Fuel> fuels;
   public LinkedList<RecipeTransferRect> transferRectsRec = new LinkedList<>();
   public LinkedList<RecipeTransferRect> transferRectsGui = new LinkedList<>();
   public LinkedList<Class<? extends GuiContainer>> guiRec = new LinkedList<>();
   public LinkedList<Class<? extends GuiContainer>> guiGui = new LinkedList<>();

   @Override
   public ItemStack[] getMachinesForRecipe() {
      return new ItemStack[]{new ItemStack(ModBlocks.machine_shredder)};
   }

   @Override
   public String getRecipeID() {
      return "ntmRadiolysis";
   }

   public String getRecipeName() {
      return "Shredder";
   }

   public String getGuiTexture() {
      return "hbm:textures/gui/nei/gui_nei_shredder.png";
   }

   public void loadCraftingRecipes(String outputId, Object... results) {
      if (outputId.equals("shredding") && this.getClass() == ShredderRecipeHandler.class) {
         Map<Object, Object> recipes = ShredderRecipes.getShredderRecipes();

         for (Entry<Object, Object> recipe : recipes.entrySet()) {
            this.arecipes.add(new ShredderRecipeHandler.SmeltingSet(((RecipesCommon.ComparableStack)recipe.getKey()).toStack(), (ItemStack)recipe.getValue()));
         }
      } else {
         super.loadCraftingRecipes(outputId, results);
      }
   }

   public void loadCraftingRecipes(ItemStack result) {
      Map<Object, Object> recipes = ShredderRecipes.getShredderRecipes();

      for (Entry<Object, Object> recipe : recipes.entrySet()) {
         if (NEIServerUtils.areStacksSameType((ItemStack)recipe.getValue(), result)) {
            this.arecipes.add(new ShredderRecipeHandler.SmeltingSet(((RecipesCommon.ComparableStack)recipe.getKey()).toStack(), (ItemStack)recipe.getValue()));
         }
      }
   }

   public void loadUsageRecipes(String inputId, Object... ingredients) {
      if (inputId.equals("shredding") && this.getClass() == ShredderRecipeHandler.class) {
         this.loadCraftingRecipes("shredding");
      } else {
         super.loadUsageRecipes(inputId, ingredients);
      }
   }

   public void loadUsageRecipes(ItemStack ingredient) {
      Map<Object, Object> recipes = ShredderRecipes.getShredderRecipes();

      for (Entry<Object, Object> recipe : recipes.entrySet()) {
         if (NEIServerUtils.areStacksSameTypeCrafting(ingredient, ((RecipesCommon.ComparableStack)recipe.getKey()).toStack())) {
            this.arecipes.add(new ShredderRecipeHandler.SmeltingSet(((RecipesCommon.ComparableStack)recipe.getKey()).toStack(), (ItemStack)recipe.getValue()));
         }
      }
   }

   public Class<? extends GuiContainer> getGuiClass() {
      return null;
   }

   public void loadTransferRects() {
      this.transferRectsGui = new LinkedList<>();
      this.guiGui = new LinkedList<>();
      this.transferRects.add(new RecipeTransferRect(new Rectangle(80, 23, 24, 18), "shredding", new Object[0]));
      this.transferRectsGui.add(new RecipeTransferRect(new Rectangle(60, 78, 34, 18), "shredding", new Object[0]));
      this.guiGui.add(GUIMachineShredder.class);
      RecipeTransferRectHandler.registerRectsToGuis(this.getRecipeTransferRectGuis(), this.transferRects);
      RecipeTransferRectHandler.registerRectsToGuis(this.guiGui, this.transferRectsGui);
   }

   public void drawExtras(int recipe) {
      this.drawProgressBar(3, 6, 36, 86, 16, 52, 480, 7);
      this.drawProgressBar(80, 23, 100, 118, 24, 16, 48, 0);
   }

   public TemplateRecipeHandler newInstance() {
      if (fuels == null || fuels.isEmpty()) {
         fuels = new ArrayList<>();
      }

      for (ItemStack i : getBlades()) {
         fuels.add(new ShredderRecipeHandler.Fuel(i));
      }

      return super.newInstance();
   }

   public static ArrayList<ItemStack> getBlades() {
      ArrayList<ItemStack> fuels = new ArrayList<>();
      fuels.add(new ItemStack(ModItems.blades_steel));
      fuels.add(new ItemStack(ModItems.blades_titanium));
      fuels.add(new ItemStack(ModItems.blades_desh));
      return fuels;
   }

   public static class Fuel {
      public PositionedStack stack0;
      public PositionedStack stack1;

      public Fuel(ItemStack ingred) {
         this.stack0 = new PositionedStack(ingred, 84, 6, false);
         this.stack1 = new PositionedStack(ingred, 84, 42, false);
      }
   }

   public class SmeltingSet extends CachedRecipe {
      PositionedStack input;
      PositionedStack result;

      public SmeltingSet(ItemStack input, ItemStack result) {
         super();
         input.stackSize = 1;
         this.input = new PositionedStack(input, 39, 24);
         this.result = new PositionedStack(result, 129, 24);
      }

      public List<PositionedStack> getIngredients() {
         return this.getCycledIngredients(ShredderRecipeHandler.this.cycleticks / 48, Arrays.asList(this.input));
      }

      public List<PositionedStack> getOtherStacks() {
         List<PositionedStack> stacks = new ArrayList<>();
         stacks.add(ShredderRecipeHandler.fuels.get(ShredderRecipeHandler.this.cycleticks / 24 % ShredderRecipeHandler.fuels.size()).stack0);
         stacks.add(ShredderRecipeHandler.fuels.get(ShredderRecipeHandler.this.cycleticks / 24 % ShredderRecipeHandler.fuels.size()).stack1);
         return stacks;
      }

      public PositionedStack getResult() {
         return this.result;
      }
   }
}
