package com.hbm.handler.nei;

import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import codechicken.nei.recipe.TemplateRecipeHandler.CachedRecipe;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRect;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRectHandler;
import com.hbm.blocks.ModBlocks;
import com.hbm.handler.imc.ICompatNHNEI;
import com.hbm.inventory.material.Mats;
import com.hbm.inventory.material.NTMMaterial;
import com.hbm.inventory.recipes.CrucibleRecipe;
import com.hbm.inventory.recipes.CrucibleRecipes;
import com.hbm.items.ModItems;
import com.hbm.items.machine.ItemScraps;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;

public class CrucibleAlloyingHandler extends TemplateRecipeHandler implements ICompatNHNEI {
   public LinkedList<RecipeTransferRect> transferRectsRec = new LinkedList<>();
   public LinkedList<Class<? extends GuiContainer>> guiRec = new LinkedList<>();

   @Override
   public ItemStack[] getMachinesForRecipe() {
      return new ItemStack[]{new ItemStack(ModBlocks.machine_crucible)};
   }

   @Override
   public String getRecipeID() {
      return "ntmCrucibleAlloying";
   }

   public String getRecipeName() {
      return "Crucible Alloying";
   }

   public String getGuiTexture() {
      return "hbm:textures/gui/nei/gui_nei_crucible.png";
   }

   public void loadCraftingRecipes(String outputId, Object... results) {
      if (outputId.equals("ntmCrucibleAlloying")) {
         for (CrucibleRecipe recipe : CrucibleRecipes.INSTANCE.recipeOrderedList) {
            this.arecipes.add(new CrucibleAlloyingHandler.RecipeSet(recipe));
         }
      } else {
         super.loadCraftingRecipes(outputId, results);
      }
   }

   public void loadCraftingRecipes(ItemStack result) {
      if (result.getItem() == ModItems.scraps) {
         NTMMaterial material = Mats.matById.get(result.getItemDamage());

         for (CrucibleRecipe recipe : CrucibleRecipes.INSTANCE.recipeOrderedList) {
            for (Mats.MaterialStack stack : recipe.output) {
               if (stack.material == material) {
                  this.arecipes.add(new CrucibleAlloyingHandler.RecipeSet(recipe));
                  break;
               }
            }
         }
      }
   }

   public void loadUsageRecipes(String inputId, Object... ingredients) {
      if (inputId.equals("ntmCrucibleAlloying")) {
         this.loadCraftingRecipes("ntmCrucibleAlloying");
      } else {
         super.loadUsageRecipes(inputId, ingredients);
      }
   }

   public void loadUsageRecipes(ItemStack ingredient) {
      if (ingredient.getItem() == ModItems.scraps) {
         NTMMaterial material = Mats.matById.get(ingredient.getItemDamage());

         for (CrucibleRecipe recipe : CrucibleRecipes.INSTANCE.recipeOrderedList) {
            for (Mats.MaterialStack stack : recipe.input) {
               if (stack.material == material) {
                  this.arecipes.add(new CrucibleAlloyingHandler.RecipeSet(recipe));
                  break;
               }
            }
         }
      }
   }

   public void loadTransferRects() {
      this.transferRects.add(new RecipeTransferRect(new Rectangle(65, 23, 36, 18), "ntmCrucibleAlloying", new Object[0]));
      RecipeTransferRectHandler.registerRectsToGuis(this.getRecipeTransferRectGuis(), this.transferRects);
   }

   public class RecipeSet extends CachedRecipe {
      List<PositionedStack> inputs = new ArrayList<>();
      PositionedStack crucible;
      List<PositionedStack> outputs = new ArrayList<>();

      public RecipeSet(CrucibleRecipe recipe) {
         super();
         List<ItemStack> inputs = new ArrayList<>();
         List<ItemStack> outputs = new ArrayList<>();

         for (Mats.MaterialStack stack : recipe.input) {
            inputs.add(ItemScraps.create(stack, true));
         }

         for (Mats.MaterialStack stack : recipe.output) {
            outputs.add(ItemScraps.create(stack, true));
         }

         this.crucible = new PositionedStack(new ItemStack(ModBlocks.machine_crucible), 75, 42);

         for (int i = 0; i < inputs.size(); i++) {
            PositionedStack pos = new PositionedStack(inputs.get(i), 12 + i % 3 * 18, 6 + i / 3 * 18);
            this.inputs.add(pos);
         }

         for (int i = 0; i < outputs.size(); i++) {
            PositionedStack pos = new PositionedStack(outputs.get(i), 102 + i % 3 * 18, 6 + i / 3 * 18);
            this.outputs.add(pos);
         }
      }

      public List<PositionedStack> getIngredients() {
         return this.getCycledIngredients(CrucibleAlloyingHandler.this.cycleticks / 20, this.inputs);
      }

      public PositionedStack getResult() {
         return this.outputs.get(0);
      }

      public List<PositionedStack> getOtherStacks() {
         List<PositionedStack> other = new ArrayList<>();
         other.addAll(this.inputs);
         other.add(this.crucible);
         other.addAll(this.outputs);
         return this.getCycledIngredients(CrucibleAlloyingHandler.this.cycleticks / 20, other);
      }
   }
}
