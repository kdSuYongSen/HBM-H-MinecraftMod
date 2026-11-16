package com.hbm.handler.nei;

import codechicken.lib.gui.GuiDraw;
import codechicken.nei.NEIServerUtils;
import codechicken.nei.PositionedStack;
import codechicken.nei.recipe.TemplateRecipeHandler;
import codechicken.nei.recipe.TemplateRecipeHandler.CachedRecipe;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRect;
import codechicken.nei.recipe.TemplateRecipeHandler.RecipeTransferRectHandler;
import com.hbm.blocks.ModBlocks;
import com.hbm.config.CustomMachineConfigJSON;
import com.hbm.inventory.FluidStack;
import com.hbm.inventory.RecipesCommon;
import com.hbm.inventory.recipes.CustomMachineRecipes;
import com.hbm.items.machine.ItemFluidIcon;
import com.hbm.util.ItemStackUtil;
import com.hbm.util.Tuple;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;

public class CustomMachineHandler extends TemplateRecipeHandler {
   public LinkedList<RecipeTransferRect> transferRectsRec = new LinkedList<>();
   public LinkedList<Class<? extends GuiContainer>> guiRec = new LinkedList<>();
   public CustomMachineConfigJSON.MachineConfiguration conf;

   public TemplateRecipeHandler newInstance() {
      try {
         return new CustomMachineHandler(this.conf);
      } catch (Exception var2) {
         throw new RuntimeException(var2);
      }
   }

   public CustomMachineHandler(CustomMachineConfigJSON.MachineConfiguration conf) {
      this.conf = conf;
      this.loadTransferRects();
      RecipeTransferRectHandler.registerRectsToGuis(this.getRecipeTransferRectGuis(), this.transferRects);
   }

   public String getRecipeName() {
      return this.conf.localizedName;
   }

   public String getGuiTexture() {
      return "hbm:textures/gui/nei/gui_nei_custom.png";
   }

   public void loadCraftingRecipes(String outputId, Object... results) {
      if (outputId.equals("ntm_" + this.conf.unlocalizedName)) {
         List<CustomMachineRecipes.CustomMachineRecipe> recipes = CustomMachineRecipes.recipes.get(this.conf.recipeKey);
         if (recipes != null) {
            for (CustomMachineRecipes.CustomMachineRecipe recipe : recipes) {
               this.arecipes.add(new CustomMachineHandler.RecipeSet(recipe));
            }
         }
      } else {
         super.loadCraftingRecipes(outputId, results);
      }
   }

   public void loadCraftingRecipes(ItemStack result) {
      List<CustomMachineRecipes.CustomMachineRecipe> recipes = CustomMachineRecipes.recipes.get(this.conf.recipeKey);
      if (recipes != null) {
         label37:
         for (CustomMachineRecipes.CustomMachineRecipe recipe : recipes) {
            for (Tuple.Pair<ItemStack, Float> stack : recipe.outputItems) {
               if (NEIServerUtils.areStacksSameTypeCrafting(stack.getKey(), result)) {
                  this.arecipes.add(new CustomMachineHandler.RecipeSet(recipe));
                  continue label37;
               }
            }

            for (FluidStack fluid : recipe.outputFluids) {
               ItemStack drop = ItemFluidIcon.make(fluid);
               if (compareFluidStacks(result, drop)) {
                  this.arecipes.add(new CustomMachineHandler.RecipeSet(recipe));
                  break;
               }
            }
         }
      }
   }

   public void loadUsageRecipes(String inputId, Object... ingredients) {
      if (inputId.equals("ntm_" + this.conf.unlocalizedName)) {
         this.loadCraftingRecipes("ntm_" + this.conf.unlocalizedName);
      } else {
         super.loadUsageRecipes(inputId, ingredients);
      }
   }

   public void loadUsageRecipes(ItemStack ingredient) {
      List<CustomMachineRecipes.CustomMachineRecipe> recipes = CustomMachineRecipes.recipes.get(this.conf.recipeKey);
      if (recipes != null) {
         label45:
         for (CustomMachineRecipes.CustomMachineRecipe recipe : recipes) {
            for (RecipesCommon.AStack stack : recipe.inputItems) {
               for (ItemStack sta : stack.extractForNEI()) {
                  if (NEIServerUtils.areStacksSameTypeCrafting(ingredient, sta)) {
                     this.arecipes.add(new CustomMachineHandler.RecipeSet(recipe));
                     continue label45;
                  }
               }
            }

            for (FluidStack fluid : recipe.inputFluids) {
               ItemStack drop = ItemFluidIcon.make(fluid);
               if (compareFluidStacks(ingredient, drop)) {
                  this.arecipes.add(new CustomMachineHandler.RecipeSet(recipe));
                  break;
               }
            }
         }
      }
   }

   public static boolean compareFluidStacks(ItemStack sta1, ItemStack sta2) {
      return sta1.getItem() == sta2.getItem() && sta1.getItemDamage() == sta2.getItemDamage();
   }

   public void loadTransferRects() {
      if (this.conf != null) {
         this.transferRects.clear();
         this.transferRects.add(new RecipeTransferRect(new Rectangle(65, 23, 36, 18), "ntm_" + this.conf.unlocalizedName, new Object[0]));
         RecipeTransferRectHandler.registerRectsToGuis(this.getRecipeTransferRectGuis(), this.transferRects);
      }
   }

   public void drawExtras(int recipe) {
      CustomMachineHandler.RecipeSet Recipe = (CustomMachineHandler.RecipeSet)this.arecipes.get(recipe);
      int side = 83;
      if (Recipe.radiationAmount != 0.0F) {
         String radiation = "Radiation:" + Recipe.radiationAmount + "";
         GuiDraw.drawString(radiation, 160 - GuiDraw.fontRenderer.getStringWidth(radiation), 63, 589568);
      }

      if (Recipe.pollutionAmount != 0.0F) {
         String pollution = Recipe.pollutionType + ":" + Recipe.pollutionAmount + "";
         GuiDraw.drawString(pollution, 160 - GuiDraw.fontRenderer.getStringWidth(pollution), 75, 4210752);
      }

      if (this.conf.fluxMode) {
         String flux = "Flux:" + Recipe.flux + "";
         GuiDraw.drawString(flux, side - GuiDraw.fontRenderer.getStringWidth(flux) / 2, 16, 589568);
      }

      if (this.conf.maxHeat > 0 && Recipe.heat > 0) {
         String heat = "Heat:" + Recipe.heat + "";
         GuiDraw.drawString(heat, side - GuiDraw.fontRenderer.getStringWidth(heat) / 2, 8, 16711680);
      }
   }

   public class RecipeSet extends CachedRecipe {
      List<PositionedStack> inputs = new ArrayList<>();
      PositionedStack machine;
      List<PositionedStack> outputs = new ArrayList<>();
      public int flux = 0;
      public int heat = 0;
      public float radiationAmount = 0.0F;
      public String pollutionType;
      public float pollutionAmount = 0.0F;

      public RecipeSet(CustomMachineRecipes.CustomMachineRecipe recipe) {
         super();

         for (int i = 0; i < 3; i++) {
            if (recipe.inputFluids.length > i) {
               this.inputs.add(new PositionedStack(ItemFluidIcon.make(recipe.inputFluids[i]), 12 + i * 18, 6));
            }
         }

         for (int ix = 0; ix < 3; ix++) {
            if (recipe.inputItems.length > ix) {
               this.inputs.add(new PositionedStack(recipe.inputItems[ix].extractForNEI(), 12 + ix * 18, 24));
            }
         }

         for (int ixx = 3; ixx < 6; ixx++) {
            if (recipe.inputItems.length > ixx) {
               this.inputs.add(new PositionedStack(recipe.inputItems[ixx].extractForNEI(), 12 + (ixx - 3) * 18, 42));
            }
         }

         for (int ixxx = 0; ixxx < 3; ixxx++) {
            if (recipe.outputFluids.length > ixxx) {
               this.outputs.add(new PositionedStack(ItemFluidIcon.make(recipe.outputFluids[ixxx]), 102 + ixxx * 18, 6));
            }
         }

         for (int ixxxx = 0; ixxxx < 3; ixxxx++) {
            if (recipe.outputItems.length > ixxxx) {
               Tuple.Pair<ItemStack, Float> pair = recipe.outputItems[ixxxx];
               ItemStack out = pair.getKey().copy();
               if (pair.getValue() != 1.0F) {
                  ItemStackUtil.addTooltipToStack(out, EnumChatFormatting.RED + "" + (int)(pair.getValue() * 1000.0F) / 10.0 + "%");
               }

               this.outputs.add(new PositionedStack(out, 102 + ixxxx * 18, 24));
            }
         }

         for (int ixxxxx = 3; ixxxxx < 6; ixxxxx++) {
            if (recipe.outputItems.length > ixxxxx) {
               Tuple.Pair<ItemStack, Float> pair = recipe.outputItems[ixxxxx];
               ItemStack out = pair.getKey().copy();
               if (pair.getValue() != 1.0F) {
                  ItemStackUtil.addTooltipToStack(out, EnumChatFormatting.RED + "" + (int)(pair.getValue() * 1000.0F) / 10.0 + "%");
               }

               this.outputs.add(new PositionedStack(out, 102 + (ixxxxx - 3) * 18, 42));
            }
         }

         this.pollutionType = recipe.pollutionType;
         this.pollutionAmount = recipe.pollutionAmount;
         this.radiationAmount = recipe.radiationAmount;
         if (CustomMachineHandler.this.conf.fluxMode) {
            this.flux = recipe.flux;
         }

         if (CustomMachineHandler.this.conf.maxHeat > 0 && recipe.heat > 0) {
            this.heat = recipe.heat;
         }

         this.machine = new PositionedStack(
            new ItemStack(ModBlocks.custom_machine, 1, 100 + CustomMachineConfigJSON.niceList.indexOf(CustomMachineHandler.this.conf)), 75, 42
         );
      }

      public List<PositionedStack> getIngredients() {
         return this.getCycledIngredients(CustomMachineHandler.this.cycleticks / 20, this.inputs);
      }

      public PositionedStack getResult() {
         return this.outputs.get(0);
      }

      public List<PositionedStack> getOtherStacks() {
         List<PositionedStack> other = new ArrayList<>();
         other.addAll(this.inputs);
         other.add(this.machine);
         other.addAll(this.outputs);
         return this.getCycledIngredients(CustomMachineHandler.this.cycleticks / 20, other);
      }
   }
}
