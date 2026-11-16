package com.hbm.handler.nei;

import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import codechicken.nei.recipe.TemplateRecipeHandler.CachedRecipe;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRect;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRectHandler;
import com.hbm.blocks.ModBlocks;
import com.hbm.handler.imc.ICompatNHNEI;
import com.hbm.inventory.gui.GUIRadiolysis;
import com.hbm.inventory.recipes.RadiolysisRecipes;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;

public class RadiolysisRecipeHandler extends TemplateRecipeHandler implements ICompatNHNEI {
   public LinkedList<RecipeTransferRect> transferRectsRec = new LinkedList<>();
   public LinkedList<RecipeTransferRect> transferRectsGui = new LinkedList<>();
   public LinkedList<Class<? extends GuiContainer>> guiRec = new LinkedList<>();
   public LinkedList<Class<? extends GuiContainer>> guiGui = new LinkedList<>();

   @Override
   public ItemStack[] getMachinesForRecipe() {
      return new ItemStack[]{new ItemStack(ModBlocks.machine_radiolysis)};
   }

   @Override
   public String getRecipeID() {
      return "ntmRadiolysis";
   }

   public String getRecipeName() {
      return "Radiolysis";
   }

   public String getGuiTexture() {
      return "hbm:textures/gui/nei/gui_nei_radiolysis.png";
   }

   public void loadCraftingRecipes(String outputId, Object... results) {
      if (outputId.equals("ntmRadiolysis")) {
         HashMap<Object, Object[]> recipes = (HashMap<Object, Object[]>)RadiolysisRecipes.getRecipesForNEI();

         for (Entry<Object, Object[]> recipe : recipes.entrySet()) {
            this.arecipes
               .add(new RadiolysisRecipeHandler.RecipeSet((ItemStack)recipe.getKey(), (ItemStack)recipe.getValue()[0], (ItemStack)recipe.getValue()[1]));
         }
      } else {
         super.loadCraftingRecipes(outputId, results);
      }
   }

   public void loadCraftingRecipes(ItemStack result) {
      HashMap<Object, Object[]> recipes = (HashMap<Object, Object[]>)RadiolysisRecipes.getRecipesForNEI();

      for (Entry<Object, Object[]> recipe : recipes.entrySet()) {
         if (this.compareFluidStacks((ItemStack)recipe.getValue()[0], result) || this.compareFluidStacks((ItemStack)recipe.getValue()[1], result)) {
            this.arecipes
               .add(new RadiolysisRecipeHandler.RecipeSet((ItemStack)recipe.getKey(), (ItemStack)recipe.getValue()[0], (ItemStack)recipe.getValue()[1]));
         }
      }
   }

   public void loadUsageRecipes(String inputId, Object... ingredients) {
      if (inputId.equals("ntmRadiolysis")) {
         this.loadCraftingRecipes("ntmRadiolysis");
      } else {
         super.loadUsageRecipes(inputId, ingredients);
      }
   }

   public void loadUsageRecipes(ItemStack ingredient) {
      HashMap<Object, Object[]> recipes = (HashMap<Object, Object[]>)RadiolysisRecipes.getRecipesForNEI();

      for (Entry<Object, Object[]> recipe : recipes.entrySet()) {
         if (this.compareFluidStacks((ItemStack)recipe.getKey(), ingredient)) {
            this.arecipes
               .add(new RadiolysisRecipeHandler.RecipeSet((ItemStack)recipe.getKey(), (ItemStack)recipe.getValue()[0], (ItemStack)recipe.getValue()[1]));
         }
      }
   }

   private boolean compareFluidStacks(ItemStack sta1, ItemStack sta2) {
      return sta1.getItem() == sta2.getItem() && sta1.getItemDamage() == sta2.getItemDamage();
   }

   public void drawExtras(int recipe) {
      this.drawProgressBar(52, 19, 5, 87, 64, 28, 60, 0);
   }

   public void loadTransferRects() {
      this.transferRectsGui = new LinkedList<>();
      this.guiGui = new LinkedList<>();
      this.transferRects.add(new RecipeTransferRect(new Rectangle(52, 19, 64, 27), "ntmRadiolysis", new Object[0]));
      this.transferRectsGui.add(new RecipeTransferRect(new Rectangle(66, 25, 25, 14), "ntmRadiolysis", new Object[0]));
      this.guiGui.add(GUIRadiolysis.class);
      RecipeTransferRectHandler.registerRectsToGuis(this.getRecipeTransferRectGuis(), this.transferRects);
      RecipeTransferRectHandler.registerRectsToGuis(this.guiGui, this.transferRectsGui);
   }

   public class RecipeSet extends CachedRecipe {
      PositionedStack input;
      PositionedStack output1;
      PositionedStack output2;

      public RecipeSet(ItemStack input, ItemStack output1, ItemStack output2) {
         super();
         input.stackSize = 1;
         this.input = new PositionedStack(input, 34, 25);
         this.output1 = new PositionedStack(output1, 118, 16);
         this.output2 = new PositionedStack(output2, 118, 34);
      }

      public List<PositionedStack> getIngredients() {
         return this.getCycledIngredients(RadiolysisRecipeHandler.this.cycleticks / 20, Arrays.asList(this.input));
      }

      public PositionedStack getResult() {
         return this.output1;
      }

      public List<PositionedStack> getOtherStacks() {
         List<PositionedStack> stacks = new ArrayList<>();
         stacks.add(this.output2);
         return stacks;
      }
   }
}
