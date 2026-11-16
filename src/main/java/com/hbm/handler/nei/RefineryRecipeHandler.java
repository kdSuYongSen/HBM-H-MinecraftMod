package com.hbm.handler.nei;

import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import codechicken.nei.recipe.TemplateRecipeHandler.CachedRecipe;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRect;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRectHandler;
import com.hbm.blocks.ModBlocks;
import com.hbm.handler.imc.ICompatNHNEI;
import com.hbm.inventory.gui.GUIMachineRefinery;
import com.hbm.inventory.recipes.RefineryRecipes;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;

public class RefineryRecipeHandler extends TemplateRecipeHandler implements ICompatNHNEI {
   public LinkedList<RecipeTransferRect> transferRectsRec = new LinkedList<>();
   public LinkedList<RecipeTransferRect> transferRectsGui = new LinkedList<>();
   public LinkedList<Class<? extends GuiContainer>> guiRec = new LinkedList<>();
   public LinkedList<Class<? extends GuiContainer>> guiGui = new LinkedList<>();

   @Override
   public ItemStack[] getMachinesForRecipe() {
      return new ItemStack[]{new ItemStack(ModBlocks.machine_refinery)};
   }

   @Override
   public String getRecipeID() {
      return "refinery";
   }

   public String getRecipeName() {
      return "Refinery";
   }

   public String getGuiTexture() {
      return "hbm:textures/gui/nei/gui_nei_refinery.png";
   }

   public Class<? extends GuiContainer> getGuiClass() {
      return null;
   }

   public TemplateRecipeHandler newInstance() {
      return super.newInstance();
   }

   public void loadCraftingRecipes(String outputId, Object... results) {
      if (outputId.equals("refinery") && this.getClass() == RefineryRecipeHandler.class) {
         Map<Object, Object[]> recipes = RefineryRecipes.getRefineryRecipe();

         for (Entry<Object, Object[]> recipe : recipes.entrySet()) {
            this.arecipes
               .add(
                  new RefineryRecipeHandler.SmeltingSet(
                     (ItemStack)recipe.getKey(),
                     (ItemStack)recipe.getValue()[0],
                     (ItemStack)recipe.getValue()[1],
                     (ItemStack)recipe.getValue()[2],
                     (ItemStack)recipe.getValue()[3],
                     (ItemStack)recipe.getValue()[4]
                  )
               );
         }
      } else {
         super.loadCraftingRecipes(outputId, results);
      }
   }

   public void loadCraftingRecipes(ItemStack result) {
      Map<Object, Object[]> recipes = RefineryRecipes.getRefineryRecipe();

      for (Entry<Object, Object[]> recipe : recipes.entrySet()) {
         if (this.compareFluidStacks((ItemStack)recipe.getValue()[0], result)
            || this.compareFluidStacks((ItemStack)recipe.getValue()[1], result)
            || this.compareFluidStacks((ItemStack)recipe.getValue()[2], result)
            || this.compareFluidStacks((ItemStack)recipe.getValue()[3], result)
            || this.compareFluidStacks((ItemStack)recipe.getValue()[4], result)) {
            this.arecipes
               .add(
                  new RefineryRecipeHandler.SmeltingSet(
                     (ItemStack)recipe.getKey(),
                     (ItemStack)recipe.getValue()[0],
                     (ItemStack)recipe.getValue()[1],
                     (ItemStack)recipe.getValue()[2],
                     (ItemStack)recipe.getValue()[3],
                     (ItemStack)recipe.getValue()[4]
                  )
               );
         }
      }
   }

   public void loadUsageRecipes(String inputId, Object... ingredients) {
      if (inputId.equals("refinery") && this.getClass() == RefineryRecipeHandler.class) {
         this.loadCraftingRecipes("refinery");
      } else {
         super.loadUsageRecipes(inputId, ingredients);
      }
   }

   public void loadUsageRecipes(ItemStack ingredient) {
      Map<Object, Object[]> recipes = RefineryRecipes.getRefineryRecipe();

      for (Entry<Object, Object[]> recipe : recipes.entrySet()) {
         if (this.compareFluidStacks(ingredient, (ItemStack)recipe.getKey())) {
            this.arecipes
               .add(
                  new RefineryRecipeHandler.SmeltingSet(
                     (ItemStack)recipe.getKey(),
                     (ItemStack)recipe.getValue()[0],
                     (ItemStack)recipe.getValue()[1],
                     (ItemStack)recipe.getValue()[2],
                     (ItemStack)recipe.getValue()[3],
                     (ItemStack)recipe.getValue()[4]
                  )
               );
         }
      }
   }

   private boolean compareFluidStacks(ItemStack sta1, ItemStack sta2) {
      return sta1.getItem() == sta2.getItem() && sta1.getItemDamage() == sta2.getItemDamage();
   }

   public void drawExtras(int recipe) {
      this.drawProgressBar(3, 6, 0, 86, 16, 52, 480, 7);
      this.drawProgressBar(78, 24, 16, 86, 24, 17, 48, 0);
   }

   public void loadTransferRects() {
      this.transferRectsGui = new LinkedList<>();
      this.guiGui = new LinkedList<>();
      this.transferRects.add(new RecipeTransferRect(new Rectangle(74, 23, 36, 18), "refinery", new Object[0]));
      this.transferRectsGui.add(new RecipeTransferRect(new Rectangle(34, 34, 14, 34), "refinery", new Object[0]));
      this.guiGui.add(GUIMachineRefinery.class);
      RecipeTransferRectHandler.registerRectsToGuis(this.getRecipeTransferRectGuis(), this.transferRects);
      RecipeTransferRectHandler.registerRectsToGuis(this.guiGui, this.transferRectsGui);
   }

   public class SmeltingSet extends CachedRecipe {
      PositionedStack input;
      PositionedStack result1;
      PositionedStack result2;
      PositionedStack result3;
      PositionedStack result4;
      PositionedStack result5;

      public SmeltingSet(ItemStack input, ItemStack result1, ItemStack result2, ItemStack result3, ItemStack result4, ItemStack result5) {
         super();
         input.stackSize = 1;
         this.input = new PositionedStack(input, 48, 24);
         this.result1 = new PositionedStack(result1, 111, 6);
         this.result2 = new PositionedStack(result2, 129, 15);
         this.result3 = new PositionedStack(result3, 111, 24);
         this.result4 = new PositionedStack(result4, 129, 33);
         this.result5 = new PositionedStack(result5, 111, 42);
      }

      public List<PositionedStack> getIngredients() {
         return this.getCycledIngredients(RefineryRecipeHandler.this.cycleticks / 48, Arrays.asList(this.input));
      }

      public List<PositionedStack> getOtherStacks() {
         List<PositionedStack> stacks = new ArrayList<>();
         stacks.add(this.result2);
         stacks.add(this.result3);
         stacks.add(this.result4);
         stacks.add(this.result5);
         return stacks;
      }

      public PositionedStack getResult() {
         return this.result1;
      }
   }
}
