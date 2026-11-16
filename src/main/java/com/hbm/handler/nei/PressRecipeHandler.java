package com.hbm.handler.nei;

import codechicken.nei.NEIServerUtils;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import codechicken.nei.recipe.TemplateRecipeHandler.CachedRecipe;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRect;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRectHandler;
import com.hbm.blocks.ModBlocks;
import com.hbm.handler.imc.ICompatNHNEI;
import com.hbm.interfaces.Untested;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.gui.GUIMachineEPress;
import com.hbm.inventory.gui.GUIMachinePress;
import com.hbm.inventory.recipes.PressRecipes;
import com.hbm.items.machine.ItemStamp;
import com.hbm.util.Tuple;
import java.awt.Rectangle;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;

@Untested
public class PressRecipeHandler extends TemplateRecipeHandler implements ICompatNHNEI {
   public LinkedList<RecipeTransferRect> transferRectsRec = new LinkedList<>();
   public LinkedList<RecipeTransferRect> transferRectsPress = new LinkedList<>();
   public LinkedList<RecipeTransferRect> transferRectsEPress = new LinkedList<>();
   public LinkedList<Class<? extends GuiContainer>> guiRec = new LinkedList<>();
   public LinkedList<Class<? extends GuiContainer>> guiPress = new LinkedList<>();
   public LinkedList<Class<? extends GuiContainer>> guiEPress = new LinkedList<>();

   @Override
   public ItemStack[] getMachinesForRecipe() {
      return new ItemStack[]{new ItemStack(ModBlocks.machine_press), new ItemStack(ModBlocks.machine_epress), new ItemStack(ModBlocks.machine_conveyor_press)};
   }

   @Override
   public String getRecipeID() {
      return "pressing";
   }

   public String getRecipeName() {
      return "Press";
   }

   public String getGuiTexture() {
      return "hbm:textures/gui/nei/gui_nei_press.png";
   }

   public void loadCraftingRecipes(String outputId, Object... results) {
      if (outputId.equals("pressing") && this.getClass() == PressRecipeHandler.class) {
         HashMap<Tuple.Pair<RecipesCommon.AStack, ItemStamp.StampType>, ItemStack> recipes = PressRecipes.recipes;

         for (Entry<Tuple.Pair<RecipesCommon.AStack, ItemStamp.StampType>, ItemStack> recipe : recipes.entrySet()) {
            this.arecipes
               .add(new PressRecipeHandler.SmeltingSet(ItemStamp.stamps.get(recipe.getKey().getValue()), recipe.getKey().getKey(), recipe.getValue()));
         }
      } else {
         super.loadCraftingRecipes(outputId, results);
      }
   }

   public void loadCraftingRecipes(ItemStack result) {
      HashMap<Tuple.Pair<RecipesCommon.AStack, ItemStamp.StampType>, ItemStack> recipes = PressRecipes.recipes;

      for (Entry<Tuple.Pair<RecipesCommon.AStack, ItemStamp.StampType>, ItemStack> recipe : recipes.entrySet()) {
         if (NEIServerUtils.areStacksSameType(recipe.getValue(), result)) {
            this.arecipes
               .add(new PressRecipeHandler.SmeltingSet(ItemStamp.stamps.get(recipe.getKey().getValue()), recipe.getKey().getKey(), recipe.getValue()));
         }
      }
   }

   public void loadUsageRecipes(String inputId, Object... ingredients) {
      if (inputId.equals("pressing") && this.getClass() == PressRecipeHandler.class) {
         this.loadCraftingRecipes("pressing");
      } else {
         super.loadUsageRecipes(inputId, ingredients);
      }
   }

   public void loadUsageRecipes(ItemStack ingredient) {
      HashMap<Tuple.Pair<RecipesCommon.AStack, ItemStamp.StampType>, ItemStack> recipes = PressRecipes.recipes;

      for (Entry<Tuple.Pair<RecipesCommon.AStack, ItemStamp.StampType>, ItemStack> recipe : recipes.entrySet()) {
         RecipesCommon.AStack in = recipe.getKey().getKey();
         ItemStamp.StampType stamp = recipe.getKey().getValue();
         if (in.matchesRecipe(ingredient, true)) {
            this.arecipes
               .add(
                  new PressRecipeHandler.SmeltingSet(
                     ItemStamp.stamps.get(recipe.getKey().getValue()), new RecipesCommon.ComparableStack(ingredient), recipe.getValue()
                  )
               );
         } else if (ingredient.getItem() instanceof ItemStamp
            && ((ItemStamp)ingredient.getItem()).getStampType(ingredient.getItem(), ingredient.getItemDamage()) == stamp) {
            this.arecipes.add(new PressRecipeHandler.SmeltingSet(ingredient, recipe.getKey().getKey(), recipe.getValue()));
         }
      }
   }

   public Class<? extends GuiContainer> getGuiClass() {
      return null;
   }

   public void loadTransferRects() {
      this.transferRectsPress = new LinkedList<>();
      this.transferRectsEPress = new LinkedList<>();
      this.guiPress = new LinkedList<>();
      this.guiEPress = new LinkedList<>();
      this.transferRects.add(new RecipeTransferRect(new Rectangle(80, 23, 24, 18), "pressing", new Object[0]));
      this.transferRectsPress.add(new RecipeTransferRect(new Rectangle(98, 23, 24, 18), "pressing", new Object[0]));
      this.transferRectsEPress.add(new RecipeTransferRect(new Rectangle(37, 23, 24, 18), "pressing", new Object[0]));
      this.guiPress.add(GUIMachinePress.class);
      this.guiEPress.add(GUIMachineEPress.class);
      RecipeTransferRectHandler.registerRectsToGuis(this.getRecipeTransferRectGuis(), this.transferRects);
      RecipeTransferRectHandler.registerRectsToGuis(this.guiPress, this.transferRectsPress);
      RecipeTransferRectHandler.registerRectsToGuis(this.guiEPress, this.transferRectsEPress);
   }

   public void drawExtras(int recipe) {
      this.drawProgressBar(47, 24, 0, 86, 18, 18, 20, 1);
   }

   public TemplateRecipeHandler newInstance() {
      return super.newInstance();
   }

   public class SmeltingSet extends CachedRecipe {
      PositionedStack input;
      PositionedStack result;
      PositionedStack stamp;

      public SmeltingSet(Object stamp, RecipesCommon.AStack input, ItemStack result) {
         super();
         input.stacksize = 1;
         this.input = new PositionedStack(input.extractForNEI(), 48, 42);
         this.result = new PositionedStack(result, 111, 24);
         this.stamp = new PositionedStack(stamp, 48, 6, false);
      }

      public List<PositionedStack> getIngredients() {
         return this.getCycledIngredients(PressRecipeHandler.this.cycleticks / 48, Arrays.asList(this.input, this.stamp));
      }

      public PositionedStack getResult() {
         return this.result;
      }
   }
}
