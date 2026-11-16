package com.hbm.handler.nei;

import codechicken.nei.NEIServerUtils;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import codechicken.nei.recipe.TemplateRecipeHandler.CachedRecipe;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRect;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRectHandler;
import com.hbm.blocks.ModBlocks;
import com.hbm.handler.imc.ICompatNHNEI;
import com.hbm.inventory.gui.GUIMachineCyclotron;
import com.hbm.inventory.recipes.CyclotronRecipes;
import java.awt.Rectangle;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;

public class CyclotronRecipeHandler extends TemplateRecipeHandler implements ICompatNHNEI {
   public LinkedList<RecipeTransferRect> transferRectsRec = new LinkedList<>();
   public LinkedList<RecipeTransferRect> transferRectsGui = new LinkedList<>();
   public LinkedList<Class<? extends GuiContainer>> guiRec = new LinkedList<>();
   public LinkedList<Class<? extends GuiContainer>> guiGui = new LinkedList<>();

   @Override
   public ItemStack[] getMachinesForRecipe() {
      return new ItemStack[]{new ItemStack(ModBlocks.machine_cyclotron)};
   }

   @Override
   public String getRecipeID() {
      return "cyclotronProcessing";
   }

   public String getRecipeName() {
      return "Cyclotron";
   }

   public String getGuiTexture() {
      return "hbm:textures/gui/nei/gui_nei_cyclotron.png";
   }

   public void loadCraftingRecipes(String outputId, Object... results) {
      if (outputId.equals("cyclotronProcessing") && this.getClass() == CyclotronRecipeHandler.class) {
         Map<Object[], Object> recipes = CyclotronRecipes.getRecipes();

         for (Entry<Object[], Object> recipe : recipes.entrySet()) {
            this.arecipes
               .add(new CyclotronRecipeHandler.SmeltingSet((ItemStack)recipe.getKey()[0], (ItemStack)recipe.getKey()[1], (ItemStack)recipe.getValue()));
         }
      } else {
         super.loadCraftingRecipes(outputId, results);
      }
   }

   public void loadCraftingRecipes(ItemStack result) {
      Map<Object[], Object> recipes = CyclotronRecipes.getRecipes();

      for (Entry<Object[], Object> recipe : recipes.entrySet()) {
         if (NEIServerUtils.areStacksSameType((ItemStack)recipe.getValue(), result)) {
            this.arecipes
               .add(new CyclotronRecipeHandler.SmeltingSet((ItemStack)recipe.getKey()[0], (ItemStack)recipe.getKey()[1], (ItemStack)recipe.getValue()));
         }
      }
   }

   public void loadUsageRecipes(String inputId, Object... ingredients) {
      if (inputId.equals("cyclotronProcessing") && this.getClass() == CyclotronRecipeHandler.class) {
         this.loadCraftingRecipes("cyclotronProcessing");
      } else {
         super.loadUsageRecipes(inputId, ingredients);
      }
   }

   public void loadUsageRecipes(ItemStack ingredient) {
      Map<Object[], Object> recipes = CyclotronRecipes.getRecipes();

      for (Entry<Object[], Object> recipe : recipes.entrySet()) {
         if (NEIServerUtils.areStacksSameType(ingredient, (ItemStack)recipe.getKey()[0])
            || NEIServerUtils.areStacksSameType(ingredient, (ItemStack)recipe.getKey()[1])) {
            this.arecipes
               .add(new CyclotronRecipeHandler.SmeltingSet((ItemStack)recipe.getKey()[0], (ItemStack)recipe.getKey()[1], (ItemStack)recipe.getValue()));
         }
      }
   }

   public Class<? extends GuiContainer> getGuiClass() {
      return null;
   }

   public void loadTransferRects() {
      this.transferRectsGui = new LinkedList<>();
      this.guiGui = new LinkedList<>();
      this.transferRects.add(new RecipeTransferRect(new Rectangle(44, 24, 24, 18), "cyclotronProcessing", new Object[0]));
      this.transferRectsGui.add(new RecipeTransferRect(new Rectangle(43, 16, 34, 34), "cyclotronProcessing", new Object[0]));
      this.guiGui.add(GUIMachineCyclotron.class);
      RecipeTransferRectHandler.registerRectsToGuis(this.getRecipeTransferRectGuis(), this.transferRects);
      RecipeTransferRectHandler.registerRectsToGuis(this.guiGui, this.transferRectsGui);
   }

   public void drawExtras(int recipe) {
      this.drawProgressBar(44, 24, 100, 119, 24, 16, 48, 0);
   }

   public TemplateRecipeHandler newInstance() {
      return super.newInstance();
   }

   public class SmeltingSet extends CachedRecipe {
      PositionedStack input1;
      PositionedStack input2;
      PositionedStack result;

      public SmeltingSet(ItemStack input1, ItemStack input2, ItemStack result) {
         super();
         input1.stackSize = 1;
         input2.stackSize = 1;
         this.input1 = new PositionedStack(input1, 21, 24);
         this.input2 = new PositionedStack(input2, 75, 24);
         this.result = new PositionedStack(result, 129, 24);
      }

      public List<PositionedStack> getIngredients() {
         return this.getCycledIngredients(CyclotronRecipeHandler.this.cycleticks / 48, Arrays.asList(this.input1, this.input2));
      }

      public PositionedStack getResult() {
         return this.result;
      }
   }
}
